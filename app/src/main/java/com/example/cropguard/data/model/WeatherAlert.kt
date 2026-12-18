package com.example.cropguard.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_alerts")
data class WeatherAlert(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val location: String,
    val alertType: String,
    val severity: String, // HIGH, MEDIUM, LOW
    val temperature: String,
    val humidity: String,
    val windSpeed: String = "14 km/h",
    val title: String,
    val message: String,
    val advisoryAction: String,
    val timestamp: Long = System.currentTimeMillis()
)
