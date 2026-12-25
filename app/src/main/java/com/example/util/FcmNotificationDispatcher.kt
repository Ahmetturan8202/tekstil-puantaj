package com.example.util

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object FcmNotificationDispatcher {

    private const val TAG = "FcmDispatcher"

    /**
     * Finds the Patron user(s) strictly belonging to [companyId] and creates
     * notification documents in Firestore so Cloud Functions (or the Patron's
     * active Firestore snapshot listener) delivers the alert.
     *
     * Never broadcasts to other workshops and never displays a fake local
     * notification on the sender's (Usta's) device.
     */
    fun notifyPatron(
        context: Context,
        companyId: String,
        companyName: String,
        title: String,
        message: String,
        eventType: String,
        senderName: String = "Usta",
        senderRole: String = "USTA",
        onResult: ((sentCount: Int) -> Unit)? = null
    ) {
        val normalizedCompanyId = companyId.trim().lowercase()
        if (normalizedCompanyId.isBlank()) {
            Log.w(TAG, "notifyPatron iptal edildi: companyId boş (eventType=$eventType)")
            onResult?.invoke(0)
            return
        }

        val currentUid = FirebaseAuth.getInstance().currentUser?.uid
        if (currentUid.isNullOrBlank()) {
            Log.w(TAG, "notifyPatron iptal edildi: aktif oturum (uid) yok")
            onResult?.invoke(0)
            return
        }

        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            var writtenCount = 0
            try {
                val db = FirebaseFirestore.getInstance()

                // Strictly filter by exact companyId AND role == "PATRON"
                val patronsSnapshot = db.collection("users")
                    .whereEqualTo("companyId", normalizedCompanyId)
                    .whereEqualTo("role", "PATRON")
                    .get()
                    .await()

                if (patronsSnapshot.isEmpty) {
                    Log.w(TAG, "companyId=$normalizedCompanyId için PATRON kullanıcısı bulunamadı.")
                }

                val seenTargetUids = mutableSetOf<String>()
                for (doc in patronsSnapshot.documents) {
                    val targetUid = doc.getString("uid")?.takeIf { it.isNotBlank() } ?: doc.id
                    if (!seenTargetUids.add(targetUid)) continue

                    val token = doc.getString("fcmToken")?.takeIf { it.isNotBlank() }
                    val notificationRecord = hashMapOf<String, Any?>(
                        "title" to title,
                        "body" to message,
                        "eventType" to eventType,
                        "companyId" to normalizedCompanyId,
                        "companyName" to companyName,
                        "targetUid" to targetUid,
                        "targetEmail" to doc.getString("email"),
                        "targetToken" to token,
                        "senderUid" to currentUid,
                        "senderName" to senderName,
                        "senderRole" to senderRole,
                        "timestamp" to System.currentTimeMillis(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "read" to false,
                        "status" to if (token != null) "PENDING" else "NO_TOKEN"
                    )

                    db.collection("notifications")
                        .add(notificationRecord.filterValues { it != null })
                        .await()
                    writtenCount++
                }

                Log.d(TAG, "Patron bildirimi Firestore'a yazıldı: $writtenCount hedef (companyId=$normalizedCompanyId)")

                if (writtenCount > 0) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            appContext,
                            "Patron'a iletildi",
                            Toast.LENGTH_SHORT
                        ).show()
                        onResult?.invoke(writtenCount)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        onResult?.invoke(0)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Bildirim dağıtımında hata (companyId=$normalizedCompanyId): ${e.message}", e)
                withContext(Dispatchers.Main) {
                    onResult?.invoke(0)
                }
            }
        }
    }
}
