package com.example.cropguard.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crop_advisories")
data class CropAdvisory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cropName: String,
    val category: String,
    val title: String,
    val summary: String,
    val detailedTips: String,
    val season: String = "Kharif / Rabi"
)
