// ui/equipments/EquipmentsScreen.kt
package com.airports.morocco.anomalies.ui.equipments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airports.morocco.anomalies.data.models.Equipement
import com.airports.morocco.anomalies.viewmodel.AnomalieViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentsScreen(
    anomalieViewModel: AnomalieViewModel,
    onBack: () -> Unit
) {
    val equipements by anomalieViewModel.equipements.collectAsState()
    val isLoading by anomalieViewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Équipements") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator(modifier = Modifier.align(androidx.compose.ui.Alignment.Center))
            }
        } else if (equipements.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize()) {
                Text("Aucun équipement", modifier = Modifier.align(androidx.compose.ui.Alignment.Center))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(equipements) { equipement ->
                    EquipmentCard(equipement = equipement)
                }
            }
        }
    }
}

@Composable
fun EquipmentCard(equipement: Equipement) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = equipement.nom,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = equipement.type,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = when (equipement.sante) {
                        "Bon" -> Color(0xFF43A047).copy(alpha = 0.2f)
                        "Attention" -> Color(0xFFFFA000).copy(alpha = 0.2f)
                        else -> Color(0xFFE53935).copy(alpha = 0.2f)
                    },
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = equipement.sante,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = when (equipement.sante) {
                            "Bon" -> Color(0xFF43A047)
                            "Attention" -> Color(0xFFFFA000)
                            else -> Color(0xFFE53935)
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Location
            Row {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = equipement.localisation,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MetricItem(label = "CPU", value = "${equipement.cpu}%")
                MetricItem(label = "RAM", value = "${equipement.ram}%")
                MetricItem(label = "Disque", value = "${equipement.disque}%")
            }

            if (equipement.sante != "Bon") {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "⚠️ Ce équipement nécessite une attention",
                    fontSize = 11.sp,
                    color = when (equipement.sante) {
                        "Attention" -> Color(0xFFFFA000)
                        else -> Color(0xFFE53935)
                    }
                )
            }
        }
    }
}

@Composable
fun MetricItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}