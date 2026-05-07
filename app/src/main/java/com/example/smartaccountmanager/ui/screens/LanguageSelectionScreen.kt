package com.example.smartaccountmanager.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartaccountmanager.R

@Composable
fun LanguageSelectionScreen(onLanguageSelected: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Select Language",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "භාෂාව තෝරන්න / மொழியைத் தேர்ந்தெடுக்கவும்",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        LanguageButton("English", "en", onLanguageSelected)
        Spacer(modifier = Modifier.height(16.dp))
        LanguageButton("සිංහල", "si", onLanguageSelected)
        Spacer(modifier = Modifier.height(16.dp))
        LanguageButton("தமிழ்", "ta", onLanguageSelected)
    }
}

@Composable
fun LanguageButton(label: String, code: String, onClick: (String) -> Unit) {
    Button(
        onClick = { onClick(code) },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Text(text = label, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}
