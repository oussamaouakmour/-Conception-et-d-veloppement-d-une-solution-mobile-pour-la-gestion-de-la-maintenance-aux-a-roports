// viewmodel/DashboardViewModel.kt
package com.airports.morocco.anomalies.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.airports.morocco.anomalies.data.repository.DashboardStats
import com.airports.morocco.anomalies.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _stats = MutableStateFlow(DashboardStats())
    val stats: StateFlow<DashboardStats> = _stats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadStats() {
        viewModelScope.launch {
            _isLoading.value = true
            _stats.value = repository.getDashboardStats()
            _isLoading.value = false
        }
    }
}