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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartaccountmanager.data.model.FDCalculator
import com.example.smartaccountmanager.data.model.Savings
import com.example.smartaccountmanager.data.model.SavingsInsights
import com.example.smartaccountmanager.data.model.SavingsType
import com.example.smartaccountmanager.ui.theme.*
import com.example.smartaccountmanager.ui.viewmodels.AccountViewModel

// Gradient config per savings type
private val typeGradients: Map<SavingsType, List<Color>> = mapOf(
    SavingsType.GOLD         to listOf(Color(0xFF78350F), Color(0xFFD97706)),
    SavingsType.SILVER       to listOf(Color(0xFF1E3A5F), Color(0xFF64748B)),
    SavingsType.FIXED_DEPOSIT to listOf(Color(0xFF064E3B), Color(0xFF059669)),
    SavingsType.LAND         to listOf(Color(0xFF3B1F07), Color(0xFF92400E)),
    SavingsType.OTHER        to listOf(Color(0xFF4C1D95), Color(0xFF7C3AED))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(
    onBack: () -> Unit,
    viewModel: AccountViewModel = viewModel()
) {
    val savingsList  by viewModel.savings.collectAsState()
    var showDialog   by remember { mutableStateOf(false) }

    // Total portfolio value
    val totalValue = savingsList.sumOf { it.amount }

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
                title = { Text("Savings Portfolio", fontWeight = FontWeight.Bold) },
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
                text = { Text("Add Savings") },
                icon = { Icon(Icons.Filled.Add, null) },
                onClick = { showDialog = true },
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(0.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(heroGradient),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(24.dp)
                    ) {
                        Column(Modifier.alpha(fadeAlpha).graphicsLayer(scaleX = scaleAnim, scaleY = scaleAnim)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Savings, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Total Portfolio Value", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.72f))
                                    Text(
                                        "LKR ${String.format("%,.2f", totalValue)}",
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SavingsType.values().take(3).forEach { type ->
                                    val count = savingsList.count { it.type == type }
                                    SummaryChip(
                                        emoji = type.emoji,
                                        label = type.displayName.take(4),
                                        count = count,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Savings cards ───────────────────────────────────────────────
            if (savingsList.isEmpty()) {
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
                            Icon(Icons.Outlined.Savings, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(52.dp))
                            Text("No savings added yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            items(savingsList) { savings ->
                SavingsItemCard(savings = savings, onDelete = { viewModel.deleteSavings(savings.id) })
            }

            item { Spacer(Modifier.height(80.dp)) } // FAB clearance
        }
    }

    if (showDialog) {
        AddSavingsDialog(
            onDismiss = { showDialog = false },
            onSave = { s ->
                viewModel.addSavings(s)
                showDialog = false
            }
        )
    }
}

@Composable
private fun SummaryChip(emoji: String, label: String, count: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
        Text("$count", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}

@Composable
private fun SavingsItemCard(savings: Savings, onDelete: () -> Unit) {
    val gradient = typeGradients[savings.type] ?: listOf(Emerald700, Emerald500)
    var expanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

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
                    .height(6.dp)
                    .background(Brush.horizontalGradient(gradient))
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
                                .background(Brush.linearGradient(gradient)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(savings.type.emoji, style = MaterialTheme.typography.titleLarge)
                        }
                        Column {
                            Text(savings.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(savings.type.displayName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row {
                        IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Delete, null, tint = ExpenseRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Amount row
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Current Value", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "LKR ${String.format("%,.2f", savings.amount)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // FD details (animated expand)
                AnimatedVisibility(
                    visible = savings.type == SavingsType.FIXED_DEPOSIT,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FdDetailRow("Interest Rate", "${savings.interestRate}% p.a.")
                        FdDetailRow("Duration", "${savings.timePeriod} Months")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        FdDetailRow(
                            "Maturity Amount",
                            "LKR ${String.format("%,.2f", savings.maturityAmount)}",
                            valueColor = IncomeGreen
                        )
                        FdDetailRow(
                            "Interest Earned",
                            "LKR ${String.format("%,.2f", savings.interestEarned)}",
                            valueColor = IncomeGreen
                        )
                    }
                }

                // Insight (expandable)
                AnimatedVisibility(visible = expanded, enter = fadeIn() + expandVertically()) {
                    Column(Modifier.padding(top = 12.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Lightbulb, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
                            Text(
                                SavingsInsights.getInsight(savings.type),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Outlined.Delete, null, tint = ExpenseRed) },
            title = { Text("Delete Savings?") },
            text = { Text("'${savings.name}' will be permanently deleted.") },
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
private fun FdDetailRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = valueColor)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSavingsDialog(onDismiss: () -> Unit, onSave: (Savings) -> Unit) {
    var name          by remember { mutableStateOf("") }
    var amount        by remember { mutableStateOf("") }
    var selectedType  by remember { mutableStateOf(SavingsType.GOLD) }
    var typeExpanded  by remember { mutableStateOf(false) }
    var interestRate  by remember { mutableStateOf("") }
    var durationMonths by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        icon = { Icon(Icons.Outlined.Savings, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Add Savings", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Type selector
                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = !typeExpanded }
                ) {
                    OutlinedTextField(
                        value = "${selectedType.emoji} ${selectedType.displayName}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Savings Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        SavingsType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { Text("${type.emoji}  ${type.displayName}") },
                                onClick = { selectedType = type; typeExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name / Institution") },
                    leadingIcon = { Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (LKR)") },
                    leadingIcon = { Text("LKR", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 4.dp)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedType == SavingsType.FIXED_DEPOSIT) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Text(
                        "Fixed Deposit Details",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = interestRate,
                        onValueChange = { interestRate = it },
                        label = { Text("Annual Interest Rate (%)") },
                        leadingIcon = { Text("%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 4.dp)) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = durationMonths,
                        onValueChange = { durationMonths = it },
                        label = { Text("Duration (Months)") },
                        leadingIcon = { Icon(Icons.Outlined.CalendarMonth, null, modifier = Modifier.size(18.dp)) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Live preview
                    val principal = amount.toDoubleOrNull() ?: 0.0
                    val ir        = interestRate.toDoubleOrNull() ?: 0.0
                    val months    = durationMonths.toIntOrNull() ?: 0
                    if (principal > 0 && ir > 0 && months > 0) {
                        val maturity = FDCalculator.calculateMaturity(principal, ir, months)
                        val earned   = FDCalculator.calculateInterestEarned(maturity, principal)
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("📊 Preview", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Maturity", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text("LKR ${String.format("%,.2f", maturity)}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Interest Earned", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text("LKR ${String.format("%,.2f", earned)}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = IncomeGreen)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt     = amount.toDoubleOrNull() ?: 0.0
                    val ir      = interestRate.toDoubleOrNull() ?: 0.0
                    val months  = durationMonths.toIntOrNull() ?: 0
                    val maturity = if (selectedType == SavingsType.FIXED_DEPOSIT)
                        FDCalculator.calculateMaturity(amt, ir, months) else amt
                    val earned  = if (selectedType == SavingsType.FIXED_DEPOSIT)
                        FDCalculator.calculateInterestEarned(maturity, amt) else 0.0
                    onSave(
                        Savings(
                            name = name, amount = amt, type = selectedType,
                            interestRate = ir, timePeriod = months,
                            maturityAmount = maturity, interestEarned = earned
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp)
            ) { Text("Save") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
        }
    )
}
