package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PromoCodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PromoCodeDao {
    @Query("SELECT * FROM promo_codes ORDER BY createdAt DESC")
    fun getAllPromoCodes(): Flow<List<PromoCodeEntity>>

    @Query("SELECT * FROM promo_codes ORDER BY createdAt DESC")
    suspend fun getAllPromoCodesDirect(): List<PromoCodeEntity>

    @Query("SELECT * FROM promo_codes WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun getPromoCodeByCode(code: String): PromoCodeEntity?

    @Query("SELECT * FROM promo_codes WHERE id = :id LIMIT 1")
    suspend fun getPromoCodeById(id: Long): PromoCodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromoCode(promo: PromoCodeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromoCodes(promos: List<PromoCodeEntity>)

    @Update
    suspend fun updatePromoCode(promo: PromoCodeEntity)

    @Delete
    suspend fun deletePromoCode(promo: PromoCodeEntity)

    @Query("DELETE FROM promo_codes WHERE id = :id")
    suspend fun deletePromoCodeById(id: Long)

    @Query("UPDATE promo_codes SET usageCount = usageCount + 1 WHERE id = :id")
    suspend fun incrementUsageCount(id: Long)
}
