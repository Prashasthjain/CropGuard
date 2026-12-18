package com.example.cropguard.data.repository

import com.example.cropguard.data.dao.CropAdvisoryDao
import com.example.cropguard.data.dao.DiseaseDetectionDao
import com.example.cropguard.data.dao.MandiPriceDao
import com.example.cropguard.data.dao.WeatherAlertDao
import com.example.cropguard.data.model.CropAdvisory
import com.example.cropguard.data.model.CropInfo
import com.example.cropguard.data.model.DiseaseDetection
import com.example.cropguard.data.model.MandiPrice
import com.example.cropguard.data.model.WeatherAlert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class CropGuardRepository(
    private val diseaseDao: DiseaseDetectionDao,
    private val weatherDao: WeatherAlertDao,
    private val mandiDao: MandiPriceDao,
    private val advisoryDao: CropAdvisoryDao,
) {
    val allDetections: Flow<List<DiseaseDetection>> = diseaseDao.getAllDetections()
    val favoriteDetections: Flow<List<DiseaseDetection>> = diseaseDao.getFavoriteDetections()
    val allWeatherAlerts: Flow<List<WeatherAlert>> = weatherDao.getAllAlerts()
    val highSeverityAlerts: Flow<List<WeatherAlert>> = weatherDao.getHighSeverityAlerts()
    val allMandiPrices: Flow<List<MandiPrice>> = mandiDao.getAllPrices()
    val allStates: Flow<List<String>> = mandiDao.getAllStates()
    val allAdvisories: Flow<List<CropAdvisory>> = advisoryDao.getAllAdvisories()

    fun searchDetections(query: String): Flow<List<DiseaseDetection>> = diseaseDao.searchDetections(query)
    fun searchMandiPrices(query: String): Flow<List<MandiPrice>> = mandiDao.searchPrices(query)
    fun getMandiPricesByState(state: String): Flow<List<MandiPrice>> = mandiDao.getPricesByState(state)
    fun getAdvisoriesByCategory(category: String): Flow<List<CropAdvisory>> = advisoryDao.getAdvisoriesByCategory(category)

    suspend fun insertDetection(detection: DiseaseDetection): Long = withContext(Dispatchers.IO) {
        diseaseDao.insertDetection(detection)
    }

    suspend fun toggleFavorite(detection: DiseaseDetection) = withContext(Dispatchers.IO) {
        diseaseDao.updateDetection(detection.copy(isFavorite = !detection.isFavorite))
    }

    suspend fun deleteDetection(detection: DiseaseDetection) = withContext(Dispatchers.IO) {
        diseaseDao.deleteDetection(detection)
    }

    suspend fun insertMandiPrice(price: MandiPrice): Long = withContext(Dispatchers.IO) {
        mandiDao.insertPrice(price)
    }

    suspend fun deleteMandiPrice(price: MandiPrice) = withContext(Dispatchers.IO) {
        mandiDao.deletePrice(price)
    }

    suspend fun insertWeatherAlert(alert: WeatherAlert): Long = withContext(Dispatchers.IO) {
        weatherDao.insertAlert(alert)
    }

    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val existingPrices = mandiDao.getAllPrices().firstOrNull()
        if (existingPrices.isNullOrEmpty()) {
            mandiDao.insertAll(getInitialMandiPrices())
        }

        val existingAlerts = weatherDao.getAllAlerts().firstOrNull()
        if (existingAlerts.isNullOrEmpty()) {
            weatherDao.insertAll(getInitialWeatherAlerts())
        }

        val existingDetections = diseaseDao.getAllDetections().firstOrNull()
        if (existingDetections.isNullOrEmpty()) {
            diseaseDao.insertAll(getInitialDetections())
        }

        val existingAdvisories = advisoryDao.getAllAdvisories().firstOrNull()
        if (existingAdvisories.isNullOrEmpty()) {
            advisoryDao.insertAll(getInitialAdvisories())
        }
    }

    fun getCropEncyclopediaList(): List<CropInfo> {
        return listOf(
            CropInfo(
                id = "wheat",
                name = "Wheat",
                hindiName = "गेहूं (Gehun)",
                category = "Cereals",
                suitableSoil = "Well-drained Fertile Loam / Clay Loam",
                optimalTemperature = "15°C - 25°C",
                rainfallRequired = "75 - 100 cm",
                sowingSeason = "Rabi (Oct - Dec)",
                harvestPeriod = "March - April",
                majorDiseases = listOf("Stripe Rust", "Loose Smut", "Karnal Bunt"),
                averagePricePerQuintal = "₹2,275 - ₹2,480",
                description = "Primary winter staple food crop of India grown predominantly across northern alluvial plains.",
                keyTips = "Ensure timely sowing in November; apply split nitrogen doses at CRI stage (21 days post sowing).",
            ),
            CropInfo(
                id = "rice",
                name = "Paddy / Rice",
                hindiName = "धान (Dhan)",
                category = "Cereals",
                suitableSoil = "Clayey Loam / Deep Heavy Soil",
                optimalTemperature = "20°C - 35°C",
                rainfallRequired = "100 - 200 cm",
                sowingSeason = "Kharif (June - July)",
                harvestPeriod = "Oct - Nov",
                majorDiseases = listOf("Rice Blast", "Bacterial Leaf Blight", "Brown Spot"),
                averagePricePerQuintal = "₹3,800 - ₹4,250",
                description = "The most critical monsoon food grain crop supporting over 60% of the Indian population.",
                keyTips = "Maintain 2-5cm standing water in early vegetative growth; monitor for stem borer activity.",
            ),
            CropInfo(
                id = "cotton",
                name = "Cotton",
                hindiName = "कपास (Kapas)",
                category = "Cash Crops",
                suitableSoil = "Deep Black Cotton Soil (Regur)",
                optimalTemperature = "21°C - 30°C",
                rainfallRequired = "50 - 100 cm",
                sowingSeason = "Kharif (April - June)",
                harvestPeriod = "Oct - Feb",
                majorDiseases = listOf("Pink Bollworm", "Leaf Curl Virus", "Grey Mildew"),
                averagePricePerQuintal = "₹6,800 - ₹7,400",
                description = "Important commercial fiber crop cultivated extensively in Maharashtra, Gujarat & Telangana.",
                keyTips = "Install pheromone traps @ 5/acre for bollworm surveillance; avoid excessive early nitrogen.",
            ),
            CropInfo(
                id = "potato",
                name = "Potato",
                hindiName = "आलू (Aloo)",
                category = "Vegetables",
                suitableSoil = "Well-aerated Sandy Loam with high organic matter",
                optimalTemperature = "15°C - 20°C",
                rainfallRequired = "50 - 75 cm",
                sowingSeason = "Rabi (Oct - Nov)",
                harvestPeriod = "Jan - March",
                majorDiseases = listOf("Late Blight", "Early Blight", "Common Scab"),
                averagePricePerQuintal = "₹1,200 - ₹1,550",
                description = "Major tuber vegetable crop grown for high dietary energy yield and food processing industries.",
                keyTips = "Earthing up soil at 30 days protects developing tubers from sun scald and tuber moth.",
            ),
            CropInfo(
                id = "soybean",
                name = "Soybean",
                hindiName = "सोयाबीन",
                category = "Oilseeds",
                suitableSoil = "Black Cotton Soil / Fertile Loam",
                optimalTemperature = "22°C - 32°C",
                rainfallRequired = "60 - 90 cm",
                sowingSeason = "Kharif (June - July)",
                harvestPeriod = "Sept - Oct",
                majorDiseases = listOf("Yellow Mosaic Virus", "Girdle Beetle", "Rust"),
                averagePricePerQuintal = "₹4,100 - ₹4,600",
                description = "Rich source of protein & oil; central India (MP & Maharashtra) is the primary hub.",
                keyTips = "Treat seed with Bradyrhizobium culture before sowing to fix free atmospheric nitrogen.",
            ),
            CropInfo(
                id = "chilli",
                name = "Chilli & Pepper",
                hindiName = "मिर्च (Mirch)",
                category = "Spices",
                suitableSoil = "Black Loam / Well-drained Red Loam",
                optimalTemperature = "20°C - 30°C",
                rainfallRequired = "60 - 100 cm",
                sowingSeason = "Kharif & Rabi",
                harvestPeriod = "Nov - April",
                majorDiseases = listOf("Anthracnose / Fruit Rot", "Chilli Thrips", "Powdery Mildew"),
                averagePricePerQuintal = "₹12,000 - ₹18,500",
                description = "High-value spice crop grown widely for fresh green market consumption and dry chili export.",
                keyTips = "Use yellow & blue sticky traps to prevent thrips & whitefly infestation early.",
            ),
        )
    }

    private fun getInitialMandiPrices(): List<MandiPrice> {
        return listOf(
            MandiPrice(cropName = "Wheat (Kanak)", mandiName = "Khanna Mandi", district = "Ludhiana", state = "Punjab", minPrice = 2275.0, maxPrice = 2480.0, modalPrice = 2400.0, unit = "Quintal", priceTrend = "UP", trendPercentage = "+3.2%", updatedDate = "Today"),
            MandiPrice(cropName = "Paddy (Basmati 1121)", mandiName = "Karnal Mandi", district = "Karnal", state = "Haryana", minPrice = 3800.0, maxPrice = 4250.0, modalPrice = 4100.0, unit = "Quintal", priceTrend = "UP", trendPercentage = "+1.8%", updatedDate = "Today"),
            MandiPrice(cropName = "Potato (Jyoti)", mandiName = "Agra Mandi", district = "Agra", state = "Uttar Pradesh", minPrice = 1200.0, maxPrice = 1550.0, modalPrice = 1420.0, unit = "Quintal", priceTrend = "DOWN", trendPercentage = "-2.1%", updatedDate = "Today"),
            MandiPrice(cropName = "Tomato (Red Hybrid)", mandiName = "Kolar Mandi", district = "Kolar", state = "Karnataka", minPrice = 1800.0, maxPrice = 2300.0, modalPrice = 2100.0, unit = "Quintal", priceTrend = "UP", trendPercentage = "+5.4%", updatedDate = "Today"),
            MandiPrice(cropName = "Cotton (Long Staple)", mandiName = "Rajkot Mandi", district = "Rajkot", state = "Gujarat", minPrice = 6800.0, maxPrice = 7400.0, modalPrice = 7150.0, unit = "Quintal", priceTrend = "STABLE", trendPercentage = "0.0%", updatedDate = "Today"),
            MandiPrice(cropName = "Soybean (Yellow)", mandiName = "Indore Mandi", district = "Indore", state = "Madhya Pradesh", minPrice = 4100.0, maxPrice = 4600.0, modalPrice = 4450.0, unit = "Quintal", priceTrend = "UP", trendPercentage = "+2.9%", updatedDate = "Yesterday"),
            MandiPrice(cropName = "Onion (Red Nashik)", mandiName = "Lasalgaon Mandi", district = "Nashik", state = "Maharashtra", minPrice = 1500.0, maxPrice = 2100.0, modalPrice = 1850.0, unit = "Quintal", priceTrend = "DOWN", trendPercentage = "-1.5%", updatedDate = "Today"),
            MandiPrice(cropName = "Mustard (Sarson)", mandiName = "Bharatpur Mandi", district = "Bharatpur", state = "Rajasthan", minPrice = 5250.0, maxPrice = 5800.0, modalPrice = 5600.0, unit = "Quintal", priceTrend = "UP", trendPercentage = "+2.1%", updatedDate = "Today"),
            MandiPrice(cropName = "Sugarcane", mandiName = "Muzaffarnagar Mandi", district = "Muzaffarnagar", state = "Uttar Pradesh", minPrice = 340.0, maxPrice = 370.0, modalPrice = 355.0, unit = "Quintal", priceTrend = "STABLE", trendPercentage = "0.0%", updatedDate = "Today"),
            MandiPrice(cropName = "Chickpea (Desi Chana)", mandiName = "Bikaner Mandi", district = "Bikaner", state = "Rajasthan", minPrice = 4800.0, maxPrice = 5350.0, modalPrice = 5150.0, unit = "Quintal", priceTrend = "UP", trendPercentage = "+1.4%", updatedDate = "Today"),
            MandiPrice(cropName = "Turmeric (Finger)", mandiName = "Erode Mandi", district = "Erode", state = "Tamil Nadu", minPrice = 11500.0, maxPrice = 14200.0, modalPrice = 13500.0, unit = "Quintal", priceTrend = "UP", trendPercentage = "+4.2%", updatedDate = "Today"),
            MandiPrice(cropName = "Chilli (Teja Red)", mandiName = "Guntur Mandi", district = "Guntur", state = "Andhra Pradesh", minPrice = 16500.0, maxPrice = 21000.0, modalPrice = 18900.0, unit = "Quintal", priceTrend = "UP", trendPercentage = "+3.8%", updatedDate = "Today"),
            MandiPrice(cropName = "Maize (Yellow Corn)", mandiName = "Gulabbagh Mandi", district = "Purnia", state = "Bihar", minPrice = 2100.0, maxPrice = 2380.0, modalPrice = 2250.0, unit = "Quintal", priceTrend = "STABLE", trendPercentage = "0.0%", updatedDate = "Today"),
            MandiPrice(cropName = "Jute (Raw)", mandiName = "Barrackpore Mandi", district = "North 24 Parganas", state = "West Bengal", minPrice = 4900.0, maxPrice = 5400.0, modalPrice = 5200.0, unit = "Quintal", priceTrend = "UP", trendPercentage = "+1.9%", updatedDate = "Today"),
        )
    }

    private fun getInitialWeatherAlerts(): List<WeatherAlert> {
        return listOf(
            WeatherAlert(
                location = "Northern Plains (Punjab & Haryana)",
                alertType = "Pest Risk Warning",
                severity = "HIGH",
                temperature = "31°C",
                humidity = "78%",
                windSpeed = "18 km/h",
                title = "High Aphid & Stem Borer Activity Expected",
                message = "High humidity combined with mild temperatures creates ideal conditions for stem borer infestation in paddy crops.",
                advisoryAction = "Spray Neem oil 5% or recommended bio-pesticides within 48 hours during early morning.",
            ),
            WeatherAlert(
                location = "Central Region (Madhya Pradesh & Maharashtra)",
                alertType = "Heavy Rainfall Alert",
                severity = "HIGH",
                temperature = "26°C",
                humidity = "88%",
                windSpeed = "24 km/h",
                title = "Unexpected Downpour & Waterlogging Warning",
                message = "Heavy localized rainfall predicted over the next 3 days. Elevated risk of root rot in soybean and pulse crops.",
                advisoryAction = "Ensure field drainage channels are cleared immediately. Postpone pesticide application.",
            ),
            WeatherAlert(
                location = "Western Belts (Gujarat & Rajasthan)",
                alertType = "Heatwave Advisory",
                severity = "MEDIUM",
                temperature = "39°C",
                humidity = "42%",
                windSpeed = "12 km/h",
                title = "High Thermal Stress Alert for Cotton & Maize",
                message = "Temperatures rising 4°C above normal. Soil moisture depleting rapidly.",
                advisoryAction = "Schedule light drip irrigation during night hours to retain soil moisture and reduce heat shock.",
            ),
        )
    }

    private fun getInitialDetections(): List<DiseaseDetection> {
        return listOf(
            DiseaseDetection(
                cropName = "Wheat",
                diseaseName = "Stripe Rust (Yellow Rust)",
                confidenceScore = 96,
                symptoms = "Yellow pustules arranged in linear stripes on leaves, leading to chlorosis and stunted grain filling.",
                treatment = "Apply Propiconazole 25% EC @ 1ml/L water or Tebuconazole fungicide upon first symptom onset.",
                prevention = "Sow resistant crop varieties like HD 3086 or DBW 187; maintain optimum sowing density.",
                statusSeverity = "HIGH",
                isFavorite = true,
            ),
            DiseaseDetection(
                cropName = "Tomato",
                diseaseName = "Early Blight (Alternaria solani)",
                confidenceScore = 91,
                symptoms = "Concentric dark brown rings ('target spots') surrounded by yellow halos on lower foliage.",
                treatment = "Spray Mancozeb 75 WP (2g/L) or Copper Oxychloride at 7-10 day intervals.",
                prevention = "Practice 3-year crop rotation; avoid overhead sprinkler irrigation; remove crop debris.",
                statusSeverity = "MEDIUM",
                isFavorite = false,
            ),
            DiseaseDetection(
                cropName = "Paddy Rice",
                diseaseName = "Rice Blast (Pyricularia oryzae)",
                confidenceScore = 94,
                symptoms = "Spindle-shaped elliptical leaf spots with greyish-white centers and reddish-brown margins.",
                treatment = "Apply Tricyclazole 75 WP @ 0.6g/L or Isoprothiolane 40 EC at early leaf stage.",
                prevention = "Avoid excess nitrogen fertilizer application; ensure balanced potassium feeding.",
                statusSeverity = "HIGH",
                isFavorite = true,
            ),
        )
    }

    private fun getInitialAdvisories(): List<CropAdvisory> {
        return listOf(
            CropAdvisory(
                cropName = "Wheat & Cereals",
                category = "Fertilizer Guide",
                title = "Optimal Split Nitrogen & Micronutrient Spray",
                summary = "Boost grain weight and protein content with timely top-dressing of Urea and Zinc Sulphate.",
                detailedTips = "Apply 1/3rd Nitrogen at sowing, 1/3rd at first irrigation (CRI stage), and 1/3rd at boot stage. Spray 0.5% Zinc Sulphate + 0.25% Lime if yellowing occurs between leaf veins.",
                season = "Rabi Season",
            ),
            CropAdvisory(
                cropName = "Vegetables & Solanaceous",
                category = "Pest Management",
                title = "Integrated Pest Management (IPM) for Whiteflies & Thrips",
                summary = "Deploy yellow sticky traps and organic neem spray to prevent viral leaf curl transmission.",
                detailedTips = "Install 15-20 Yellow Sticky Traps per acre at canopy level. Spray Neem Seed Kernel Extract (NSKE 5%) or Azadirachtin 10,000 ppm every 12 days to break pest life cycles.",
                season = "Year Round",
            ),
            CropAdvisory(
                cropName = "Paddy & Pulses",
                category = "Soil Health & Bio-Fertilizers",
                title = "Rhizobium & Azospirillum Bio-Inoculants",
                summary = "Improve natural atmospheric nitrogen fixation and reduce synthetic fertilizer cost by 25%.",
                detailedTips = "Treat seeds with Rhizobium culture (200g per 10kg seed) before sowing pulse crops like Chickpea or Lentils. Mix Trichoderma viride in well-decomposed FYM compost.",
                season = "Kharif Season",
            ),
            CropAdvisory(
                cropName = "All Crops",
                category = "Irrigation & Water Management",
                title = "Micro-Irrigation & Mulching Guidelines",
                summary = "Conserve up to 40% irrigation water while boosting crop yields during hot weather spells.",
                detailedTips = "Adopt Drip or Sprinkler systems with fertigation. Lay organic straw mulching (5cm thickness) or silver-black plastic mulch to reduce soil evaporative moisture loss.",
                season = "Summer / Pre-Monsoon",
            ),
        )
    }
}
