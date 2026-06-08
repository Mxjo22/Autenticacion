package com.example.authentication

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
class PushNotification : FirebaseMessagingService() {
    companion object {
        private const val TAG = "PushNotification"
        private const val CHANNEL_ID = "fcm_default_channel"
        fun obtenerToken() {
            FirebaseMessaging.getInstance().token
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val token = task.result
                        Log.d(TAG, "Token FCM: $token")
                    } else {
                        Log.w(TAG, "Error al obtener token", task.exception)
                    }
                }
        }
    }
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "Mensaje recibido de: ${remoteMessage.from}")
        val title = remoteMessage.notification?.title ?: "Notificación"
        val body  = remoteMessage.notification?.body  ?: "Tienes un nuevo mensaje"

        showNotification(title, body)
    }

    // Se llama cuando Firebase genera un nuevo token para este dispositivo
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Nuevo token FCM: $token")

        // Si el usuario está autenticado, guarda el token para uso futuro
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            Log.d(TAG, "Token listo para el usuario: $uid")
            // Aquí después puedes guardarlo en Firestore:
            // db.collection("users").document(uid).update("fcmToken", token)
        }
    }

    private fun showNotification(title: String, body: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Notificaciones Importantes",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para alertas prioritarias"
                enableLights(true)
                enableVibration(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)

        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }
}
