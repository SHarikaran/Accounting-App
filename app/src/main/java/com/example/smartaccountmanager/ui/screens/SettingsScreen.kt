package com.example.smartaccountmanager.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.smartaccountmanager.data.PreferenceManager
import com.example.smartaccountmanager.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLanguageChanged: (String) -> Unit,
    onThemeChanged: (Boolean) -> Unit
) {
    val context         = LocalContext.current
    val activity        = context as? FragmentActivity
    val prefManager     = remember { PreferenceManager(context) }
    val executor        = remember { ContextCompat.getMainExecutor(context) }

    var isDarkMode        by remember { mutableStateOf(prefManager.isDarkMode()) }
    var notifications     by remember { mutableStateOf(prefManager.areNotificationsEnabled()) }
    var currentCurrency   by remember { mutableStateOf(prefManager.getCurrency()) }
    var biometricEnabled  by remember { mutableStateOf(prefManager.isBiometricEnabled()) }
    var currentLanguage   by remember { mutableStateOf(prefManager.getLanguage()) }

    var showCurrencyDialog  by remember { mutableStateOf(false) }
    var showLanguageDialog  by remember { mutableStateOf(false) }

    val biometricPrompt = remember {
        activity?.let {
            BiometricPrompt(it, executor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    biometricEnabled = true
                    prefManager.setBiometricEnabled(true)
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    biometricEnabled = false
                    prefManager.setBiometricEnabled(false)
                }
            })
        }
    }

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Verify Fingerprint")
        .setSubtitle("Confirm your identity to enable biometric login")
        .setNegativeButtonText("Cancel")
        .build()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ── Appearance section ──────────────────────────────────────────
            SettingsSectionLabel("Appearance")

            SettingsCard {
                SettingsToggleRow(
                    icon = Icons.Outlined.DarkMode,
                    iconColor = Indigo500,
                    title = "Dark Mode",
                    subtitle = "Switch to dark theme",
                    checked = isDarkMode,
                    onCheckedChange = {
                        isDarkMode = it
                        prefManager.setDarkMode(it)
                        onThemeChanged(it)
                    }
                )
                SettingsDivider()
                SettingsClickRow(
                    icon = Icons.Outlined.Language,
                    iconColor = Emerald500,
                    title = "Language",
                    subtitle = getLanguageName(currentLanguage),
                    onClick = { showLanguageDialog = true }
                )
            }

            Spacer(Modifier.height(4.dp))

            // ── Security section ────────────────────────────────────────────
            SettingsSectionLabel("Security")

            SettingsCard {
                SettingsToggleRow(
                    icon = Icons.Outlined.Fingerprint,
                    iconColor = Color(0xFF7C3AED),
                    title = "Fingerprint Login",
                    subtitle = "Use biometrics to unlock the app",
                    checked = biometricEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled) {
                            val bm = BiometricManager.from(context)
                            if (bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                                == BiometricManager.BIOMETRIC_SUCCESS
                            ) {
                                biometricPrompt?.authenticate(promptInfo)
                            }
                        } else {
                            biometricEnabled = false
                            prefManager.setBiometricEnabled(false)
                        }
                    }
                )
            }

            Spacer(Modifier.height(4.dp))

            // ── Preferences section ─────────────────────────────────────────
            SettingsSectionLabel("Preferences")

            SettingsCard {
                SettingsToggleRow(
                    icon = Icons.Outlined.Notifications,
                    iconColor = WarnAmber,
                    title = "Notifications",
                    subtitle = "Alerts for transactions and reports",
                    checked = notifications,
                    onCheckedChange = {
                        notifications = it
                        prefManager.setNotificationsEnabled(it)
                    }
                )
                SettingsDivider()
                SettingsClickRow(
                    icon = Icons.Outlined.Payments,
                    iconColor = Emerald700,
                    title = "Currency",
                    subtitle = currentCurrency,
                    onClick = { showCurrencyDialog = true }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // ── Language dialog ─────────────────────────────────────────────────────
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            shape = RoundedCornerShape(20.dp),
            icon = { Icon(Icons.Outlined.Language, null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Select Language") },
            text = {
                Column {
                    mapOf("en" to "🇬🇧  English", "si" to "🇱🇰  සිංහල", "ta" to "🇮🇳  தமிழ்").forEach { (code, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    currentLanguage = code
                                    prefManager.setLanguage(code)
                                    onLanguageChanged(code)
                                    showLanguageDialog = false
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(name, style = MaterialTheme.typography.bodyMedium)
                            if (currentLanguage == code) {
                                Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
            }
        )
    }

    // ── Currency dialog ─────────────────────────────────────────────────────
    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            shape = RoundedCornerShape(20.dp),
            icon = { Icon(Icons.Outlined.Payments, null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Select Currency") },
            text = {
                Column {
                    listOf("LKR (Rs)", "USD ($)", "EUR (€)", "INR (₹)", "GBP (£)").forEach { cur ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    currentCurrency = cur
                                    prefManager.setCurrency(cur)
                                    showCurrencyDialog = false
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cur, style = MaterialTheme.typography.bodyMedium)
                            if (currentCurrency == cur) {
                                Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) { Text("Close") }
            }
        )
    }
}

// ── Settings helper components ─────────────────────────────────────────────────

fun getLanguageName(code: String): String = when (code) {
    "si" -> "සිංහල"
    "ta" -> "தமிழ்"
    else -> "English"
}

@Composable
private fun SettingsSectionLabel(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun SettingsClickRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}
