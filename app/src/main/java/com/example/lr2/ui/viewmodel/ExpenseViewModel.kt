package com.example.lr2.ui.viewmodel

import com.example.lr2.model.Expense
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ExpenseViewModel : ViewModel(){
    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()
    private var nextId = 4

    val totalAmount: StateFlow<Double> = _expenses
        .map { list -> list.sumOf { e -> e.amount } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    private val _showDialogFor = MutableStateFlow<Int?>(null)
    val showDialogFor: StateFlow<Int?> = _showDialogFor.asStateFlow()

    init {
        loadInitialExpenses()
    }

    private fun loadInitialExpenses() {
        _expenses.value = listOf(
            Expense(id = 1, name = "Кава", amount = 65.0),
            Expense(id = 2, name = "Проїзд", amount = 24.0),
            Expense(id = 3, name = "Обід", amount = 320.0)
        )
    }

    fun addExpense(name: String, amount: Double) {
        val newExpense = Expense(id = nextId++, name = name, amount = amount)
        _expenses.value += newExpense
    }

    fun confirmDelete(id: Int) {
        _showDialogFor.value = id
    }

    fun dismissDialog() {
        _showDialogFor.value = null
    }

    fun deleteExpense() {
        val idToDelete = _showDialogFor.value
        if (idToDelete != null) {
            _expenses.value = _expenses.value.filter { it.id != idToDelete }
            _showDialogFor.value = null
        }
    }
}