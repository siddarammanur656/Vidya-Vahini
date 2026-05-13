package com.example.vidyavahini.utils

import com.example.vidyavahini.models.BusRoute

object RouteUtils {
    /**
     * Calculates the estimated time of arrival (ETA) in minutes.
     * 
     * @param lastPingStopIndex The index of the stop where the bus was last pinged.
     * @param userStopIndex The index of the stop where the student is waiting.
     * @param route The BusRoute object containing the sequence of stops and average times.
     * @return ETA in minutes, or -1 if the bus has already passed the user's stop.
     */
    fun calculateETA(lastPingStopIndex: Int, userStopIndex: Int, route: BusRoute): Int {
        if (lastPingStopIndex >= userStopIndex) return -1 // Bus Passed

        var eta = 0
        for (i in (lastPingStopIndex + 1)..userStopIndex) {
            if (i < route.stops.size) {
                eta += route.stops[i].averageTimeFromPrevious
            }
        }
        return eta
    }

    /**
     * Detects if a new ping is physically possible based on the previous ping.
     * 
     * @param lastPing The previous ping stored in the database.
     * @param newPing The incoming ping from a student.
     * @param route The BusRoute object.
     * @return True if the ping is realistic, false otherwise.
     */
    fun isPingValid(lastPing: com.example.vidyavahini.models.BusPing?, newPing: com.example.vidyavahini.models.BusPing, route: BusRoute): Boolean {
        if (lastPing == null) return true // First ping of the day is always valid
        
        val stopDiff = newPing.stopIndex - lastPing.stopIndex
        if (stopDiff < 0) return false // Bus can't go backwards
        if (stopDiff == 0) return true // Same stop is fine (congestion)
        
        val timeDiffSeconds = (newPing.timestamp - lastPing.timestamp) / 1000
        
        // Calculate minimum required time to travel between these stops
        var minRequiredTime = 0
        for (i in (lastPing.stopIndex + 1)..newPing.stopIndex) {
            if (i < route.stops.size) {
                // Minimum time is 25% of average time (very fast bus)
                minRequiredTime += (route.stops[i].averageTimeFromPrevious * 60 * 0.25).toInt()
            }
        }
        
        // If the bus arrived much faster than physically possible, ignore it
        return timeDiffSeconds >= minRequiredTime
    }
}
