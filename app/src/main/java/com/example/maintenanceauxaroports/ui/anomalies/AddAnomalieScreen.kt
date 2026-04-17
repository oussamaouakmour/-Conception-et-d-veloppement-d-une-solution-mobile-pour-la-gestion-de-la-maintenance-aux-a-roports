package com.airports.morocco.anomalies.ui.anomalies

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.airports.morocco.anomalies.data.models.Anomalie          // هذا الـ import المهم
import com.airports.morocco.anomalies.data.models.Equipement
import com.airports.morocco.anomalies.viewmodel.AnomalieViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import androidx.preference.PreferenceManager
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AddAnomalieScreen(
    anomalieViewModel: AnomalieViewModel,
    onAnomalieAdded: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isLoading by anomalieViewModel.isLoading.collectAsState()

    // ============= Variables =============
    var selectedCategorie by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedGravite by remember { mutableStateOf("") }
    var selectedEquipement by remember { mutableStateOf<Equipement?>(null) }
    var location by remember { mutableStateOf("") }
    var locationLat by remember { mutableStateOf(0.0) }
    var locationLng by remember { mutableStateOf(0.0) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    // États des dialogues
    var showMapDialog by remember { mutableStateOf(false) }
    var showCategorieMenu by remember { mutableStateOf(false) }
    var showEquipementMenu by remember { mutableStateOf(false) }

    // Options
    val categories = listOf("📡 Panne Réseau", "💧 Fuite d'Eau", "⚡ Problème Électrique", "🔧 Défaillance Matériel", "📱 Autre")
    val gravites = listOf(
        Triple("Haute", Color(0xFFE53935), "🔴"),
        Triple("Moyenne", Color(0xFFFFA000), "🟠"),
        Triple("Faible", Color(0xFF43A047), "🟢")
    )

    // Équipements temporaires
    val tempEquipements = listOf(
        Equipement("1", "🖥️ Serveur Principal", "Serveur", "Zone A - Salle Serveurs", "Bon", "SRV-001"),
        Equipement("2", "📡 Routeur Terminal 1", "Réseau", "Zone A - Salle Technique", "Attention", "RT-001"),
        Equipement("3", "⚡ Générateur Principal", "Électrique", "Hall B - Local Technique", "Critique", "GEN-001"),
        Equipement("4", "🔌 Switch Central", "Réseau", "Zone B - Salle Réseau", "Bon", "SW-001"),
        Equipement("5", "📹 Caméra Surveillance", "Sécurité", "Parking P1", "Bon", "CAM-001")
    )

    // Permissions
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val storagePermission = rememberPermissionState(Manifest.permission.READ_MEDIA_IMAGES)

    // ============= Launchers =============
    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(photoUri!!)
                capturedBitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                Toast.makeText(context, "📸 Photo prise avec succès!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "❌ Erreur lors du chargement de la photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                photoUri = uri
                val inputStream = context.contentResolver.openInputStream(uri)
                capturedBitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                Toast.makeText(context, "🖼️ Photo sélectionnée avec succès!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "❌ Erreur lors du chargement de l'image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ============= Fonctions =============
    fun createPhotoFile(): File {
        val timeStamp = System.currentTimeMillis()
        return File(context.cacheDir, "photo_$timeStamp.jpg")
    }

    fun saveImageToLocal(bitmap: Bitmap): String {
        val fileName = "anomalie_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)
        val outputStream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        outputStream.close()
        return file.absolutePath
    }

    fun updateLocationFromMap(lat: Double, lng: Double) {
        location = "$lat, $lng"
        locationLat = lat
        locationLng = lng
        showMapDialog = false
        Toast.makeText(context, "📍 Position sélectionnée: $lat, $lng", Toast.LENGTH_LONG).show()
    }

    // ============= UI =============
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "➕ Ajouter une anomalie", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E88E5))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .background(Color(0xFFF5F5F5))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // En-tête
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E88E5).copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "⚠️", fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "Signaler un problème", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E88E5))
                }
            }

            // Catégorie
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "📂 Catégorie", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF1E88E5))
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedCategorie, onValueChange = {}, readOnly = true,
                            modifier = Modifier.fillMaxWidth(), placeholder = { Text("Sélectionnez une catégorie") },
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { IconButton(onClick = { showCategorieMenu = true }) { Icon(Icons.Default.ArrowDropDown, contentDescription = "Choisir") } }
                        )
                        DropdownMenu(
                            expanded = showCategorieMenu, onDismissRequest = { showCategorieMenu = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            categories.forEach { category ->
                                DropdownMenuItem(text = { Text(category) }, onClick = { selectedCategorie = category; showCategorieMenu = false })
                            }
                        }
                    }
                }
            }

            // Description
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "📝 Description", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF1E88E5))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = description, onValueChange = { description = it },
                        modifier = Modifier.fillMaxWidth(), placeholder = { Text("Décrivez le problème en détail...") },
                        minLines = 4, maxLines = 6, shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Gravité
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "⚠️ Gravité", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF1E88E5))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        gravites.forEach { (gravite, color, emoji) ->
                            FilterChip(
                                selected = selectedGravite == gravite, onClick = { selectedGravite = gravite },
                                label = { Text("$emoji $gravite", fontWeight = FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = color.copy(alpha = 0.2f), selectedLabelColor = color),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Équipement
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "🖥️ Équipement concerné", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF1E88E5))
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedEquipement?.let { "${it.nom} - ${it.localisation}" } ?: "", onValueChange = {}, readOnly = true,
                            modifier = Modifier.fillMaxWidth(), placeholder = { Text("Sélectionnez un équipement") },
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { IconButton(onClick = { showEquipementMenu = true }) { Icon(Icons.Default.ArrowDropDown, contentDescription = "Choisir") } }
                        )
                        DropdownMenu(
                            expanded = showEquipementMenu, onDismissRequest = { showEquipementMenu = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            tempEquipements.forEach { equip ->
                                DropdownMenuItem(text = { Text("${equip.nom} - ${equip.localisation}") }, onClick = { selectedEquipement = equip; showEquipementMenu = false })
                            }
                        }
                    }
                }
            }

            // Localisation
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "📍 Localisation", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF1E88E5))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = location, onValueChange = { location = it },
                        modifier = Modifier.fillMaxWidth(), placeholder = { Text("Cliquez sur l'icône pour choisir un emplacement") },
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = { IconButton(onClick = { showMapDialog = true }) { Icon(Icons.Default.Map, contentDescription = "Carte", tint = Color(0xFF1E88E5)) } },
                        readOnly = true
                    )
                    if (locationLat != 0.0 && locationLng != 0.0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE8F5E9)) {
                            Text(text = "📍 Coordonnées: $locationLat, $locationLng", fontSize = 12.sp, color = Color(0xFF2E7D32), modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }

            // Photo
            OutlinedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📸 Photo", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF1E88E5))
                    Spacer(modifier = Modifier.height(12.dp))
                    if (capturedBitmap != null) {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)).background(Color.LightGray)) {
                            Image(bitmap = capturedBitmap!!.asImageBitmap(), contentDescription = "Photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            IconButton(onClick = { capturedBitmap = null; photoUri = null }, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)) {
                                Icon(Icons.Default.Close, contentDescription = "Supprimer", tint = Color.White)
                            }
                        }
                        Text("✅ Photo ajoutée", color = Color(0xFF43A047), fontSize = 12.sp)
                    } else {
                        Box(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)).border(1.dp, Color.Gray, RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Aucune photo", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = {
                            if (cameraPermission.status.isGranted) {
                                val photoFile = createPhotoFile()
                                photoUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                                takePhotoLauncher.launch(photoUri!!)
                            } else { cameraPermission.launchPermissionRequest() }
                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))) {
                            Icon(Icons.Default.Camera, contentDescription = null); Spacer(modifier = Modifier.width(8.dp)); Text("📷 Appareil")
                        }
                        Button(onClick = {
                            if (storagePermission.status.isGranted) { pickImageLauncher.launch("image/*") } else { storagePermission.launchPermissionRequest() }
                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5).copy(alpha = 0.8f))) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null); Spacer(modifier = Modifier.width(8.dp)); Text("🖼️ Galerie")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bouton Ajouter
            Button(
                onClick = {
                    if (isSaving) return@Button
                    if (selectedCategorie.isNotBlank() && description.isNotBlank() && selectedGravite.isNotBlank() && selectedEquipement != null && location.isNotBlank()) {
                        isSaving = true
                        val (technicienEmail, technicienNom) = anomalieViewModel.getTechnicienForAnomalie(selectedCategorie)

                        var imagePath = ""
                        if (capturedBitmap != null) {
                            imagePath = saveImageToLocal(capturedBitmap!!)
                        }

                        val newAnomalie = Anomalie(
                            categorie = selectedCategorie,
                            description = description,
                            gravite = selectedGravite,
                            localisation = location,
                            equipementId = selectedEquipement?.id ?: "",
                            latitude = locationLat,
                            longitude = locationLng,
                            etat = "En attente",
                            technicienAssigne = technicienEmail,
                            imageUrl = imagePath
                        )
                        anomalieViewModel.addAnomalie(newAnomalie) { success ->
                            isSaving = false
                            if (success) {
                                Toast.makeText(context, "✅ Anomalie ajoutée avec succès!", Toast.LENGTH_LONG).show()
                                onAnomalieAdded()
                            } else {
                                Toast.makeText(context, "❌ Erreur lors de l'ajout", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "⚠️ Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                elevation = ButtonDefaults.buttonElevation(4.dp),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        Text("Envoi en cours...", fontSize = 14.sp, color = Color.White)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                        Text("Envoyer le signalement", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }

    // Dialogue de la carte
    if (showMapDialog) {
        Dialog(onDismissRequest = { showMapDialog = false }) {
            Card(modifier = Modifier.fillMaxWidth().height(550.dp), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("🗺️ Choisir un emplacement", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1E88E5))
                        IconButton(onClick = { showMapDialog = false }) { Icon(Icons.Default.Close, contentDescription = "Fermer") }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        OpenStreetMapView(onLocationSelected = { lat, lng -> updateLocationFromMap(lat, lng) })
                    }
                }
            }
        }
    }
}

@Composable
fun OpenStreetMapView(onLocationSelected: (Double, Double) -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context)) }
    AndroidView(
        factory = { ctx ->
            MapView(ctx).apply {
                setMultiTouchControls(true); controller.setZoom(17.0); controller.setCenter(GeoPoint(33.3679, -7.5896))
                val defaultMarker = Marker(this).apply { position = GeoPoint(33.3679, -7.5896); title = "📍 Aéroport de Casablanca"; setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM) }
                overlays.add(defaultMarker)
                setOnTouchListener { _, event ->
                    if (event.action == android.view.MotionEvent.ACTION_UP) {
                        val geoPoint = projection.fromPixels(event.x.toInt(), event.y.toInt()) as GeoPoint
                        overlays.removeAll(overlays.filterIsInstance<Marker>())
                        val marker = Marker(this).apply { position = geoPoint; title = "📍 Position sélectionnée"; setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM) }
                        overlays.add(marker)
                        onLocationSelected(geoPoint.latitude, geoPoint.longitude)
                        Toast.makeText(context, "📍 Position: ${geoPoint.latitude}, ${geoPoint.longitude}", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}