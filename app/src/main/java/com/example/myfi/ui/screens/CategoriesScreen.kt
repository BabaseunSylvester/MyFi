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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.data.BudgetAllocation
import com.example.myfi.ui.LinearProgressBar
import com.example.myfi.ui.MyFiCard
import com.example.myfi.ui.MyFiDetailTopBar
import com.example.myfi.ui.theme.*
import com.example.myfi.ui.viewmodels.FinanceViewModel
import java.util.Locale

@Composable
fun CategoriesScreen(
    modifier: Modifier = Modifier,
    viewModel: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory),
    onBack: () -> Unit = {},
    onCreateNewCategory: () -> Unit = {},
) {
    val budgetAllocations by viewModel.allBudgetAllocations.collectAsState()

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
            MyFiDetailTopBar(title = "Categories", onBack = onBack)

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                budgetAllocations.forEach { item -> CategoryFullRow(item) }
            }

            Spacer(Modifier.height(32.dp))

            // New Category CTA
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
                Text("Create New Category",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground)

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onCreateNewCategory,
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

@Composable
private fun CategoryFullRow(item: BudgetAllocation) {
    val ext = MaterialTheme.extendedColors
    val barColor = Blue700
    val remainingColor = ext.textMeta

    MyFiCard(TextPrimary, 2, modifier = Modifier.padding(bottom = 12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ext.ledgerIconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Category, null, tint = Color(item.color), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(item.name, style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            val progress = if (item.limitAmount > 0) (item.amount / item.limitAmount).toFloat() else 0f
            LinearProgressBar(progress = progress, color = barColor)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text(String.format(Locale.getDefault(), "$%.2f", item.limitAmount), style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary)
                val left = (item.limitAmount - item.amount).coerceAtLeast(0.0)
                Text("${String.format(Locale.getDefault(), "$%.2f", left)} LEFT", style = MaterialTheme.typography.labelSmall,
                    color = remainingColor, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
            }
        }
    }
}
