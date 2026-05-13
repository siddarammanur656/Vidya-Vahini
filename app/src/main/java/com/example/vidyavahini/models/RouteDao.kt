package com.example.vidyavahini.models

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RouteDao {
    @Query("SELECT * FROM routes")
    fun getAllRoutes(): Flow<List<RouteEntity>>

    @Query("SELECT * FROM routes WHERE isFavorite = 1")
    fun getFavoriteRoutes(): Flow<List<RouteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutes(routes: List<RouteEntity>)

    @Query("UPDATE routes SET isFavorite = :isFav WHERE id = :routeId")
    suspend fun updateFavoriteStatus(routeId: String, isFav: Boolean)

    @Query("SELECT * FROM routes WHERE id = :routeId")
    suspend fun getRouteById(routeId: String): RouteEntity?

    @Query("SELECT * FROM routes")
    suspend fun getAllRoutesOnce(): List<RouteEntity>

    @Query("DELETE FROM routes WHERE id = :routeId")
    suspend fun deleteRouteById(routeId: String)

    @Query("DELETE FROM routes")
    suspend fun clearAll()
}
