package com.example.vidyavahini

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Animate logo entrance
        val logo = findViewById<ImageView>(R.id.ivSplashLogo)
        logo.scaleX = 0f
        logo.scaleY = 0f

        ObjectAnimator.ofFloat(logo, View.SCALE_X, 0f, 1f).apply {
            duration = 600
            interpolator = OvershootInterpolator(2f)
            start()
        }
        ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0f, 1f).apply {
            duration = 600
            interpolator = OvershootInterpolator(2f)
            start()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, LandingActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2000)
    }
}
