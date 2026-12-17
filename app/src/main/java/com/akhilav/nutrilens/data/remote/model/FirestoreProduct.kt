package com.akhilav.nutrilens.data.remote.model

import com.akhilav.nutrilens.utils.parser.IngredientLabelData
import com.google.firebase.Timestamp

data class FirestoreProduct(
    val productId: String= "",
    val barcode: String? = null,
    val normalizedBarcode: String? = null,

    val productName: String = "",
    val brand: String? = null,
    val description: String? = null,
    val categories: List<String> = emptyList(),
    val imageUrl: String? = null,

    val ingredients: IngredientLabelData? = null,
    val nutrition: FirestoreNutritionData? = null,

    val allergens: List<String> = emptyList(),
    val additives: List<String> = emptyList(),

    val source: String = "NUTRILENS",
    val status: String = "DRAFT",

    val schemaVersion: Int = 1,

    val createdBy: String = "",
    val updatedBy: String = "",

    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
