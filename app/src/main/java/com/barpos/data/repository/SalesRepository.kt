package com.barpos.data.repository

import androidx.room.withTransaction
import com.barpos.data.database.AppDatabase
import com.barpos.data.database.entity.Transaction
import com.barpos.data.database.entity.TransactionItem
import com.barpos.data.database.entity.TransactionType

/**
 * Writes a sale (or its undo) as one database transaction, so the receipt and the
 * member's balance can never get out of step, even if the app is closed mid-way.
 */
class SalesRepository(private val db: AppDatabase) {

    suspend fun recordPurchase(memberId: Long, items: List<TransactionItem>): Long {
        val total = items.sumOf { it.quantity * it.unitPrice }
        return db.withTransaction {
            val id = db.transactionDao().insertTransactionWithItems(
                Transaction(memberId = memberId, type = TransactionType.PURCHASE, totalAmount = total),
                items
            )
            db.memberDao().subtractBalance(memberId, total)
            id
        }
    }

    /** Reverses a purchase made a moment ago (the "Fortryd" button). */
    suspend fun undoPurchase(transactionId: Long, memberId: Long, total: Double) {
        db.withTransaction {
            db.transactionDao().deleteTransactionItems(transactionId)
            db.transactionDao().deleteTransaction(transactionId)
            db.memberDao().addBalance(memberId, total)
        }
    }
}
