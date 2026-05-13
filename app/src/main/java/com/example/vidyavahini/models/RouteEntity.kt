package com.example.vidyavahini.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey val id: String,
    val routeName: String,
    val startPoint: String,
    val endPoint: String,
    val stopsJson: String, // Store stops as JSON string
    val isFavorite: Boolean = false,
    val campus: String = "Main Campus"
)

class RouteConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromStopsList(stops: List<Stop>): String {
        return gson.toJson(stops)
    }

    @TypeConverter
    fun toStopsList(stopsJson: String): List<Stop> {
        val type = object : TypeToken<List<Stop>>() {}.type
        return gson.fromJson(stopsJson, type)
    }
}
