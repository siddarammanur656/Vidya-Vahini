package com.example.vidyavahini.models

data class BusPing(
    val routeId: String = "",
    val lastKnownLocation: String = "",
    val timestamp: Long = 0L,
    val status: String = "", // e.g., "On-Time", "Delayed", "Breakdown"
    val senderId: String = "",
    val stopIndex: Int = 0
)
