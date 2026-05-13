package com.example.vidyavahini

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vidyavahini.models.BusRoute
import com.example.vidyavahini.models.Stop
import com.example.vidyavahini.utils.FirebaseManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class AdminActivity : AppCompatActivity() {

    private val firebaseManager = FirebaseManager()
    private lateinit var adapter: AdminRouteAdapter
    private val routeList = mutableListOf<BusRoute>()
    private lateinit var rootView: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_admin)

        // Handle Status Bar Insets
        val topBar = findViewById<android.view.View>(R.id.adminTopBar)
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(topBar) { view, windowInsets ->
            val insets = windowInsets.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars())
            view.setPadding(view.paddingLeft, (16 * resources.displayMetrics.density).toInt() + insets.top, view.paddingRight, view.paddingBottom)
            windowInsets
        }

        rootView = findViewById(android.R.id.content)

        // Back button
        findViewById<ImageView>(R.id.ivAdminBack).setOnClickListener { finish() }

        // RecyclerView setup
        val rv = findViewById<RecyclerView>(R.id.rvAdminRoutes)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = AdminRouteAdapter(
            routeList,
            { route, position -> confirmDelete(route, position) },
            { route -> showEditDialog(route) }
        )
        rv.adapter = adapter

        // Add Route button
        findViewById<MaterialButton>(R.id.btnAddRoute).setOnClickListener {
            addNewRoute()
        }

        // Load existing routes from Firebase
        loadRoutes()
    }

    private fun showEditDialog(route: BusRoute) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_route, null)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etEditRouteName)
        val etStart = dialogView.findViewById<TextInputEditText>(R.id.etEditStartPoint)
        val etEnd = dialogView.findViewById<TextInputEditText>(R.id.etEditEndPoint)
        val etStops = dialogView.findViewById<TextInputEditText>(R.id.etEditStops)

        // Pre-fill existing data
        etName.setText(route.routeName)
        etStart.setText(route.startPoint)
        etEnd.setText(route.endPoint)
        etStops.setText(route.stops.joinToString(", ") { it.name })

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Route")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val name = etName.text.toString().trim()
                val start = etStart.text.toString().trim()
                val end = etEnd.text.toString().trim()
                val stopsText = etStops.text.toString().trim()

                if (name.isNotEmpty() && start.isNotEmpty() && end.isNotEmpty() && stopsText.isNotEmpty()) {
                    val stopNames = stopsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val stops = stopNames.mapIndexed { index, stopName ->
                        Stop(stopName, if (index == 0) 0 else 10)
                    }

                    val updatedMap = mapOf(
                        "routeName" to name,
                        "startPoint" to start,
                        "endPoint" to end,
                        "stops" to stops.map { mapOf("name" to it.name, "averageTimeFromPrevious" to it.averageTimeFromPrevious) }
                    )

                    firebaseManager.database.getReference("routes").child(route.id).updateChildren(updatedMap)
                        .addOnSuccessListener { showSnack("Route updated successfully") }
                        .addOnFailureListener { showSnack("Update failed: ${it.message}") }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadRoutes() {
        val routesRef = firebaseManager.database.getReference("routes")
        routesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                routeList.clear()
                for (child in snapshot.children) {
                    val id = child.key ?: continue
                    val name = child.child("routeName").getValue(String::class.java) ?: continue
                    val start = child.child("startPoint").getValue(String::class.java) ?: ""
                    val end = child.child("endPoint").getValue(String::class.java) ?: ""

                    val stops = mutableListOf<Stop>()
                    for (stopSnap in child.child("stops").children) {
                        val stopName = stopSnap.child("name").getValue(String::class.java) ?: ""
                        val eta = stopSnap.child("averageTimeFromPrevious").getValue(Int::class.java) ?: 0
                        stops.add(Stop(stopName, eta))
                    }

                    routeList.add(BusRoute(id, name, start, end, stops))
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                showSnack("Failed to load routes")
            }
        })
    }

    private fun addNewRoute() {
        val etName = findViewById<TextInputEditText>(R.id.etRouteName)
        val etStart = findViewById<TextInputEditText>(R.id.etStartPoint)
        val etEnd = findViewById<TextInputEditText>(R.id.etEndPoint)
        val etStops = findViewById<TextInputEditText>(R.id.etStops)

        val name = etName.text.toString().trim()
        val start = etStart.text.toString().trim()
        val end = etEnd.text.toString().trim()
        val stopsText = etStops.text.toString().trim()

        if (name.isEmpty() || start.isEmpty() || end.isEmpty() || stopsText.isEmpty()) {
            showSnack("Please fill all fields")
            return
        }

        val stopNames = stopsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (stopNames.size < 2) {
            showSnack("Please enter at least 2 stops (comma-separated)")
            return
        }

        val stops = stopNames.mapIndexed { index, stopName ->
            Stop(stopName, if (index == 0) 0 else 10)
        }

        val routeId = firebaseManager.database.getReference("routes").push().key ?: return
        val route = BusRoute(routeId, name, start, end, stops)

        val routeMap = mapOf(
            "routeName" to name,
            "startPoint" to start,
            "endPoint" to end,
            "stops" to stops.map { mapOf("name" to it.name, "averageTimeFromPrevious" to it.averageTimeFromPrevious) }
        )

        firebaseManager.database.getReference("routes").child(routeId).setValue(routeMap)
            .addOnSuccessListener {
                showSnack("Route added successfully")
                etName.text?.clear()
                etStart.text?.clear()
                etEnd.text?.clear()
                etStops.text?.clear()
            }
            .addOnFailureListener {
                showSnack("Failed to add route: ${it.message}")
            }
    }

    private fun confirmDelete(route: BusRoute, position: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Route")
            .setMessage("Are you sure you want to delete \"${route.routeName}\"? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                deleteRoute(route, position)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteRoute(route: BusRoute, position: Int) {
        firebaseManager.database.getReference("routes").child(route.id).removeValue()
            .addOnSuccessListener {
                showSnack("Route deleted")
            }
            .addOnFailureListener {
                showSnack("Failed to delete: ${it.message}")
            }
    }

    private fun showSnack(message: String) {
        Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT).show()
    }
}
