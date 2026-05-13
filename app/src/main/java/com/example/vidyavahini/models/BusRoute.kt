package com.example.vidyavahini.models

data class BusRoute(
    val id: String = "",
    val routeName: String = "",
    val startPoint: String = "",
    val endPoint: String = "",
    val stops: List<Stop> = emptyList(),
    val isFavorite: Boolean = false,
    val campus: String = "Main Campus"
)
