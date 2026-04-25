package com.example.myfi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.ui.AmountDisplayCard
import com.example.myfi.ui.FormFieldCard
import com.example.myfi.ui.MyFiCard
import com.example.myfi.ui.MyFiDetailTopBar
import com.example.myfi.ui.theme.*
import com.example.myfi.ui.viewmodels.FinanceViewModel

@Composable
fun NewLedgerScreen(
    modifier: Modifier = Modifier,
    viewModel: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory),
    onBack: () -> Unit = {},
    onSave: () -> Unit = {},
) {
    val tabs = listOf("Manual", "Capture", "Upload Data")
    var selectedTab  by remember { mutableIntStateOf(0) }
    var payerName    by remember { mutableStateOf("") }
    var dateText     by remember { mutableStateOf("11/24/2023") }
    var dropdownText by remember { mutableStateOf("General") }
    var amount       by remember { mutableStateOf("0.00") }
    var notes        by remember { mutableStateOf("") }
    
    val budgetAllocations by viewModel.allBudgetAllocations.collectAsState()
    var selectedBudgetId by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(top = 0.dp, bottom = 0.dp),
        bottomBar = {
            Button(
                onClick = {
                    viewModel.saveLedger(
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        categoryId = selectedBudgetId,
                        note = notes,
                        type = "Expense"
                    )
                    onSave()
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Blue700, contentColor = Color.White),
            ) {
                Text("Save Up!", style = MaterialTheme.typography.labelLarge)
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            MyFiDetailTopBar(title = "Add Transaction", onBack = onBack)

            Spacer(Modifier.height(8.dp))

            // Tab selector
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
            ) {
                tabs.forEachIndexed { index, label ->
                    val selected = index == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable { selectedTab = index }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.extendedColors.textMeta)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Manual tab content
            if (selectedTab == 0) {
                // Form fields card
                MyFiCard(TextPrimary, 2, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        // Field 1 — name
                        TransactionFormField(
                            label = "ADD TRANSACTION",
                            icon = Icons.Outlined.Person,
                            content = {
                                Text(if (payerName.isEmpty()) "John Doe" else payerName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (payerName.isEmpty()) MaterialTheme.extendedColors.textMeta
                                    else MaterialTheme.colorScheme.onSurface)
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                        // Field 2 — date
                        TransactionFormField(
                            label = "ADD TRANSACTION",
                            icon = Icons.Outlined.CalendarMonth,
                            content = {
                                Text(dateText, style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.extendedColors.textMeta)
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                        // Field 3 — dropdown (Category/BudgetAllocation)
                        var expanded by remember { mutableStateOf(false) }
                        TransactionFormField(
                            label = "CATEGORY",
                            icon = null,
                            content = {
                                Box {
                                    Row(modifier = Modifier.fillMaxWidth().clickable { expanded = true },
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically) {
                                        Text(budgetAllocations.find { it.id == selectedBudgetId }?.name ?: "Select Category", 
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface)
                                        Icon(Icons.Outlined.ExpandMore, null,
                                            tint = MaterialTheme.extendedColors.textMeta, modifier = Modifier.size(20.dp))
                                    }
                                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        budgetAllocations.forEach { budget ->
                                            DropdownMenuItem(
                                                text = { Text(budget.name) },
                                                onClick = {
                                                    selectedBudgetId = budget.id
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Amount card
                AmountDisplayCard(
                    value = amount,
                    onValueChange = { amount = it },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(16.dp))

                // Notes card
                FormFieldCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Outlined.Notes, null,
                            tint = MaterialTheme.extendedColors.textMeta, modifier = Modifier.size(20.dp))
                        Column {
                            Text("NOTES", style = MaterialTheme.extendedTypography.balanceCardLabel,
                                color = MaterialTheme.extendedColors.textMeta)
                            androidx.compose.foundation.text.BasicTextField(
                                value = notes, onValueChange = { notes = it },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = if (notes.isEmpty()) MaterialTheme.extendedColors.textMeta
                                    else MaterialTheme.colorScheme.onSurface),
                                decorationBox = { inner ->
                                    if (notes.isEmpty()) Text("What was this for?",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.extendedColors.textMeta)
                                    inner()
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TransactionFormField(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(label, style = MaterialTheme.extendedTypography.balanceCardLabel,
            color = MaterialTheme.extendedColors.textMeta, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (icon != null) {
                Icon(icon, null, tint = MaterialTheme.extendedColors.textMeta, modifier = Modifier.size(18.dp))
            }
            content()
        }
    }
}
