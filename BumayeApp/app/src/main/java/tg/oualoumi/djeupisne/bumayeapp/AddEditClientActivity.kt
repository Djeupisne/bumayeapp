package tg.oualoumi.djeupisne.bumayeapp

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.material.textfield.TextInputEditText
import tg.oualoumi.djeupisne.bumayeapp.data.ClientRepository
import tg.oualoumi.djeupisne.bumayeapp.models.Client
import tg.oualoumi.djeupisne.bumayeapp.utils.Validator
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class AddEditClientActivity : AppCompatActivity() {

    private lateinit var ivPhotoClient: ImageView
    private lateinit var btnAddPhoto: Button
    private lateinit var etNomPrenoms: TextInputEditText
    private lateinit var etTelephone: TextInputEditText
    private lateinit var etDateCommande: TextInputEditText
    private lateinit var etDateLivraison: TextInputEditText
    private lateinit var etSommeTotale: TextInputEditText
    private lateinit var etAvance: TextInputEditText
    private lateinit var tvReste: TextView
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var etEpaule: EditText
    private lateinit var etPoitrine: EditText
    private lateinit var etLongueurTaille: EditText
    private lateinit var etTourVentrale: EditText
    private lateinit var etHanche: EditText
    private lateinit var etLongueurCorsage: EditText
    private lateinit var etCeinture: EditText
    private lateinit var etLongueurJupe: EditText
    private lateinit var etLongueurRobe: EditText
    private lateinit var etLongueurManche: EditText
    private lateinit var etTailleManche: EditText
    private lateinit var etLongueurPantalon: EditText
    private lateinit var etLongueurRobeCourte: EditText
    private lateinit var etTourCuisson: EditText
    private lateinit var etLongueurGenoux: EditText
    private lateinit var etTourGenoux: EditText
    private lateinit var etBas: EditText
    private lateinit var etAutresMesures: EditText

    private lateinit var clientRepository: ClientRepository

    private var isEditMode = false
    private var currentClient: Client? = null
    private val calendar = Calendar.getInstance()
    private val currencyFormat = NumberFormat.getNumberInstance(Locale.FRANCE)

    private var photoUri: Uri? = null
    private var photoPath: String? = null
    private var tempPhotoFile: File? = null


    private val takePhotoLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoFile != null) {
            photoUri = Uri.fromFile(tempPhotoFile)
            photoPath = tempPhotoFile?.absolutePath
            ivPhotoClient.setImageURI(photoUri)
            Toast.makeText(this, "Photo prise avec succès", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Échec de la prise de photo", Toast.LENGTH_SHORT).show()
        }
    }


    private val pickPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            photoPath = saveImageToInternalStorage(uri)
            if (photoPath != null) {
                photoUri = uri
                ivPhotoClient.setImageURI(uri)
                Toast.makeText(this, "Photo sélectionnée avec succès", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Erreur lors de la sauvegarde de l'image", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            takePhoto()
        } else {
            Toast.makeText(
                this,
                "Permission caméra refusée. Vous ne pouvez pas prendre de photos.",
                Toast.LENGTH_LONG
            ).show()
        }
    }


    private val requestReadPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pickPhotoLauncher.launch("image/*")
        } else {
            Toast.makeText(
                this,
                "Permission refusée. Vous ne pouvez pas sélectionner de photos.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_client)

        clientRepository = ClientRepository(this)

        initViews()

        currentClient = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("CLIENT", Client::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("CLIENT") as? Client
        }

        if (currentClient != null) {
            isEditMode = true
            title = getString(R.string.title_edit_client)
            loadClientData()
        } else {
            isEditMode = false
            title = getString(R.string.title_add_client)
            setupDefaultDates()
        }

        setupListeners()
    }

    private fun initViews() {
        ivPhotoClient = findViewById(R.id.ivPhotoClient)
        btnAddPhoto = findViewById(R.id.btnAddPhoto)
        etNomPrenoms = findViewById(R.id.etNomPrenoms)
        etTelephone = findViewById(R.id.etTelephone)
        etDateCommande = findViewById(R.id.etDateCommande)
        etDateLivraison = findViewById(R.id.etDateLivraison)
        etSommeTotale = findViewById(R.id.etSommeTotale)
        etAvance = findViewById(R.id.etAvance)
        tvReste = findViewById(R.id.tvReste)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)
        etEpaule = findViewById(R.id.etEpaule)
        etPoitrine = findViewById(R.id.etPoitrine)
        etLongueurTaille = findViewById(R.id.etLongueurTaille)
        etTourVentrale = findViewById(R.id.etTourVentrale)
        etHanche = findViewById(R.id.etHanche)
        etLongueurCorsage = findViewById(R.id.etLongueurCorsage)
        etCeinture = findViewById(R.id.etCeinture)
        etLongueurJupe = findViewById(R.id.etLongueurJupe)
        etLongueurRobe = findViewById(R.id.etLongueurRobe)
        etLongueurManche = findViewById(R.id.etLongueurManche)
        etTailleManche = findViewById(R.id.etTailleManche)
        etLongueurPantalon = findViewById(R.id.etLongueurPantalon)
        etLongueurRobeCourte = findViewById(R.id.etLongueurRobeCourte)
        etTourCuisson = findViewById(R.id.etTourCuisson)
        etLongueurGenoux = findViewById(R.id.etLongueurGenoux)
        etTourGenoux = findViewById(R.id.etTourGenoux)
        etBas = findViewById(R.id.etBas)
        etAutresMesures = findViewById(R.id.etAutresMesures)
    }

    private fun setupListeners() {
        btnSave.setOnClickListener { saveClient() }
        btnCancel.setOnClickListener { finish() }

        btnAddPhoto.setOnClickListener {
            showPhotoOptionsDialog()
        }

        etDateCommande.setOnClickListener { showDatePicker(etDateCommande) }
        etDateLivraison.setOnClickListener { showDatePicker(etDateLivraison) }

        etSommeTotale.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) calculateReste()
        }
        etAvance.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) calculateReste()
        }

        etSommeTotale.addTextChangedListener(createTextWatcher { calculateReste() })
        etAvance.addTextChangedListener(createTextWatcher { calculateReste() })
    }

    private fun showPhotoOptionsDialog() {
        val options = arrayOf("Prendre une photo", "Choisir dans la galerie", "Annuler")

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Photo du client")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermission()
                    1 -> checkReadPermission()

                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                takePhoto()
            }

            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Permission requise")
                    .setMessage("L'application a besoin de la permission caméra pour prendre des photos.")
                    .setPositiveButton("OK") { _, _ ->
                        requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                    .setNegativeButton("Annuler", null)
                    .show()
            }

            else -> {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun checkReadPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        when {
            ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED -> {
                pickPhotoLauncher.launch("image/*")
            }

            shouldShowRequestPermissionRationale(permission) -> {
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Permission requise")
                    .setMessage("L'application a besoin de la permission de lecture pour sélectionner des photos.")
                    .setPositiveButton("OK") { _, _ ->
                        requestReadPermissionLauncher.launch(permission)
                    }
                    .setNegativeButton("Annuler", null)
                    .show()
            }

            else -> {
                requestReadPermissionLauncher.launch(permission)
            }
        }
    }

    private fun createTextWatcher(onTextChanged: () -> Unit): android.text.TextWatcher {
        return object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                onTextChanged()
            }
        }
    }

    private fun takePhoto() {
        try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            tempPhotoFile = File.createTempFile(
                "client_${timeStamp}_",
                ".jpg",
                storageDir
            )

            photoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                tempPhotoFile!!
            )

            photoPath = tempPhotoFile?.absolutePath
            takePhotoLauncher.launch(photoUri)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "client_photo_$timeStamp.jpg"
            val file = File(filesDir, fileName)

            inputStream?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun loadClientData() {
        currentClient?.let { client ->
            etNomPrenoms.setText(client.nomPrenoms)
            etTelephone.setText(client.telephone)
            etDateCommande.setText(client.dateCommande)
            etDateLivraison.setText(client.dateLivraison)
            etSommeTotale.setText(client.sommeTotale.toString())
            etAvance.setText(client.avance.toString())
            tvReste.text = getString(R.string.text_balance_format, currencyFormat.format(client.reste))
            etEpaule.setText(client.epaule)
            etPoitrine.setText(client.poitrine)
            etLongueurTaille.setText(client.longueurTaille)
            etTourVentrale.setText(client.tourVentrale)
            etHanche.setText(client.hanche)
            etLongueurCorsage.setText(client.longueurCorsage)
            etCeinture.setText(client.ceinture)
            etLongueurJupe.setText(client.longueurJupe)
            etLongueurRobe.setText(client.longueurRobe)
            etLongueurManche.setText(client.longueurManche)
            etTailleManche.setText(client.tailleManche)
            etLongueurPantalon.setText(client.longueurPantalon)
            etLongueurRobeCourte.setText(client.longueurRobeCourte)
            etTourCuisson.setText(client.tourCuisson)
            etLongueurGenoux.setText(client.longueurGenoux)
            etTourGenoux.setText(client.tourGenoux)
            etBas.setText(client.bas)
            etAutresMesures.setText(client.autresMesures)

            if (client.photoPath.isNotEmpty()) {
                val file = File(client.photoPath)
                if (file.exists()) {
                    photoUri = Uri.fromFile(file)
                    photoPath = client.photoPath
                    ivPhotoClient.setImageURI(photoUri)
                } else {
                    photoPath = ""
                }
            } else {
                photoPath = ""
            }
        }
    }

    private fun setupDefaultDates() {
        val currentDate = Validator.getCurrentDate()
        etDateCommande.setText(currentDate)

        val livraisonDate = Validator.addDaysToDate(currentDate, 7)
        etDateLivraison.setText(livraisonDate)

        calculateReste()
    }

    private fun showDatePicker(editText: TextInputEditText) {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val date = "${selectedDay.toString().padStart(2, '0')}/${(selectedMonth + 1).toString().padStart(2, '0')}/$selectedYear"
            editText.setText(date)

            if (editText.id == R.id.etDateCommande) {
                val newLivraisonDate = Validator.addDaysToDate(date, 7)
                etDateLivraison.setText(newLivraisonDate)
            }
        }, year, month, day).show()
    }

    private fun calculateReste() {
        val sommeText = etSommeTotale.text.toString()
        val avanceText = etAvance.text.toString()

        if (sommeText.isNotEmpty() && avanceText.isNotEmpty() &&
            Validator.isNumeric(sommeText) && Validator.isNumeric(avanceText)) {
            val somme = sommeText.toDouble()
            val avance = avanceText.toDouble()
            val reste = somme - avance
            tvReste.text = getString(R.string.text_balance_format, currencyFormat.format(reste))

            if (reste > 0) {
                tvReste.setTextColor(ContextCompat.getColor(this, R.color.error))
            } else {
                tvReste.setTextColor(ContextCompat.getColor(this, R.color.success))
            }
        } else {
            tvReste.text = getString(R.string.text_balance_format, "0")
            tvReste.setTextColor(ContextCompat.getColor(this, R.color.success))
        }
    }

    private fun saveClient() {
        if (!validateForm()) {
            return
        }

        val sommeTotale = etSommeTotale.text.toString().toDoubleOrNull() ?: 0.0
        val avance = etAvance.text.toString().toDoubleOrNull() ?: 0.0
        val reste = sommeTotale - avance

        val client = Client(
            id = if (isEditMode) currentClient!!.id else clientRepository.getNextClientId(),
            nomPrenoms = etNomPrenoms.text.toString().trim(),
            telephone = etTelephone.text.toString().trim(),
            dateCommande = etDateCommande.text.toString().trim(),
            dateLivraison = etDateLivraison.text.toString().trim(),
            sommeTotale = sommeTotale,
            avance = avance,
            reste = reste,
            epaule = etEpaule.text.toString().trim(),
            poitrine = etPoitrine.text.toString().trim(),
            longueurTaille = etLongueurTaille.text.toString().trim(),
            tourVentrale = etTourVentrale.text.toString().trim(),
            hanche = etHanche.text.toString().trim(),
            longueurCorsage = etLongueurCorsage.text.toString().trim(),
            ceinture = etCeinture.text.toString().trim(),
            longueurJupe = etLongueurJupe.text.toString().trim(),
            longueurRobe = etLongueurRobe.text.toString().trim(),
            longueurManche = etLongueurManche.text.toString().trim(),
            tailleManche = etTailleManche.text.toString().trim(),
            longueurPantalon = etLongueurPantalon.text.toString().trim(),
            longueurRobeCourte = etLongueurRobeCourte.text.toString().trim(),
            tourCuisson = etTourCuisson.text.toString().trim(),
            longueurGenoux = etLongueurGenoux.text.toString().trim(),
            tourGenoux = etTourGenoux.text.toString().trim(),
            bas = etBas.text.toString().trim(),
            autresMesures = etAutresMesures.text.toString().trim(),
            photoPath = photoPath ?: ""
        )

        if (isEditMode) {
            clientRepository.updateClient(client)
            Toast.makeText(this, getString(R.string.msg_client_updated), Toast.LENGTH_SHORT).show()
        } else {
            clientRepository.addClient(client)
            Toast.makeText(this, getString(R.string.msg_client_added), Toast.LENGTH_SHORT).show()
        }

        setResult(Activity.RESULT_OK)
        finish()
    }

    private fun validateForm(): Boolean {
        var isValid = true

        etNomPrenoms.error = null
        etTelephone.error = null
        etDateCommande.error = null
        etDateLivraison.error = null
        etSommeTotale.error = null
        etAvance.error = null

        if (!Validator.isNotEmpty(etNomPrenoms.text.toString())) {
            etNomPrenoms.error = getString(R.string.error_required_field)
            etNomPrenoms.requestFocus()
            isValid = false
        }

        val telephone = etTelephone.text.toString().trim()
        if (!Validator.isNotEmpty(telephone)) {
            etTelephone.error = getString(R.string.error_required_field)
            etTelephone.requestFocus()
            isValid = false
        } else if (!Validator.isPhoneValid(telephone)) {
            etTelephone.error = getString(R.string.error_invalid_phone)
            etTelephone.requestFocus()
            isValid = false
        }

        val dateCommande = etDateCommande.text.toString().trim()
        if (!Validator.isNotEmpty(dateCommande)) {
            etDateCommande.error = getString(R.string.error_required_field)
            etDateCommande.requestFocus()
            isValid = false
        } else if (!Validator.isDateValid(dateCommande)) {
            etDateCommande.error = getString(R.string.error_invalid_date)
            etDateCommande.requestFocus()
            isValid = false
        }

        val dateLivraison = etDateLivraison.text.toString().trim()
        if (!Validator.isNotEmpty(dateLivraison)) {
            etDateLivraison.error = getString(R.string.error_required_field)
            etDateLivraison.requestFocus()
            isValid = false
        } else if (!Validator.isDateValid(dateLivraison)) {
            etDateLivraison.error = getString(R.string.error_invalid_date)
            etDateLivraison.requestFocus()
            isValid = false
        }

        if (Validator.isNotEmpty(dateCommande) && Validator.isNotEmpty(dateLivraison) &&
            !Validator.isDateEqualOrAfter(dateLivraison, dateCommande)) {
            etDateLivraison.error = getString(R.string.error_delivery_before_order)
            etDateLivraison.requestFocus()
            isValid = false
        }

        val sommeText = etSommeTotale.text.toString().trim()
        if (!Validator.isNotEmpty(sommeText)) {
            etSommeTotale.error = getString(R.string.error_required_field)
            etSommeTotale.requestFocus()
            isValid = false
        } else if (!Validator.isNumeric(sommeText)) {
            etSommeTotale.error = getString(R.string.error_invalid_amount)
            etSommeTotale.requestFocus()
            isValid = false
        } else {
            val somme = sommeText.toDouble()
            if (!Validator.isStrictlyPositiveAmount(somme)) {
                etSommeTotale.error = getString(R.string.error_zero_amount)
                etSommeTotale.requestFocus()
                isValid = false
            }
        }

        val avanceText = etAvance.text.toString().trim()
        if (!Validator.isNotEmpty(avanceText)) {
            etAvance.error = getString(R.string.error_required_field)
            etAvance.requestFocus()
            isValid = false
        } else if (!Validator.isNumeric(avanceText)) {
            etAvance.error = getString(R.string.error_invalid_amount)
            etAvance.requestFocus()
            isValid = false
        } else {
            val avance = avanceText.toDouble()
            if (!Validator.isPositiveAmount(avance)) {
                etAvance.error = getString(R.string.error_negative_advance)
                etAvance.requestFocus()
                isValid = false
            } else if (Validator.isNotEmpty(sommeText)) {
                val somme = sommeText.toDouble()
                if (avance > somme) {
                    etAvance.error = getString(R.string.error_advance_exceeds_total)
                    etAvance.requestFocus()
                    isValid = false
                }
            }
        }

        return isValid
    }
}