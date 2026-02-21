package tg.oualoumi.djeupisne.bumayeapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputEditText
import tg.oualoumi.djeupisne.bumayeapp.models.Client
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class ClientDetailsActivity : AppCompatActivity() {

    private val currencyFormat = NumberFormat.getNumberInstance(Locale.FRANCE)

    private lateinit var toolbar: MaterialToolbar
    private lateinit var ivPhotoClient: ImageView
    private lateinit var btnChangePhoto: Button
    private lateinit var tvNomPrenoms: TextView
    private lateinit var tvTelephone: TextView
    private lateinit var tvNomPrenomsInfo: TextInputEditText
    private lateinit var tvTelephoneInfo: TextInputEditText
    private lateinit var tvDates: TextInputEditText
    private lateinit var tvSommeTotale: TextInputEditText
    private lateinit var tvAvance: TextInputEditText
    private lateinit var tvReste: TextInputEditText

    private lateinit var tvEpaule: TextView
    private lateinit var tvPoitrine: TextView
    private lateinit var tvLongueurTaille: TextView
    private lateinit var tvTourVentrale: TextView
    private lateinit var tvHanche: TextView
    private lateinit var tvLongueurCorsage: TextView
    private lateinit var tvCeinture: TextView
    private lateinit var tvLongueurJupe: TextView
    private lateinit var tvLongueurRobe: TextView
    private lateinit var tvLongueurManche: TextView
    private lateinit var tvTailleManche: TextView
    private lateinit var tvLongueurPantalon: TextView
    private lateinit var tvLongueurRobeCourte: TextView
    private lateinit var tvTourCuisson: TextView
    private lateinit var tvLongueurGenoux: TextView
    private lateinit var tvTourGenoux: TextView
    private lateinit var tvBas: TextView
    private lateinit var tvAutresMesures: TextView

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
            Toast.makeText(this, "Photo mise à jour", Toast.LENGTH_SHORT).show()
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
                Toast.makeText(this, "Photo mise à jour", Toast.LENGTH_SHORT).show()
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
        setContentView(R.layout.activity_client_detail)

        try {
            initViews()
            setupToolbar()
            setupPhotoButton()
            loadClientData()
        } catch (e: Exception) {
            e.printStackTrace()
            toast("Erreur lors du chargement: ${e.message}")
        }
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        ivPhotoClient = findViewById(R.id.ivPhotoClient)
        btnChangePhoto = findViewById(R.id.btnChangePhoto)

        tvNomPrenoms = findViewById(R.id.tvNomPrenoms)
        tvTelephone = findViewById(R.id.tvTelephone)

        tvNomPrenomsInfo = findViewById(R.id.tvNomPrenomsInfo)
        tvTelephoneInfo = findViewById(R.id.tvTelephoneInfo)
        tvDates = findViewById(R.id.tvDates)
        tvSommeTotale = findViewById(R.id.tvSommeTotale)
        tvAvance = findViewById(R.id.tvAvance)
        tvReste = findViewById(R.id.tvReste)

        tvEpaule = findViewById(R.id.tvEpaule)
        tvPoitrine = findViewById(R.id.tvPoitrine)
        tvLongueurTaille = findViewById(R.id.tvLongueurTaille)
        tvTourVentrale = findViewById(R.id.tvTourVentrale)
        tvHanche = findViewById(R.id.tvHanche)
        tvLongueurCorsage = findViewById(R.id.tvLongueurCorsage)
        tvCeinture = findViewById(R.id.tvCeinture)
        tvLongueurJupe = findViewById(R.id.tvLongueurJupe)
        tvLongueurRobe = findViewById(R.id.tvLongueurRobe)
        tvLongueurManche = findViewById(R.id.tvLongueurManche)
        tvTailleManche = findViewById(R.id.tvTailleManche)
        tvLongueurPantalon = findViewById(R.id.tvLongueurPantalon)
        tvLongueurRobeCourte = findViewById(R.id.tvLongueurRobeCourte)
        tvTourCuisson = findViewById(R.id.tvTourCuisson)
        tvLongueurGenoux = findViewById(R.id.tvLongueurGenoux)
        tvTourGenoux = findViewById(R.id.tvTourGenoux)
        tvBas = findViewById(R.id.tvBas)
        tvAutresMesures = findViewById(R.id.tvAutresMesures)
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupPhotoButton() {
        btnChangePhoto.setOnClickListener {
            showPhotoOptionsDialog()
        }
    }

    private fun showPhotoOptionsDialog() {
        val options = arrayOf("Prendre une photo", "Choisir dans la galerie", "Annuler")

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Mettre à jour la photo")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermission()
                    1 -> checkReadPermission()
                    // 2 est Annuler, donc ne rien faire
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

    private fun takePhoto() {
        try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val storageDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)
            tempPhotoFile = File.createTempFile(
                "client_update_${timeStamp}_",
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
            toast("Erreur: ${e.message}")
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "client_photo_update_$timeStamp.jpg"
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
        val client = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("CLIENT", Client::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("CLIENT") as? Client
        }

        client?.let { c ->
            supportActionBar?.title = getString(R.string.title_client_detail)
            tvNomPrenoms.text = c.nomPrenoms
            tvTelephone.text = c.telephone
            tvNomPrenomsInfo.setText(c.nomPrenoms)
            tvTelephoneInfo.setText(c.telephone)
            tvDates.setText("${c.dateCommande} → ${c.dateLivraison}")
            tvSommeTotale.setText(getString(R.string.format_currency, currencyFormat.format(c.sommeTotale)))
            tvAvance.setText(getString(R.string.format_currency, currencyFormat.format(c.avance)))

            val resteText = getString(R.string.format_currency, currencyFormat.format(c.reste))
            tvReste.setText(resteText)

            if (c.reste > 0) {
                tvReste.setTextColor(ContextCompat.getColor(this, R.color.error))
            } else {
                tvReste.setTextColor(ContextCompat.getColor(this, R.color.success))
                tvReste.setText(getString(R.string.status_balance_paid))
            }

            tvEpaule.text = c.epaule.ifEmpty { getString(R.string.default_text) }
            tvPoitrine.text = c.poitrine.ifEmpty { getString(R.string.default_text) }
            tvLongueurTaille.text = c.longueurTaille.ifEmpty { getString(R.string.default_text) }
            tvTourVentrale.text = c.tourVentrale.ifEmpty { getString(R.string.default_text) }
            tvHanche.text = c.hanche.ifEmpty { getString(R.string.default_text) }
            tvLongueurCorsage.text = c.longueurCorsage.ifEmpty { getString(R.string.default_text) }
            tvCeinture.text = c.ceinture.ifEmpty { getString(R.string.default_text) }
            tvLongueurJupe.text = c.longueurJupe.ifEmpty { getString(R.string.default_text) }
            tvLongueurRobe.text = c.longueurRobe.ifEmpty { getString(R.string.default_text) }
            tvLongueurManche.text = c.longueurManche.ifEmpty { getString(R.string.default_text) }
            tvTailleManche.text = c.tailleManche.ifEmpty { getString(R.string.default_text) }
            tvLongueurPantalon.text = c.longueurPantalon.ifEmpty { getString(R.string.default_text) }
            tvLongueurRobeCourte.text = c.longueurRobeCourte.ifEmpty { getString(R.string.default_text) }
            tvTourCuisson.text = c.tourCuisson.ifEmpty { getString(R.string.default_text) }
            tvLongueurGenoux.text = c.longueurGenoux.ifEmpty { getString(R.string.default_text) }
            tvTourGenoux.text = c.tourGenoux.ifEmpty { getString(R.string.default_text) }
            tvBas.text = c.bas.ifEmpty { getString(R.string.default_text) }
            tvAutresMesures.text = c.autresMesures.ifEmpty { getString(R.string.text_none) }

            if (c.photoPath.isNotEmpty()) {
                val file = File(c.photoPath)
                if (file.exists()) {
                    photoUri = Uri.fromFile(file)
                    photoPath = c.photoPath
                    ivPhotoClient.setImageURI(photoUri)
                }
            }

        } ?: run {
            toast(getString(R.string.error_data_not_found))
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}