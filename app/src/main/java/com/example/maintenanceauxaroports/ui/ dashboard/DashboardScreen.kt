package com.airports.morocco.anomalies.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airports.morocco.anomalies.ui.components.NotificationCard
import com.airports.morocco.anomalies.viewmodel.AnomalieViewModel
import com.airports.morocco.anomalies.viewmodel.DashboardViewModel
import com.airports.morocco.anomalies.viewmodel.NotificationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    notificationViewModel: NotificationViewModel,
    anomalieViewModel: AnomalieViewModel,
    onNavigateToAnomalies: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToEquipments: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAddAnomalie: () -> Unit
) {
    val stats by dashboardViewModel.stats.collectAsState()
    val notifications by notificationViewModel.notifications.collectAsState()
    val anomalies by anomalieViewModel.anomalies.collectAsState()

    LaunchedEffect(Unit) {
        dashboardViewModel.loadStats()
        anomalieViewModel.loadAnomalies()
    }

    val totalAnomalies = anomalies.size
    val anomaliesEnCours = anomalies.count { it.etat == "En cours" }
    val anomaliesResolues = anomalies.count { it.etat == "Résolue" }
    val anomaliesHaute = anomalies.count { it.gravite == "Haute" }
    val anomaliesMoyenne = anomalies.count { it.gravite == "Moyenne" }
    val anomaliesFaible = anomalies.count { it.gravite == "Faible" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Dashboard", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = "Superviseur", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profil", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E88E5))
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddAnomalie,
                containerColor = Color(0xFF1E88E5),
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter", tint = Color.White)
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF1E88E5), Color(0xFF1565C0))
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Bienvenue 👋", fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f))
                                Text(text = "oussama ouakmour", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Surface(
                                modifier = Modifier.size(50.dp),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "✈️", fontSize = 24.sp)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = totalAnomalies.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(text = "Total", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = anomaliesEnCours.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFA000))
                                Text(text = "En cours", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = anomaliesResolues.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF43A047))
                                Text(text = "Résolues", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }

            // Stats Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = totalAnomalies.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE53935))
                                Text(text = "Anomalies", fontSize = 12.sp, color = Color.Gray)
                            }
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = Color(0xFFE53935).copy(alpha = 0.1f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "⚠️", fontSize = 20.sp)
                                }
                            }
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = anomaliesEnCours.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFA000))
                                Text(text = "En cours", fontSize = 12.sp, color = Color.Gray)
                            }
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = Color(0xFFFFA000).copy(alpha = 0.1f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "🔄", fontSize = 20.sp)
                                }
                            }
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = anomaliesResolues.toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF43A047))
                                Text(text = "Résolues", fontSize = 12.sp, color = Color.Gray)
                            }
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = Color(0xFF43A047).copy(alpha = 0.1f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "✅", fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Actions Rapides
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🚀", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "⚡ Actions Rapides", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E88E5))
                }
            }

            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    item {
                        QuickActionCard(
                            icon = "📋",
                            title = "Anomalies",
                            subtitle = "Voir la liste",
                            color = Color(0xFFE53935),
                            onClick = onNavigateToAnomalies
                        )
                    }
                    item {
                        QuickActionCard(
                            icon = "🗺️",
                            title = "Carte",
                            subtitle = "Voir la carte",
                            color = Color(0xFF1E88E5),
                            onClick = onNavigateToMap
                        )
                    }
                    item {
                        QuickActionCard(
                            icon = "🔧",
                            title = "Tâches",
                            subtitle = "Gérer les tâches",
                            color = Color(0xFFFFA000),
                            onClick = onNavigateToTasks
                        )
                    }
                    item {
                        QuickActionCard(
                            icon = "💻",
                            title = "Équipements",
                            subtitle = "État des équipements",
                            color = Color(0xFF43A047),
                            onClick = onNavigateToEquipments
                        )
                    }
                }
            }

            // Anomalies par gravité
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "📊", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "⚠️ Anomalies par gravité", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E88E5))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GravityCard(
                        modifier = Modifier.weight(1f),
                        title = "Haute",
                        count = anomaliesHaute,
                        color = Color(0xFFE53935),
                        icon = "🔴"
                    )
                    GravityCard(
                        modifier = Modifier.weight(1f),
                        title = "Moyenne",
                        count = anomaliesMoyenne,
                        color = Color(0xFFFFA000),
                        icon = "🟠"
                    )
                    GravityCard(
                        modifier = Modifier.weight(1f),
                        title = "Faible",
                        count = anomaliesFaible,
                        color = Color(0xFF43A047),
                        icon = "🟢"
                    )
                }
            }

            // Notifications
            if (notifications.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "📢", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "🔔 Notifications", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E88E5))
                    }
                }
                items(notifications.take(3)) { notification ->
                    NotificationCard(notification = notification)
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(icon: String, title: String, subtitle: String, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(120.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                color = color.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = icon, fontSize = 24.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = subtitle, fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun GravityCard(modifier: Modifier, title: String, count: Int, color: Color, icon: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = icon, fontSize = 24.sp)
            Text(text = count.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = title, fontSize = 12.sp, color = color)
        }
    }
}