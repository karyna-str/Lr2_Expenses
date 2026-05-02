package com.example.lr2.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lr2.ui.viewmodel.ExpenseViewModel

@Composable
fun ExpenseScreen(modifier: Modifier = Modifier, viewModel: ExpenseViewModel = viewModel()) {
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val totalAmount by viewModel.totalAmount.collectAsStateWithLifecycle()
    val showDialogFor by viewModel.showDialogFor.collectAsStateWithLifecycle()
    var nameInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    val parsedAmount = amountInput.toDoubleOrNull()
    val isAddEnabled = nameInput.isNotBlank() && parsedAmount != null && parsedAmount > 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Витрати за день", fontSize = 28.sp, fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Разом: ₴${totalAmount.toLong()}",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Назва") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("Сума") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (isAddEnabled) {
                    viewModel.addExpense(nameInput, parsedAmount)
                    nameInput = ""
                    amountInput = ""
                }
            },
            enabled = isAddEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("+ Додати витрату", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(expenses, key = { it.id }) { expense ->
                ExpenseCard(
                    expense = expense,
                    onLongClick = { viewModel.confirmDelete(expense.id) }
                )
            }
        }
        Text(
            text = "довгий тап → видалити",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 12.dp, bottom = 8.dp)
        )
    }

    if (showDialogFor != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDialog() },
            title = { Text("Підтвердження") },
            text = { Text("Ви впевнені, що хочете видалити цей запис?") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteExpense() }) {
                    Text("Видалити", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDialog() }) {
                    Text("Скасувати")
                }
            }
        )
    }
}