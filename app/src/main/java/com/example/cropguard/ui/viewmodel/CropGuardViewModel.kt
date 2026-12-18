package com.example.cropguard.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cropguard.data.database.CropGuardDatabase
import com.example.cropguard.data.model.CropAdvisory
import com.example.cropguard.data.model.DiseaseDetection
import com.example.cropguard.data.model.MandiPrice
import com.example.cropguard.data.model.WeatherAlert
import com.example.cropguard.data.repository.CropGuardRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CropGuardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CropGuardRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStateFilter = MutableStateFlow("All")
    val selectedStateFilter: StateFlow<String> = _selectedStateFilter.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    val allDetections: StateFlow<List<DiseaseDetection>>
    val weatherAlerts: StateFlow<List<WeatherAlert>>
    val highSeverityWeatherAlerts: StateFlow<List<WeatherAlert>>
    val mandiPrices: StateFlow<List<MandiPrice>>
    val mandiStates: StateFlow<List<String>>
    val cropAdvisories: StateFlow<List<CropAdvisory>>

    init {
        val database = CropGuardDatabase.getDatabase(application)
        repository = CropGuardRepository(
            database.diseaseDetectionDao(),
            database.weatherAlertDao(),
            database.mandiPriceDao(),
            database.cropAdvisoryDao(),
        )

        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }

        allDetections = searchQuery
            .flatMapLatest { query ->
                if (query.isBlank()) repository.allDetections
                else repository.searchDetections(query)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        weatherAlerts = repository.allWeatherAlerts
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        highSeverityWeatherAlerts = repository.highSeverityAlerts
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        mandiStates = repository.allStates
            .map { list -> listOf("All") + list }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("All"))

        mandiPrices = combine(searchQuery, selectedStateFilter) { query, state ->
            Pair(query, state)
        }.flatMapLatest { (query, state) ->
            if (query.isNotBlank()) {
                repository.searchMandiPrices(query)
            } else if (state != "All") {
                repository.getMandiPricesByState(state)
            } else {
                repository.allMandiPrices
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        cropAdvisories = selectedCategoryFilter.flatMapLatest { category ->
            if (category == "All") repository.allAdvisories
            else repository.getAdvisoriesByCategory(category)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onStateFilterSelect(state: String) {
        _selectedStateFilter.value = state
    }

    fun onCategoryFilterSelect(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun toggleFavorite(detection: DiseaseDetection) {
        viewModelScope.launch {
            repository.toggleFavorite(detection)
        }
    }

    fun deleteDetection(detection: DiseaseDetection) {
        viewModelScope.launch {
            repository.deleteDetection(detection)
        }
    }

    fun addMandiPrice(
        cropName: String,
        mandiName: String,
        district: String,
        state: String,
        minPrice: Double,
        maxPrice: Double,
        modalPrice: Double,
        priceTrend: String
    ) {
        viewModelScope.launch {
            val price = MandiPrice(
                cropName = cropName,
                mandiName = mandiName,
                district = district,
                state = state,
                minPrice = minPrice,
                maxPrice = maxPrice,
                modalPrice = modalPrice,
                priceTrend = priceTrend,
                trendPercentage = if (priceTrend == "UP") "+2.5%" else if (priceTrend == "DOWN") "-1.8%" else "0.0%",
                updatedDate = "Today"
            )
            repository.insertMandiPrice(price)
        }
    }

    fun deleteMandiPrice(mandiPrice: MandiPrice) {
        viewModelScope.launch {
            repository.deleteMandiPrice(mandiPrice)
        }
    }

    fun simulateAiScan(selectedCrop: String) {
        viewModelScope.launch {
            val simulatedResult = when (selectedCrop.lowercase()) {
                "potato" -> DiseaseDetection(
                    cropName = "Potato",
                    diseaseName = "Late Blight (Phytophthora infestans)",
                    confidenceScore = 97,
                    symptoms = "Large, water-soaked dark brown leaf lesions surrounded by pale green borders and white fungal growth on underside.",
                    treatment = "Apply Metalaxyl 8% + Mancozeb 64% WP @ 2.5g/L water immediately.",
                    prevention = "Use disease-free seed tubers; avoid excess nitrogen; ensure proper hilling up of soil.",
                    statusSeverity = "HIGH"
                )
                "cotton" -> DiseaseDetection(
                    cropName = "Cotton",
                    diseaseName = "Cotton Leaf Curl Virus (CLCuV)",
                    confidenceScore = 93,
                    symptoms = "Upward/downward leaf curling, thickening of veins, and leaf-like enations on lower leaf surfaces.",
                    treatment = "Manage whitefly vectors using Diafenthiuron 50 WP (1g/L) or Flonicamid 50 WG.",
                    prevention = "Sow CLCuV resistant hybrids; destroy weed hosts near field perimeters.",
                    statusSeverity = "HIGH"
                )
                "corn", "maize" -> DiseaseDetection(
                    cropName = "Corn / Maize",
                    diseaseName = "Common Rust (Puccinia sorghi)",
                    confidenceScore = 95,
                    symptoms = "Small cinnamon-brown elongated pustules appearing on both upper and lower leaf surfaces.",
                    treatment = "Foliar spray of Azoxystrobin 23% SC @ 1ml/L water at early symptom stage.",
                    prevention = "Plant resistant cultivars; practice early planting to avoid peak fungal spore season.",
                    statusSeverity = "MEDIUM"
                )
                "chilli", "pepper" -> DiseaseDetection(
                    cropName = "Chilli / Pepper",
                    diseaseName = "Chilli Anthracnose / Fruit Rot",
                    confidenceScore = 92,
                    symptoms = "Circular sunken spots on green/ripe fruits with concentric rings of black acervuli.",
                    treatment = "Spray Carbendazim 12% + Mancozeb 63% WP @ 2g/L water at flowering and fruiting stage.",
                    prevention = "Collect and burn infected fruits; use certified disease-free seeds.",
                    statusSeverity = "MEDIUM"
                )
                else -> DiseaseDetection(
                    cropName = selectedCrop.ifBlank { "Crop Leaf Sample" },
                    diseaseName = "Powdery Mildew (Erysiphe spp.)",
                    confidenceScore = 94,
                    symptoms = "White flour-like powdery patches covering leaf surface, petioles, and young shoots.",
                    treatment = "Dust Wettable Sulphur 80 WP @ 3g/L water or Hexaconazole 5 EC @ 1ml/L.",
                    prevention = "Ensure good field sunlight and airflow; clear excessive leaf canopy dense growth.",
                    statusSeverity = "MEDIUM"
                )
            }
            repository.insertDetection(simulatedResult)
        }
    }
}
