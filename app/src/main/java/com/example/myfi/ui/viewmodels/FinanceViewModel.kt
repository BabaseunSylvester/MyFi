package com.example.myfi.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myfi.MyFiApplication
import com.example.myfi.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FinanceViewModel(private val repository: MyFiRepository) : ViewModel() {

    val allLedgers: StateFlow<List<Ledger>> = repository.getAllLedgers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBudgetAllocations: StateFlow<List<BudgetAllocation>> = repository.getAllBudgetAllocations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveLedger(amount: Double, categoryId: Int, note: String, type: String) {
        viewModelScope.launch {
            val ledger = Ledger(
                amount = amount,
                categoryId = categoryId,
                note = note,
                date = System.currentTimeMillis(),
                type = type
            )
            repository.insertLedger(ledger)
        }
    }

    fun saveBudgetAllocation(
        name: String,
        iconName: String,
        color: Int,
        limitAmount: Double,
        period: String,
        amount: Double,
        targetDate: Long
    ) {
        viewModelScope.launch {
            val budgetAllocation = BudgetAllocation(
                name = name,
                iconName = iconName,
                color = color,
                limitAmount = limitAmount,
                period = period,
                amount = amount,
                targetDate = targetDate
            )
            repository.insertBudgetAllocation(budgetAllocation)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as MyFiApplication
                FinanceViewModel(application.container.repository)
            }
        }
    }
}
