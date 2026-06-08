package com.example.authentication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        PushNotification.obtenerToken()

        // Arranca tu servicio de segundo plano
        val intentBackgroundService = Intent(this, PushNotification::class.java)
        startService(intentBackgroundService)

        // METODO PARA OBTENER EL TOKEN DE FIREBASE
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM_TOKEN", "Error al obtener el token", task.exception)
                return@addOnCompleteListener
            }

            // Este es el token que necesitas copiar
            val token = task.result
            Log.d("FCM_TOKEN", "Tu Token actual es: $token")
        }
    }
}