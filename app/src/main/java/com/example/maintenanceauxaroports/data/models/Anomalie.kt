package com.airports.morocco.anomalies.data.models

import java.util.Date

data class Anomalie(
    val id: String = "",
    val categorie: String = "",
    val description: String = "",
    val gravite: String = "",
    val localisation: String = "",
    val image: String = "",
    val imageUrl: String = "",
    val etat: String = "En attente",
    val equipementId: String = "",
    val numeroTicket: String = "",
    val dateCreationTicket: Date = Date(),
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val technicienAssigne: String? = null,
    val historique: List<HistoriqueItem> = emptyList()
) {
    companion object {
        const val ETAT_EN_ATTENTE = "En attente"
        const val ETAT_EN_COURS = "En cours"
        const val ETAT_RESOLUE = "Résolue"

        const val GRAVITE_HAUTE = "Haute"
        const val GRAVITE_MOYENNE = "Moyenne"
        const val GRAVITE_FAIBLE = "Faible"
    }
}

data class HistoriqueItem(
    val action: String,
    val technicienNom: String? = null,
    val date: Date = Date()
)