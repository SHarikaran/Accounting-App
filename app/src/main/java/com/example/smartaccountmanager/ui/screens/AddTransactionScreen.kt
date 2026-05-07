package com.example.smartaccountmanager.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartaccountmanager.data.PreferenceManager
import com.example.smartaccountmanager.data.model.Transaction
import com.example.smartaccountmanager.data.model.TransactionType
import com.example.smartaccountmanager.ui.theme.*
import com.example.smartaccountmanager.ui.viewmodels.AccountViewModel
import java.util.Date

// ── Category Data ─────────────────────────────────────────────────────────────
private data class CatOption(val label: String, val icon: ImageVector, val color: Color)

private val EXPENSE_CATS = listOf(
    CatOption("Food",        Icons.Outlined.Restaurant,    Color(0xFFF97316)),
    CatOption("Transport",   Icons.Outlined.DirectionsCar, Color(0xFF3B82F6)),
    CatOption("Shopping",    Icons.Outlined.ShoppingBag,   Color(0xFFA855F7)),
    CatOption("Health",      Icons.Outlined.LocalHospital, Color(0xFFEC4899)),
    CatOption("Bills",       Icons.Outlined.Receipt,       Color(0xFFF59E0B)),
    CatOption("Entertainment", Icons.Outlined.Movie,       Color(0xFF6366F1)),
    CatOption("Education",   Icons.Outlined.School,        Color(0xFF10B981)),
    CatOption("General",     Icons.Outlined.Category,      Color(0xFF64748B))
)

private val INCOME_CATS = listOf(
    CatOption("Salary",      Icons.Outlined.Work,          Color(0xFF10B981)),
    CatOption("Freelance",   Icons.Outlined.Laptop,        Color(0xFF6366F1)),
    CatOption("Investment",  Icons.Outlined.TrendingUp,    Color(0xFFF59E0B)),
    CatOption("Business",    Icons.Outlined.Store,         Color(0xFFF97316)),
    CatOption("Gift",        Icons.Outlined.CardGiftcard,  Color(0xFFEC4899)),
    CatOption("General",     Icons.Outlined.Category,      Color(0xFF64748B))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onBack: () -> Unit,
    viewModel: AccountViewModel = viewModel()
) {
    val context      = LocalContext.current
    val prefManager  = remember { PreferenceManager(context) }
    val currency     = prefManager.getCurrency()

    var amount        by remember { mutableStateOf("") }
    var note          by remember { mutableStateOf("") }
    var isExpense     by remember { mutableStateOf(true) }
    var showCatPicker by remember { mutableStateOf(false) }
    var showError     by remember { mutableStateOf(false) }
    var selectedCat   by remember { mutableStateOf(EXPENSE_CATS[0]) }

    val categories    = if (isExpense) EXPENSE_CATS else INCOME_CATS
    val accentColor   = if (isExpense) ExpenseRed else IncomeGreen
    val gradient      = if (isExpense)
        listOf(Color(0xFF7F1D1D), Color(0xFFDC2626))
    else
        listOf(Color(0xFF064E3B), Color(0xFF10B981))

    LaunchedEffect(isExpense) {
        selectedCat = if (isExpense) EXPENSE_CATS[0] else INCOME_CATS[0]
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
                title = { Text("Add Transaction", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Type toggle tabs ────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                TxTypeTab(
                    label = "Expense",
                    icon = Icons.Filled.ArrowDownward,
                    selected = isExpense,
                    selectedColor = ExpenseRed,
                    modifier = Modifier.weight(1f)
                ) { isExpense = true }
                TxTypeTab(
                    label = "Income",
                    icon = Icons.Filled.ArrowUpward,
                    selected = !isExpense,
                    selectedColor = IncomeGreen,
                    modifier = Modifier.weight(1f)
                ) { isExpense = false }
            }

            // ── Amount display card ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(gradient))
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .alpha(fadeAlpha)
                        .graphicsLayer(scaleX = scaleAnim, scaleY = scaleAnim)
                ) {
                    Text(
                        "Enter Amount",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            currency,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White.copy(alpha = 0.75f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it; showError = false },
                            placeholder = {
                                Text(
                                    "0.00",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 40.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.35f)
                                )
                            },
                            textStyle = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 40.sp,
                                color = Color.White
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor   = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                cursorColor          = Color.White
                            ),
                            modifier = Modifier.width(220.dp)
                        )
                    }
                    if (showError) {
                        Text(
                            "Enter a valid amount",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFCA5A5)
                        )
                    }
                }
            }

            // ── Category row ────────────────────────────────────────────────
            Text("Category", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))

            Card(
                onClick = { showCatPicker = !showCatPicker },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(selectedCat.color.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(selectedCat.icon, null, tint = selectedCat.color, modifier = Modifier.size(20.dp))
                        }
                        Text(selectedCat.label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                    }
                    Icon(
                        if (showCatPicker) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = showCatPicker, enter = fadeIn() + expandVertically()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.chunked(4).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { cat ->
                                    val sel = cat.label == selectedCat.label
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (sel) cat.color.copy(0.15f) else MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable { selectedCat = cat; showCatPicker = false }
                                            .padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(cat.icon, null, tint = cat.color, modifier = Modifier.size(20.dp))
                                        Text(
                                            cat.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (sel) cat.color else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                // Fill gaps so row is balanced
                                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }

            // ── Note field ──────────────────────────────────────────────────
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                leadingIcon = { Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2
            )

            // ── Save button ─────────────────────────────────────────────────
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull()
                    if (amt == null || amt <= 0.0) {
                        showError = true
                    } else {
                        viewModel.addTransaction(
                            Transaction(
                                id       = System.currentTimeMillis().toString(),
                                amount   = amt,
                                note     = note,
                                category = selectedCat.label,
                                type     = if (isExpense) TransactionType.EXPENSE else TransactionType.INCOME,
                                date     = Date()
                            )
                        )
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Icon(Icons.Filled.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (isExpense) "Save Expense" else "Save Income",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp)
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ── Tab button ─────────────────────────────────────────────────────────────────
@Composable
private fun TxTypeTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    selectedColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) selectedColor else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                icon, null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
