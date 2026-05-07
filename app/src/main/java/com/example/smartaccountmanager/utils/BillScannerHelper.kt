package com.example.smartaccountmanager.utils

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

data class ExtractedBillData(
    val amount: Double? = null,
    val date: String? = null,
    val category: String? = null,
    val note: String? = null,
    val rawText: String = ""
)

object BillScannerHelper {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun extractDataFromImage(context: Context, imageUri: Uri): ExtractedBillData {
        return try {
            val image = InputImage.fromFilePath(context, imageUri)
            val result = recognizer.process(image).await()
            val text = result.text
            
            // Basic parsing logic
            val amount = extractAmount(text)
            val date = extractDate(text)
            val (category, note) = detectCategoryAndNote(text)

            ExtractedBillData(
                amount = amount,
                date = date,
                category = category,
                note = note,
                rawText = text
            )
        } catch (e: Exception) {
            e.printStackTrace()
            ExtractedBillData()
        }
    }

    private fun extractAmount(text: String): Double? {
        // Regex to find amounts like 1,000.50 or 500.00
        val regex = Regex("""(?i)(?:total|sum|amount|rs|lkr|balance|net|due)?\s*[:\-]?\s*(?:rs\.?|lkr)?\s*([\d,]+\.\d{2})""")
        val matches = regex.findAll(text)
        
        var maxAmount = 0.0
        for (match in matches) {
            val amountStr = match.groupValues[1].replace(",", "")
            val amt = amountStr.toDoubleOrNull() ?: 0.0
            if (amt > maxAmount) {
                maxAmount = amt
            }
        }
        
        // Fallback: just look for the largest monetary value format
        if (maxAmount == 0.0) {
            val fallbackRegex = Regex("""([\d,]+\.\d{2})""")
            val fbMatches = fallbackRegex.findAll(text)
            for (match in fbMatches) {
                val amountStr = match.groupValues[1].replace(",", "")
                val amt = amountStr.toDoubleOrNull() ?: 0.0
                if (amt > maxAmount) {
                    maxAmount = amt
                }
            }
        }
        
        return if (maxAmount > 0) maxAmount else null
    }

    private fun extractDate(text: String): String? {
        // Look for DD/MM/YYYY, YYYY-MM-DD, etc.
        val regex = Regex("""(\d{1,4}[-/]\d{1,2}[-/]\d{1,4})""")
        val match = regex.find(text)
        return match?.groupValues?.get(1)
    }

    private fun detectCategoryAndNote(text: String): Pair<String?, String?> {
        val lowerText = text.lowercase()
        var category: String? = null
        var note: String? = null

        // Simple heuristic for Sri Lankan / generic bills
        when {
            lowerText.contains("supermarket") || lowerText.contains("grocery") || lowerText.contains("food") || lowerText.contains("restaurant") || lowerText.contains("cafe") || lowerText.contains("kfc") || lowerText.contains("mcdonalds") || lowerText.contains("pizzahut") || lowerText.contains("cargills") || lowerText.contains("keells") || lowerText.contains("arpico") -> {
                category = "Food"
                note = "Food & Dining"
            }
            lowerText.contains("ceb") || lowerText.contains("electricity") || lowerText.contains("water") || lowerText.contains("telecom") || lowerText.contains("dialog") || lowerText.contains("mobitel") || lowerText.contains("airtel") || lowerText.contains("hutch") || lowerText.contains("slt") -> {
                category = "Bills"
                note = "Utility Bill"
            }
            lowerText.contains("pharmacy") || lowerText.contains("hospital") || lowerText.contains("medical") || lowerText.contains("clinic") || lowerText.contains("asiri") || lowerText.contains("nawaloka") || lowerText.contains("lanka hospitals") -> {
                category = "Health"
                note = "Medical Expenses"
            }
            lowerText.contains("fashion") || lowerText.contains("clothing") || lowerText.contains("garments") || lowerText.contains("mall") || lowerText.contains("shoes") || lowerText.contains("nolimit") || lowerText.contains("cool planet") || lowerText.contains("kandy") -> {
                category = "Shopping"
                note = "Retail Shopping"
            }
            lowerText.contains("fuel") || lowerText.contains("petrol") || lowerText.contains("diesel") || lowerText.contains("filling station") || lowerText.contains("ioc") || lowerText.contains("ceypetco") || lowerText.contains("sinopec") -> {
                category = "Transport"
                note = "Fuel"
            }
            else -> {
                category = "General"
                // Just use the first line or a generic note
                val lines = text.split("\n").filter { it.isNotBlank() }
                note = lines.firstOrNull()?.take(25) ?: "Scanned Bill"
            }
        }
        return Pair(category, note)
    }
}
