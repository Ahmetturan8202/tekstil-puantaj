package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ReferralFriendEntity
import com.example.data.model.ReferralProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReferralDao {
    @Query("SELECT * FROM referral_profile WHERE id = 1 LIMIT 1")
    fun getReferralProfile(): Flow<ReferralProfileEntity?>

    @Query("SELECT * FROM referral_profile WHERE id = 1 LIMIT 1")
    suspend fun getReferralProfileDirect(): ReferralProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: ReferralProfileEntity)

    @Query("SELECT * FROM referral_friends ORDER BY inviteTimestamp DESC")
    fun getAllReferralFriends(): Flow<List<ReferralFriendEntity>>

    @Query("SELECT * FROM referral_friends ORDER BY inviteTimestamp DESC")
    suspend fun getAllReferralFriendsDirect(): List<ReferralFriendEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferralFriend(friend: ReferralFriendEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferralFriends(friends: List<ReferralFriendEntity>)

    @Query("DELETE FROM referral_friends WHERE id = :id")
    suspend fun deleteReferralFriend(id: Long)

    @Query("DELETE FROM referral_friends")
    suspend fun clearAllReferralFriends()
}
