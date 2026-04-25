package com.example.myfi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.data.BudgetAllocation
import com.example.myfi.ui.LinearProgressBar
import com.example.myfi.ui.MyFiCard
import com.example.myfi.ui.MyFiDetailTopBar
import com.example.myfi.ui.StatusBadge
import com.example.myfi.ui.theme.*
import com.example.myfi.ui.viewmodels.FinanceViewModel
import java.util.Locale

@Composable
fun AllocationsScreen(
    modifier: Modifier = Modifier,
    financeViewModel: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory),
    onBack: () -> Unit = {},
    onQuickAdd: () -> Unit = {},
) {
    val filters = listOf("All", "Food", "Travel", "Shop", "Home")
    var selectedFilter by remember { mutableIntStateOf(0) }
    val budgetAllocations by financeViewModel.allBudgetAllocations.collectAsState()

    Scaffold(
        modifier = Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(top = 0.dp, bottom = 0.dp),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            MyFiDetailTopBar(title = "Allocations", onBack = onBack)

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filters.forEachIndexed { index, label ->
                    val selected = index == selectedFilter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) Blue700 else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedFilter = index }
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else MaterialTheme.extendedColors.textMeta,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
                Icon(Icons.Outlined.ChevronRight, null,
                    tint = MaterialTheme.extendedColors.textMeta,
                    modifier = Modifier.size(20.dp).align(Alignment.CenterVertically))
            }

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                budgetAllocations.forEach { item -> AllocationDetailCard(item) }
            }

            Spacer(Modifier.height(32.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.CreditScore, null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("New Allocation", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(4.dp))
                Text("Record a new Allocation", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.extendedColors.textMeta)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onQuickAdd,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue700, contentColor = Color.White),
                ) {
                    Text("Quick Add", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AllocationDetailCard(item: BudgetAllocation) {
    val ext = MaterialTheme.extendedColors
    val barColor = Blue700
    val remainingColor = ext.incomeGreen

    MyFiCard(TextPrimary, 2) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(ext.ledgerIconBg),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Savings, null, tint = Color(item.color), modifier = Modifier.size(20.dp))
                }
                StatusBadge("ON TRACK", color = Blue700)
            }
            Spacer(Modifier.height(12.dp))
            Text(item.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                val formattedAmount = String.format(Locale.getDefault(), "$%.2f", item.limitAmount)
                Text(formattedAmount, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                val progress = if (item.limitAmount > 0) (item.amount / item.limitAmount).toFloat() else 0f
                Text("USED ${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall,
                    color = ext.textMeta, letterSpacing = 0.5.sp)
                val left = (item.limitAmount - item.amount).coerceAtLeast(0.0)
                Text("+${String.format(Locale.getDefault(), "$%.2f", left)} LEFT", style = MaterialTheme.typography.labelSmall,
                    color = remainingColor, fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp)
            }
            Spacer(Modifier.height(4.dp))
            val progress = if (item.limitAmount > 0) (item.amount / item.limitAmount).toFloat() else 0.5f
            LinearProgressBar(progress = progress, color = barColor)
        }
    }
}
