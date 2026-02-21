package tg.oualoumi.djeupisne.tp1

import android.content.Intent
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import tg.oualoumi.djeupisne.tp1.AsteriskPasswordTransformationMethod

class MainActivity : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var togglePassword: TextView
    private lateinit var inscriptionText: TextView

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        trouverElements()
        configurerOeilMotDePasse()
        configurerBoutonConnexion()
        configurerLienInscription()
    }

    private fun trouverElements() {
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        togglePassword = findViewById(R.id.togglePassword)
        inscriptionText = findViewById(R.id.inscriptionText)
    }

    private fun configurerOeilMotDePasse() {
        passwordInput.transformationMethod = AsteriskPasswordTransformationMethod()
        togglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible

            if (isPasswordVisible) {
                passwordInput.transformationMethod = null
                togglePassword.text = "👁️"
            } else {
                passwordInput.transformationMethod = AsteriskPasswordTransformationMethod()
                togglePassword.text = "🙈"
            }

            passwordInput.setSelection(passwordInput.text.length)
        }




   }

    private fun configurerBoutonConnexion() {
        loginButton.setOnClickListener {
            if (champsSontValides()) {
                faireConnexion()
            }
        }
    }

    private fun configurerLienInscription() {
        inscriptionText.setOnClickListener {
            allerAPageInscription()
        }

        findViewById<TextView>(R.id.noAccount).setOnClickListener {
            allerAPageInscription()
        }
    }

    private fun champsSontValides(): Boolean {
        var toutEstValide = true

        if (!emailEstValide()) {
            toutEstValide = false
        }

        if (!motDePasseEstValide()) {
            toutEstValide = false
        }

        return toutEstValide
    }

    private fun emailEstValide(): Boolean {
        val email = emailInput.text.toString().trim()

        if (email.isEmpty()) {
            emailInput.error = "L'email est obligatoire"
            emailInput.requestFocus()
            return false
        }

        val regex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{4,}$")

        if (!regex.matches(email)) {
            emailInput.error = "Email invalide (ex: test@exemple.com)"
            emailInput.requestFocus()
            return false
        }

        emailInput.error = null
        return true
    }

    private fun motDePasseEstValide(): Boolean {
        val password = passwordInput.text.toString()

        if (password.isEmpty()) {
            passwordInput.error = "Le mot de passe est obligatoire"
            passwordInput.requestFocus()
            return false
        }

        if (password.length < 6) {
            passwordInput.error = "Le mot de passe doit avoir au moins 6 caractères"
            passwordInput.requestFocus()
            return false
        }

        passwordInput.error = null
        return true
    }

    private fun faireConnexion() {
        val email = emailInput.text.toString().trim()

        val message = """
            Connexion réussie !
            
            Email: $email
            Bienvenue !
        """.trimIndent()

        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun allerAPageInscription() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
}