package com.example.smartaccountmanager.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartaccountmanager.data.model.Loan
import com.example.smartaccountmanager.data.model.LoanCalculator
import com.example.smartaccountmanager.ui.theme.*
import com.example.smartaccountmanager.ui.viewmodels.AccountViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanScreen(
    onBack: () -> Unit,
    viewModel: AccountViewModel = viewModel()
) {
    val loans            by viewModel.loans.collectAsState()
    var showAddDialog    by remember { mutableStateOf(false) }
    var selectedLoan     by remember { mutableStateOf<Loan?>(null) }

    // Summary totals
    val totalBorrowed = loans.sumOf { it.loanAmount }
    val totalRemaining = loans.sumOf { it.remainingBalance }

    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val heroGradient = if (isDark) {
        listOf(DarkGradStart, DarkGradMid, DarkGradEnd)
    } else {
        listOf(LightGradStart, LightGradEnd)
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val fadeAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 800),
        label = "heroFade"
    )
    val scaleAnim by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (visible) 1f else 0.95f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 800, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "heroScale"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Loan Management", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("Add Loan") },
                icon = { Icon(Icons.Filled.Add, null) },
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Summary header card ─────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(heroGradient))
                        .padding(24.dp)
                ) {
                    Column(Modifier.alpha(fadeAlpha).graphicsLayer(scaleX = scaleAnim, scaleY = scaleAnim)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.AccountBalance, null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Column {
                                Text("Total Outstanding", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.72f))
                                Text(
                                    "LKR ${String.format("%,.2f", totalRemaining)}",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LoanSummaryChip("Borrowed", "LKR ${String.format("%,.2f", totalBorrowed)}", Modifier.weight(1f))
                            LoanSummaryChip("Active Loans", "${loans.size}", Modifier.weight(1f))
                        }
                    }
                }
            }

            // ── Empty state ─────────────────────────────────────────────────
            if (loans.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Outlined.AccountBalance, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(52.dp))
                            Text("No loans added yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            items(loans) { loan ->
                LoanItemCard(
                    loan = loan,
                    onPayClick = { selectedLoan = loan },
                    onDelete = { viewModel.deleteLoan(loan.id) }
                )
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showAddDialog) {
        AddLoanDialog(
            onDismiss = { showAddDialog = false },
            onSave = { loan ->
                viewModel.addLoan(loan)
                showAddDialog = false
            }
        )
    }

    selectedLoan?.let { loan ->
        PayLoanDialog(
            loan = loan,
            onDismiss = { selectedLoan = null },
            onPay = { amount ->
                viewModel.updateLoan(loan.copy(amountPaid = loan.amountPaid + amount))
                selectedLoan = null
            }
        )
    }
}

@Composable
private fun LoanSummaryChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}

