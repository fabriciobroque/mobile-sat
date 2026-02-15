package com.mobilesat.fieldinventory.di

import com.mobilesat.fieldinventory.presentation.viewmodel.ConsumePartViewModel
import com.mobilesat.fieldinventory.presentation.viewmodel.InventoryViewModel
import com.mobilesat.fieldinventory.presentation.viewmodel.SyncStatusViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { InventoryViewModel() }
    viewModel { (partId: Long) -> ConsumePartViewModel(partId) }
    viewModel { SyncStatusViewModel() }
}
