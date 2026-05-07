package com.example.smartaccountmanager.ui.screens

import android.text.format.DateFormat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartaccountmanager.data.PreferenceManager
import com.example.smartaccountmanager.data.model.TransactionType
import com.example.smartaccountmanager.ui.theme.*
import com.example.smartaccountmanager.ui.viewmodels.AccountViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToSettings: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToCreditCards: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToSavings: () -> Unit,
    onNavigateToLoans: () -> Unit,
    onNavigateToScanBill: () -> Unit,
    viewModel: AccountViewModel = viewModel()
) {
    val context     = LocalContext.current
    val prefManager = remember { PreferenceManager(context) }
    val currency    = prefManager.getCurrency()
    val balance     by viewModel.balanceSummary.collectAsState()
    val recentTxns  by viewModel.recentTransactions.collectAsState()

    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val heroGradient = if (isDark) {
        listOf(DarkGradStart, DarkGradMid, DarkGradEnd)
    } else {
        listOf(LightGradStart, LightGradEnd)
    }

    // Fade-in and scale animation for the balance section
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val fadeAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "heroFade"
    )
    val scaleAnim by animateFloatAsState(
        targetValue = if (visible) 1f else 0.95f,
        animationSpec = tween(durationMillis = 800, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "heroScale"
    )

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp + innerPadding.calculateBottomPadding())
        ) {

            // ── Hero gradient header ────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(272.dp)
                        .background(Brush.linearGradient(heroGradient))
                ) {
                    // Decorative blurred circles
                    Box(
                        Modifier
                            .size(200.dp)
                            .offset((-50).dp, (-50).dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                    )
                    Box(
                        Modifier
                            .size(160.dp)
                            .align(Alignment.TopEnd)
                            .offset(50.dp, 30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.06f))
                    )

                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(
                                top = innerPadding.calculateTopPadding() + 12.dp,
                                start = 24.dp, end = 24.dp, bottom = 24.dp
                            ),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top row: title + actions
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Smart Account",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    "Manager",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.65f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HeroIconButton(Icons.Outlined.Person, "Profile", onNavigateToProfile)
                                HeroIconButton(Icons.Outlined.Settings, "Settings", onNavigateToSettings)
                            }
                        }

                        // Balance
                        Column(Modifier.alpha(fadeAlpha).graphicsLayer(scaleX = scaleAnim, scaleY = scaleAnim)) {
                            Text(
                                "Total Balance",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "$currency ${String.format("%,.2f", balance.totalBalance)}",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 38.sp
                                ),
                                color = Color.White
                            )
                            Spacer(Modifier.height(20.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BalancePill(
                                    label = "Income",
                                    amount = "$currency ${String.format("%,.2f", balance.totalIncome)}",
                                    icon = Icons.Filled.ArrowUpward,
                                    tintColor = Emerald300,
                                    bgColor = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.weight(1f)
                                )
                                BalancePill(
                                    label = "Expenses",
                                    amount = "$currency ${String.format("%,.2f", balance.totalExpenses)}",
                                    icon = Icons.Filled.ArrowDownward,
                                    tintColor = Color(0xFFFCA5A5),
                                    bgColor = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // ── Add transaction button (overlaps header) ───────────────────
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .offset(y = (-20).dp)
                ) {
                    Button(
                        onClick = onNavigateToAddTransaction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .shadow(8.dp, RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add Transaction", style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp))
                    }
                }
            }

            // ── Quick Actions ──────────────────────────────────────────────
            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    DashSectionHeader("Quick Actions")
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientActionCard(
                            Icons.Outlined.History, "History",
                            listOf(Color(0xFF1E3A5F), Color(0xFF2563EB)),
                            Modifier.weight(1f), onNavigateToHistory
                        )
                        GradientActionCard(
                            Icons.Outlined.PieChart, "Analytics",
                            listOf(Color(0xFF4C1D95), Color(0xFF7C3AED)),
                            Modifier.weight(1f), onNavigateToReports
                        )
                        GradientActionCard(
                            Icons.Outlined.CreditCard, "Cards",
                            listOf(Color(0xFF7C2D12), Color(0xFFEA580C)),
                            Modifier.weight(1f), onNavigateToCreditCards
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientActionCard(
                            Icons.Outlined.Savings, "Savings",
                            listOf(Color(0xFF064E3B), Color(0xFF10B981)),
                            Modifier.weight(1f), onNavigateToSavings
                        )
                        GradientActionCard(
                            Icons.Outlined.AccountBalance, "Loans",
                            listOf(Color(0xFF831843), Color(0xFFDB2777)),
                            Modifier.weight(1f), onNavigateToLoans
                        )
                        GradientActionCard(
                            Icons.Outlined.DocumentScanner, "Scan Bill",
                            listOf(Color(0xFF047857), Color(0xFF10B981)),
                            Modifier.weight(1f), onNavigateToScanBill
                        )
                    }
                }
            }

            // ── Recent Transactions ────────────────────────────────────────
            item {
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DashSectionHeader("Recent Transactions")
                    TextButton(onClick = onNavigateToHistory) {
                        Text(
                            "See All",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            if (recentTxns.isEmpty()) {
                item {
                    DashEmptyState(
                        icon = Icons.Outlined.ReceiptLong,
                        message = "No transactions yet.\nTap 'Add Transaction' to get started.",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                items(recentTxns) { tx ->
                    DashTransactionRow(
                        category = tx.category,
                        note = tx.note,
                        date = DateFormat.format("dd MMM yyyy", tx.date).toString(),
                        amount = tx.amount,
                        currency = currency,
                        isExpense = tx.type == TransactionType.EXPENSE,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

// ── Private sub-components ─────────────────────────────────────────────────────

@Composable
private fun HeroIconButton(icon: ImageVector, desc: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, desc, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun BalancePill(
    label: String,
    amount: String,
    icon: ImageVector,
    tintColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, null, tint = tintColor, modifier = Modifier.size(15.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = tintColor.copy(alpha = 0.75f))
            Text(amount, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = tintColor)
        }
    }
}

@Composable
private fun GradientActionCard(
    icon: ImageVector,
    label: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(90.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradient))
                .padding(12.dp)
        ) {
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun DashSectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun DashEmptyState(icon: ImageVector, message: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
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
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DashTransactionRow(
    category: String,
    note: String,
    date: String,
    amount: Double,
    currency: String,
    isExpense: Boolean,
    modifier: Modifier = Modifier
) {
    val iconColor   = if (isExpense) ExpenseRed else IncomeGreen
    val amtColor    = if (isExpense) ExpenseRed else IncomeGreen
    val prefix      = if (isExpense) "- " else "+ "

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isExpense) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                    null, tint = iconColor, modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(category, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (note.isNotBlank()) {
                    Text(note, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                "$prefix$currency ${String.format("%,.2f", amount)}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = amtColor
            )
        }
    }
}