@Composable
private fun LoanItemCard(loan: Loan, onPayClick: () -> Unit, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val progressFraction = (loan.progressFraction).coerceIn(0f, 1f)
    val progressColor    = when {
        progressFraction < 0.33f -> ExpenseRed
        progressFraction < 0.66f -> WarnAmber
        else                     -> IncomeGreen
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth()) {
            // Coloured top strip
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Brush.horizontalGradient(listOf(LoanBlue, Color(0xFF60A5FA)))
                    )
            )

            Column(Modifier.padding(18.dp)) {
                // Header row
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF1E3A5F), LoanBlue))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.AccountBalance, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text(loan.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(loan.lenderName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row {
                        IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Delete, null, tint = ExpenseRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Stats grid
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LoanStatBox("Principal", "LKR ${String.format("%,.2f", loan.loanAmount)}", modifier = Modifier.weight(1f))
                    LoanStatBox("Monthly EMI", "LKR ${String.format("%,.2f", loan.emi)}", valueColor = ExpenseRed, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LoanStatBox("Total Payable", "LKR ${String.format("%,.2f", loan.totalPayable)}", modifier = Modifier.weight(1f))
                    LoanStatBox("Remaining", "LKR ${String.format("%,.2f", loan.remainingBalance)}", valueColor = LoanBlue, modifier = Modifier.weight(1f))
                }

                Spacer(Modifier.height(16.dp))

                // Progress section
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Repayment Progress", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${(progressFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = progressColor
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = progressColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${loan.monthsPaid} of ${loan.durationMonths} months paid",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.End)
                )

                Spacer(Modifier.height(14.dp))

                // Pay EMI button
                Button(
                    onClick = onPayClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LoanBlue)
                ) {
                    Icon(Icons.Filled.Payment, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Pay EMI  •  LKR ${String.format("%,.2f", loan.emi)}")
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Outlined.Delete, null, tint = ExpenseRed) },
            title = { Text("Delete Loan?") },
            text = { Text("'${loan.name}' will be permanently removed.") },
            confirmButton = {
                Button(
                    onClick = { onDelete(); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed)
                ) { Text("Delete") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun LoanStatBox(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp), color = valueColor)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLoanDialog(onDismiss: () -> Unit, onSave: (Loan) -> Unit) {
    var name           by remember { mutableStateOf("") }
    var lenderName     by remember { mutableStateOf("") }
    var amount         by remember { mutableStateOf("") }
    var interestRate   by remember { mutableStateOf("") }
    var durationMonths by remember { mutableStateOf("") }

    // Live EMI preview
    val principal = amount.toDoubleOrNull() ?: 0.0
    val ir        = interestRate.toDoubleOrNull() ?: 0.0
    val months    = durationMonths.toIntOrNull() ?: 0
    val previewEmi     = if (principal > 0 && ir > 0 && months > 0) LoanCalculator.calculateEMI(principal, ir, months) else 0.0
    val previewTotal   = previewEmi * months

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        icon = { Icon(Icons.Outlined.AccountBalance, null, tint = LoanBlue) },
        title = { Text("Add Loan", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Loan Name (e.g. Home Loan)") },
                    leadingIcon = { Icon(Icons.Outlined.Label, null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lenderName,
                    onValueChange = { lenderName = it },
                    label = { Text("Lender / Bank Name") },
                    leadingIcon = { Icon(Icons.Outlined.Business, null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Principal Amount (LKR)") },
                    leadingIcon = { Text("LKR", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 4.dp)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = interestRate,
                        onValueChange = { interestRate = it },
                        label = { Text("Rate (% p.a.)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationMonths,
                        onValueChange = { durationMonths = it },
                        label = { Text("Months") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Live EMI preview
                AnimatedVisibility(visible = previewEmi > 0, enter = fadeIn() + expandVertically()) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = LoanBlue.copy(alpha = 0.1f))
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("📊 EMI Preview", style = MaterialTheme.typography.labelMedium, color = LoanBlue)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Monthly EMI", style = MaterialTheme.typography.bodySmall)
                                Text("LKR ${String.format("%,.2f", previewEmi)}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = ExpenseRed)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Payable", style = MaterialTheme.typography.bodySmall)
                                Text("LKR ${String.format("%,.2f", previewTotal)}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = LoanBlue)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val loan = LoanCalculator.buildLoan(name, lenderName, principal, ir, months)
                    onSave(loan)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LoanBlue)
            ) { Text("Save Loan") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayLoanDialog(loan: Loan, onDismiss: () -> Unit, onPay: (Double) -> Unit) {
    var amountStr by remember { mutableStateOf(String.format("%.2f", loan.emi)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        icon = { Icon(Icons.Filled.Payment, null, tint = LoanBlue) },
        title = { Text("Pay EMI", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Suggested EMI", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "LKR ${String.format("%,.2f", loan.emi)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = LoanBlue
                        )
                    }
                }
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount to Pay (LKR)") },
                    leadingIcon = { Text("LKR", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 4.dp)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Remaining after payment: LKR ${String.format("%,.2f", (loan.remainingBalance - (amountStr.toDoubleOrNull() ?: 0.0)).coerceAtLeast(0.0))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onPay(amountStr.toDoubleOrNull() ?: 0.0) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LoanBlue)
            ) { Text("Pay Now") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
        }
    )
}
