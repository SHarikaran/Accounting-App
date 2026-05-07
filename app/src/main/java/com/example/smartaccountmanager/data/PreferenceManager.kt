package com.example.smartaccountmanager.data

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("smart_account_prefs", Context.MODE_PRIVATE)

    fun setDarkMode(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun isDarkMode(): Boolean {
        return sharedPreferences.getBoolean("dark_mode", false)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("notifications", enabled).apply()
    }

    fun areNotificationsEnabled(): Boolean {
        return sharedPreferences.getBoolean("notifications", true)
    }

    fun setCurrency(currency: String) {
        sharedPreferences.edit().putString("currency", currency).apply()
    }

    fun getCurrency(): String {
        return sharedPreferences.getString("currency", "USD") ?: "USD"
    }

    fun setLanguage(language: String) {
        sharedPreferences.edit().putString("language", language).apply()
    }

    fun getLanguage(): String {
        return sharedPreferences.getString("language", "en") ?: "en"
    }

    fun setBiometricEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("biometric_enabled", enabled).apply()
    }

    fun isBiometricEnabled(): Boolean {
        return sharedPreferences.getBoolean("biometric_enabled", false)
    }

    fun setSavedUsername(username: String?) {
        sharedPreferences.edit().putString("saved_username", username).apply()
    }

    fun getSavedUsername(): String? {
        return sharedPreferences.getString("saved_username", null)
    }

    fun setPasscode(passcode: String) {
        sharedPreferences.edit().putString("user_passcode", passcode).apply()
    }

    fun getPasscode(): String? {
        return sharedPreferences.getString("user_passcode", null)
    }
    
    fun setLastActiveTime(time: Long) {
        sharedPreferences.edit().putLong("last_active_time", time).apply()
    }
    
    fun getLastActiveTime(): Long {
        return sharedPreferences.getLong("last_active_time", 0L)
    }
}
