package com.DigitalConvenienceTool.warrantytrack.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val purchaseDate: Long,
    val expiryDate: Long,
    val vendor: String?,
    val price: Double?,
    val notes: String?,
    val photoUri: String?, // TODO: image support later
    val receiptNumber: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
