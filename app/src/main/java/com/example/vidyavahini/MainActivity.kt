package com.example.vidyavahini

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.vidyavahini.models.AppDatabase
import com.example.vidyavahini.models.BusRoute
import com.example.vidyavahini.models.RouteEntity
import com.example.vidyavahini.utils.NetworkMonitor
import com.example.vidyavahini.utils.PreferencesHelper
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val firebaseManager = com.example.vidyavahini.utils.FirebaseManager()
    private val routeList = mutableListOf<BusRoute>()
    private val fullRouteList = mutableListOf<BusRoute>()
    private lateinit var adapter: BusRouteAdapter
    private lateinit var prefsHelper: PreferencesHelper
    private lateinit var networkMonitor: NetworkMonitor
    private lateinit var tvOfflineBanner: TextView
    private lateinit var shimmerContainer: ShimmerFrameLayout
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var rootView: View
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)

        // Appbar and Insets are handled via XML fitsSystemWindows="true"

        prefsHelper = PreferencesHelper(this)
        database = AppDatabase.getDatabase(this)
        rootView = findViewById(android.R.id.content)
        tvOfflineBanner = findViewById(R.id.tvOfflineBanner)
        shimmerContainer = findViewById(R.id.shimmerContainer)
        swipeRefresh = findViewById(R.id.swipeRefresh)

        setupAdapter()
        setupSearch()
        updateGamificationUI()

        networkMonitor = NetworkMonitor(this) { isConnected ->
            tvOfflineBanner.visibility = if (isConnected) View.GONE else View.VISIBLE
        }

        observeLocalRoutes()
        
        swipeRefresh.setOnRefreshListener { syncWithFirebase() }
        syncWithFirebase()

        if (!prefsHelper.isOnboardingComplete()) {
            showOnboarding()
        }

        findViewById<ImageView>(R.id.ivSettings).setOnClickListener {
            showSettingsDialog()
        }

        scheduleTrackingWorker()
    }

    private fun scheduleTrackingWorker() {
        val workRequest = androidx.work.PeriodicWorkRequestBuilder<com.example.vidyavahini.workers.BusTrackingWorker>(
            15, java.util.concurrent.TimeUnit.MINUTES
        ).build()
        androidx.work.WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "bus_tracking",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun observeLocalRoutes() {
        lifecycleScope.launch {
            database.routeDao().getAllRoutes().collectLatest { entities ->
                val routes = entities.map { entity ->
                    val converter = com.example.vidyavahini.models.RouteConverters()
                    BusRoute(
                        id = entity.id,
                        routeName = entity.routeName,
                        startPoint = entity.startPoint,
                        endPoint = entity.endPoint,
                        stops = converter.toStopsList(entity.stopsJson),
                        isFavorite = entity.isFavorite,
                        campus = entity.campus
                    )
                }.sortedByDescending { it.isFavorite }

                fullRouteList.clear()
                fullRouteList.addAll(routes)
                
                if (fullRouteList.isEmpty()) {
                    shimmerContainer.startShimmer()
                    shimmerContainer.visibility = View.VISIBLE
                    findViewById<RecyclerView>(R.id.rvBusRoutes).visibility = View.GONE
                } else {
                    shimmerContainer.stopShimmer()
                    shimmerContainer.visibility = View.GONE
                    findViewById<RecyclerView>(R.id.rvBusRoutes).visibility = View.VISIBLE
                }

                filterRoutes(findViewById<android.widget.EditText>(R.id.etSearchRoutes).text.toString())
            }
        }
    }

    private fun syncWithFirebase() {
        val routesRef = firebaseManager.database.getReference("routes")
        routesRef.addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val converter = com.example.vidyavahini.models.RouteConverters()
                val firebaseIds = snapshot.children.mapNotNull { it.key }
                
                lifecycleScope.launch {
                    // 1. Delete local routes that are not in Firebase anymore
                    val localEntities = database.routeDao().getAllRoutesOnce() // I'll add this to Dao
                    localEntities.forEach { local ->
                        if (!firebaseIds.contains(local.id)) {
                            database.routeDao().deleteRouteById(local.id) // I'll add this to Dao
                        }
                    }

                    // 2. Sync Firebase routes
                    for (child in snapshot.children) {
                        val id = child.key ?: continue
                        val name = child.child("routeName").getValue(String::class.java) ?: continue
                        val start = child.child("startPoint").getValue(String::class.java) ?: ""
                        val end = child.child("endPoint").getValue(String::class.java) ?: ""

                        val stops = mutableListOf<com.example.vidyavahini.models.Stop>()
                        for (stopSnap in child.child("stops").children) {
                            val stopName = stopSnap.child("name").getValue(String::class.java) ?: ""
                            val eta = stopSnap.child("averageTimeFromPrevious").getValue(Int::class.java) ?: 0
                            stops.add(com.example.vidyavahini.models.Stop(stopName, eta))
                        }

                        val existing = database.routeDao().getRouteById(id)
                        val isFav = existing?.isFavorite ?: false
                        val entity = com.example.vidyavahini.models.RouteEntity(id, name, start, end, converter.fromStopsList(stops), isFav)
                        database.routeDao().insertRoutes(listOf(entity))
                    }
                    swipeRefresh.isRefreshing = false
                }
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                swipeRefresh.isRefreshing = false
                Snackbar.make(rootView, "Sync failed: ${error.message}", Snackbar.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupSearch() {
        val etSearch = findViewById<android.widget.EditText>(R.id.etSearchRoutes)
        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterRoutes(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun filterRoutes(query: String) {
        if (query.isEmpty()) {
            routeList.clear()
            routeList.addAll(fullRouteList)
        } else {
            val filtered = fullRouteList.filter {
                it.routeName.contains(query, ignoreCase = true) ||
                it.startPoint.contains(query, ignoreCase = true) ||
                it.endPoint.contains(query, ignoreCase = true)
            }
            routeList.clear()
            routeList.addAll(filtered)
        }
        adapter.notifyDataSetChanged()
    }

    private fun updateGamificationUI() {
        findViewById<TextView>(R.id.tvBadge).text = prefsHelper.getBadgeTitle()
        findViewById<TextView>(R.id.tvStreak).text = "${prefsHelper.getStreakCount()} Day Streak"
    }

    private fun setupAdapter() {
        val recyclerView = findViewById<RecyclerView>(R.id.rvBusRoutes)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = BusRouteAdapter(routeList, { selectedRoute ->
            val intent = Intent(this, RouteDetailActivity::class.java).apply {
                putExtra("EXTRA_ROUTE_ID", selectedRoute.id)
                putExtra("EXTRA_ROUTE_NAME", selectedRoute.routeName)
            }
            startActivity(intent)
        }, { routeToFav ->
            lifecycleScope.launch {
                database.routeDao().updateFavoriteStatus(routeToFav.id, !routeToFav.isFavorite)
            }
        })
        recyclerView.adapter = adapter
    }

    private fun showOnboarding() {
        val steps = listOf(
            "Welcome to Vidya-Vahini!" to "Find your college bus in the route list below. Tap any route to see its live status.",
            "Help Track the Bus" to "When you see your bus, tap 'I See The Bus' to update its location for everyone.",
            "Stay Safe" to "Tap 'Safe Reach' to send an SMS to your emergency contact when you arrive safely."
        )

        var currentStep = 0
        fun showNextStep() {
            if (currentStep < steps.size) {
                val (title, message) = steps[currentStep]
                MaterialAlertDialogBuilder(this)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(if (currentStep < steps.size - 1) "Next" else "Got it") { _, _ ->
                        currentStep++
                        showNextStep()
                    }
                    .setCancelable(false)
                    .show()
            } else {
                prefsHelper.setOnboardingComplete()
            }
        }
        showNextStep()
    }

    override fun onResume() {
        super.onResume()
        networkMonitor.startMonitoring()
    }

    override fun onPause() {
        super.onPause()
        networkMonitor.stopMonitoring()
    }

    private fun showSettingsDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_settings, null)
        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.etContactName)
        val phoneInput = dialogView.findViewById<TextInputEditText>(R.id.etContactPhone)
        val btnLang = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSwitchLanguage)
        val btnAdmin = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAdminPanel)
        val adminSection = dialogView.findViewById<View>(R.id.admin_section_header)
        val adminLabel = dialogView.findViewById<View>(R.id.admin_section_label)
        val spinnerCampus = dialogView.findViewById<android.widget.Spinner>(R.id.spinnerCampus)

        val campuses = arrayOf("Main Campus", "North Branch", "West Campus", "Medical Center")
        val campusAdapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, campuses)
        spinnerCampus.adapter = campusAdapter
        
        val savedCampus = prefsHelper.getString("pref_campus", "Main Campus")
        val campusIndex = campuses.indexOf(savedCampus).coerceAtLeast(0)
        spinnerCampus.setSelection(campusIndex)

        if (prefsHelper.getUserRole() != "admin") {
            btnAdmin.visibility = View.GONE
            adminSection.visibility = View.GONE
            adminLabel.visibility = View.GONE
        }

        nameInput.setText(prefsHelper.getEmergencyName())
        phoneInput.setText(prefsHelper.getEmergencyPhone())

        btnLang.setOnClickListener {
            val languages = arrayOf(
                "English", "Hindi (हिन्दी)", "Kannada (ಕನ್ನಡ)", "Tamil (தமிழ்)", 
                "Telugu (తెలుగు)", "Malayalam (മലയാളം)", "Marathi (मराठी)", 
                "Bengali (বাংলা)", "Gujarati (ગુજરાતી)", "Punjabi (ਪੰਜਾਬੀ)"
            )
            val codes = arrayOf("en", "hi", "kn", "ta", "te", "ml", "mr", "bn", "gu", "pa")
            
            val currentLocale = AppCompatDelegate.getApplicationLocales().get(0)?.language ?: "en"
            val checkedItem = codes.indexOf(currentLocale).coerceAtLeast(0)

            MaterialAlertDialogBuilder(this)
                .setTitle("Select Language")
                .setSingleChoiceItems(languages, checkedItem) { dialog, which ->
                    val newLocale = codes[which]
                    AppCompatDelegate.setApplicationLocales(
                        androidx.core.os.LocaleListCompat.forLanguageTags(newLocale)
                    )
                    dialog.dismiss()
                }
                .show()
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Settings")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = nameInput.text.toString().trim()
                val phone = phoneInput.text.toString().trim()
                val selectedCampus = campuses[spinnerCampus.selectedItemPosition]
                
                prefsHelper.putString("pref_campus", selectedCampus)

                if (name.isNotEmpty() && phone.isNotEmpty()) {
                    prefsHelper.saveEmergencyContact(name, phone)
                    Snackbar.make(rootView, "Settings saved", Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(rootView, "Please enter valid contact details", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()

        btnAdmin.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, AdminActivity::class.java))
        }

        dialog.show()
    }
}