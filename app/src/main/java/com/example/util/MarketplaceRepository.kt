package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/*
 * İş ilanları pazaryeri: mal diktirmek isteyen firmalar ilan verir, atölye patronları
 * ilanları görüp iletişime geçer. Firma bir patronun talebini onaylayınca iş, o patronun
 * Fason listesine kendiliğinden eklenir.
 *
 * Ücretsiz kalmak için fotoğraflar/dosyalar Firebase Storage yerine sıkıştırılıp
 * Firestore belgelerinde (base64) saklanır.
 *
 * Koleksiyonlar:
 *  firms/{uid}                         firma profili
 *  job_listings/{id}                   ilan (küçük önizleme resmi dahil)
 *  listing_media/{listingId}_{n}       ilan fotoğrafları ve dosyası
 *  listing_requests/{listingId}_{uid}  patronun talebi (+ messages alt koleksiyonu)
 *  firm_reviews/{firmUid}_{patronUid}  patronların firma puanı ve yorumu
 */

object MarketOptions {
    val SECTIONS = listOf("Kesim", "Dikim", "Overlok", "Ütü-Paket", "Nakış", "Baskı", "Komple (A-Z)")
    val PRODUCTS = listOf(
        "Gömlek", "Penye / Tişört", "Kot", "Pantolon", "Elbise", "Etek", "Sweatshirt",
        "Eşofman", "Mont / Kaban", "Ceket", "Bebe / Çocuk", "İç giyim", "Diğer"
    )
}

object ListingStatus {
    const val OPEN = "OPEN"
    const val AWARDED = "AWARDED"
    const val CLOSED = "CLOSED"
}

object RequestStatus {
    const val PENDING = "PENDING"
    const val ACCEPTED = "ACCEPTED"
    const val REJECTED = "REJECTED"
}

data class FirmProfile(
    val uid: String = "",
    val name: String = "",
    val contactName: String = "",
    val phone: String = "",
    val city: String = "",
    val email: String = "",
    val about: String = ""
)

data class JobListing(
    val id: String = "",
    val firmUid: String = "",
    val firmName: String = "",
    val firmCity: String = "",
    val title: String = "",
    val productType: String = "",
    val sections: List<String> = emptyList(),
    val quantity: Int = 0,
    val unitPrice: Double = 0.0,
    val deadline: String = "",
    val fabric: String = "",
    val sizes: String = "",
    val description: String = "",
    val fileLink: String = "",
    val photoCount: Int = 0,
    val fileName: String = "",
    val thumb: String = "",
    val status: String = ListingStatus.OPEN,
    val awardedPatronUid: String = "",
    val awardedCompanyName: String = "",
    val requestCount: Int = 0,
    val createdAt: Long = 0L
) {
    val totalValue: Double get() = quantity * unitPrice
}

