package com.example.vidyavahini

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.vidyavahini.utils.PreferencesHelper
import com.google.android.material.card.MaterialCardView

class LandingActivity : AppCompatActivity() {

    private lateinit var prefsHelper: PreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_landing)

        // Handle Status Bar Insets
        val header = findViewById<View>(R.id.landingHeader)
        ViewCompat.setOnApplyWindowInsetsListener(header) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.updatePadding(top = (24 * resources.displayMetrics.density).toInt() + insets.top)
            windowInsets
        }

        prefsHelper = PreferencesHelper(this)

        findViewById<MaterialCardView>(R.id.cardStudent).setOnClickListener {
            prefsHelper.setUserRole("student")
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<MaterialCardView>(R.id.cardAdmin).setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }
    }
}
