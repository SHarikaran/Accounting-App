package com.example.smartaccountmanager.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartaccountmanager.data.model.CreditCard
import com.example.smartaccountmanager.data.model.Loan
import com.example.smartaccountmanager.data.model.Savings
import com.example.smartaccountmanager.data.model.Transaction
import com.example.smartaccountmanager.data.model.TransactionType
import com.example.smartaccountmanager.data.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountViewModel : ViewModel() {
    private val repository = AccountRepository()

    val transactions: StateFlow<List<Transaction>> = repository.getTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTransactions: StateFlow<List<Transaction>> = repository.getRecentTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cards: StateFlow<List<CreditCard>> = repository.getCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savings: StateFlow<List<Savings>> = repository.getSavings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loans: StateFlow<List<Loan>> = repository.getLoans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val balanceSummary: StateFlow<BalanceSummary> = combine(transactions, cards) { list, cardList ->
        val income = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expenses = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val cardSpent = cardList.sumOf { it.spent }
        BalanceSummary(income - expenses - cardSpent, income, expenses + cardSpent)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BalanceSummary())

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.addTransaction(transaction)
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun addSavings(item: Savings) {
        viewModelScope.launch { repository.addSavings(item) }
    }

    fun deleteSavings(id: String) {
        viewModelScope.launch { repository.deleteSavings(id) }
    }

    fun addLoan(item: Loan) {
        viewModelScope.launch { repository.addLoan(item) }
    }

    fun updateLoan(item: Loan) {
        viewModelScope.launch { repository.updateLoan(item) }
    }

    fun deleteLoan(id: String) {
        viewModelScope.launch { repository.deleteLoan(id) }
    }
}

data class BalanceSummary(
    val totalBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0
)
