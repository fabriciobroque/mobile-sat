package com.mobilesat.fieldinventory.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobilesat.fieldinventory.data.local.entity.ConsumptionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class SyncStatusViewModel : ViewModel(), KoinComponent {

    private val repository: com.mobilesat.fieldinventory.data.repository.InventoryRepository by inject()

    private val _consumptions = MutableStateFlow<List<ConsumptionEntity>>(emptyList())
    val consumptions: StateFlow<List<ConsumptionEntity>> = _consumptions.asStateFlow()

    init {
        loadConsumptions()
    }

    private fun loadConsumptions() {
        viewModelScope.launch {
            repository.getAllConsumptions()
                .catch { }
                .collect { _consumptions.value = it }
        }
    }
}
