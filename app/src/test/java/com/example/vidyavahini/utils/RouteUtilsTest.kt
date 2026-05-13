package com.example.vidyavahini.utils

import com.example.vidyavahini.models.BusRoute
import com.example.vidyavahini.models.Stop
import org.junit.Assert.assertEquals
import org.junit.Test

class RouteUtilsTest {

    @Test
    fun `calculateETA should return sum of average times when bus is behind user`() {
        val stops = listOf(
            Stop("Stop A", 0),  // index 0
            Stop("Stop B", 10), // index 1
            Stop("Stop C", 15), // index 2
            Stop("Stop D", 5)   // index 3
        )
        val route = BusRoute("r1", "Test Route", "Stop A", "Stop D", stops)

        // Bus at Stop A (0), User at Stop C (2)
        // ETA should be Stop B (10) + Stop C (15) = 25
        val eta = RouteUtils.calculateETA(0, 2, route)
        assertEquals(25, eta)
    }

    @Test
    fun `calculateETA should return negative one when bus has passed user stop`() {
        val stops = listOf(
            Stop("Stop A", 0),
            Stop("Stop B", 10),
            Stop("Stop C", 15)
        )
        val route = BusRoute("r1", "Test Route", "Stop A", "Stop C", stops)

        // Bus at Stop C (2), User at Stop B (1)
        val eta = RouteUtils.calculateETA(2, 1, route)
        assertEquals(-1, eta)
    }

    @Test
    fun `calculateETA should return negative one when bus is exactly at user stop`() {
        val stops = listOf(
            Stop("Stop A", 0),
            Stop("Stop B", 10)
        )
        val route = BusRoute("r1", "Test Route", "Stop A", "Stop B", stops)

        // Bus at Stop B (1), User at Stop B (1)
        val eta = RouteUtils.calculateETA(1, 1, route)
        assertEquals(-1, eta)
    }

    @Test
    fun `isPingValid should return false if bus goes backwards`() {
        val stops = listOf(Stop("A", 0), Stop("B", 10))
        val route = BusRoute("r1", "T", "A", "B", stops)
        val lastPing = com.example.vidyavahini.models.BusPing("r1", "At B", 1000, "OK", "u1", 1)
        val newPing = com.example.vidyavahini.models.BusPing("r1", "At A", 2000, "OK", "u1", 0)
        
        val isValid = RouteUtils.isPingValid(lastPing, newPing, route)
        assertEquals(false, isValid)
    }

    @Test
    fun `isPingValid should return false if bus moves too fast`() {
        val stops = listOf(Stop("A", 0), Stop("B", 10)) // 10 mins avg
        val route = BusRoute("r1", "T", "A", "B", stops)
        val lastPing = com.example.vidyavahini.models.BusPing("r1", "At A", 1000000, "OK", "u1", 0)
        
        // 10 mins = 600 seconds. 25% is 150 seconds.
        // Let's ping 30 seconds later (impossible)
        val newPing = com.example.vidyavahini.models.BusPing("r1", "At B", 1030000, "OK", "u1", 1)
        
        val isValid = RouteUtils.isPingValid(lastPing, newPing, route)
        assertEquals(false, isValid)
    }

    @Test
    fun `isPingValid should return true for realistic movement`() {
        val stops = listOf(Stop("A", 0), Stop("B", 10))
        val route = BusRoute("r1", "T", "A", "B", stops)
        val lastPing = com.example.vidyavahini.models.BusPing("r1", "At A", 1000000, "OK", "u1", 0)
        
        // 5 mins later (50% of avg) should be valid
        val newPing = com.example.vidyavahini.models.BusPing("r1", "At B", 1300000, "OK", "u1", 1)
        
        val isValid = RouteUtils.isPingValid(lastPing, newPing, route)
        assertEquals(true, isValid)
    }
}
