// data/models/Intervention.kt
package com.airports.morocco.anomalies.data.models

import java.util.Date

data class Intervention(
    val id: String = "",
    val technicienId: String = "",
    val anomalieId: String = "",
    val description: String = "",
    val heureDebut: Date = Date(),
    val heureFin: Date? = null,
    val equipementId: String = "",
    val statut: String = "En cours"
)