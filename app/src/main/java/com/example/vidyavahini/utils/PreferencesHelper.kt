package com.example.vidyavahini.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesHelper(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("vidyavahini_prefs", Context.MODE_PRIVATE)

    fun saveEmergencyContact(name: String, phone: String) {
        prefs.edit().apply {
            putString("emergency_name", name)
            putString("emergency_phone", phone)
            apply()
        }
    }

    fun getEmergencyName(): String {
        return prefs.getString("emergency_name", "") ?: ""
    }

    fun getEmergencyPhone(): String {
        return prefs.getString("emergency_phone", "") ?: ""
    }

    // Gamification & Onboarding
    fun incrementPingCount() {
        val current = prefs.getInt("ping_count", 0)
        prefs.edit().putInt("ping_count", current + 1).apply()
        updateStreak()
    }

    fun getPingCount(): Int = prefs.getInt("ping_count", 0)

    fun getBadgeTitle(): String {
        val count = getPingCount()
        return when {
            count >= 50 -> "Commute Legend"
            count >= 20 -> "Commute Hero"
            count >= 5 -> "Route Scout"
            else -> "New Traveler"
        }
    }

    private fun updateStreak() {
        val lastDate = prefs.getString("last_ping_date", "")
        val today = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault()).format(java.util.Date())
        
        if (lastDate != today) {
            val currentStreak = prefs.getInt("streak_count", 0)
            prefs.edit().apply {
                putInt("streak_count", currentStreak + 1)
                putString("last_ping_date", today)
                apply()
            }
        }
    }

    fun getStreakCount(): Int = prefs.getInt("streak_count", 0)

    fun isOnboardingComplete(): Boolean = prefs.getBoolean("onboarding_complete", false)
    fun setOnboardingComplete() {
        prefs.edit().putBoolean("onboarding_complete", true).apply()
    }

    fun setUserRole(role: String) {
        prefs.edit().putString("user_role", role).apply()
    }

    fun getUserRole(): String {
        return prefs.getString("user_role", "student") ?: "student"
    }

    fun getString(key: String, default: String): String {
        return prefs.getString(key, default) ?: default
    }

    fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }
}
