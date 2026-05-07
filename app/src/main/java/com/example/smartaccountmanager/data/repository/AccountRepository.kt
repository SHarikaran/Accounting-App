package com.example.smartaccountmanager.data.repository

import com.example.smartaccountmanager.data.model.CreditCard
import com.example.smartaccountmanager.data.model.Loan
import com.example.smartaccountmanager.data.model.Savings
import com.example.smartaccountmanager.data.model.Transaction
import com.example.smartaccountmanager.data.model.TransactionType
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AccountRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val userId: String
        get() = auth.currentUser?.uid ?: ""

    private val transactionCollection
        get() = firestore.collection("users")
            .document(userId)
            .collection("transactions")

    private val cardCollection
        get() = firestore.collection("users")
            .document(userId)
            .collection("cards")

    private val savingsCollection
        get() = firestore.collection("users")
            .document(userId)
            .collection("savings")

    private val loanCollection
        get() = firestore.collection("users")
            .document(userId)
            .collection("loans")

    fun getTransactions(): Flow<List<Transaction>> = callbackFlow {
        val uid = userId
        if (uid.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }

        val listener = transactionCollection
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                val transactions = snapshot?.toObjects(Transaction::class.java) ?: emptyList()
                trySend(transactions)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addTransaction(transaction: Transaction) {
        val uid = userId
        if (uid.isEmpty()) return
        val doc = transactionCollection.document()
        transactionCollection.document(doc.id).set(transaction.copy(id = doc.id, userId = uid)).await()
    }

    suspend fun updateTransaction(transaction: Transaction) {
        val uid = userId
        if (uid.isEmpty()) return
        transactionCollection.document(transaction.id).set(transaction).await()
    }

    suspend fun deleteTransaction(transactionId: String) {
        val uid = userId
        if (uid.isEmpty()) return
        transactionCollection.document(transactionId).delete().await()
    }

    fun getRecentTransactions(limit: Long = 5): Flow<List<Transaction>> = callbackFlow {
        val uid = userId
        if (uid.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val listener = transactionCollection
            .orderBy("date", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                val transactions = snapshot?.toObjects(Transaction::class.java) ?: emptyList()
                trySend(transactions)
            }
        awaitClose { listener.remove() }
    }

    fun getCards(): Flow<List<CreditCard>> = callbackFlow {
        val uid = userId
        if (uid.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val listener = cardCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val cards = snapshot?.toObjects(CreditCard::class.java) ?: emptyList()
                trySend(cards)
            }
        awaitClose { listener.remove() }
    }

    // --- Savings ---
    fun getSavings(): Flow<List<Savings>> = callbackFlow {
        val uid = userId
        if (uid.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val listener = savingsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.toObjects(Savings::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addSavings(savings: Savings) {
        val uid = userId
        if (uid.isEmpty()) return
        val doc = savingsCollection.document()
        savingsCollection.document(doc.id).set(savings.copy(id = doc.id, userId = uid)).await()
    }

    suspend fun deleteSavings(id: String) {
        if (userId.isEmpty()) return
        savingsCollection.document(id).delete().await()
    }

    // --- Loans ---
    fun getLoans(): Flow<List<Loan>> = callbackFlow {
        val uid = userId
        if (uid.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val listener = loanCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.toObjects(Loan::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addLoan(loan: Loan) {
        val uid = userId
        if (uid.isEmpty()) return
        val doc = loanCollection.document()
        loanCollection.document(doc.id).set(loan.copy(id = doc.id, userId = uid)).await()
    }
    
    suspend fun updateLoan(loan: Loan) {
        if (userId.isEmpty()) return
        loanCollection.document(loan.id).set(loan).await()
    }

    suspend fun deleteLoan(id: String) {
        if (userId.isEmpty()) return
        loanCollection.document(id).delete().await()
    }
}
