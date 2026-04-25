package com.example.myfi.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.ui.LedgerCard
import com.example.myfi.ui.MyFiDetailTopBar
import com.example.myfi.ui.theme.*
import com.example.myfi.ui.viewmodels.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecentLedgersScreen(
    modifier: Modifier = Modifier,
    viewModel: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory),
    onBack: () -> Unit = {},
    onQuickAdd: () -> Unit = {},
) {
    val ledgers by viewModel.allLedgers.collectAsState()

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
            MyFiDetailTopBar(title = "Recent Ledgers", onBack = onBack)

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ledgers.forEach { item ->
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

            Spacer(Modifier.height(32.dp))

            // New Entry CTA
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
                Text("New Entry", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(4.dp))
                Text("Record a new Transaction", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.extendedColors.textMeta)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onQuickAdd,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Blue700,
                        contentColor = androidx.compose.ui.graphics.Color.White),
                ) {
                    Text("Quick Add", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
