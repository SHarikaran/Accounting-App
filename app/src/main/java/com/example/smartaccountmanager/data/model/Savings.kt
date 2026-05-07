package com.example.smartaccountmanager.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Represents a savings entry (Gold, Silver, FD, Land, Other).
 * FD-specific fields (interestRate, timePeriod, maturityAmount, interestEarned)
 * are only meaningful when type == FIXED_DEPOSIT.
 */
data class Savings(
    val id: String = "",
    val userId: String = "",
    val type: SavingsType = SavingsType.GOLD,
    val name: String = "",
    val amount: Double = 0.0,           // Principal / current value
    val note: String = "",
    // Fixed Deposit specific fields
    val interestRate: Double = 0.0,     // Annual rate in %
    val timePeriod: Int = 0,            // Duration in months
    val maturityAmount: Double = 0.0,   // Auto-calculated on save
    val interestEarned: Double = 0.0,   // maturityAmount - amount
    val startDate: Date = Date(),
    @ServerTimestamp val timestamp: Date? = null
)

/** All supported savings categories */
enum class SavingsType(val displayName: String, val emoji: String) {
    GOLD("Gold", "🥇"),
    SILVER("Silver", "🥈"),
    FIXED_DEPOSIT("Fixed Deposit", "🏦"),
    LAND("Land", "🏞️"),
    OTHER("Other", "💰")
}

/** Compound interest calculator for Fixed Deposits (quarterly compounding) */
object FDCalculator {
    /**
     * A = P × (1 + r/4)^(4t)
     * where t = time in years, r = annual rate as decimal
     */
    fun calculateMaturity(principal: Double, annualRatePercent: Double, months: Int): Double {
        if (principal <= 0.0 || months <= 0) return principal
        val t = months / 12.0
        val r = annualRatePercent / 100.0
        return principal * Math.pow(1 + r / 4.0, 4.0 * t)
    }

    fun calculateInterestEarned(maturity: Double, principal: Double): Double =
        (maturity - principal).coerceAtLeast(0.0)
}

/** Sri Lankan context savings insights */
object SavingsInsights {
    fun getInsight(type: SavingsType): String = when (type) {
        SavingsType.GOLD ->
            "Gold is a culturally significant and inflation-resistant asset in Sri Lanka. " +
            "Prices track global USD/oz rates. Consider sovereign gold bonds for liquidity."
        SavingsType.SILVER ->
            "Silver offers a lower entry cost than gold. NSB and BOC offer silver savings schemes. " +
            "Industrial demand drives prices globally."
        SavingsType.FIXED_DEPOSIT ->
            "Sri Lankan licensed banks offer FD rates between 10–15% p.a. " +
            "Compare NSB, BOC, People's Bank rates. NDTF guarantees deposits up to LKR 600,000."
        SavingsType.LAND ->
            "Land in Sri Lanka appreciates 8–15% annually depending on location. " +
            "Prime zones: Colombo 1–7, Kandy, Galle. Verify deeds through the Land Registry."
        SavingsType.OTHER ->
            "Diversifying across multiple asset classes reduces financial risk. " +
            "Maintain at least 3 months of expenses as liquid emergency savings."
    }
}
