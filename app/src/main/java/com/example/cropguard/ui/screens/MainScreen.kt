package com.example.cropguard.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.cropguard.ui.theme.CropGreenPrimary
import com.example.cropguard.ui.viewmodel.CropGuardViewModel

data class NavItem(
    val title: String,
    val icon: ImageVector,
    val index: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: CropGuardViewModel,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedStateFilter by viewModel.selectedStateFilter.collectAsState()
    val selectedCategoryFilter by viewModel.selectedCategoryFilter.collectAsState()

    val allDetections by viewModel.allDetections.collectAsState()
    val weatherAlerts by viewModel.weatherAlerts.collectAsState()
    val highSeverityWeatherAlerts by viewModel.highSeverityWeatherAlerts.collectAsState()
    val mandiPrices by viewModel.mandiPrices.collectAsState()
    val mandiStates by viewModel.mandiStates.collectAsState()
    val cropAdvisories by viewModel.cropAdvisories.collectAsState()

    val navItems = listOf(
        NavItem("Home", Icons.Default.Home, 0),
        NavItem("AI Scan", Icons.Default.CameraAlt, 1),
        NavItem("Mandis", Icons.AutoMirrored.Filled.TrendingUp, 2),
        NavItem("Weather", Icons.Default.WbSunny, 3),
        NavItem("Advisories", Icons.Default.Lightbulb, 4),
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = selectedTab == item.index,
                        onClick = { selectedTab = item.index },
                        label = { Text(item.title) },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CropGreenPrimary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }
            }
        },
        modifier = modifier,
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (selectedTab) {
            0 -> HomeScreen(
                highSeverityAlerts = highSeverityWeatherAlerts,
                recentDetections = allDetections,
                topMandiPrices = mandiPrices,
                onNavigateToTab = { tabIndex -> selectedTab = tabIndex },
                onSimulateScan = { crop -> viewModel.simulateAiScan(crop) },
                onToggleFavorite = { detection -> viewModel.toggleFavorite(detection) },
                modifier = contentModifier,
            )

            1 -> ScanScreen(
                detections = allDetections,
                searchQuery = searchQuery,
                onSearchQueryChange = { query -> viewModel.onSearchQueryChange(query) },
                onSimulateScan = { crop -> viewModel.simulateAiScan(crop) },
                onToggleFavorite = { detection -> viewModel.toggleFavorite(detection) },
                onDeleteDetection = { detection -> viewModel.deleteDetection(detection) },
                modifier = contentModifier,
            )

            2 -> MandiScreen(
                mandiPrices = mandiPrices,
                states = mandiStates,
                selectedState = selectedStateFilter,
                searchQuery = searchQuery,
                onSearchQueryChange = { query -> viewModel.onSearchQueryChange(query) },
                onSelectState = { state -> viewModel.onStateFilterSelect(state) },
                onAddMandiPrice = { crop, mandi, district, state, min, max, modal, trend ->
                    viewModel.addMandiPrice(crop, mandi, district, state, min, max, modal, trend)
                },
                onDeleteMandiPrice = { price -> viewModel.deleteMandiPrice(price) },
                modifier = contentModifier,
            )

            3 -> WeatherScreen(
                weatherAlerts = weatherAlerts,
                modifier = contentModifier,
            )

            4 -> AdvisoryScreen(
                advisories = cropAdvisories,
                selectedCategory = selectedCategoryFilter,
                onSelectCategory = { category -> viewModel.onCategoryFilterSelect(category) },
                modifier = contentModifier,
            )
        }
    }
}
