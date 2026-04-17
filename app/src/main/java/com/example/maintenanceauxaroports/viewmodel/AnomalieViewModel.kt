package com.airports.morocco.anomalies.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.airports.morocco.anomalies.data.models.Anomalie
import com.airports.morocco.anomalies.data.models.Equipement
import com.airports.morocco.anomalies.data.models.HistoriqueItem
import com.airports.morocco.anomalies.data.models.Intervention
import com.airports.morocco.anomalies.data.models.Utilisateur
import com.airports.morocco.anomalies.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.util.Date
import java.util.UUID

class AnomalieViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _anomalies = MutableStateFlow<List<Anomalie>>(emptyList())
    val anomalies: StateFlow<List<Anomalie>> = _anomalies.asStateFlow()

    private val _equipements = MutableStateFlow<List<Equipement>>(emptyList())
    val equipements: StateFlow<List<Equipement>> = _equipements.asStateFlow()

    private val _techniciens = MutableStateFlow<List<Utilisateur>>(emptyList())
    val techniciens: StateFlow<List<Utilisateur>> = _techniciens.asStateFlow()

    private val _interventions = MutableStateFlow<List<Intervention>>(emptyList())
    val interventions: StateFlow<List<Intervention>> = _interventions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    init {
        loadSampleData()
    }

    private fun loadSampleData() {
        val sampleAnomalies = listOf(
            Anomalie(
                id = "1",
                categorie = "Panne Réseau",
                description = "Perte de connexion dans la salle des serveurs",
                gravite = "Haute",
                localisation = "Zone A - Terminal 1",
                etat = "En attente",
                numeroTicket = "TKT-001",
                dateCreationTicket = Date(),
                historique = listOf(HistoriqueItem("CREATED", null, Date()))
            ),
            Anomalie(
                id = "2",
                categorie = "Fuite d'Eau",
                description = "Fuite d'eau détectée dans le Hall B",
                gravite = "Moyenne",
                localisation = "Hall B",
                etat = "En cours",
                numeroTicket = "TKT-002",
                dateCreationTicket = Date(),
                historique = listOf(
                    HistoriqueItem("CREATED", null, Date()),
                    HistoriqueItem("STARTED", "Ahmed Khalil", Date())
                )
            ),
            Anomalie(
                id = "3",
                categorie = "Problème Électrique",
                description = "Variations de tension dans le terminal 2",
                gravite = "Haute",
                localisation = "Terminal 2",
                etat = "Résolue",
                numeroTicket = "TKT-003",
                dateCreationTicket = Date(),
                historique = listOf(
                    HistoriqueItem("CREATED", null, Date()),
                    HistoriqueItem("STARTED", "Youssef Amrani", Date()),
                    HistoriqueItem("COMPLETED", "Youssef Amrani", Date())
                )
            )
        )
        _anomalies.value = sampleAnomalies

        // Données temporaires pour les techniciens
        val sampleTechniciens = listOf(
            Utilisateur("1", "Ahmed Khalil", "Technicien", "Réseau", "Disponible", "", "ahmed@airport.ma"),
            Utilisateur("2", "Youssef Amrani", "Technicien", "Électrique", "Disponible", "", "youssef@airport.ma"),
            Utilisateur("3", "Rachid El Fassi", "Technicien", "Maintenance", "Disponible", "", "rachid@airport.ma"),
            Utilisateur("4", "Samir Benjelloun", "Technicien", "Sécurité", "Disponible", "", "samir@airport.ma")
        )
        _techniciens.value = sampleTechniciens
    }

    fun loadAnomalies() {
        viewModelScope.launch {
            _isLoading.value = true
            delay(500)
            _isLoading.value = false
        }
    }

    fun loadAnomaliesByEtat(etat: String) {
        viewModelScope.launch {
            _isLoading.value = true
            delay(300)
            val filtered = if (etat == "Toutes") {
                _anomalies.value
            } else {
                _anomalies.value.filter { it.etat == etat }
            }
            _anomalies.value = filtered
            _isLoading.value = false
        }
    }

    fun addAnomalie(anomalie: Anomalie, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val newId = (_anomalies.value.size + 1).toString()
                val numeroTicket = "TKT-${System.currentTimeMillis()}"

                val newAnomalie = anomalie.copy(
                    id = newId,
                    numeroTicket = numeroTicket,
                    dateCreationTicket = Date(),
                    etat = "En attente",
                    historique = listOf(HistoriqueItem("CREATED", null, Date()))
                )

                val currentList = _anomalies.value.toMutableList()
                currentList.add(0, newAnomalie)
                _anomalies.value = currentList

                addNotification("➕ Nouvelle anomalie ajoutée: ${newAnomalie.categorie}", newId)

                _isLoading.value = false
                onComplete(true)

            } catch (e: Exception) {
                _error.value = e.message
                _isLoading.value = false
                onComplete(false)
            }
        }
    }

    fun updateAnomalieEtat(anomalieId: String, nouvelEtat: String, technicienNom: String, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val updatedAnomalies = _anomalies.value.map { anomalie ->
                    if (anomalie.id == anomalieId) {
                        val action = when (nouvelEtat) {
                            "En cours" -> "STARTED"
                            "Résolue" -> "COMPLETED"
                            else -> "UPDATED"
                        }
                        val newHistorique = anomalie.historique.toMutableList()
                        newHistorique.add(HistoriqueItem(action, technicienNom, Date()))

                        val message = when (nouvelEtat) {
                            "En cours" -> "🔧 $technicienNom a commencé à traiter l'anomalie"
                            "Résolue" -> "✅ $technicienNom a résolu l'anomalie"
                            else -> "📝 L'état a été changé"
                        }
                        addNotification(message, anomalieId)

                        anomalie.copy(etat = nouvelEtat, historique = newHistorique)
                    } else {
                        anomalie
                    }
                }
                _anomalies.value = updatedAnomalies
                _isLoading.value = false
                onComplete(true)

            } catch (e: Exception) {
                _error.value = e.message
                _isLoading.value = false
                onComplete(false)
            }
        }
    }

    fun assignTechnician(anomalieId: String, technicienId: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                delay(500)
                val technicien = _techniciens.value.find { it.id == technicienId }
                val technicienNom = technicien?.nom ?: "Technicien"

                val updatedAnomalies = _anomalies.value.map { anomalie ->
                    if (anomalie.id == anomalieId) {
                        val newHistorique = anomalie.historique.toMutableList()
                        newHistorique.add(HistoriqueItem("ASSIGNED", technicienNom, Date()))
                        addNotification("👨‍🔧 $technicienNom a été assigné à l'anomalie", anomalieId)
                        anomalie.copy(technicienAssigne = technicienId, historique = newHistorique)
                    } else {
                        anomalie
                    }
                }
                _anomalies.value = updatedAnomalies
                _isLoading.value = false
                onComplete(true)
            } catch (e: Exception) {
                _error.value = e.message
                _isLoading.value = false
                onComplete(false)
            }
        }
    }

    fun completeIntervention(interventionId: String, anomalieId: String, description: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                delay(500)
                val updatedAnomalies = _anomalies.value.map { anomalie ->
                    if (anomalie.id == anomalieId) {
                        val newHistorique = anomalie.historique.toMutableList()
                        newHistorique.add(HistoriqueItem("COMPLETED", anomalie.technicienAssigne ?: "Technicien", Date()))
                        addNotification("✅ Intervention terminée: $description", anomalieId)
                        anomalie.copy(etat = "Résolue", historique = newHistorique)
                    } else {
                        anomalie
                    }
                }
                _anomalies.value = updatedAnomalies
                _isLoading.value = false
                onComplete(true)
            } catch (e: Exception) {
                _error.value = e.message
                _isLoading.value = false
                onComplete(false)
            }
        }
    }

    private fun addNotification(message: String, anomalieId: String) {
        val newNotification = Notification(
            id = System.currentTimeMillis().toString(),
            title = when {
                message.contains("commencé") -> "Début d'intervention"
                message.contains("résolu") -> "Intervention terminée"
                message.contains("ajoutée") -> "Nouvelle anomalie"
                message.contains("assigné") -> "Technicien assigné"
                else -> "Mise à jour"
            },
            message = message,
            type = "anomalie",
            timestamp = System.currentTimeMillis(),
            anomalieId = anomalieId
        )
        _notifications.value = listOf(newNotification) + _notifications.value
    }

    fun getTechnicienForAnomalie(categorie: String): Pair<String?, String?> {
        return when {
            categorie.contains("Réseau") -> Pair("tech.reseau@airport.ma", "Ahmed Khalil")
            categorie.contains("Fuite") || categorie.contains("Eau") -> Pair("tech.maintenance@airport.ma", "Rachid El Fassi")
            categorie.contains("Électrique") -> Pair("tech.elec@airport.ma", "Youssef Amrani")
            categorie.contains("Sécurité") || categorie.contains("Caméra") -> Pair("tech.securite@airport.ma", "Samir Benjelloun")
            else -> Pair(null, "Non assigné")
        }
    }

    fun getAnomalieById(anomalieId: String): Anomalie? {
        return _anomalies.value.find { it.id == anomalieId }
    }

    fun getEquipementById(equipementId: String): Equipement? {
        return _equipements.value.find { it.id == equipementId }
    }

    fun clearError() {
        _error.value = null
    }
}

