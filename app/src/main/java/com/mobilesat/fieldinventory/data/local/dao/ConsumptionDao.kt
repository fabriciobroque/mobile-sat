package com.mobilesat.fieldinventory.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mobilesat.fieldinventory.data.local.entity.ConsumptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConsumptionDao {

    @Query("SELECT * FROM consumptions ORDER BY createdAt DESC")
    fun getAllConsumptions(): Flow<List<ConsumptionEntity>>

    @Query("SELECT * FROM consumptions WHERE syncStatus = :status")
    suspend fun getConsumptionsByStatus(status: String): List<ConsumptionEntity>

    @Query("SELECT * FROM consumptions WHERE syncStatus = 'PENDING'")
    suspend fun getPendingConsumptions(): List<ConsumptionEntity>

    @Query("SELECT COUNT(*) FROM consumptions WHERE syncStatus = 'PENDING'")
    fun getPendingCount(): Flow<Int>

    @Insert
    suspend fun insertConsumption(consumption: ConsumptionEntity): Long

    @Update
    suspend fun updateConsumption(consumption: ConsumptionEntity)

    @Query("SELECT * FROM consumptions WHERE id = :id")
    suspend fun getConsumptionById(id: Long): ConsumptionEntity?
}
