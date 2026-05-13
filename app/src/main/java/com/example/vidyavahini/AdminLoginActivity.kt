package com.example.vidyavahini

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.vidyavahini.utils.PreferencesHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class AdminLoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var prefsHelper: PreferencesHelper
    private lateinit var rootView: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_admin_login)

        // Handle Status Bar Insets
        val topBar = findViewById<android.view.View>(R.id.loginTopBar)
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(topBar) { view, windowInsets ->
            val insets = windowInsets.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars())
            view.setPadding(view.paddingLeft, (16 * resources.displayMetrics.density).toInt() + insets.top, view.paddingRight, view.paddingBottom)
            windowInsets
        }

        auth = FirebaseAuth.getInstance()
        prefsHelper = PreferencesHelper(this)
        rootView = findViewById(android.R.id.content)

        findViewById<ImageView>(R.id.ivLoginBack).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnAdminLogin).setOnClickListener {
            val email = findViewById<TextInputEditText>(R.id.etAdminEmail).text.toString().trim()
            val pass = findViewById<TextInputEditText>(R.id.etAdminPassword).text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                showSnack("Please enter email and password")
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener {
                    prefsHelper.setUserRole("admin")
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity() // Clear task stack
                }
                .addOnFailureListener {
                    showSnack("Login failed: ${it.message}")
                }
        }

        findViewById<TextView>(R.id.tvGoToSignup).setOnClickListener {
            startActivity(Intent(this, AdminSignupActivity::class.java))
        }
    }

    private fun showSnack(msg: String) {
        Snackbar.make(rootView, msg, Snackbar.LENGTH_SHORT).show()
    }
}
