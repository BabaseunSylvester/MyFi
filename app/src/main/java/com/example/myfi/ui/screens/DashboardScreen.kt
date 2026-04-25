package com.example.myfi.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.ui.AllocationCard
import com.example.myfi.ui.BalanceCard
import com.example.myfi.ui.LedgerCard
import com.example.myfi.ui.MyFiTopBar
import com.example.myfi.ui.SectionHeader
import com.example.myfi.ui.SpendingTrendCard
import com.example.myfi.ui.viewmodels.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    financeViewModel: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory),
    onDeposit: () -> Unit = {},
    onWithdraw: () -> Unit = {},
    onViewAllAllocations: () -> Unit = {},
    onViewAllLedger: () -> Unit = {}
) {
    val ledgers by financeViewModel.allLedgers.collectAsState()
    val budgetAllocations by financeViewModel.allBudgetAllocations.collectAsState()

    val trendPoints = listOf(0.45f, 0.30f, 0.20f, 0.28f, 0.55f, 0.80f, 0.70f, 0.50f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 80.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        MyFiTopBar(
            title = "Sovereign Ledger",
            onNotificationsClick = {},
        )

        val totalBalance = ledgers.sumOf { if (it.type == "Income") it.amount else -it.amount }

        BalanceCard(
            portfolioLabel = "LIQUID WEALTH PORTFOLIO",
            balance = String.format(Locale.getDefault(), "$%.2f", totalBalance),
            subtitle = "flow for today",
            badgeText = "+12.5%",
            onDeposit = onDeposit,
            onWithdraw = onWithdraw,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(28.dp))

        SectionHeader(
            title = "Allocations",
            onViewAll = onViewAllAllocations,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            budgetAllocations.forEach { item ->
                val progress = if (item.limitAmount > 0) (item.amount / item.limitAmount).toFloat() else 0f
                AllocationCard(
                    icon = Icons.Outlined.Savings,
                    category = item.name,
                    spentAmount = String.format(Locale.getDefault(), "$%.2f", item.limitAmount),
                    remainingLabel = "Target: ${SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(item.targetDate))}",
                    progress = progress,
                    isOverBudget = item.limitAmount > 0 && item.amount > item.limitAmount,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        SpendingTrendCard(
            dateRange = "Oct 1 – Oct 15, 2023",
            points = trendPoints,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(28.dp))

        SectionHeader(
            title = "Recent Ledger",
            onViewAll = onViewAllLedger,
            viewAllCaps = true,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ledgers.take(5).forEach { item ->
                LedgerCard(
                    icon = if (item.type == "Income") Icons.Outlined.AddCircle else Icons.Outlined.RemoveCircle,
                    name = item.note.ifEmpty { "Transaction" },
                    categoryAndTime = "${item.type} • ${SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(item.date))}",
                    amount = "${if (item.type == "Income") "+" else "-"}${String.format(Locale.getDefault(), "$%.2f", item.amount)}",
                    date = SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(item.date)),
                    isPositive = item.type == "Income",
                )
            }
        }

        Spacer(Modifier.height(80.dp))
    }
}
