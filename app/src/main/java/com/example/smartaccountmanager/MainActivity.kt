package com.example.smartaccountmanager

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartaccountmanager.data.PreferenceManager
import com.example.smartaccountmanager.ui.screens.*
import com.example.smartaccountmanager.ui.theme.SmartAccountManagerTheme
import java.util.Locale

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val preferenceManager = PreferenceManager(this)
        applyLanguage(preferenceManager.getLanguage())

        setContent {
            val context = LocalContext.current
            val preferenceManagerLocal = remember { PreferenceManager(context) }
            
            var isDarkMode by remember { 
                mutableStateOf(preferenceManagerLocal.isDarkMode()) 
            }

            SmartAccountManagerTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                
                LaunchedEffect(Unit) {
                    val lastActive = preferenceManagerLocal.getLastActiveTime()
                    val currentTime = System.currentTimeMillis()
                    if (currentTime - lastActive > 60000 && lastActive != 0L) {
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }
                }

                DisposableEffect(Unit) {
                    onDispose {
                        preferenceManagerLocal.setLastActiveTime(System.currentTimeMillis())
                    }
                }

                NavHost(
                    navController = navController, 
                    startDestination = if (preferenceManagerLocal.getSavedUsername() == null) "signup" else "login"
                ) {
                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = { username ->
                                preferenceManagerLocal.setSavedUsername(username)
                                preferenceManagerLocal.setLastActiveTime(System.currentTimeMillis())
                                navController.navigate("dashboard") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onSignupClick = { navController.navigate("signup") }
                        )
                    }
                    composable("signup") {
                        SignupScreen(
                            onSignupComplete = { username, passcode ->
                                preferenceManagerLocal.setSavedUsername(username)
                                preferenceManagerLocal.setPasscode(passcode)
                                preferenceManagerLocal.setLastActiveTime(System.currentTimeMillis())
                                navController.navigate("dashboard") {
                                    popUpTo("signup") { inclusive = true }
                                }
                            },
                            onBackToLogin = { navController.navigate("login") }
                        )
                    }
                    composable("dashboard") {
                        DashboardScreen(
                            onNavigateToSettings = { navController.navigate("settings") },
                            onNavigateToProfile = { navController.navigate("profile") },
                            onNavigateToCreditCards = { navController.navigate("credit_cards") },
                            onNavigateToAddTransaction = { navController.navigate("add_transaction") },
                            onNavigateToHistory = { navController.navigate("history") },
                            onNavigateToReports = { navController.navigate("reports") },
                            onNavigateToSavings = { navController.navigate("savings") },
                            onNavigateToLoans = { navController.navigate("loans") },
                            onNavigateToScanBill = { navController.navigate("scan_bill") }
                        )
                    }
                    composable("savings") {
                        SavingsScreen(onBack = { navController.popBackStack() })
                    }
                    composable("loans") {
                        LoanScreen(onBack = { navController.popBackStack() })
                    }
                    composable("add_transaction") {
                        AddTransactionScreen(onBack = { navController.popBackStack() })
                    }
                    composable("scan_bill") {
                        ScanBillScreen(onBack = { navController.popBackStack() })
                    }
                    composable("history") {
                        HistoryScreen(onBack = { navController.popBackStack() })
                    }
                    composable("reports") {
                        ReportsScreen(onBack = { navController.popBackStack() })
                    }
                    composable("settings") {
                        SettingsScreen(
                            onBack = { navController.popBackStack() },
                            onLanguageChanged = { lang ->
                                applyLanguage(lang)
                                recreate()
                            },
                            onThemeChanged = { dark ->
                                isDarkMode = dark
                            }
                        )
                    }
                    composable("profile") {
                        ProfileScreen(
                            onBack = { navController.popBackStack() },
                            onLogout = {
                                preferenceManagerLocal.setSavedUsername(null)
                                navController.navigate("login") {
                                    popUpTo(0)
                                }
                            }
                        )
                    }
                    composable("credit_cards") {
                        CreditCardScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }

    private fun applyLanguage(languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        val preferenceManager = PreferenceManager(this)
        preferenceManager.setLastActiveTime(System.currentTimeMillis())
    }
}
