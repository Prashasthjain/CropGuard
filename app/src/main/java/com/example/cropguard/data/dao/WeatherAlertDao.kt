package com.example.cropguard.data.dao

import androidx.room.*
import com.example.cropguard.data.model.WeatherAlert
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherAlertDao {
    @Query("SELECT * FROM weather_alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<WeatherAlert>>

    @Query("SELECT * FROM weather_alerts WHERE severity = 'HIGH' ORDER BY timestamp DESC")
    fun getHighSeverityAlerts(): Flow<List<WeatherAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: WeatherAlert): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(alerts: List<WeatherAlert>)

    @Delete
    suspend fun deleteAlert(alert: WeatherAlert)
}
