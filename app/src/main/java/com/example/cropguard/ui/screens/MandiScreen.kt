package com.example.cropguard.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.cropguard.data.model.MandiPrice
import com.example.cropguard.ui.theme.CropGreenPrimary
import com.example.cropguard.ui.theme.HighSeverityRed
import com.example.cropguard.ui.theme.LeafGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MandiScreen(
    mandiPrices: List<MandiPrice>,
    states: List<String>,
    selectedState: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectState: (String) -> Unit,
    onAddMandiPrice: (String, String, String, String, Double, Double, Double, String) -> Unit,
    onDeleteMandiPrice: (MandiPrice) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Price") },
                text = { Text("Add Mandi Rate") },
                containerColor = CropGreenPrimary,
                contentColor = Color.White,
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Live Mandi Market Rates",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "Real-time crop prices across major agricultural markets (Mandis).",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search by crop, mandi or state...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
            }

            // State Filter Chips Row
            item {
                Column {
                    Text(
                        text = "Filter by State:",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(states) { state ->
                            FilterChip(
                                selected = selectedState == state,
                                onClick = { onSelectState(state) },
                                label = { Text(state) },
                            )
                        }
                    }
                }
            }

            if (mandiPrices.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        ),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No mandi prices found for the selected query.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            } else {
                items(mandiPrices, key = { it.id }) { price ->
                    MandiPriceCardDetail(
                        price = price,
                        onDelete = { onDeleteMandiPrice(price) },
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddMandiPriceDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { crop, mandi, district, state, min, max, modal, trend ->
                onAddMandiPrice(crop, mandi, district, state, min, max, modal, trend)
                showAddDialog = false
            },
        )
    }
}

@Composable
fun MandiPriceCardDetail(
    price: MandiPrice,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = price.cropName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "📍 ${price.mandiName}, ${price.district}, ${price.state}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Price",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Modal Rate (Current)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                    Text(
                        text = "₹${price.modalPrice.toInt()} / ${price.unit}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = CropGreenPrimary,
                        ),
                    )
                }

                Surface(
                    color = if (price.priceTrend == "UP") LeafGreen.copy(alpha = 0.15f)
                    else if (price.priceTrend == "DOWN") HighSeverityRed.copy(alpha = 0.15f)
                    else Color.Gray.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (price.priceTrend == "UP") Icons.AutoMirrored.Filled.TrendingUp else if (price.priceTrend == "DOWN") Icons.AutoMirrored.Filled.TrendingDown else Icons.Default.Remove,
                            contentDescription = null,
                            tint = if (price.priceTrend == "UP") LeafGreen else if (price.priceTrend == "DOWN") HighSeverityRed else Color.Gray,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${price.priceTrend} (${price.trendPercentage})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (price.priceTrend == "UP") LeafGreen else if (price.priceTrend == "DOWN") HighSeverityRed else Color.Gray,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Range: ₹${price.minPrice.toInt()} - ₹${price.maxPrice.toInt()}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                Text(
                    text = "Updated: ${price.updatedDate}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@Composable
fun AddMandiPriceDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Double, Double, Double, String) -> Unit,
) {
    var cropName by remember { mutableStateOf("") }
    var mandiName by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("Punjab") }
    var modalPriceText by remember { mutableStateOf("") }
    var minPriceText by remember { mutableStateOf("") }
    var maxPriceText by remember { mutableStateOf("") }
    var priceTrend by remember { mutableStateOf("UP") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Mandi Price Entry", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = cropName,
                    onValueChange = { cropName = it },
                    label = { Text("Crop Name (e.g. Rice, Mustard)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = mandiName,
                    onValueChange = { mandiName = it },
                    label = { Text("Mandi Market Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("District") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = state,
                        onValueChange = { state = it },
                        label = { Text("State") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = modalPriceText,
                    onValueChange = { modalPriceText = it },
                    label = { Text("Modal Price (₹/Quintal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minPriceText,
                        onValueChange = { minPriceText = it },
                        label = { Text("Min Price") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = maxPriceText,
                        onValueChange = { maxPriceText = it },
                        label = { Text("Max Price") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Text(
                    text = "Price Trend:",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UP", "DOWN", "STABLE").forEach { trend ->
                        FilterChip(
                            selected = priceTrend == trend,
                            onClick = { priceTrend = trend },
                            label = { Text(trend) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val modal = modalPriceText.toDoubleOrNull() ?: 2000.0
                    val min = minPriceText.toDoubleOrNull() ?: (modal - 200)
                    val max = maxPriceText.toDoubleOrNull() ?: (modal + 200)
                    if (cropName.isNotBlank() && mandiName.isNotBlank()) {
                        onConfirm(cropName, mandiName, district, state, min, max, modal, priceTrend)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CropGreenPrimary),
            ) {
                Text("Save Price")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
