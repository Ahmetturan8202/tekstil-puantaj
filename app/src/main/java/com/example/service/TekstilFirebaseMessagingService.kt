package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class TekstilFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "FCM mesajı alındı. Gönderen: ${remoteMessage.from}")

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "Tekstil Puantaj Bildirimi"

        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: "Yeni bir işlem kaydedildi."

        showLocalNotification(
            context = applicationContext,
            title = title,
            body = body,
            notificationId = (System.currentTimeMillis() % 100000).toInt()
        )
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Yeni FCM cihaz token'ı oluşturuldu: $token")
        saveTokenToFirestore(token)
    }

    private fun saveTokenToFirestore(token: String) {
        try {
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid.isNullOrBlank()) {
                Log.w(TAG, "FCM token kaydedilmedi: aktif kullanıcı uid yok")
                return
            }

            val tokenData = mapOf(
                "fcmToken" to token,
                "fcmUpdatedAt" to System.currentTimeMillis(),
                "fcmDevice" to Build.MODEL
            )

            FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .set(tokenData, SetOptions.merge())
        } catch (e: Exception) {
            Log.e(TAG, "Token Firestore'a kaydedilirken hata: ${e.message}", e)
        }
    }

    companion object {
        private const val TAG = "TekstilFCMService"
        const val CHANNEL_ID = "tekstil_yoklama_channel"
        const val CHANNEL_NAME = "Tekstil Yoklama & Finans Bildirimleri"

        fun showLocalNotification(
            context: Context,
            title: String,
            body: String,
            notificationId: Int = (System.currentTimeMillis() % 100000).toInt()
        ) {
            try {
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Yoklama, avans ve maaş bildirimleri"
                        enableVibration(true)
                        enableLights(true)
                    }
                    notificationManager.createNotificationChannel(channel)
                }

                val intent = Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra("from_fcm", true)
                    putExtra("notification_title", title)
                    putExtra("notification_body", body)
                }

                val pendingIntent = PendingIntent.getActivity(
                    context,
                    notificationId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

                val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setAutoCancel(true)
                    .setSound(defaultSoundUri)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setContentIntent(pendingIntent)

                notificationManager.notify(notificationId, notificationBuilder.build())
            } catch (e: Exception) {
                Log.e(TAG, "Bildirim gösterilirken hata oluştu: ${e.message}", e)
            }
        }
    }
}
