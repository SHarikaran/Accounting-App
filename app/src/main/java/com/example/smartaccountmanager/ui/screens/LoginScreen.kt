package com.example.smartaccountmanager.ui.screens

import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.smartaccountmanager.data.PreferenceManager
import com.example.smartaccountmanager.ui.components.PasscodeInputField
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit, onSignupClick: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val preferenceManager = remember { PreferenceManager(context) }
    val executor = remember { ContextCompat.getMainExecutor(context) }

    val savedUsername = remember { preferenceManager.getSavedUsername() }
    val isBiometricEnabled = remember { preferenceManager.isBiometricEnabled() }

    var username by remember { mutableStateOf(savedUsername ?: "") }
    var passcode by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val biometricPrompt = remember {
        activity?.let {
            BiometricPrompt(it, executor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onLoginSuccess(username)
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    errorMessage = errString.toString()
                }
            })
        }
    }

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Biometric Login")
        .setSubtitle("Log in using your fingerprint")
        .setNegativeButtonText("Use Passcode")
        .build()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.AccountBalanceWallet,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Welcome Back",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }

        if (errorMessage.isNotEmpty()) {
            Text(text = errorMessage, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
        }

        if (savedUsername != null) {
            Text(
                text = "Logging in as:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = savedUsername,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(onClick = {
                preferenceManager.setSavedUsername(null)
                username = ""
            }) {
                Text("Logout / Switch User")
            }
        } else {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        PasscodeInputField(
            value = passcode,
            onValueChange = { if (it.length <= 6) passcode = it },
            label = "Enter 6-digit Passcode"
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                isLoading = true
                errorMessage = ""
                // Find user by username in Firestore
                firestore.collection("users")
                    .whereEqualTo("username", username)
                    .get()
                    .addOnSuccessListener { querySnapshot ->
                        val document = querySnapshot.documents.firstOrNull()
                        if (document != null) {
                            val email = document.getString("email") ?: ""
                            val storedPasscode = document.getString("passcode") ?: ""
                            
                            if (passcode == storedPasscode) {
                                // Sign in to Firebase Auth
                                auth.signInWithEmailAndPassword(email, "passcode_$passcode")
                                    .addOnSuccessListener {
                                        isLoading = false
                                        preferenceManager.setSavedUsername(username)
                                        preferenceManager.setPasscode(passcode)
                                        onLoginSuccess(username)
                                    }
                                    .addOnFailureListener { e ->
                                        isLoading = false
                                        errorMessage = e.localizedMessage ?: "Auth failed"
                                    }
                            } else {
                                isLoading = false
                                errorMessage = "Incorrect Passcode"
                            }
                        } else {
                            isLoading = false
                            errorMessage = "User not found"
                        }
                    }
                    .addOnFailureListener { e ->
                        isLoading = false
                        errorMessage = e.localizedMessage ?: "Firestore error"
                    }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = username.isNotEmpty() && passcode.length == 6 && !isLoading
        ) {
            Text("Login")
        }

        if (isBiometricEnabled && savedUsername != null) {
            Spacer(modifier = Modifier.height(16.dp))
            IconButton(
                onClick = { biometricPrompt?.authenticate(promptInfo) },
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    Icons.Default.Fingerprint,
                    contentDescription = "Login with fingerprint",
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Text("Login with Fingerprint", style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(32.dp))

        TextButton(onClick = onSignupClick) {
            Text("New user? Create an account")
        }
    }
}
