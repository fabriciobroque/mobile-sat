package com.mobilesat.fieldinventory.di

import com.mobilesat.fieldinventory.data.local.AppDatabase
import com.mobilesat.fieldinventory.data.local.dao.ConsumptionDao
import com.mobilesat.fieldinventory.data.local.dao.PartDao
import com.mobilesat.fieldinventory.data.remote.FakeApiService
import com.mobilesat.fieldinventory.data.repository.InventoryRepository
import com.mobilesat.fieldinventory.util.NetworkMonitor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        androidx.room.Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .build()
    }
    single<PartDao> { get<AppDatabase>().partDao() }
    single<ConsumptionDao> { get<AppDatabase>().consumptionDao() }
}

val repositoryModule = module {
    single { FakeApiService() }
    single {
        InventoryRepository(
            partDao = get(),
            consumptionDao = get(),
            fakeApiService = get()
        )
    }
}

val utilModule = module {
    single { NetworkMonitor(androidContext()) }
}
