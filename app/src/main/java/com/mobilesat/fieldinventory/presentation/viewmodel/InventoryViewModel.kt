package com.mobilesat.fieldinventory.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobilesat.fieldinventory.domain.model.Part
import com.mobilesat.fieldinventory.worker.SyncWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class InventoryViewModel : ViewModel(), KoinComponent {

    private val repository: com.mobilesat.fieldinventory.data.repository.InventoryRepository by inject()

    private val _parts = MutableStateFlow<List<Part>>(emptyList())
    val parts: StateFlow<List<Part>> = _parts.asStateFlow()

    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()

    init {
        loadParts()
        loadPendingCount()
    }

    fun loadParts() {
        viewModelScope.launch {
            repository.getAllParts()
                .catch { }
                .collect { _parts.value = it }
        }
    }

    private fun loadPendingCount() {
        viewModelScope.launch {
            repository.getPendingConsumptionCount()
                .catch { }
                .collect { _pendingCount.value = it }
        }
    }

    fun triggerSync(context: android.content.Context) {
        SyncWorker.enqueue(context)
    }
}
