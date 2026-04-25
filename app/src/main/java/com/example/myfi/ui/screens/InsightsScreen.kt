package com.example.myfi.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.ui.LinearProgressBar
import com.example.myfi.ui.MyFiCard
import com.example.myfi.ui.MyFiTopBar
import com.example.myfi.ui.SectionHeader
import com.example.myfi.ui.SegmentedControl
import com.example.myfi.ui.StatusBadge
import com.example.myfi.ui.theme.MyFiTheme
import com.example.myfi.ui.theme.*
import com.example.myfi.ui.viewmodels.FinanceViewModel
import java.util.Locale

data class InsightSuggestion(
    val icon: ImageVector,
    val title: String,
    val tag: String,
    val tagColor: Color,
    val body: String,
    val actionLabel: String,
)


@Composable
fun InsightsScreen(
    modifier: Modifier = Modifier,
    financeViewModel: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory),
    onViewAllAllocations: () -> Unit = {},
    onViewAllSuggestions: () -> Unit = {}
) {
    var selectedPeriod by remember { mutableIntStateOf(2) }
    val budgetAllocations by financeViewModel.allBudgetAllocations.collectAsState()
    val ledgers by financeViewModel.allLedgers.collectAsState()

    val totalSpent = ledgers.filter { it.type == "Expense" }.sumOf { it.amount }
    val totalLimit = budgetAllocations.sumOf { it.limitAmount }

    val barHeights = listOf(0.45f, 0.35f, 0.50f, 0.40f, 0.55f, 0.80f, 0.75f)
    val barDays = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

    val donutSlices = budgetAllocations.take(4).map { 
        DonutSlice(it.name, if(totalLimit > 0) (it.limitAmount / totalLimit).toFloat() else 0.25f, Color(it.color))
    }.ifEmpty {
        listOf(
            DonutSlice("Housing & Utilities", 0.45f, Blue700),
            DonutSlice("Investments", 0.25f, Blue600),
            DonutSlice("Lifestyle", 0.15f, Green500),
            DonutSlice("Others", 0.15f, Slate400),
        )
    }

    val suggestions = listOf(
        InsightSuggestion(
            Icons.Outlined.AutoAwesome,
            "Optimize Subscriptions",
            "HIGH IMPACT",
            Red500,
            "You have 3 overlapping streaming services. Consolidating could save you \$34.99/mo.",
            "Take Action >"
        ),
        InsightSuggestion(
            Icons.Outlined.AccountBalance,
            "Investment Rebalance",
            "STRATEGY",
            Blue600,
            "Your 'Lifestyle' allocation is exceeding targets. Shift \$200 to your index fund.",
            "Review Portfolio >"
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 70.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        MyFiTopBar(title = "Sovereign Ledger")

        // Header
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                "PERFORMANCE ANALYTICS", style = MaterialTheme.extendedTypography.balanceCardLabel,
                color = MaterialTheme.extendedColors.textMeta, letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Financial Insights", style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        SegmentedControl(
            labels = listOf("Daily", "Weekly", "Monthly"),
            selectedIndex = selectedPeriod, onSelect = { selectedPeriod = it },
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(16.dp))

        // Spending velocity card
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
                InsightsBarChart(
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
                        color = MaterialTheme.colorScheme.onSurface,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Normal
                    )
                    val remaining = (totalLimit - totalSpent).coerceAtLeast(0.0)
                    Text(
                        String.format(Locale.getDefault(), "$%.2f", remaining), style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // September Budgets section
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                "MONTHLY OVERVIEW", style = MaterialTheme.extendedTypography.balanceCardLabel,
                color = MaterialTheme.extendedColors.textMeta, letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Month Budgets", style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            val overallProgress = if (totalLimit > 0) (totalSpent / totalLimit).toFloat() else 0f
            Text(
                text = buildAnnotatedString {
                    append("You've utilized ")
                    withStyle(
                        androidx.compose.ui.text.SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    ) { append("${(overallProgress * 100).toInt()}%") }
                    append(" of your total monthly allowance. Your trajectory suggests you'll remain within limits by month-end.")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.extendedColors.textMeta,
            )
        }

        Spacer(Modifier.height(14.dp))

        // Total Spent sub-card
        MyFiCard(TextPrimary, 2, modifier = Modifier.padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Total Spent", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.extendedColors.textMeta
                )
                Text(
                    String.format(Locale.getDefault(), "$%.2f", totalSpent), style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                val overallProgress = if (totalLimit > 0) (totalSpent / totalLimit).toFloat() else 0f
                LinearProgressBar(progress = overallProgress, color = Blue700)
                Spacer(Modifier.height(6.dp))
                Text(
                    "of ${String.format(Locale.getDefault(), "$%.2f", totalLimit)} total budget", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.extendedColors.textMeta
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Allocation donut card
        SectionHeader(
            title = "Allocation", onViewAll = onViewAllAllocations,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        MyFiCard(TextPrimary, 2, modifier = Modifier.padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    DonutChart(
                        slices = donutSlices, centerLabel = "TOTAL", centerValue = String.format(Locale.getDefault(), "$%.1fk", totalLimit/1000),
                        modifier = Modifier.size(120.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        donutSlices.forEach { DonutLegendItem(it) }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Smart Suggestions
        SectionHeader(
            title = "Smart Suggestions", onViewAll = onViewAllSuggestions,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            suggestions.forEach { InsightSuggestionCard(it) }
        }

        Spacer(Modifier.height(20.dp))

        // Smart Allocation detected card
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Blue700)
                .padding(24.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 8.dp.toPx()
                        val inset = stroke / 2
                        drawArc(
                            color = Color.White.copy(alpha = 0.2f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round),
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke)
                        )
                        drawArc(
                            color = Green500, startAngle = -90f, sweepAngle = 360f * 0.75f,
                            useCenter = false, style = Stroke(stroke, cap = StrokeCap.Round),
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "75%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "GOAL", style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f), letterSpacing = 1.sp
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Smart Allocation\nDetected", style = MaterialTheme.typography.headlineMedium,
                    color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "We noticed you've spent 40% less on Transport this month. Would you like to re-allocate \$150 towards your \"Vacation Fund\"?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.75f),
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Normal,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {}, modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Blue700
                    )
                ) {
                    Text(
                        "Allocate Now",
                        style = MaterialTheme.typography.labelLarge,
                        color = Blue700
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

// Helpers

@Composable
private fun InsightsBarChart(
    heights: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Canvas(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            val count = heights.size;
            val gap = size.width / count;
            val barW = gap * 0.45f
            heights.forEachIndexed { i, h ->
                val x = i * gap + (gap - barW) / 2f;
                val barH = h * size.height;
                val y = size.height - barH
                val color = if (i >= count - 2) Blue700 else Slate200
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.extendedColors.textMeta,
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.3.sp
                )
            }
        }
    }
}

data class DonutSlice(val label: String, val fraction: Float, val color: Color)

@Composable
private fun DonutChart(
    slices: List<DonutSlice>,
    centerLabel: String,
    centerValue: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 18.dp.toPx();
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(inset, inset)
            var startAngle = -90f
            slices.forEach { slice ->
                val sweep = slice.fraction * 360f
                drawArc(
                    color = slice.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Butt),
                    topLeft = topLeft,
                    size = arcSize
                )
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                centerLabel, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.extendedColors.textMeta, letterSpacing = 0.5.sp
            )
            Text(
                centerValue, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DonutLegendItem(slice: DonutSlice) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(slice.color))
        Text(
            slice.label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            "${(slice.fraction * 100).toInt()}%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.extendedColors.textMeta
        )
    }
}

@Composable
private fun InsightSuggestionCard(data: InsightSuggestion) {
    MyFiCard(Grey50, 0) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        data.icon,
                        null,
                        tint = MaterialTheme.extendedColors.ledgerIconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                StatusBadge(data.tag, color = data.tagColor)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                data.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                data.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.extendedColors.textMeta,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Normal
            )
            Spacer(Modifier.height(8.dp))
            Text(
                data.actionLabel, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold
            )
        }
    }
}
