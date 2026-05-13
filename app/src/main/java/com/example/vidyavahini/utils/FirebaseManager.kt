package com.example.vidyavahini.utils

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class FirebaseManager {
    val database: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance()
    }

    fun getBusRoutesReference(): DatabaseReference {
        return database.getReference("bus_routes")
    }

    fun getBusPingsReference(): DatabaseReference {
        return database.getReference("bus_pings")
    }
}
