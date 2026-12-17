package com.akhilav.nutrilens.data.remote.model

import com.akhilav.nutrilens.utils.parser.NutritionLabelData

data class FirestoreNutritionData(
    val servingSize:String? = null,
    val per100g: Map<String, Double?> = emptyMap(),
    val perServing: Map<String, Double?> = emptyMap(),
    val rda: Map<String, String?> = emptyMap(),

    val labelRows: List<NutritionLabelData> = emptyList()
)
