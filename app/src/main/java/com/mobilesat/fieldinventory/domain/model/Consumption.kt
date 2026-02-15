package com.mobilesat.fieldinventory.domain.model

data class Consumption(
    val id: Long,
    val partId: Long,
    val quantityUsed: Int,
    val createdAt: Long,
    val syncStatus: SyncStatus,
    val remoteId: String?
)

enum class SyncStatus {
    PENDING,
    SYNCED,
    FAILED
}
