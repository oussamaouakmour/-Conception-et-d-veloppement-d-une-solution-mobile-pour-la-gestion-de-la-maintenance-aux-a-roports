package com.airports.morocco.anomalies.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.airports.morocco.anomalies.data.models.Utilisateur
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    private val _currentUser = MutableStateFlow<Utilisateur?>(null)
    val currentUser: StateFlow<Utilisateur?> = _currentUser

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            delay(500)

            // قائمة المستخدمين المسموح لهم (Superviseur + Techniciens)
            val users = mapOf(
                // Superviseur et Admin
                "admin@airport.ma" to "admin123",
                "superviseur@airport.ma" to "super123",


                // Techniciens
                "tech.reseau@airport.ma" to "tech123",
                "tech.elec@airport.ma" to "tech123",
                "tech.maintenance@airport.ma" to "tech123",
                "tech.securite@airport.ma" to "tech123"
            )

            if (users[email] == password) {
                _isAuthenticated.value = true

                // تحديد البيانات حسب الإيميل
                val userData = when (email) {
                    "admin@airport.ma" -> Triple("Administrateur Principal", "Admin", "Administration")
                    "superviseur@airport.ma" -> Triple("Karim Benali", "Superviseur", "Supervision")
                    "tech.reseau@airport.ma" -> Triple("Ahmed Khalil", "Technicien", "Réseau")
                    "tech.elec@airport.ma" -> Triple("Youssef Amrani", "Technicien", "Électrique")
                    "tech.maintenance@airport.ma" -> Triple("Rachid El Fassi", "Technicien", "Maintenance")
                    "tech.securite@airport.ma" -> Triple("Samir Benjelloun", "Technicien", "Sécurité")
                    else -> Triple("Utilisateur", "Utilisateur", "Général")
                }

                _currentUser.value = Utilisateur(
                    id = "1",
                    nom = userData.first,
                    role = userData.second,
                    specialite = userData.third,
                    statut = "Disponible",
                    email = email,
                    password = ""
                )
                _error.value = null
            } else {
                _error.value = "❌ Email ou mot de passe incorrect!\n\n📧 Essayez: admin@airport.ma\n🔑 Mot de passe: admin123"
                _isAuthenticated.value = false
            }

            _isLoading.value = false
        }
    }

    fun logout() {
        _currentUser.value = null
        _isAuthenticated.value = false
    }
}
