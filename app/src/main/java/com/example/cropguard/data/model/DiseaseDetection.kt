
package com.example.cropguard.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "disease_detections")
data class DiseaseDetection(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val cropName: String,

    val diseaseName: String,

    val confidenceScore: Int,

    val symptoms: String,

    val treatment: String,

    val prevention: String,

    val statusSeverity: String = "MEDIUM",

    val timestamp: Long = System.currentTimeMillis(),

    val isFavorite: Boolean = false
)
