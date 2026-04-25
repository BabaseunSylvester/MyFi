package com.example.myfi.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.ui.AmountDisplayCard
import com.example.myfi.ui.CategoryChipGrid
import com.example.myfi.ui.CategoryOption
import com.example.myfi.ui.FormFieldCard
import com.example.myfi.ui.MyFiDetailTopBar
import com.example.myfi.ui.SegmentedControl
import com.example.myfi.ui.theme.*
import com.example.myfi.ui.viewmodels.FinanceViewModel

@Composable
fun NewBudgetAllocationScreen(
    modifier: Modifier = Modifier,
    viewModel: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory),
    onBack: () -> Unit = {},
    onSave: () -> Unit = {},
    isAllocation: Boolean = false
) {
    var limitAmount     by remember { mutableStateOf("0.00") }
    var currentAmount   by remember { mutableStateOf("0.00") }
    var selectedCategory by remember { mutableIntStateOf(0) }
    var selectedPeriod   by remember { mutableIntStateOf(1) }
    var dateText         by remember { mutableStateOf("11/24/2023") }
    var isRecurring      by remember { mutableStateOf(false) }
    var thresholdAlert   by remember { mutableStateOf(true) }
    var notes            by remember { mutableStateOf("") }

    val categories = listOf(
        CategoryOption(Icons.Outlined.Restaurant, "Food"),
        CategoryOption(Icons.Outlined.DirectionsCar, "Travel"),
        CategoryOption(Icons.Outlined.Payments,      "Salary"),
        CategoryOption(Icons.Outlined.ShoppingBag,   "Shop"),
        CategoryOption(Icons.Outlined.Home,          "Home"),
        CategoryOption(Icons.Outlined.MoreHoriz,     "Other"),
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(top = 0.dp, bottom = 0.dp),
        bottomBar = {
            Button(
                onClick = {
                    viewModel.saveBudgetAllocation(
                        name = categories[selectedCategory].label,
                        iconName = "Category",
                        color = Blue700.toArgb(),
                        limitAmount = limitAmount.toDoubleOrNull() ?: 0.0,
                        period = listOf("Daily", "Weekly", "Monthly")[selectedPeriod],
                        amount = currentAmount.toDoubleOrNull() ?: 0.0,
                        targetDate = System.currentTimeMillis()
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
            MyFiDetailTopBar(title = if (isAllocation) "New Allocation" else "New Budget", onBack = onBack)

            Spacer(Modifier.height(8.dp))

            if (isAllocation) {
                AmountDisplayCard(
                    value = currentAmount,
                    onValueChange = { currentAmount = it },
                    label = "ALLOCATION AMOUNT",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(12.dp))
                AmountDisplayCard(
                    value = limitAmount,
                    onValueChange = { limitAmount = it },
                    label = "LIMIT (OPTIONAL)",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                AmountDisplayCard(
                    value = limitAmount,
                    onValueChange = { limitAmount = it },
                    label = "BUDGET LIMIT",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text("CATEGORY", style = MaterialTheme.extendedTypography.balanceCardLabel,
                color = MaterialTheme.extendedColors.textMeta,
                modifier = Modifier.padding(horizontal = 16.dp), letterSpacing = 1.5.sp)
            Spacer(Modifier.height(12.dp))
            CategoryChipGrid(categories = categories, selectedIndex = selectedCategory,
                onSelect = { selectedCategory = it }, modifier = Modifier.padding(horizontal = 16.dp))

            Spacer(Modifier.height(20.dp))

            FormFieldCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column {
                    Text("Timeframe", style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    SegmentedControl(labels = listOf("Daily", "Weekly", "Monthly"),
                        selectedIndex = selectedPeriod, onSelect = { selectedPeriod = it })
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Outlined.CalendarMonth, null,
                            tint = MaterialTheme.extendedColors.textMeta, modifier = Modifier.size(18.dp))
                        Column {
                            Text("DATE", style = MaterialTheme.extendedTypography.balanceCardLabel,
                                color = MaterialTheme.extendedColors.textMeta)
                            Text(dateText, style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            FormFieldCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.Sync, null,
                                tint = MaterialTheme.extendedColors.textMeta, modifier = Modifier.size(20.dp))
                            Text("Recurring Transaction", style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface)
                        }
                        Switch(checked = isRecurring, onCheckedChange = { isRecurring = it },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedTrackColor = MaterialTheme.extendedColors.progressTrack,
                                checkedThumbColor = Color.White, uncheckedThumbColor = Color.White))
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                    Spacer(Modifier.height(12.dp))
                    Text("Threshold Alert", style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.Notifications, null,
                                tint = MaterialTheme.extendedColors.textMeta, modifier = Modifier.size(20.dp))
                            Column {
                                Text("Notify at 80%", style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface)
                                Text("SPENDING LIMIT", style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.extendedColors.textMeta, letterSpacing = 0.5.sp)
                            }
                        }
                        Switch(checked = thresholdAlert, onCheckedChange = { thresholdAlert = it },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedTrackColor = MaterialTheme.extendedColors.progressTrack,
                                checkedThumbColor = Color.White, uncheckedThumbColor = Color.White))
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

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

            Spacer(Modifier.height(16.dp))
        }
    }
}
