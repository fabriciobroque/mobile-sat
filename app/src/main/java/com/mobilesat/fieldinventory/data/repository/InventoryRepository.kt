package com.mobilesat.fieldinventory.data.repository

import com.mobilesat.fieldinventory.data.local.dao.ConsumptionDao
import com.mobilesat.fieldinventory.data.local.dao.PartDao
import com.mobilesat.fieldinventory.data.local.entity.ConsumptionEntity
import com.mobilesat.fieldinventory.data.local.entity.PartEntity
import com.mobilesat.fieldinventory.data.remote.FakeApiService
import com.mobilesat.fieldinventory.domain.model.Part
import com.mobilesat.fieldinventory.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class InventoryRepository(
    private val partDao: PartDao,
    private val consumptionDao: ConsumptionDao,
    private val fakeApiService: FakeApiService
) {

    fun getAllParts(): Flow<List<Part>> =
        partDao.getAllParts().map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun getPartById(partId: Long): Part? =
        partDao.getPartById(partId)?.toDomain()

    suspend fun registerConsumption(partId: Long, quantityUsed: Int): Result<Unit> {
        val part = partDao.getPartById(partId) ?: return Result.failure(IllegalArgumentException("Peça não encontrada"))
        if (quantityUsed <= 0) return Result.failure(IllegalArgumentException("Quantidade deve ser maior que zero"))
        if (quantityUsed > part.quantity) return Result.failure(IllegalArgumentException("Quantidade insuficiente em estoque"))

        val updatedPart = part.copy(
            quantity = part.quantity - quantityUsed,
            updatedAt = System.currentTimeMillis()
        )
        partDao.updatePart(updatedPart)

        val consumption = ConsumptionEntity(
            partId = partId,
            quantityUsed = quantityUsed,
            createdAt = System.currentTimeMillis(),
            syncStatus = SyncStatus.PENDING.name
        )
        consumptionDao.insertConsumption(consumption)

        return Result.success(Unit)
    }

    fun getPendingConsumptionCount(): Flow<Int> =
        consumptionDao.getPendingCount()

    fun getAllConsumptions(): Flow<List<ConsumptionEntity>> =
        consumptionDao.getAllConsumptions()

    suspend fun getPendingConsumptions(): List<ConsumptionEntity> =
        consumptionDao.getPendingConsumptions()

    suspend fun syncPendingConsumptions(): SyncResult {
        val pending = consumptionDao.getPendingConsumptions()
        var synced = 0
        var failed = 0

        for (consumption in pending) {
            val result = fakeApiService.syncConsumption(
                partId = consumption.partId,
                quantityUsed = consumption.quantityUsed,
                createdAt = consumption.createdAt,
                localId = consumption.id
            )
            if (result.isSuccess) {
                consumptionDao.updateConsumption(
                    consumption.copy(
                        syncStatus = SyncStatus.SYNCED.name,
                        remoteId = result.getOrNull()
                    )
                )
                synced++
            } else {
                consumptionDao.updateConsumption(
                    consumption.copy(syncStatus = SyncStatus.FAILED.name)
                )
                failed++
            }
        }

        return SyncResult(synced = synced, failed = failed)
    }

    suspend fun getPartCount(): Int = partDao.getPartCount()

    suspend fun seedPartsIfEmpty(parts: List<PartEntity>) {
        if (partDao.getPartCount() == 0) {
            partDao.insertParts(parts)
        }
    }

    data class SyncResult(val synced: Int, val failed: Int)
}

private fun PartEntity.toDomain() = Part(
    id = id,
    sku = sku,
    name = name,
    quantity = quantity,
    updatedAt = updatedAt
)
