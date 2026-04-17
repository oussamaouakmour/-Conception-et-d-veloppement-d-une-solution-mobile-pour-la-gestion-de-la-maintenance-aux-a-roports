// data/models/Equipement.kt
package com.airports.morocco.anomalies.data.models

data class Equipement(
    val id: String = "",
    val nom: String = "",
    val type: String = "",
    val localisation: String = "",
    val sante: String = "Bon",
    val code: String = "",
    val cpu: Int = 0,
    val ram: Int = 0,
    val disque: Int = 0
)