data class ListingRequest(
    val id: String = "",
    val listingId: String = "",
    val listingTitle: String = "",
    val firmUid: String = "",
    val firmName: String = "",
    val patronUid: String = "",
    val patronName: String = "",
    val companyName: String = "",
    val phone: String = "",
    val message: String = "",
    val offerPrice: Double = 0.0,
    val quantity: Int = 0,
    val deadline: String = "",
    val status: String = RequestStatus.PENDING,
    val imported: Boolean = false,
    val firmUnread: Boolean = true,
    val patronUnread: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class ChatMessage(val id: String, val senderUid: String, val text: String, val createdAt: Long)

data class FirmReview(
    val firmUid: String = "",
    val patronUid: String = "",
    val patronName: String = "",
    val stars: Int = 0,
    val comment: String = "",
    val createdAt: Long = 0L
)

data class FirmRating(val average: Double, val count: Int)

/** Yüklemeye hazır, sıkıştırılmış ek. */
data class MediaPayload(val kind: String, val name: String, val mime: String, val base64: String)

object MarketplaceRepository {
    private const val FIRMS = "firms"
    private const val LISTINGS = "job_listings"
    private const val MEDIA = "listing_media"
    private const val REQUESTS = "listing_requests"
    private const val REVIEWS = "firm_reviews"

    private val db get() = FirebaseFirestore.getInstance()
    val uid: String get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    val email: String get() = FirebaseAuth.getInstance().currentUser?.email.orEmpty()
    val displayName: String get() = FirebaseAuth.getInstance().currentUser?.displayName.orEmpty()

    // ------------------------------------------------------------------ Firma profili

    suspend fun loadMyFirm(): FirmProfile? {
        if (uid.isBlank()) return null
        val d = db.collection(FIRMS).document(uid).get().await()
        if (!d.exists()) return null
        return FirmProfile(
            uid = d.id,
            name = d.getString("name").orEmpty(),
            contactName = d.getString("contactName").orEmpty(),
            phone = d.getString("phone").orEmpty(),
            city = d.getString("city").orEmpty(),
            email = d.getString("email").orEmpty(),
            about = d.getString("about").orEmpty()
        )
    }

    suspend fun loadFirm(firmUid: String): FirmProfile? = runCatching {
        val d = db.collection(FIRMS).document(firmUid).get().await()
        if (!d.exists()) null else FirmProfile(
            uid = d.id,
            name = d.getString("name").orEmpty(),
            contactName = d.getString("contactName").orEmpty(),
            phone = d.getString("phone").orEmpty(),
            city = d.getString("city").orEmpty(),
            email = d.getString("email").orEmpty(),
            about = d.getString("about").orEmpty()
        )
    }.getOrNull()

    suspend fun saveMyFirm(p: FirmProfile) {
        db.collection(FIRMS).document(uid).set(
            mapOf(
                "uid" to uid,
                "name" to p.name.trim(),
                "contactName" to p.contactName.trim(),
                "phone" to p.phone.trim(),
                "city" to p.city.trim(),
                "email" to email,
                "about" to p.about.trim(),
                "updatedAt" to System.currentTimeMillis()
            ),
            SetOptions.merge()
        ).await()
    }

    // ------------------------------------------------------------------ İlanlar

    private fun toListing(id: String, m: Map<String, Any?>): JobListing = JobListing(
        id = id,
        firmUid = m["firmUid"] as? String ?: "",
        firmName = m["firmName"] as? String ?: "",
        firmCity = m["firmCity"] as? String ?: "",
        title = m["title"] as? String ?: "",
        productType = m["productType"] as? String ?: "",
        sections = (m["sections"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
        quantity = (m["quantity"] as? Number)?.toInt() ?: 0,
        unitPrice = (m["unitPrice"] as? Number)?.toDouble() ?: 0.0,
        deadline = m["deadline"] as? String ?: "",
        fabric = m["fabric"] as? String ?: "",
        sizes = m["sizes"] as? String ?: "",
        description = m["description"] as? String ?: "",
        fileLink = m["fileLink"] as? String ?: "",
        photoCount = (m["photoCount"] as? Number)?.toInt() ?: 0,
        fileName = m["fileName"] as? String ?: "",
        thumb = m["thumb"] as? String ?: "",
        status = m["status"] as? String ?: ListingStatus.OPEN,
        awardedPatronUid = m["awardedPatronUid"] as? String ?: "",
        awardedCompanyName = m["awardedCompanyName"] as? String ?: "",
        requestCount = (m["requestCount"] as? Number)?.toInt() ?: 0,
        createdAt = (m["createdAt"] as? Number)?.toLong() ?: 0L
    )

    /** Patronların gördüğü açık ilanlar (en yüksek fiyattan en düşüğe sıralama ekranda yapılır). */
    fun listenOpenListings(onChange: (List<JobListing>) -> Unit, onError: (String) -> Unit): ListenerRegistration =
        db.collection(LISTINGS)
            .whereEqualTo("status", ListingStatus.OPEN)
            .addSnapshotListener { snap, e ->
                if (e != null) { onError(e.localizedMessage ?: "İlanlar yüklenemedi"); return@addSnapshotListener }
                onChange(snap?.documents.orEmpty().map { toListing(it.id, it.data.orEmpty()) })
            }

    fun listenMyListings(onChange: (List<JobListing>) -> Unit, onError: (String) -> Unit): ListenerRegistration =
        db.collection(LISTINGS)
            .whereEqualTo("firmUid", uid)
            .addSnapshotListener { snap, e ->
                if (e != null) { onError(e.localizedMessage ?: "İlanlar yüklenemedi"); return@addSnapshotListener }
                onChange(snap?.documents.orEmpty().map { toListing(it.id, it.data.orEmpty()) }.sortedByDescending { it.createdAt })
            }

    suspend fun createListing(firm: FirmProfile, l: JobListing, media: List<MediaPayload>, thumb: String): String {
        val ref = db.collection(LISTINGS).document()
        val photos = media.filter { it.kind == "photo" }
        val file = media.firstOrNull { it.kind == "file" }
        // Önce ekler, sonra ilan: ilan görünür olduğunda fotoğraflar hazır olsun
        media.forEachIndexed { i, p ->
            db.collection(MEDIA).document("${ref.id}_$i").set(
                mapOf(
                    "listingId" to ref.id,
                    "firmUid" to uid,
                    "index" to i,
                    "kind" to p.kind,
                    "name" to p.name,
                    "mime" to p.mime,
                    "data" to p.base64
                )
            ).await()
        }
        ref.set(
            mapOf(
                "firmUid" to uid,
                "firmName" to firm.name,
                "firmCity" to firm.city,
                "title" to l.title.trim(),
                "productType" to l.productType,
                "sections" to l.sections,
                "quantity" to l.quantity,
                "unitPrice" to l.unitPrice,
                "deadline" to l.deadline,
                "fabric" to l.fabric.trim(),
                "sizes" to l.sizes.trim(),
                "description" to l.description.trim(),
                "fileLink" to l.fileLink.trim(),
                "photoCount" to photos.size,
                "mediaCount" to media.size,
                "fileName" to (file?.name ?: ""),
                "thumb" to thumb,
                "status" to ListingStatus.OPEN,
                "requestCount" to 0,
                "createdAt" to System.currentTimeMillis()
            )
        ).await()
        return ref.id
    }

    suspend fun setListingStatus(listingId: String, status: String) {
        db.collection(LISTINGS).document(listingId).update("status", status).await()
    }

    suspend fun deleteListing(l: JobListing) {
        val media = db.collection(MEDIA).whereEqualTo("listingId", l.id).whereEqualTo("firmUid", uid).get().await()
        media.documents.forEach { it.reference.delete().await() }
        db.collection(LISTINGS).document(l.id).delete().await()
    }

    /** İlanın tüm ekleri (fotoğraflar sırayla, en sonda dosya). */
    suspend fun loadMedia(listingId: String): List<MediaPayload> {
        val snap = db.collection(MEDIA).whereEqualTo("listingId", listingId).get().await()
        return snap.documents
            .sortedBy { (it.getLong("index") ?: 0L) }
            .map {
                MediaPayload(
                    kind = it.getString("kind").orEmpty(),
                    name = it.getString("name").orEmpty(),
                    mime = it.getString("mime").orEmpty(),
                    base64 = it.getString("data").orEmpty()
                )
            }
    }

    // ------------------------------------------------------------------ Talepler (patron -> firma)

    private fun toRequest(id: String, m: Map<String, Any?>) = ListingRequest(
        id = id,
        listingId = m["listingId"] as? String ?: "",
        listingTitle = m["listingTitle"] as? String ?: "",
        firmUid = m["firmUid"] as? String ?: "",
        firmName = m["firmName"] as? String ?: "",
        patronUid = m["patronUid"] as? String ?: "",
        patronName = m["patronName"] as? String ?: "",
        companyName = m["companyName"] as? String ?: "",
        phone = m["phone"] as? String ?: "",
        message = m["message"] as? String ?: "",
        offerPrice = (m["offerPrice"] as? Number)?.toDouble() ?: 0.0,
        quantity = (m["quantity"] as? Number)?.toInt() ?: 0,
        deadline = m["deadline"] as? String ?: "",
        status = m["status"] as? String ?: RequestStatus.PENDING,
        imported = m["imported"] as? Boolean ?: false,
        firmUnread = m["firmUnread"] as? Boolean ?: false,
        patronUnread = m["patronUnread"] as? Boolean ?: false,
        createdAt = (m["createdAt"] as? Number)?.toLong() ?: 0L,
        updatedAt = (m["updatedAt"] as? Number)?.toLong() ?: 0L
    )

    fun listenRequestsForFirm(onChange: (List<ListingRequest>) -> Unit, onError: (String) -> Unit): ListenerRegistration =
        db.collection(REQUESTS).whereEqualTo("firmUid", uid)
            .addSnapshotListener { snap, e ->
                if (e != null) { onError(e.localizedMessage ?: "Talepler yüklenemedi"); return@addSnapshotListener }
                onChange(snap?.documents.orEmpty().map { toRequest(it.id, it.data.orEmpty()) }.sortedByDescending { it.updatedAt })
            }

    fun listenRequestsForPatron(onChange: (List<ListingRequest>) -> Unit, onError: (String) -> Unit): ListenerRegistration =
        db.collection(REQUESTS).whereEqualTo("patronUid", uid)
            .addSnapshotListener { snap, e ->
                if (e != null) { onError(e.localizedMessage ?: "Talepler yüklenemedi"); return@addSnapshotListener }
                onChange(snap?.documents.orEmpty().map { toRequest(it.id, it.data.orEmpty()) }.sortedByDescending { it.updatedAt })
            }

    suspend fun sendRequest(l: JobListing, companyName: String, phone: String, message: String, offerPrice: Double) {
        val id = "${l.id}_$uid"
        val now = System.currentTimeMillis()
        val ref = db.collection(REQUESTS).document(id)
        val existing = ref.get().await()
        val data = mutableMapOf<String, Any>(
            "listingId" to l.id,
            "listingTitle" to l.title,
            "firmUid" to l.firmUid,
            "firmName" to l.firmName,
            "patronUid" to uid,
            "patronName" to displayName.ifBlank { email },
            "companyName" to companyName,
            "phone" to phone.trim(),
            "message" to message.trim(),
            "offerPrice" to offerPrice,
            "quantity" to l.quantity,
            "deadline" to l.deadline,
            "firmUnread" to true,
            "patronUnread" to false,
            "updatedAt" to now
        )
        if (!existing.exists()) {
            data["status"] = RequestStatus.PENDING
            data["imported"] = false
            data["createdAt"] = now
        }
        ref.set(data, SetOptions.merge()).await()
        if (message.isNotBlank()) {
            ref.collection("messages").add(mapOf("senderUid" to uid, "text" to message.trim(), "createdAt" to now)).await()
        }
        if (!existing.exists()) {
            runCatching { db.collection(LISTINGS).document(l.id).update("requestCount", FieldValue.increment(1)).await() }
        }
    }

    /** Firma bir talebi onaylar: ilan kapanır, iş patronun Fason listesine düşer. */
    suspend fun acceptRequest(r: ListingRequest) {
        val now = System.currentTimeMillis()
        db.collection(REQUESTS).document(r.id).update(
            mapOf("status" to RequestStatus.ACCEPTED, "patronUnread" to true, "firmUnread" to false, "updatedAt" to now)
        ).await()
        db.collection(LISTINGS).document(r.listingId).update(
            mapOf("status" to ListingStatus.AWARDED, "awardedPatronUid" to r.patronUid, "awardedCompanyName" to r.companyName)
        ).await()
        notify(r.patronUid, "İşi aldınız: ${r.listingTitle}", "${r.firmName} talebinizi onayladı. İş Fason listenize eklendi.", "LISTING_ACCEPTED")
    }

    suspend fun rejectRequest(r: ListingRequest) {
        db.collection(REQUESTS).document(r.id).update(
            mapOf("status" to RequestStatus.REJECTED, "patronUnread" to true, "firmUnread" to false, "updatedAt" to System.currentTimeMillis())
        ).await()
    }

    suspend fun markImported(requestId: String) {
        db.collection(REQUESTS).document(requestId).update("imported", true).await()
    }

    suspend fun markRead(r: ListingRequest, asFirm: Boolean) {
        runCatching {
            db.collection(REQUESTS).document(r.id).update(if (asFirm) "firmUnread" else "patronUnread", false).await()
        }
    }

    fun listenMessages(requestId: String, onChange: (List<ChatMessage>) -> Unit): ListenerRegistration =
        db.collection(REQUESTS).document(requestId).collection("messages")
            .addSnapshotListener { snap, _ ->
                onChange(
                    snap?.documents.orEmpty().map {
                        ChatMessage(it.id, it.getString("senderUid").orEmpty(), it.getString("text").orEmpty(), it.getLong("createdAt") ?: 0L)
                    }.sortedBy { it.createdAt }
                )
            }

    suspend fun sendMessage(r: ListingRequest, text: String, asFirm: Boolean) {
        val now = System.currentTimeMillis()
        val ref = db.collection(REQUESTS).document(r.id)
        ref.collection("messages").add(mapOf("senderUid" to uid, "text" to text.trim().take(2000), "createdAt" to now)).await()
        ref.update(
            mapOf(
                (if (asFirm) "patronUnread" else "firmUnread") to true,
                "updatedAt" to now
            )
        ).await()
        if (asFirm) notify(r.patronUid, "${r.firmName}: yeni mesaj", text.take(120), "LISTING_MESSAGE")
    }

    // ------------------------------------------------------------------ Puan ve yorum

    suspend fun loadReviews(firmUid: String): List<FirmReview> = runCatching {
        db.collection(REVIEWS).whereEqualTo("firmUid", firmUid).get().await().documents.map {
            FirmReview(
                firmUid = it.getString("firmUid").orEmpty(),
                patronUid = it.getString("patronUid").orEmpty(),
                patronName = it.getString("patronName").orEmpty(),
                stars = (it.getLong("stars") ?: 0L).toInt(),
                comment = it.getString("comment").orEmpty(),
                createdAt = it.getLong("createdAt") ?: 0L
            )
        }.sortedByDescending { it.createdAt }
    }.getOrDefault(emptyList())

    /** Görünen tüm firmaların puan ortalamaları (tek sorguda). */
    suspend fun loadRatings(firmUids: Collection<String>): Map<String, FirmRating> {
        if (firmUids.isEmpty()) return emptyMap()
        val out = mutableMapOf<String, FirmRating>()
        firmUids.distinct().chunked(10).forEach { chunk ->
            runCatching {
                val snap = db.collection(REVIEWS).whereIn("firmUid", chunk).get().await()
                snap.documents.groupBy { it.getString("firmUid").orEmpty() }.forEach { (f, docs) ->
                    val stars = docs.map { (it.getLong("stars") ?: 0L).toInt() }.filter { it in 1..5 }
                    if (stars.isNotEmpty()) out[f] = FirmRating(stars.average(), stars.size)
                }
            }
        }
        return out
    }

    suspend fun saveReview(firmUid: String, companyName: String, stars: Int, comment: String) {
        db.collection(REVIEWS).document("${firmUid}_$uid").set(
            mapOf(
                "firmUid" to firmUid,
                "patronUid" to uid,
                "patronName" to companyName.ifBlank { displayName.ifBlank { "Atölye" } },
                "stars" to stars.coerceIn(1, 5),
                "comment" to comment.trim().take(600),
                "createdAt" to System.currentTimeMillis()
            )
        ).await()
    }

    // ------------------------------------------------------------------ Bildirim

    private suspend fun notify(targetUid: String, title: String, body: String, type: String) {
        if (targetUid.isBlank()) return
        runCatching {
            db.collection("notifications").add(
                mapOf(
                    "title" to title,
                    "body" to body,
                    "eventType" to type,
                    "targetUid" to targetUid,
                    "senderUid" to uid,
                    "senderName" to "İş ilanları",
                    "senderRole" to "FIRMA",
                    "timestamp" to System.currentTimeMillis(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "read" to false,
                    "status" to "NO_TOKEN"
                )
            ).await()
        }
    }

    // ------------------------------------------------------------------ Görsel / dosya hazırlama

    private fun queryName(context: Context, uri: Uri): String =
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull() ?: "dosya"

    private fun decodeScaled(context: Context, uri: Uri, maxSide: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
        val scale = maxSide.toFloat() / maxOf(raw.width, raw.height)
        return if (scale < 1f) Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true) else raw
    }

    private fun jpegBase64(bmp: Bitmap, maxBase64: Int): String {
        var q = 80
        while (true) {
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, q, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            if (b64.length <= maxBase64 || q <= 30) return b64
            q -= 10
        }
    }

    /** Fotoğrafı 1280 px'e küçültüp ~600 KB altına sıkıştırır. */
    suspend fun preparePhoto(context: Context, uri: Uri): MediaPayload? = withContext(Dispatchers.IO) {
        runCatching {
            val bmp = decodeScaled(context, uri, 1280) ?: return@runCatching null
            MediaPayload("photo", queryName(context, uri), "image/jpeg", jpegBase64(bmp, 600_000))
        }.getOrNull()
    }

    /** Liste için küçük önizleme (~25 KB). */
    suspend fun prepareThumb(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        runCatching {
            val bmp = decodeScaled(context, uri, 360) ?: return@runCatching ""
            jpegBase64(bmp, 40_000)
        }.getOrDefault("")
    }

    const val MAX_FILE_BYTES = 700 * 1024

    /** Teknik föy / PDF gibi küçük dosyalar (en fazla 700 KB). Büyükse null döner. */
    suspend fun prepareFile(context: Context, uri: Uri): MediaPayload? = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@runCatching null
            if (bytes.size > MAX_FILE_BYTES) return@runCatching null
            MediaPayload(
                "file",
                queryName(context, uri),
                context.contentResolver.getType(uri) ?: "application/octet-stream",
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            )
        }.getOrNull()
    }

    fun decodeBitmap(b64: String): Bitmap? = runCatching {
        val bytes = Base64.decode(b64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()
}
