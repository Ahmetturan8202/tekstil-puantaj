package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing the local user's referral (davet) profile and progress.
 */
@Entity(tableName = "referral_profile")
data class ReferralProfileEntity(
    @PrimaryKey
    val id: Long = 1,
    val referralCode: String = "TEKSTIL-8492",
    val invitedCount: Int = 0,
    val targetCount: Int = 10,
    val rewardEarned: Boolean = false,
    val rewardClaimed: Boolean = false,
    val rewardDurationMonths: Int = 3,
    val rewardClaimedTimestamp: Long? = null,
    val enteredReferralCode: String? = null,
    val enteredCodeBonusDays: Int = 14,
    val enteredTimestamp: Long? = null,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    fun isTargetReached(): Boolean = invitedCount >= targetCount

    fun getRemainingInvites(): Int = (targetCount - invitedCount).coerceAtLeast(0)

    fun getProgressFraction(): Float = (invitedCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)

    fun getStatusDescription(): String {
        return when {
            rewardClaimed -> "🎉 3 Aylık Ücretsiz Lisansınız Aktifleştirildi!"
            invitedCount >= targetCount -> "🎁 Tebrikler! 10 davete ulaştınız, 3 aylık ücretsiz lisansınızı hemen alın!"
            invitedCount == 0 -> "Arkadaşlarınızı davet edin, 10 kişiye ulaştığınızda 3 aylık lisans hediye kazanın!"
            else -> "Hedefe ${getRemainingInvites()} davet kaldı! ($invitedCount/$targetCount)"
        }
    }
}

/**
 * Entity representing a referred friend / textile workshop.
 */
@Entity(tableName = "referral_friends")
data class ReferralFriendEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val friendName: String,
    val workshopName: String,
    val phoneOrEmail: String,
    val inviteDate: String, // YYYY-MM-DD
    val inviteTimestamp: Long = System.currentTimeMillis(),
    val status: String = "Kayıt Oldu & Aktif",
    val referralCodeUsed: String
)

data class ReferralActionResult(
    val isSuccess: Boolean,
    val message: String,
    val isRewardUnlocked: Boolean = false
)
