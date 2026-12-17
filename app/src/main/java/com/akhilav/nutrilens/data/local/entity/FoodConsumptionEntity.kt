package com.akhilav.nutrilens.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "food_consumption", indices = [
    Index(value = ["healthConnectRecordId"], unique = true)
])
data class FoodConsumptionEntity(
    @PrimaryKey(autoGenerate = true)
    val id:Long = 0,
    val barcode:String? = null,
    val productName:String,
    val categories: String? = null,
    val quantityGrams: Double,
    val calories: Double?,
    val protein: Double?,
    val carbohydrates: Double?,
    val fat: Double?,
    val vitaminA:Double?= null,
    val vitaminC: Double? = null,
    val vitaminD: Double? = null,
    val vitaminB12: Double? = null,
    val calcium: Double? = null,
    val iron: Double? = null,
    val potassium: Double? = null,
    val magnesium: Double? = null,
    val zinc: Double? = null,
    val mealType: String = "Other",
    val consumedAt: Long = System.currentTimeMillis(),
    val healthConnectRecordId: String? = null,
    @ColumnInfo(defaultValue = "'NOT_TRACKED'")
    val healthConnectSyncStatus: String = "PENDING",
    @ColumnInfo(defaultValue = "''")
    val healthConnectClientRecordId: String = UUID.randomUUID().toString()
)