package com.mobilesat.fieldinventory.data.remote

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Fake API service para simular envio de consumos ao servidor.
 * Simula delay de rede e retorno de sucesso.
 */
class FakeApiService {

    suspend fun syncConsumption(
        partId: Long,
        quantityUsed: Int,
        createdAt: Long,
        localId: Long
    ): Result<String> {
        return try {
            delay(500) // Simula latência de rede
            Result.success("remote_${localId}_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun syncConsumptionFlow(
        partId: Long,
        quantityUsed: Int,
        createdAt: Long,
        localId: Long
    ): Flow<Result<String>> = flow {
        emit(Result.runCatching {
            delay(500)
            "remote_${localId}_${System.currentTimeMillis()}"
        })
    }
}
