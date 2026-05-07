package com.example.smartaccountmanager.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.smartaccountmanager.ui.components.PasscodeInputField
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SignupScreen(onSignupComplete: (String, String) -> Unit, onBackToLogin: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    var step by remember { mutableStateOf(1) }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var passcode by remember { mutableStateOf("") }
    var confirmPasscode by remember { mutableStateOf("") }
    
    val suggestions = remember(email) {
        if (email.contains("@")) {
            val prefix = email.split("@")[0]
            listOf(prefix, "${prefix}123", "${prefix}_smart")
        } else emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Step Indicator
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(5) { i ->
                val current = i + 1
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(if (step >= current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                )
                if (i < 4) {
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(2.dp)
                            .align(Alignment.CenterVertically)
                            .background(if (step > current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }

        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = when(step) {
                1 -> "Let's start with your email"
                2 -> "Verify your phone"
                3 -> "Choose a username"
                4 -> "Security - Create passcode"
                5 -> "Confirm your passcode"
                else -> ""
            }, 
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        if (errorMessage.isNotEmpty()) {
            Text(text = errorMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = step, 
            label = "SignupStep",
            transitionSpec = {
                if (targetState > initialState) {
                    slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                } else {
                    slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                }
            }
        ) { currentStep ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                when (currentStep) {
                    1 -> {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { if (email.isNotEmpty()) step = 2 },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            enabled = email.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Next") }
                    }
                    2 -> {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        if (otp.isEmpty()) {
                            Button(
                                onClick = { otp = "123456" }, 
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Send OTP") }
                        } else {
                            OutlinedTextField(
                                value = otp,
                                onValueChange = { otp = it },
                                label = { Text("Enter OTP (Simulated: 123456)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { step = 3 }, 
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Verify & Next") }
                        }
                    }
                    3 -> {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("Username") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Suggestions:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.align(Alignment.Start))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            suggestions.forEach { suggestion ->
                                AssistChip(
                                    onClick = { username = suggestion },
                                    label = { Text(suggestion) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { step = 4 }, 
                            modifier = Modifier.fillMaxWidth().height(56.dp), 
                            enabled = username.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Next") }
                    }
                    4 -> {
                        PasscodeInputField(
                            value = passcode,
                            onValueChange = { if (it.length <= 6) passcode = it },
                            label = "Create 6-digit Passcode"
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { step = 5 }, 
                            modifier = Modifier.fillMaxWidth().height(56.dp), 
                            enabled = passcode.length == 6,
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Next") }
                    }
                    5 -> {
                        PasscodeInputField(
                            value = confirmPasscode,
                            onValueChange = { if (it.length <= 6) confirmPasscode = it },
                            label = "Confirm Passcode"
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { 
                                if (passcode == confirmPasscode) {
                                    isLoading = true
                                    errorMessage = ""
                                    auth.createUserWithEmailAndPassword(email, "passcode_$passcode")
                                        .addOnCompleteListener { task ->
                                            if (task.isSuccessful) {
                                                val uid = task.result?.user?.uid ?: ""
                                                val userData = hashMapOf(
                                                    "username" to username,
                                                    "email" to email,
                                                    "phone" to phone,
                                                    "passcode" to passcode,
                                                    "uid" to uid
                                                )
                                                firestore.collection("users").document(uid).set(userData)
                                                    .addOnSuccessListener {
                                                        isLoading = false
                                                        onSignupComplete(username, passcode)
                                                    }
                                                    .addOnFailureListener { e ->
                                                        isLoading = false
                                                        errorMessage = e.localizedMessage ?: "Firestore error"
                                                    }
                                            } else {
                                                isLoading = false
                                                errorMessage = task.exception?.localizedMessage ?: "Auth failed"
                                            }
                                        }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            enabled = confirmPasscode == passcode && !isLoading,
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Complete Signup") }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (step > 1) {
            TextButton(onClick = { step-- }) {
                Text("Go Back")
            }
        }

        TextButton(onClick = onBackToLogin) {
            Text("Already have an account? Login")
        }
    }
}
