package com.example.cropguard.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mandi_prices")
data class MandiPrice(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cropName: String,
    val mandiName: String,
    val district: String,
    val state: String,
    val minPrice: Double,
    val maxPrice: Double,
    val modalPrice: Double,
    val unit: String = "Quintal",
    val priceTrend: String = "UP", // UP, DOWN, STABLE
    val trendPercentage: String = "+2.4%",
    val updatedDate: String = "Today"
)
