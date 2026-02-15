package com.mobilesat.fieldinventory

import android.app.Application
import com.mobilesat.fieldinventory.data.local.entity.PartEntity
import com.mobilesat.fieldinventory.di.databaseModule
import com.mobilesat.fieldinventory.di.repositoryModule
import com.mobilesat.fieldinventory.di.utilModule
import com.mobilesat.fieldinventory.di.viewModelModule
import com.mobilesat.fieldinventory.worker.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class FieldInventoryApp : Application() {


    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@FieldInventoryApp)
            workManagerFactory()
            modules(
                databaseModule,
                repositoryModule,
                utilModule,
                viewModelModule
            )
        }

        applicationScope.launch {
            seedInitialData()
        }

        SyncWorker.enqueue(this)
    }

    private suspend fun seedInitialData() {
        val repository: com.mobilesat.fieldinventory.data.repository.InventoryRepository by inject()
        val initialParts = listOf(
            PartEntity(1, "SKU-001", "Parafuso 6mm", 100, System.currentTimeMillis()),
            PartEntity(2, "SKU-002", "Porca M6", 200, System.currentTimeMillis()),
            PartEntity(3, "SKU-003", "Arruela plana", 150, System.currentTimeMillis()),
            PartEntity(4, "SKU-004", "Cabo elétrico 2,5mm", 50, System.currentTimeMillis()),
            PartEntity(5, "SKU-005", "Conector RJ45", 80, System.currentTimeMillis())
        )
        repository.seedPartsIfEmpty(initialParts)
    }
}
