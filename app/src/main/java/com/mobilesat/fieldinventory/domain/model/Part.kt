package com.mobilesat.fieldinventory.domain.model

data class Part(
    val id: Long,
    val sku: String,
    val name: String,
    val quantity: Int,
    val updatedAt: Long
)
