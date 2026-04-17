// data/models/Utilisateur.kt
package com.airports.morocco.anomalies.data.models

data class Utilisateur(
    val id: String = "",
    val nom: String = "",
    val role: String = "",
    val specialite: String = "",
    val statut: String = "",
    val password: String = "",
    val email: String = ""
) {
    companion object {
        const val ROLE_TECHNICIEN = "Technicien"
        const val ROLE_SUPERVISEUR = "Superviseur"
        const val ROLE_ADMIN = "Admin"

        const val STATUT_DISPONIBLE = "Disponible"
        const val STATUT_OCCUPE = "Occupé"
        const val STATUT_INDISPONIBLE = "Indisponible"
    }
}