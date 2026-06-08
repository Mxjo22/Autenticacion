package com.example.authentication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.authentication.ui.login.LoginActivity

class WelcomeActivity : AppCompatActivity() {

    private lateinit var btnRegister: Button
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_welcome)

        initViews()
        setListeners()
    }

    private fun initViews() {
        btnRegister = findViewById(R.id.btnRegister)
        btnLogin    = findViewById(R.id.btnLogin)
    }

    private fun setListeners() {

        // Botón "Registrarse" → por ahora va a Login (luego se cambia a RegisterActivity)
        btnRegister.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // Botón "Iniciar sesión" → abre LoginActivity
        btnLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }
}