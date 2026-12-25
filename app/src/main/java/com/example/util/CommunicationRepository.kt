package com.example.util

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

/** Patron, usta ve muhasebecinin ortak ekip sohbetindeki bir mesaj. */
data class TeamMessage(
    val id: String,
    val senderUid: String,
    val senderName: String,
    val senderRole: String,
    val text: String,
    val createdAt: Long
)

/** Kullanici ile super yonetici arasindaki destek yazismasi. */
data class SupportThread(
    val uid: String,
    val name: String,
    val email: String,
    val role: String,
    val companyId: String,
    val status: String,
    val lastMessage: String,
    val updatedAt: Long,
    val userUnread: Boolean,
    val adminUnread: Boolean,
    val appVersion: String
) {
    val isAnswered: Boolean get() = status == SupportStatus.ANSWERED
}

data class SupportMessage(
    val id: String,
    val senderUid: String,
    val fromAdmin: Boolean,
    val text: String,
    val createdAt: Long
)

object SupportStatus {
    const val OPEN = "OPEN"          // Kullanici yazdi, yonetici inceliyor
    const val ANSWERED = "ANSWERED"  // Yonetici cevap verdi
}

object CommunicationRepository {
    private const val TEAM = "company_messages"
    private const val SUPPORT = "support_threads"
    private const val MAX_LEN = 2000

    private val db get() = FirebaseFirestore.getInstance()
    val currentUid: String get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    fun roleTitle(role: String): String = when (role.uppercase()) {
        "PATRON" -> "Patron"
        "USTA" -> "Usta"
        "MUHASEBECI" -> "Muhasebeci"
        "ADMIN" -> "Destek ekibi"
        else -> role
    }

    // ------------------------------------------------------------------ Ekip sohbeti

    fun listenTeam(
        companyId: String,
        onChange: (List<TeamMessage>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration =
        db.collection(TEAM)
            .whereEqualTo("companyId", companyId)
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    onError(e.localizedMessage ?: "Mesajlar yüklenemedi")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().map { d ->
                    TeamMessage(
                        id = d.id,
                        senderUid = d.getString("senderUid").orEmpty(),
                        senderName = d.getString("senderName").orEmpty(),
                        senderRole = d.getString("senderRole").orEmpty(),
                        text = d.getString("text").orEmpty(),
                        createdAt = d.getLong("createdAt") ?: 0L
                    )
                }.sortedBy { it.createdAt }.takeLast(500)
                onChange(list)
            }

    fun sendTeam(
        companyId: String,
        senderName: String,
        senderRole: String,
        text: String,
        onDone: (Boolean) -> Unit
    ) {
        val clean = text.trim().take(MAX_LEN)
        if (clean.isEmpty() || companyId.isBlank() || currentUid.isBlank()) {
            onDone(false); return
        }
        val data = hashMapOf(
            "companyId" to companyId,
            "senderUid" to currentUid,
            "senderName" to senderName.ifBlank { roleTitle(senderRole) },
            "senderRole" to senderRole,
            "text" to clean,
            "createdAt" to System.currentTimeMillis(),
            "serverTime" to FieldValue.serverTimestamp()
        )
        db.collection(TEAM).add(data)
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    // ------------------------------------------------------------------ Destek (kullanici)

    fun listenMyThread(onChange: (SupportThread?) -> Unit): ListenerRegistration? {
        val uid = currentUid.ifBlank { return null }
        return db.collection(SUPPORT).document(uid).addSnapshotListener { d, _ ->
            onChange(if (d != null && d.exists()) d.toThread() else null)
        }
    }

    fun listenSupportMessages(
        threadUid: String,
        onChange: (List<SupportMessage>) -> Unit,
        onError: (String) -> Unit = {}
    ): ListenerRegistration =
        db.collection(SUPPORT).document(threadUid).collection("messages")
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    onError(e.localizedMessage ?: "Mesajlar yüklenemedi")
                    return@addSnapshotListener
                }
                onChange(
                    snap?.documents.orEmpty().map { d ->
                        SupportMessage(
                            id = d.id,
                            senderUid = d.getString("senderUid").orEmpty(),
                            fromAdmin = d.getBoolean("fromAdmin") == true,
                            text = d.getString("text").orEmpty(),
                            createdAt = d.getLong("createdAt") ?: 0L
                        )
                    }.sortedBy { it.createdAt }
                )
            }

