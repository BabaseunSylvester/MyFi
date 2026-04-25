package com.example.myfi.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.data.BudgetAllocation
import com.example.myfi.ui.LinearProgressBar
import com.example.myfi.ui.MyFiCard
import com.example.myfi.ui.MyFiTopBar
import com.example.myfi.ui.SectionHeader
import com.example.myfi.ui.StatusBadge
import com.example.myfi.ui.theme.*
import com.example.myfi.ui.viewmodels.FinanceViewModel
import java.util.Locale

@Composable
fun BudgetsScreen(
    modifier: Modifier = Modifier,
    financeViewModel: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory),
    onAddCategory: () -> Unit = {},
    onViewAllCategories: () -> Unit = {}
) {
    val budgetAllocations by financeViewModel.allBudgetAllocations.collectAsState()
    val ledgers by financeViewModel.allLedgers.collectAsState()

    val totalSpent = ledgers.filter { it.type == "Expense" }.sumOf { it.amount }
    val totalLimit = budgetAllocations.sumOf { it.limitAmount }
    val progress = if (totalLimit > 0) (totalSpent / totalLimit).toFloat() else 0f

    val barHeights = listOf(0.40f, 0.30f, 0.45f, 0.38f, 0.55f, 0.72f, 0.68f)
    val barDays = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 70.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        MyFiTopBar(title = "Sovereign Ledger")

        MyFiCard(NavActiveBg, 2, modifier = Modifier.padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "MONTHLY BURN", style = MaterialTheme.extendedTypography.balanceCardLabel,
                        color = MaterialTheme.extendedColors.textMeta, letterSpacing = 1.2.sp
                    )
                    StatusBadge(if (progress < 1.0f) "ON TRACK" else "OVER BUDGET", color = if (progress < 1.0f) Green500 else Red500)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    String.format(Locale.getDefault(), "$%.2f", totalSpent),
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
                LinearProgressBar(
                    progress = progress,
                    color = Blue700,
                    modifier = Modifier
                        .height(16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.dp,
                            color = TextPrimary,
                            shape = RoundedCornerShape(16.dp)
                        )
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${(progress * 100).toInt()}% of ${String.format(Locale.getDefault(), "$%.2f", totalLimit)} budget limit",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.extendedColors.textMeta
                    )
                    val left = (totalLimit - totalSpent).coerceAtLeast(0.0)
                    Text(
                        String.format(Locale.getDefault(), "$%.2f left", left),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.extendedColors.textMeta
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        MyFiCard(Grey50, 0, modifier = Modifier.padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Spending Velocity", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Trend relative to baseline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.extendedColors.textMeta
                        )
                    }
                    StatusBadge("↘ 12.4%", color = Red500)
                }
                Spacer(Modifier.height(16.dp))
                BudgetBarChart(
                    heights = barHeights, labels = barDays,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Budget Remaining", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val remaining = (totalLimit - totalSpent).coerceAtLeast(0.0)
                    Text(
                        String.format(Locale.getDefault(), "$%.2f", remaining),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                "CATEGORY", style = MaterialTheme.extendedTypography.balanceCardLabel,
                color = MaterialTheme.extendedColors.textMeta, letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                budgetAllocations.forEach { budgetAllocation ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.Category, budgetAllocation.name,
                                tint = Color(budgetAllocation.color),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                budgetAllocation.name, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onAddCategory,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Blue700,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Add New Category", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(20.dp))

        SectionHeader(
            title = "Budgets", onViewAll = onViewAllCategories, viewAllCaps = true,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            budgetAllocations.forEach { budgetAllocation ->
                BudgetCard(budgetAllocation)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun BudgetCard(budgetAllocation: BudgetAllocation) {
    val ext = MaterialTheme.extendedColors
    MyFiCard(Grey50, 0) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ext.ledgerIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Category, null, tint = Color(budgetAllocation.color), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                budgetAllocation.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressBar(progress = 0.0f, color = Blue700)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    String.format(Locale.getDefault(), "$%.2f", budgetAllocation.limitAmount),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    budgetAllocation.period.uppercase(), style = MaterialTheme.typography.labelSmall,
                    color = ext.textMeta, fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun BudgetBarChart(
    heights: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Canvas(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            val count = heights.size
            val gap = size.width / count
            val barW = gap * 0.45f
            heights.forEachIndexed { i, h ->
                val x = i * gap + (gap - barW) / 2f
                val barH = h * size.height
                val y = size.height - barH
                val color = if (i >= count - 2) Blue700 else Slate200
                drawRoundRect(
                    color = color, topLeft = Offset(x, y), size = Size(barW, barH),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEach { label ->
                Text(
                    text = label, modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.extendedColors.textMeta,
                    textAlign = TextAlign.Center, letterSpacing = 0.3.sp
                )
            }
        }
    }
}
