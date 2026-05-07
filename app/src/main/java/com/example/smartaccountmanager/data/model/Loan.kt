package com.example.smartaccountmanager.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Represents a loan taken by the user.
 * EMI, totalPayable, and totalInterest are calculated automatically
 * using [LoanCalculator] before saving to Firestore.
 */
data class Loan(
    val id: String = "",
    val userId: String = "",
    val name: String = "",            // e.g. "Home Loan", "Vehicle Loan"
    val lenderName: String = "",       // Bank or person name
    val loanAmount: Double = 0.0,      // Principal
    val interestRate: Double = 0.0,    // Annual interest rate in %
    val durationMonths: Int = 0,
    val emi: Double = 0.0,             // Monthly installment (auto-calculated)
    val totalPayable: Double = 0.0,    // EMI × months (auto-calculated)
    val totalInterest: Double = 0.0,   // totalPayable - loanAmount
    val amountPaid: Double = 0.0,      // Manually tracked paid amount
    val startDate: Date = Date(),
    val isActive: Boolean = true,
    @ServerTimestamp val timestamp: Date? = null
) {
    /** Remaining balance = totalPayable - amountPaid */
    val remainingBalance: Double get() = (totalPayable - amountPaid).coerceAtLeast(0.0)

    /** Progress as 0f–1f */
    val progressFraction: Float get() =
        if (totalPayable <= 0.0) 0f else (amountPaid / totalPayable).toFloat().coerceIn(0f, 1f)

    /** Months paid so far (approximate) */
    val monthsPaid: Int get() =
        if (emi <= 0.0) 0 else (amountPaid / emi).toInt().coerceIn(0, durationMonths)
}

/**
 * Utility object for EMI and loan calculations.
 * Formula: EMI = P × r × (1+r)^n / ((1+r)^n – 1)
 * where P = principal, r = monthly interest rate, n = total months.
 */
object LoanCalculator {

    /** Calculate monthly EMI */
    fun calculateEMI(principal: Double, annualRatePercent: Double, months: Int): Double {
        if (months <= 0 || principal <= 0.0) return 0.0
        val r = annualRatePercent / 12.0 / 100.0   // monthly rate
        return if (r == 0.0) {
            principal / months
        } else {
            val pow = Math.pow(1 + r, months.toDouble())
            (principal * r * pow) / (pow - 1)
        }
    }

    fun calculateTotalPayable(emi: Double, months: Int): Double = emi * months

    fun calculateTotalInterest(totalPayable: Double, principal: Double): Double =
        (totalPayable - principal).coerceAtLeast(0.0)

    /**
     * Build a complete Loan from user inputs (before saving).
     */
    fun buildLoan(
        name: String,
        lenderName: String,
        loanAmount: Double,
        interestRate: Double,
        durationMonths: Int,
        startDate: Date = Date()
    ): Loan {
        val emi = calculateEMI(loanAmount, interestRate, durationMonths)
        val total = calculateTotalPayable(emi, durationMonths)
        val interest = calculateTotalInterest(total, loanAmount)
        return Loan(
            name = name,
            lenderName = lenderName,
            loanAmount = loanAmount,
            interestRate = interestRate,
            durationMonths = durationMonths,
            emi = emi,
            totalPayable = total,
            totalInterest = interest,
            startDate = startDate
        )
    }
}
