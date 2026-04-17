package com.airports.morocco.anomalies.ui.technician

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airports.morocco.anomalies.data.models.Anomalie
import com.airports.morocco.anomalies.viewmodel.AnomalieViewModel
import com.airports.morocco.anomalies.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicianTasksScreen(
    anomalieViewModel: AnomalieViewModel,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onAnomalieClick: (String) -> Unit
) {
    val context = LocalContext.current
    val allAnomalies by anomalieViewModel.anomalies.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val isLoading by anomalieViewModel.isLoading.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    var showCompleteDialog by remember { mutableStateOf(false) }
    var selectedAnomalie by remember { mutableStateOf<Anomalie?>(null) }
    var resolutionDescription by remember { mutableStateOf("") }

    val tabs = listOf("À faire", "En cours", "Terminées")

    val technicienSpecialite = currentUser?.specialite ?: ""
    val technicienNom = currentUser?.nom ?: ""

    val anomaliesForTechnicien = allAnomalies.filter { anomalie ->
        when (technicienSpecialite) {
            "Réseau" -> anomalie.categorie.contains("Réseau") || anomalie.categorie.contains("Connexion") || anomalie.categorie.contains("Wi-Fi")
            "Électrique" -> anomalie.categorie.contains("Électrique") || anomalie.categorie.contains("Électricité") || anomalie.categorie.contains("Générateur")
            "Maintenance" -> anomalie.categorie.contains("Fuite") || anomalie.categorie.contains("Eau") || anomalie.categorie.contains("Plomberie")
            "Sécurité" -> anomalie.categorie.contains("Sécurité") || anomalie.categorie.contains("Caméra") || anomalie.categorie.contains("Surveillance")
            else -> true
        }
    }

    val anomaliesEnAttente = anomaliesForTechnicien.filter { it.etat == Anomalie.ETAT_EN_ATTENTE }
    val anomaliesEnCours = anomaliesForTechnicien.filter { it.etat == Anomalie.ETAT_EN_COURS }
    val anomaliesResolues = anomaliesForTechnicien.filter { it.etat == Anomalie.ETAT_RESOLUE }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mes Tâches", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("${currentUser?.nom} - ${currentUser?.specialite}", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        onBack()
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Déconnexion", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E88E5))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        }
                    } else if (anomaliesEnAttente.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Green)
                                Text("Aucune tâche en attente", fontSize = 16.sp, color = Color.Gray)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(anomaliesEnAttente) { anomalie ->
                                TaskCard(
                                    anomalie = anomalie,
                                    type = "pending",
                                    onClick = {
                                        anomalieViewModel.updateAnomalieEtat(
                                            anomalie.id,
                                            "En cours",
                                            technicienNom
                                        ) { success ->
                                            if (success) {
                                                Toast.makeText(context, "✅ Tâche commencée!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (anomaliesEnCours.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Work, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color(0xFFFFA000))
                                Text("Aucune tâche en cours", fontSize = 16.sp, color = Color.Gray)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(anomaliesEnCours) { anomalie ->
                                TaskCard(
                                    anomalie = anomalie,
                                    type = "in_progress",
                                    onClick = {
                                        selectedAnomalie = anomalie
                                        showCompleteDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    if (anomaliesResolues.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                                Text("Aucune tâche terminée", fontSize = 16.sp, color = Color.Gray)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(anomaliesResolues) { anomalie ->
                                TaskCard(
                                    anomalie = anomalie,
                                    type = "completed",
                                    onClick = { onAnomalieClick(anomalie.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCompleteDialog && selectedAnomalie != null) {
        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            title = { Text("Terminer l'intervention") },
            text = {
                Column {
                    Text("Anomalie: ${selectedAnomalie!!.categorie}")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = resolutionDescription,
                        onValueChange = { resolutionDescription = it },
                        label = { Text("Description de la résolution") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    if (selectedAnomalie!!.imageUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("📸 Photo jointe à l'anomalie", fontSize = 12.sp, color = Color(0xFF1E88E5))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (resolutionDescription.isNotBlank()) {
                            anomalieViewModel.updateAnomalieEtat(
                                selectedAnomalie!!.id,
                                "Résolue",
                                technicienNom
                            ) { success ->
                                if (success) {
                                    Toast.makeText(context, "✅ Intervention terminée!", Toast.LENGTH_LONG).show()
                                    showCompleteDialog = false
                                    resolutionDescription = ""
                                }
                            }
                        } else {
                            Toast.makeText(context, "Veuillez ajouter une description", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Terminer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCompleteDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun TaskCard(
    anomalie: Anomalie,
    type: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (type) {
                "pending" -> Color(0xFFE53935).copy(alpha = 0.1f)
                "in_progress" -> Color(0xFFFFA000).copy(alpha = 0.1f)
                else -> Color(0xFF43A047).copy(alpha = 0.1f)
            }
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = anomalie.categorie, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Surface(
                        color = when (anomalie.gravite) {
                            "Haute" -> Color(0xFFE53935)
                            "Moyenne" -> Color(0xFFFFA000)
                            else -> Color(0xFF43A047)
                        },
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(text = anomalie.gravite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = Color.White, fontSize = 10.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = anomalie.description, fontSize = 14.sp, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = anomalie.localisation, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (anomalie.imageUrl.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF1E88E5))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Photo jointe", fontSize = 10.sp, color = Color(0xFF1E88E5))
                    }
                }
                Text(text = "Ticket: ${anomalie.numeroTicket}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            }
            Column(horizontalAlignment = Alignment.End) {
                when (type) {
                    "pending" -> Icon(Icons.Default.Schedule, contentDescription = "En attente", tint = Color(0xFFE53935), modifier = Modifier.size(24.dp))
                    "in_progress" -> Icon(Icons.Default.PlayArrow, contentDescription = "En cours", tint = Color(0xFFFFA000), modifier = Modifier.size(24.dp))
                    else -> Icon(Icons.Default.Done, contentDescription = "Terminée", tint = Color(0xFF43A047), modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}