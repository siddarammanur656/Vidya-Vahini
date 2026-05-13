package com.example.vidyavahini.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.vidyavahini.models.AppDatabase
import com.example.vidyavahini.models.BusPing
import com.example.vidyavahini.utils.FirebaseManager
import com.example.vidyavahini.utils.NotificationHelper
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.tasks.await

class BusTrackingWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    private val firebaseManager = FirebaseManager()
    private val notificationHelper = NotificationHelper(context)
    private val userStopIndex = 2 // Hardcoded for demo, should be user preference

    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val favoriteRoutes = database.routeDao().getRouteById("some_id") // Simplified for now
        
        // In a real app, we iterate over all favorites.
        // For the sake of this task, I'll listen to one favorite if it exists.
        
        return try {
            val snapshot = firebaseManager.database.getReference("routes").get().await()
            for (routeSnap in snapshot.children) {
                val routeId = routeSnap.key ?: continue
                val lastPing = routeSnap.child("lastPing").getValue(BusPing::class.java) ?: continue
                
                val stopsAway = userStopIndex - lastPing.stopIndex
                if (stopsAway in 1..2) {
                    val routeName = routeSnap.child("routeName").getValue(String::class.java) ?: "Your Bus"
                    notificationHelper.showArrivalNotification(routeName, stopsAway)
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
