package com.example.authentication.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.authentication.MainActivity
import com.example.authentication.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: Button
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvGoRegister: TextView

    private lateinit var mAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_login)

        mAuth = FirebaseAuth.getInstance()

        initViews()
        setListeners()
    }

    override fun onStart() {
        super.onStart()
        if (mAuth.currentUser != null) {
            goToMain()
        }
    }

    private fun initViews() {
        btnBack          = findViewById(R.id.btnBack)
        tilEmail         = findViewById(R.id.tilEmail)
        tilPassword      = findViewById(R.id.tilPassword)
        etEmail          = findViewById(R.id.etEmail)
        etPassword       = findViewById(R.id.etPassword)
        btnLogin         = findViewById(R.id.btnLogin)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvGoRegister     = findViewById(R.id.tvGoRegister)
    }

    private fun setListeners() {

        btnBack.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        btnLogin.setOnClickListener { attemptLogin() }

        tvForgotPassword.setOnClickListener { sendPasswordReset() }

        tvGoRegister.setOnClickListener {
            Toast.makeText(this, "Registro próximamente", Toast.LENGTH_SHORT).show()
        }
    }

    private fun attemptLogin() {
        val email    = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty()) {
            tilEmail.error = "Ingresa tu correo"
            return
        } else {
            tilEmail.error = null
        }

        if (password.isEmpty()) {
            tilPassword.error = "Ingresa tu contraseña"
            return
        } else {
            tilPassword.error = null
        }

        btnLogin.isEnabled = false
        btnLogin.text = "Ingresando..."

        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val email = mAuth.currentUser?.email ?: "usuario"
                    showSuccessDialog(email)
                } else {
                    Toast.makeText(this,
                        "Correo o contraseña incorrectos",
                        Toast.LENGTH_LONG).show()
                    btnLogin.isEnabled = true
                    btnLogin.text = "Entrar"
                }
            }
    }

    private fun showSuccessDialog(email: String) {
        AlertDialog.Builder(this)
            .setTitle("✅ ¡Bienvenido!")
            .setMessage("Sesión iniciada correctamente con:\n$email")
            .setPositiveButton("Continuar") { _, _ ->
                goToMain()
            }
            .setCancelable(false)
            .show()
    }

    private fun goToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun sendPasswordReset() {
        val email = etEmail.text.toString().trim()
        if (email.isEmpty()) {
            tilEmail.error = "Ingresa tu correo primero"
            return
        }
        mAuth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this,
                        "Se envió un correo para restablecer tu contraseña.",
                        Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this,
                        "Error: ${task.exception?.message}",
                        Toast.LENGTH_LONG).show()
                }
            }
    }
}