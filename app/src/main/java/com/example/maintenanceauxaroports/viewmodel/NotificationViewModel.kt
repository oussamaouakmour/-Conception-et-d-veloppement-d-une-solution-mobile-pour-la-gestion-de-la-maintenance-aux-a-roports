// viewmodel/NotificationViewModel.kt
package com.airports.morocco.anomalies.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.airports.morocco.anomalies.data.models.Anomalie
import com.airports.morocco.anomalies.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val type: String,
    val timestamp: Long = System.currentTimeMillis(),
    val anomalieId: String? = null
)

class NotificationViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            repository.getAnomalies().collect { anomalies ->
                val newNotifications = anomalies
                    .filter { it.etat == Anomalie.ETAT_EN_ATTENTE }
                    .map { anomalie ->
                        Notification(
                            id = anomalie.id,
                            title = "Nouvelle anomalie",
                            message = "${anomalie.categorie} détectée à ${anomalie.localisation}",
                            type = "anomalie",
                            anomalieId = anomalie.id
                        )
                    }
                _notifications.value = newNotifications
                _unreadCount.value = newNotifications.size
            }
        }
    }

    fun markAsRead(notificationId: String) {
        _notifications.value = _notifications.value.map { notification ->
            if (notification.id == notificationId) {
                notification
            } else {
                notification
            }
        }
        _unreadCount.value = _notifications.value.size
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
        _unreadCount.value = 0
    }
}