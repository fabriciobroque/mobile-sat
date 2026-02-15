package com.mobilesat.fieldinventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parts")
data class PartEntity(
    @PrimaryKey
    val id: Long,
    val sku: String,
    val name: String,
    val quantity: Int,
    val updatedAt: Long
)
