package com.example.cropguard.data.model

data class CropInfo(
    val id: String,
    val name: String,
    val hindiName: String,
    val category: String, // Cereals, Pulses, Oilseeds, Vegetables, Cash Crops, Spices
    val suitableSoil: String,
    val optimalTemperature: String,
    val rainfallRequired: String,
    val sowingSeason: String,
    val harvestPeriod: String,
    val majorDiseases: List<String>,
    val averagePricePerQuintal: String,
    val description: String,
    val keyTips: String,
)