    fun sendSupportFromUser(
        name: String,
        email: String,
        role: String,
        companyId: String,
        appVersion: String,
        text: String,
        onDone: (Boolean) -> Unit
    ) {
        val uid = currentUid
        val clean = text.trim().take(MAX_LEN)
        if (uid.isBlank() || clean.isEmpty()) { onDone(false); return }
        val now = System.currentTimeMillis()
        val threadRef = db.collection(SUPPORT).document(uid)
        val msgRef = threadRef.collection("messages").document()
        val thread = hashMapOf(
            "uid" to uid,
            "name" to name,
            "email" to email,
            "role" to role,
            "companyId" to companyId,
            "appVersion" to appVersion,
            "status" to SupportStatus.OPEN,
            "lastMessage" to clean.take(140),
            "updatedAt" to now,
            "adminUnread" to true,
            "userUnread" to false
        )
        val message = hashMapOf(
            "senderUid" to uid,
            "fromAdmin" to false,
            "text" to clean,
            "createdAt" to now
        )
        // Once konu belgesi (kurallar mesaj icin konunun sahibini kontrol eder), sonra mesaj.
        threadRef.set(thread, SetOptions.merge())
            .continueWithTask { t ->
                if (!t.isSuccessful) throw t.exception ?: IllegalStateException()
                msgRef.set(message)
            }
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun markThreadReadByUser() {
        val uid = currentUid.ifBlank { return }
        db.collection(SUPPORT).document(uid).update("userUnread", false)
    }

    // ------------------------------------------------------------------ Destek (super yonetici)

    fun listenAllThreads(
        onChange: (List<SupportThread>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration =
        db.collection(SUPPORT).addSnapshotListener { snap, e ->
            if (e != null) {
                onError(e.localizedMessage ?: "Geri bildirimler yüklenemedi")
                return@addSnapshotListener
            }
            onChange(snap?.documents.orEmpty().map { it.toThread() }.sortedByDescending { it.updatedAt })
        }

    fun sendSupportFromAdmin(threadUid: String, text: String, onDone: (Boolean) -> Unit) {
        val clean = text.trim().take(MAX_LEN)
        if (clean.isEmpty() || currentUid.isBlank()) { onDone(false); return }
        val now = System.currentTimeMillis()
        val threadRef = db.collection(SUPPORT).document(threadUid)
        val batch = db.batch()
        batch.set(
            threadRef.collection("messages").document(),
            hashMapOf("senderUid" to currentUid, "fromAdmin" to true, "text" to clean, "createdAt" to now)
        )
        batch.update(
            threadRef,
            mapOf(
                "status" to SupportStatus.ANSWERED,
                "lastMessage" to clean.take(140),
                "updatedAt" to now,
                "userUnread" to true,
                "adminUnread" to false
            )
        )
        batch.commit()
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    fun markThreadReadByAdmin(threadUid: String) {
        db.collection(SUPPORT).document(threadUid).update("adminUnread", false)
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toThread() = SupportThread(
        uid = getString("uid") ?: id,
        name = getString("name").orEmpty(),
        email = getString("email").orEmpty(),
        role = getString("role").orEmpty(),
        companyId = getString("companyId").orEmpty(),
        status = getString("status") ?: SupportStatus.OPEN,
        lastMessage = getString("lastMessage").orEmpty(),
        updatedAt = getLong("updatedAt") ?: 0L,
        userUnread = getBoolean("userUnread") == true,
        adminUnread = getBoolean("adminUnread") == true,
        appVersion = getString("appVersion").orEmpty()
    )
}
