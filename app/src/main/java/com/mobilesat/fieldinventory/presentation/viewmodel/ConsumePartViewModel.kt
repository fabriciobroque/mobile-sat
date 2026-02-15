package com.mobilesat.fieldinventory.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobilesat.fieldinventory.domain.model.Part
import com.mobilesat.fieldinventory.worker.SyncWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class ConsumePartViewModel(
    private val partId: Long
) : ViewModel(), KoinComponent {

    private val repository: com.mobilesat.fieldinventory.data.repository.InventoryRepository by inject()

    private val _part = MutableStateFlow<Part?>(null)
    val part: StateFlow<Part?> = _part.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _consumptionSuccess = MutableStateFlow(false)
    val consumptionSuccess: StateFlow<Boolean> = _consumptionSuccess.asStateFlow()

    init {
        loadPart()
    }

    private fun loadPart() {
        viewModelScope.launch {
            _part.value = repository.getPartById(partId)
        }
    }

    fun registerConsumption(quantityUsed: Int, context: android.content.Context) {
        viewModelScope.launch {
            _error.value = null
            repository.registerConsumption(partId, quantityUsed)
                .onSuccess {
                    _consumptionSuccess.value = true
                    SyncWorker.enqueue(context)
                }
                .onFailure {
                    _error.value = it.message ?: "Erro ao registrar consumo"
                }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun resetSuccess() {
        _consumptionSuccess.value = false
    }
}
