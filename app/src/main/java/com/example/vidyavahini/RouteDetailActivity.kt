package com.example.vidyavahini

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.vidyavahini.models.BusPing
import com.example.vidyavahini.models.BusRoute
import com.example.vidyavahini.models.Stop
import com.example.vidyavahini.utils.FirebaseManager
import com.example.vidyavahini.utils.PreferencesHelper
import com.example.vidyavahini.utils.RouteUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RouteDetailActivity : AppCompatActivity() {

    private lateinit var tvRouteName: TextView
    private lateinit var tvLastLocation: TextView
    private lateinit var tvTimestamp: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvETA: TextView
    private lateinit var routeProgressView: com.example.vidyavahini.ui.RouteProgressView
    private lateinit var btnPing: MaterialButton
    private lateinit var btnSafeReach: MaterialButton
    private lateinit var btnBreakdown: MaterialButton
    private lateinit var tvOfflineBanner: TextView
    private lateinit var rootView: View
    private lateinit var tts: TextToSpeech

    private lateinit var routeId: String
    private lateinit var routeName: String
    private var currentRoute: BusRoute? = null
    private val firebaseManager = FirebaseManager()
    private lateinit var prefsHelper: PreferencesHelper
    private lateinit var networkMonitor: com.example.vidyavahini.utils.NetworkMonitor
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private val userStopIndex = 2
    private var simulatedCurrentStopIndex = 0

    private val requestSmsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                sendSafeReachSms()
            } else {
                showSnack("SMS Permission Denied")
            }
        }

    override fun onResume() {
        super.onResume()
        networkMonitor.startMonitoring()
    }

    override fun onPause() {
        super.onPause()
        networkMonitor.stopMonitoring()
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_route_detail)

        // Handle Status Bar Insets
        val topBar = findViewById<View>(R.id.topBar)
        ViewCompat.setOnApplyWindowInsetsListener(topBar) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.updatePadding(top = (16 * resources.displayMetrics.density).toInt() + insets.top)
            windowInsets
        }

        firebaseAnalytics = Firebase.analytics
        prefsHelper = PreferencesHelper(this)
        rootView = findViewById(android.R.id.content)

        tts = TextToSpeech(this) { status ->
            if (status != TextToSpeech.ERROR) {
                tts.language = Locale.getDefault()
            }
        }

        routeId = intent.getStringExtra("EXTRA_ROUTE_ID") ?: ""
        routeName = intent.getStringExtra("EXTRA_ROUTE_NAME") ?: "Unknown Route"

        tvRouteName = findViewById(R.id.tvRouteName)
        tvLastLocation = findViewById(R.id.tvLastLocation)
        tvTimestamp = findViewById(R.id.tvTimestamp)
        tvStatus = findViewById(R.id.tvStatus)
        tvETA = findViewById(R.id.tvETA)
        routeProgressView = findViewById(R.id.routeProgressView)
        btnPing = findViewById(R.id.btnPing)
        btnSafeReach = findViewById(R.id.btnSafeReach)
        btnBreakdown = findViewById(R.id.btnBreakdown)
        tvOfflineBanner = findViewById(R.id.tvOfflineBanner)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.ivSpeak).setOnClickListener { speakStatus() }

        networkMonitor = com.example.vidyavahini.utils.NetworkMonitor(this) { isConnected ->
            tvOfflineBanner.visibility = if (isConnected) View.GONE else View.VISIBLE
        }

        tvRouteName.text = routeName

        if (routeId.isNotEmpty()) {
            loadRouteDetails()
            setupBreakdownListener()

            btnPing.setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                showStopSelectionDialog()
            }

            btnSafeReach.setOnClickListener {
                firebaseAnalytics.logEvent("safe_reach_clicked", null)
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                    sendSafeReachSms()
                } else {
                    requestSmsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                }
            }

            btnBreakdown.setOnClickListener {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Report Issue")
                    .setMessage("Are you sure you want to report a bus breakdown/delay?")
                    .setPositiveButton("Report") { _, _ -> reportBreakdown() }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    private fun speakStatus() {
        val locationText = tvLastLocation.text.toString()
        val etaText = tvETA.text.toString()
        val statusText = tvStatus.text.toString()
        val fullText = "$routeName. $locationText. $etaText. $statusText."
        tts.speak(fullText, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    private fun loadRouteDetails() {
        firebaseManager.database.getReference("routes").child(routeId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val name = snapshot.child("routeName").getValue(String::class.java) ?: ""
                    val start = snapshot.child("startPoint").getValue(String::class.java) ?: ""
                    val end = snapshot.child("endPoint").getValue(String::class.java) ?: ""
                    
                    val stops = mutableListOf<Stop>()
                    for (stopSnap in snapshot.child("stops").children) {
                        val stopName = stopSnap.child("name").getValue(String::class.java) ?: ""
                        val eta = stopSnap.child("averageTimeFromPrevious").getValue(Int::class.java) ?: 0
                        stops.add(Stop(stopName, eta))
                    }

                    currentRoute = BusRoute(routeId, name, start, end, stops)
                    setupRealtimeListener()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun setupRealtimeListener() {
        val route = currentRoute ?: return
        val lastPingRef = firebaseManager.database.getReference("routes").child(routeId).child("lastPing")

        routeProgressView.setRouteData(route.stops.map { it.name }, -1)

        lastPingRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val ping = snapshot.getValue(BusPing::class.java)
                    if (ping != null) {
                        simulatedCurrentStopIndex = ping.stopIndex
                        tvLastLocation.text = "Location: ${ping.lastKnownLocation}"
                        tvStatus.text = "Status: ${ping.status}"
                        routeProgressView.setRouteData(route.stops.map { it.name }, ping.stopIndex)

                        val eta = RouteUtils.calculateETA(ping.stopIndex, userStopIndex, route)
                        if (eta == -1) {
                            tvETA.text = getString(R.string.bus_passed)
                        } else {
                            tvETA.text = getString(R.string.bus_expected_in, eta)
                        }

                        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
                        tvTimestamp.text = getString(R.string.last_updated_label, sdf.format(Date(ping.timestamp)))
                        tvStatus.setTextColor(resources.getColor(if (ping.status == "Breakdown") R.color.status_danger else R.color.status_safe, theme))
                    }
                } else {
                    tvLastLocation.text = "Location: Not started yet"
                    tvStatus.text = "Status: Waiting"
                    tvETA.text = "Tracking will start soon"
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun showStopSelectionDialog() {
        val route = currentRoute ?: return
        val stopNames = route.stops.map { it.name }.toTypedArray()

        MaterialAlertDialogBuilder(this)
            .setTitle("Where is the bus?")
            .setItems(stopNames) { _, which ->
                simulatedCurrentStopIndex = which
                sendBusPing("On-Time")
                prefsHelper.incrementPingCount()
                showSnack("Location updated to ${stopNames[which]}")
            }
            .show()
    }

    private fun sendBusPing(status: String) {
        val route = currentRoute ?: return
        val currentStop = route.stops[simulatedCurrentStopIndex]
        
        val newPing = BusPing(
            routeId = routeId,
            lastKnownLocation = "At ${currentStop.name}",
            timestamp = System.currentTimeMillis(),
            status = status,
            senderId = "user_${System.currentTimeMillis()}",
            stopIndex = simulatedCurrentStopIndex
        )

        firebaseManager.database.getReference("routes").child(routeId).child("lastPing")
            .setValue(newPing)
            .addOnSuccessListener {
                firebaseAnalytics.logEvent("bus_ping_sent", null)
            }
    }

    private fun reportBreakdown() {
        sendBusPing("Breakdown")
        firebaseManager.database.getReference("routes").child(routeId).child("status").setValue("BROKEN_DOWN")
    }

    private fun setupBreakdownListener() {
        firebaseManager.database.getReference("routes").child(routeId).child("status")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.getValue(String::class.java) == "BROKEN_DOWN") {
                        MaterialAlertDialogBuilder(this@RouteDetailActivity)
                            .setTitle(getString(R.string.breakdown_alert_title))
                            .setMessage(getString(R.string.breakdown_alert_msg, routeName))
                            .setPositiveButton("Dismiss", null)
                            .show()
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun sendSafeReachSms() {
        val contactPhone = prefsHelper.getEmergencyPhone()
        val contactName = prefsHelper.getEmergencyName()
        if (contactPhone.isNotEmpty()) {
            try {
                val smsManager = android.telephony.SmsManager.getDefault()
                smsManager.sendTextMessage(contactPhone, null, "Hi $contactName, I have reached my destination safely via Vidya-Vahini ($routeName).", null, null)
                showSnack("Safe Reach SMS sent to $contactName")
            } catch (e: Exception) {
                showSnack("Failed to send SMS")
            }
        } else {
            showSnack("Please set emergency contact in Settings")
        }
    }

    private fun showSnack(msg: String) {
        Snackbar.make(rootView, msg, Snackbar.LENGTH_SHORT).show()
    }
}
