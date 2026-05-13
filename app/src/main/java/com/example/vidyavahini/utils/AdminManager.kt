package com.example.vidyavahini.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object AdminManager {
    
    /**
     * Checks if the currently logged-in user has admin privileges.
     * Stored in database under /users/{uid}/isAdmin
     */
    fun checkAdminStatus(onResult: (Boolean) -> Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return onResult(false)
        val userRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("isAdmin")
        
        userRef.get().addOnSuccessListener { snapshot ->
            onResult(snapshot.getValue(Boolean::class.java) ?: false)
        }.addOnFailureListener {
            onResult(false)
        }
    }

    /**
     * Example admin-only action: Resetting a route status
     */
    fun resetRouteStatus(routeId: String, onSuccess: () -> Unit) {
        checkAdminStatus { isAdmin ->
            if (isAdmin) {
                FirebaseDatabase.getInstance().getReference("routes").child(routeId).child("status")
                    .setValue("ACTIVE")
                    .addOnSuccessListener { onSuccess() }
            }
        }
    }
}
