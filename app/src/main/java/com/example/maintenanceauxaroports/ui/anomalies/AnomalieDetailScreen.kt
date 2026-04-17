package com.airports.morocco.anomalies.ui.anomalies

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.airports.morocco.anomalies.data.models.Anomalie
import com.airports.morocco.anomalies.data.models.Utilisateur
import com.airports.morocco.anomalies.viewmodel.AnomalieViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnomalieDetailScreen(
    anomalieId: String,
    anomalieViewModel: AnomalieViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val anomalies by anomalieViewModel.anomalies.collectAsState()
    val techniciens by anomalieViewModel.techniciens.collectAsState()
    val isLoading by anomalieViewModel.isLoading.collectAsState()

    val anomalie = anomalies.find { it.id == anomalieId }
    var showAssignDialog by remember { mutableStateOf(false) }
    var showCompleteDialog by remember { mutableStateOf(false) }
    var selectedTechnicien by remember { mutableStateOf<Utilisateur?>(null) }
    var resolutionDescription by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détail de l'anomalie", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E88E5),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            when (anomalie?.etat) {
                Anomalie.ETAT_EN_ATTENTE -> {
                    FloatingActionButton(
                        onClick = { showAssignDialog = true },
                        containerColor = Color(0xFF1E88E5),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Assigner", tint = Color.White)
                    }
                }
                Anomalie.ETAT_EN_COURS -> {
                    FloatingActionButton(
                        onClick = { showCompleteDialog = true },
                        containerColor = Color(0xFF43A047),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Default.Done, contentDescription = "Terminer", tint = Color.White)
                    }
                }
            }
        }
    ) { paddingValues ->
        if (anomalie == null) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Anomalie non trouvée", fontSize = 16.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onBack) {
                        Text("Retour")
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ============= Carte principale =============
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // En-tête avec catégorie et gravité
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = anomalie.categorie,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E88E5)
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
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Description
                        Text(
                            text = anomalie.description,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )

                        Divider(modifier = Modifier.padding(vertical = 12.dp))

                        // Localisation
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF1E88E5))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Localisation:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(anomalie.localisation, fontSize = 14.sp)
                        }

                        // Équipement
                        val equipement = anomalieViewModel.getEquipementById(anomalie.equipementId)
                        if (equipement != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Devices, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF1E88E5))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Équipement:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${equipement.nom} (${equipement.type})", fontSize = 14.sp)
                            }
                        }

                        // Ticket
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF1E88E5))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ticket:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(anomalie.numeroTicket, fontSize = 14.sp)
                        }

                        // Date de création
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF1E88E5))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Créé le:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                            Text(dateFormat.format(anomalie.dateCreationTicket), fontSize = 14.sp)
                        }

                        // Statut
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Statut:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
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
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    color = when (anomalie.etat) {
                                        Anomalie.ETAT_EN_ATTENTE -> Color(0xFFE53935)
                                        Anomalie.ETAT_EN_COURS -> Color(0xFFFFA000)
                                        else -> Color(0xFF43A047)
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // ============= Section Photo =============
                if (anomalie.imageUrl.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "📸 Photo de l'anomalie",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E88E5)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            val file = File(anomalie.imageUrl)
                            if (file.exists()) {
                                Image(
                                    painter = rememberAsyncImagePainter(file),
                                    contentDescription = "Photo anomalie",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .background(Color.LightGray, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.BrokenImage, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Image non trouvée", color = Color.Gray, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // ============= Section Historique =============
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "📜 Historique des actions",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E88E5)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (anomalie.historique.isEmpty()) {
                            Text("Aucun historique disponible", fontSize = 12.sp, color = Color.Gray)
                        } else {
                            anomalie.historique.forEachIndexed { index, item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        when (item.action) {
                                            "CREATED" -> Text("➕", fontSize = 16.sp)
                                            "STARTED" -> Text("🔧", fontSize = 16.sp)
                                            "COMPLETED" -> Text("✅", fontSize = 16.sp)
                                            "ASSIGNED" -> Text("👨‍🔧", fontSize = 16.sp)
                                            else -> Text("📝", fontSize = 16.sp)
                                        }
                                        if (index < anomalie.historique.size - 1) {
                                            Box(modifier = Modifier.width(2.dp).height(30.dp).background(Color.LightGray))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = when (item.action) {
                                                "CREATED" -> "Anomalie créée"
                                                "STARTED" -> "Traitement commencé par ${item.technicienNom ?: ""}"
                                                "COMPLETED" -> "Intervention terminée par ${item.technicienNom ?: ""}"
                                                "ASSIGNED" -> "Technicien assigné: ${item.technicienNom ?: ""}"
                                                else -> "Action effectuée"
                                            },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(item.date),
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                if (index < anomalie.historique.size - 1) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }

                // ============= Section Coordonnées GPS =============
                if (anomalie.latitude != 0.0 && anomalie.longitude != 0.0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "📍 Coordonnées GPS",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E88E5)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Latitude: ${anomalie.latitude}", fontSize = 13.sp)
                            Text("Longitude: ${anomalie.longitude}", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    // ============= Dialog pour assigner un technicien =============
    if (showAssignDialog) {
        AlertDialog(
            onDismissRequest = { showAssignDialog = false },
            title = { Text("👨‍🔧 Assigner un technicien", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Sélectionnez un technicien pour cette anomalie:")
                    Spacer(modifier = Modifier.height(12.dp))
                    if (techniciens.isEmpty()) {
                        Text("Aucun technicien disponible", color = Color.Gray, fontSize = 12.sp)
                    } else {
                        techniciens.forEach { technicien ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedTechnicien = technicien
                                        showAssignDialog = false
                                        anomalieViewModel.assignTechnician(anomalieId, technicien.id) { success ->
                                            if (success) {
                                                Toast.makeText(context, "✅ Technicien assigné avec succès!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(technicien.nom, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(technicien.specialite, fontSize = 12.sp, color = Color.Gray)
                                }
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = if (technicien.statut == "Disponible") Color(0xFF43A047).copy(alpha = 0.2f) else Color(0xFFE53935).copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        technicien.statut,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        color = if (technicien.statut == "Disponible") Color(0xFF43A047) else Color(0xFFE53935)
                                    )
                                }
                            }
                            Divider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAssignDialog = false }) {
                    Text("Annuler", color = Color.Gray)
                }
            }
        )
    }

    // ============= Dialog pour terminer l'intervention =============
    if (showCompleteDialog) {
        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            title = { Text("✅ Terminer l'intervention", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Anomalie: ${anomalie?.categorie}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = resolutionDescription,
                        onValueChange = { resolutionDescription = it },
                        label = { Text("Description de la résolution") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = MaterialTheme.shapes.medium
                    )
                    if (anomalie?.imageUrl?.isNotBlank() == true) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("📸 Une photo est jointe à cette anomalie", fontSize = 12.sp, color = Color(0xFF1E88E5))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (resolutionDescription.isNotBlank()) {
                            showCompleteDialog = false
                            anomalieViewModel.completeIntervention(
                                interventionId = "int_${System.currentTimeMillis()}",
                                anomalieId = anomalieId,
                                description = resolutionDescription
                            ) { success ->
                                if (success) {
                                    Toast.makeText(context, "✅ Intervention terminée avec succès!", Toast.LENGTH_LONG).show()
                                    resolutionDescription = ""
                                } else {
                                    Toast.makeText(context, "❌ Erreur lors de la finalisation", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            Toast.makeText(context, "Veuillez ajouter une description", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = resolutionDescription.isNotBlank()
                ) {
                    Text("Terminer", color = Color(0xFF43A047))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCompleteDialog = false }) {
                    Text("Annuler", color = Color.Gray)
                }
            }
        )
    }
}