package tg.oualoumi.djeupisne.tp1

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class LoginActivity : AppCompatActivity() {


    private lateinit var editTextNom: EditText
    private lateinit var editTextPrenom: EditText
    private lateinit var editTextDate: EditText
    private lateinit var spinnerFiliere: Spinner
    private lateinit var radioGroupSexe: RadioGroup
    private lateinit var checkBoxConditions: CheckBox
    private lateinit var buttonValider: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        initialiserElements()

        configurerSpinner()

        configurerDatePicker()

        configurerBouton()
    }

    private fun initialiserElements() {
        editTextNom = findViewById(R.id.edTextNom)
        editTextPrenom = findViewById(R.id.editTextPrenom)
        editTextDate = findViewById(R.id.editTextDate)
        spinnerFiliere = findViewById(R.id.spinnerFiliere)
        radioGroupSexe = findViewById(R.id.radioGroupSexe)
        checkBoxConditions = findViewById(R.id.checkBoxConditions)
        buttonValider = findViewById(R.id.buttonValider)
    }

    private fun configurerSpinner() {
        val filieres = arrayOf("Sélectionnez", "DA", "SRI", "SI", "IA-BD")

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            filieres
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFiliere.adapter = adapter
    }

    private fun configurerDatePicker() {
        editTextDate.setOnClickListener {
            val calendrier = Calendar.getInstance()
            val annee = calendrier.get(Calendar.YEAR)
            val mois = calendrier.get(Calendar.MONTH)
            val jour = calendrier.get(Calendar.DAY_OF_MONTH)

            val dialogueDate = DatePickerDialog(
                this,
                { _, anneeSelectionnee, moisSelectionne, jourSelectionne ->
                    val dateFormatee = "$jourSelectionne/${moisSelectionne + 1}/$anneeSelectionnee"
                    editTextDate.setText(dateFormatee)
                },
                annee,
                mois,
                jour
            )

            dialogueDate.show()
        }
    }

    private fun configurerBouton() {
        buttonValider.setOnClickListener {
            if (validerFormulaire()) {
                soumettreFormulaire()
            }
        }
    }

    private fun validerFormulaire(): Boolean {
        var formulaireValide = true

        if (editTextNom.text.isEmpty()) {
            editTextNom.error = "Le nom est obligatoire"
            formulaireValide = false
        }

        if (editTextPrenom.text.isEmpty()) {
            editTextPrenom.error = "Le prénom est obligatoire"
            formulaireValide = false
        }

        if (editTextDate.text.isEmpty()) {
            editTextDate.error = "La date est obligatoire"
            formulaireValide = false
        }

        if (spinnerFiliere.selectedItemPosition == 0) {
            Toast.makeText(this, "Sélectionnez une filière", Toast.LENGTH_SHORT).show()
            formulaireValide = false
        }

        if (radioGroupSexe.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Sélectionnez votre sexe", Toast.LENGTH_SHORT).show()
            formulaireValide = false
        }

        if (!checkBoxConditions.isChecked) {
            Toast.makeText(this, "Acceptez les conditions", Toast.LENGTH_SHORT).show()
            formulaireValide = false
        }

        return formulaireValide
    }

    private fun soumettreFormulaire() {
        val nom = editTextNom.text.toString()
        val prenom = editTextPrenom.text.toString()
        val date = editTextDate.text.toString()
        val filiere = spinnerFiliere.selectedItem.toString()

        val radioButtonSexe = findViewById<RadioButton>(radioGroupSexe.checkedRadioButtonId)
        val sexe = radioButtonSexe.text.toString()

        val message = """
            Inscription réussie !
            
            Nom : $nom
            Prénom : $prenom
            Date : $date
            Filière : $filiere
            Sexe : $sexe
        """.trimIndent()

        Toast.makeText(this, message, Toast.LENGTH_LONG).show()

        reinitialiserFormulaire()
    }

    private fun reinitialiserFormulaire() {
        editTextNom.text.clear()
        editTextPrenom.text.clear()
        editTextDate.text.clear()
        spinnerFiliere.setSelection(0)
        radioGroupSexe.clearCheck()
        checkBoxConditions.isChecked = false
    }
}