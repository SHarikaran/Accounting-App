package com.example.smartaccountmanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartaccountmanager.data.model.TransactionType
import com.example.smartaccountmanager.ui.theme.*
import com.example.smartaccountmanager.ui.viewmodels.AccountViewModel
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.util.Calendar

private val MONTHS = listOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    onBack: () -> Unit,
    viewModel: AccountViewModel = viewModel()
) {
    val context      = LocalContext.current
    val transactions by viewModel.transactions.collectAsState()
    val savings      by viewModel.savings.collectAsState()
    val loans        by viewModel.loans.collectAsState()
    val scrollState  = rememberScrollState()

    val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
    val currentYear  = Calendar.getInstance().get(Calendar.YEAR)

    var selectedMonthIndex by remember { mutableStateOf(currentMonth) }
    var selectedYear       by remember { mutableStateOf(currentYear) }
    var monthExpanded      by remember { mutableStateOf(false) }

    // Filtered data
    val filtered = remember(transactions, selectedMonthIndex, selectedYear) {
        transactions.filter {
            val cal = Calendar.getInstance().apply { time = it.date }
            cal.get(Calendar.MONTH) == selectedMonthIndex && cal.get(Calendar.YEAR) == selectedYear
        }
    }

    val income   = filtered.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val expenses = filtered.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val balance  = income - expenses

    // Chart colors (as ints for MPAndroidChart)
    val incomeArgb  = IncomeGreen.toArgb()
    val expenseArgb = ExpenseRed.toArgb()
    val pieColors   = listOf(
        Color(0xFFF97316).toArgb(),
        Color(0xFF3B82F6).toArgb(),
        Color(0xFFA855F7).toArgb(),
        Color(0xFFEC4899).toArgb(),
        Color(0xFF10B981).toArgb(),
        Color(0xFFF59E0B).toArgb()
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Monthly Analysis", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    // Export PDF button
                    IconButton(onClick = {
                        val monthYear = "${MONTHS[selectedMonthIndex]} $selectedYear"
                        ReportGenerator.generatePdfReport(context, monthYear, filtered, savings, loans, "LKR")
                    }) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.PictureAsPdf,
                                "Export PDF",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Month Selector ──────────────────────────────────────────────
            ExposedDropdownMenuBox(
                expanded = monthExpanded,
                onExpandedChange = { monthExpanded = !monthExpanded }
            ) {
                OutlinedTextField(
                    value = "${MONTHS[selectedMonthIndex]} $selectedYear",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select Month") },
                    leadingIcon = { Icon(Icons.Outlined.CalendarMonth, null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(monthExpanded) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = monthExpanded,
                    onDismissRequest = { monthExpanded = false }
                ) {
                    MONTHS.forEachIndexed { index, month ->
                        DropdownMenuItem(
                            text = { Text("$month $selectedYear") },
                            onClick = { selectedMonthIndex = index; monthExpanded = false }
                        )
                    }
                }
            }

            // ── Summary Cards ───────────────────────────────────────────────
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsSummaryCard(
                    label = "Income",
                    amount = "LKR ${String.format("%,.2f", income)}",
                    icon = Icons.Filled.ArrowUpward,
                    gradient = listOf(Color(0xFF064E3B), Color(0xFF10B981)),
                    modifier = Modifier.weight(1f)
                )
                AnalyticsSummaryCard(
                    label = "Expenses",
                    amount = "LKR ${String.format("%,.2f", expenses)}",
                    icon = Icons.Filled.ArrowDownward,
                    gradient = listOf(Color(0xFF7F1D1D), Color(0xFFEF4444)),
                    modifier = Modifier.weight(1f)
                )
            }

            // Balance card (full-width)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (balance >= 0) IncomeGreen.copy(alpha = 0.12f) else ExpenseRed.copy(alpha = 0.12f)
                )
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (balance >= 0) IncomeGreen.copy(0.2f) else ExpenseRed.copy(0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (balance >= 0) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                                null,
                                tint = if (balance >= 0) IncomeGreen else ExpenseRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text("Net Balance", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        "LKR ${String.format("%,.2f", balance)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = if (balance >= 0) IncomeGreen else ExpenseRed
                    )
                }
            }

            // ── Bar Chart ───────────────────────────────────────────────────
            ChartSectionHeader(Icons.Outlined.BarChart, "Income vs Expenses")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .padding(8.dp),
                    factory = { ctx ->
                        BarChart(ctx).apply {
                            description.isEnabled = false
                            legend.isEnabled = false
                            setDrawGridBackground(false)
                            setDrawBarShadow(false)
                            setFitBars(true)
                            xAxis.position = XAxis.XAxisPosition.BOTTOM
                            xAxis.setDrawGridLines(false)
                            xAxis.valueFormatter = IndexAxisValueFormatter(listOf("Income", "Expenses"))
                            xAxis.granularity = 1f
                            xAxis.textSize = 12f
                            axisLeft.axisMinimum = 0f
                            axisLeft.setDrawGridLines(true)
                            axisLeft.gridColor = android.graphics.Color.argb(30, 150, 150, 150)
                            axisRight.isEnabled = false
                            animateY(600)
                        }
                    },
                    update = { chart ->
                        val entries = listOf(
                            BarEntry(0f, income.toFloat()),
                            BarEntry(1f, expenses.toFloat())
                        )
                        val dataSet = BarDataSet(entries, "").apply {
                            colors = listOf(incomeArgb, expenseArgb)
                            valueTextSize = 11f
                            valueTextColor = android.graphics.Color.DKGRAY
                        }
                        chart.data = BarData(dataSet).apply { barWidth = 0.5f }
                        chart.invalidate()
                    }
                )
            }

            // ── Pie Chart ───────────────────────────────────────────────────
            ChartSectionHeader(Icons.Outlined.PieChart, "Expense Breakdown")
            if (expenses > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .padding(8.dp),
                        factory = { ctx ->
                            PieChart(ctx).apply {
                                description.isEnabled = false
                                isDrawHoleEnabled = true
                                holeRadius = 52f
                                setHoleColor(android.graphics.Color.TRANSPARENT)
                                transparentCircleRadius = 57f
                                setEntryLabelTextSize(10f)
                                setEntryLabelColor(android.graphics.Color.DKGRAY)
                                legend.isEnabled = true
                                legend.textSize = 11f
                                animateY(700)
                            }
                        },
                        update = { chart ->
                            val byCategory = filtered
                                .filter { it.type == TransactionType.EXPENSE }
                                .groupBy { it.category }
                                .mapValues { it.value.sumOf { t -> t.amount }.toFloat() }

                            val entries = byCategory.map { PieEntry(it.value, it.key) }
                            val dataSet = PieDataSet(entries, "").apply {
                                colors = pieColors
                                valueTextSize = 11f
                                sliceSpace = 2f
                                valueTextColor = android.graphics.Color.WHITE
                            }
                            chart.data = PieData(dataSet)
                            chart.invalidate()
                        }
                    )
                }

                // Category legend breakdown
                val byCategory = filtered
                    .filter { it.type == TransactionType.EXPENSE }
                    .groupBy { it.category }
                    .mapValues { it.value.sumOf { t -> t.amount } }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Category Breakdown", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        byCategory.entries.forEachIndexed { idx, entry ->
                            val catColor = Color(pieColors[idx % pieColors.size])
                            val pct = if (expenses > 0) (entry.value / expenses * 100).toInt() else 0
                            CategoryBreakdownRow(entry.key, entry.value, pct, catColor)
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.PieChart, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
                        Text("No expenses recorded for ${MONTHS[selectedMonthIndex]} $selectedYear", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AnalyticsSummaryCard(
    label: String,
    amount: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradient))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                Text(amount, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = Color.White)
            }
        }
    }
}

@Composable
private fun ChartSectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun CategoryBreakdownRow(category: String, amount: Double, percent: Int, color: Color) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Text(category, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Text(
            "$percent%",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "LKR ${String.format("%,.2f", amount)}",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
