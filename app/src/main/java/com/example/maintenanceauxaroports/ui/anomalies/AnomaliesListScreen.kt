// ui/anomalies/AnomaliesListScreen.kt
package com.airports.morocco.anomalies.ui.anomalies

import androidx.compose.foundation.clickable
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
import com.airports.morocco.anomalies.data.models.Anomalie
import com.airports.morocco.anomalies.ui.components.CustomTopBar
import com.airports.morocco.anomalies.viewmodel.AnomalieViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnomaliesListScreen(
    anomalieViewModel: AnomalieViewModel,
    onAnomalieClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val anomalies by anomalieViewModel.anomalies.collectAsState()
    val isLoading by anomalieViewModel.isLoading.collectAsState()
    var selectedFilter by remember { mutableStateOf("Toutes") }
    val filters = listOf("Toutes", "En attente", "En cours", "Résolue")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Liste des Anomalies") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Filter chips
            ScrollableTabRow(
                selectedTabIndex = filters.indexOf(selectedFilter),
                containerColor = MaterialTheme.colorScheme.surface,
                edgePadding = 16.dp
            ) {
                filters.forEachIndexed { index, filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = {
                            selectedFilter = filter
                            when (filter) {
                                "En attente" -> anomalieViewModel.loadAnomaliesByEtat(Anomalie.ETAT_EN_ATTENTE)
                                "En cours" -> anomalieViewModel.loadAnomaliesByEtat(Anomalie.ETAT_EN_COURS)
                                "Résolue" -> anomalieViewModel.loadAnomaliesByEtat(Anomalie.ETAT_RESOLUE)
                                else -> anomalieViewModel.loadAnomalies()
                            }
                        },
                        label = { Text(filter) },
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(modifier = Modifier.align(androidx.compose.ui.Alignment.Center))
                }
            } else if (anomalies.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.align(androidx.compose.ui.Alignment.Center),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Aucune anomalie trouvée",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(anomalies) { anomalie ->
                        AnomalieCard(
                            anomalie = anomalie,
                            onClick = { onAnomalieClick(anomalie.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnomalieCard(
    anomalie: Anomalie,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                Text(
                    text = anomalie.categorie,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Surface(
                    color = when (anomalie.gravite) {
                        Anomalie.GRAVITE_HAUTE -> Color(0xFFE53935)
                        Anomalie.GRAVITE_MOYENNE -> Color(0xFFFFA000)
                        else -> Color(0xFF43A047)
                    },
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = anomalie.gravite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = anomalie.description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = anomalie.localisation,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = when (anomalie.etat) {
                        Anomalie.ETAT_EN_ATTENTE -> Color(0xFFE53935).copy(alpha = 0.1f)
                        Anomalie.ETAT_EN_COURS -> Color(0xFFFFA000).copy(alpha = 0.1f)
                        else -> Color(0xFF43A047).copy(alpha = 0.1f)
                    },
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = anomalie.etat,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        color = when (anomalie.etat) {
                            Anomalie.ETAT_EN_ATTENTE -> Color(0xFFE53935)
                            Anomalie.ETAT_EN_COURS -> Color(0xFFFFA000)
                            else -> Color(0xFF43A047)
                        }
                    )
                }
            }

            Text(
                text = "Ticket: ${anomalie.numeroTicket}",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}