package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.PaymentTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentTransactionDao {
    @Query("SELECT * FROM payment_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<PaymentTransactionEntity>>

    @Query("SELECT * FROM payment_transactions ORDER BY timestamp DESC")
    suspend fun getAllTransactionsDirect(): List<PaymentTransactionEntity>

    @Query("SELECT * FROM payment_transactions ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestTransaction(): PaymentTransactionEntity?

    @Query("SELECT * FROM payment_transactions WHERE invoiceNumber = :invoiceNumber LIMIT 1")
    suspend fun getTransactionByInvoiceNumber(invoiceNumber: String): PaymentTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: PaymentTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<PaymentTransactionEntity>)

    @Query("DELETE FROM payment_transactions")
    suspend fun clearTransactions()
}
