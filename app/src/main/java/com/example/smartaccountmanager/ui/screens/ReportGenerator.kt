package com.example.smartaccountmanager.ui.screens

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import com.example.smartaccountmanager.data.model.Loan
import com.example.smartaccountmanager.data.model.Savings
import com.example.smartaccountmanager.data.model.Transaction
import com.example.smartaccountmanager.data.model.TransactionType
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates reports as PDF for the user.
 */
object ReportGenerator {
    fun generatePdfReport(
        context: Context,
        monthYear: String, // e.g., "Jan 2024"
        transactions: List<Transaction>,
        savings: List<Savings>,
        loans: List<Loan>,
        currency: String
    ) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        // Draw Header
        paint.color = Color.rgb(46, 125, 50) // LeafGreen
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("Smart Account Manager - Financial Report", 50f, 60f, paint)

        paint.color = Color.BLACK
        paint.textSize = 16f
        paint.isFakeBoldText = false
        canvas.drawText("Month: $monthYear", 50f, 100f, paint)
        canvas.drawText("Generated on: ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())}", 350f, 100f, paint)

        // Calculate Summaries
        val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val balance = income - expense

        var yPos = 150f
        
        // Income / Expense
        paint.textSize = 18f
        paint.isFakeBoldText = true
        canvas.drawText("Monthly Summary", 50f, yPos, paint)
        yPos += 30f
        
        paint.textSize = 14f
        paint.isFakeBoldText = false
        canvas.drawText("Total Income: $currency ${String.format("%.2f", income)}", 50f, yPos, paint)
        yPos += 20f
        canvas.drawText("Total Expenses: $currency ${String.format("%.2f", expense)}", 50f, yPos, paint)
        yPos += 20f
        canvas.drawText("Remaining Balance: $currency ${String.format("%.2f", balance)}", 50f, yPos, paint)
        yPos += 40f

        // Savings
        paint.textSize = 18f
        paint.isFakeBoldText = true
        canvas.drawText("Savings Portfolio", 50f, yPos, paint)
        yPos += 30f
        
        paint.textSize = 14f
        paint.isFakeBoldText = false
        if (savings.isEmpty()) {
            canvas.drawText("No savings recorded.", 50f, yPos, paint)
            yPos += 20f
        } else {
            savings.forEach { s ->
                canvas.drawText("- ${s.name} (${s.type.displayName}): $currency ${String.format("%.2f", s.amount)}", 50f, yPos, paint)
                yPos += 20f
            }
        }
        yPos += 20f

        // Loans
        paint.textSize = 18f
        paint.isFakeBoldText = true
        canvas.drawText("Active Loans", 50f, yPos, paint)
        yPos += 30f
        
        paint.textSize = 14f
        paint.isFakeBoldText = false
        if (loans.isEmpty()) {
            canvas.drawText("No active loans.", 50f, yPos, paint)
            yPos += 20f
        } else {
            loans.forEach { l ->
                canvas.drawText("- ${l.name} (${l.lenderName}): $currency ${String.format("%.2f", l.remainingBalance)} remaining", 50f, yPos, paint)
                yPos += 20f
            }
        }

        document.finishPage(page)

        // Save PDF
        try {
            val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val fileName = "SAM_Report_${monthYear.replace(" ", "_")}.pdf"
            val file = File(directory, fileName)
            document.writeTo(FileOutputStream(file))
            Toast.makeText(context, "Report saved to Downloads: $fileName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error saving report: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            document.close()
        }
    }
}
