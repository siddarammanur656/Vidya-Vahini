package com.example.vidyavahini

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class VidyaVahiniApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Force Light Mode globally
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
    }
}
