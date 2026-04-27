package com.example.metrobog.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.metrobog.data.local.entities.StopTimeEntity

@Dao
interface StopTimeDao {

    // 🔹 Insertar tiempos de parada
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStopTime(stopTimes: List<StopTimeEntity>)

    // 🔹 Obtener todas las conexiones (grafo de rutas)
    @Query("""
        SELECT DISTINCT 
            st1.stopId AS fromStop,
            st2.stopId AS toStop
        FROM stop_times st1
        JOIN stop_times st2 
            ON st1.tripId = st2.tripId
           AND st2.stopSequence = st1.stopSequence + 1
    """)
    suspend fun getStopConnections(): List<StopConnection>

    // 🔹 Obtener siguientes paradas desde una parada
    @Query("""
        SELECT DISTINCT st2.stopId
        FROM stop_times st1
        JOIN stop_times st2 
            ON st1.tripId = st2.tripId
        WHERE st1.stopId = :stopId
          AND st2.stopSequence = st1.stopSequence + 1
    """)
    suspend fun getNextStops(stopId: String): List<String>

    // 🔹 Contar registros
    @Query("SELECT COUNT(*) FROM stop_times")
    suspend fun getCount(): Int

    // 🔹 Borrar todo
    @Query("DELETE FROM stop_times")
    suspend fun deleteAll()
}

// 🔹 Modelo de conexión entre paradas
data class StopConnection(
    val fromStop: String,
    val toStop: String
)