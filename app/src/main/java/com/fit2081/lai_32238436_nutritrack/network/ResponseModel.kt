package com.fit2081.lai_32238436_nutritrack.network

data class ResponseModel(
    var name: String,
    var id: Int,
    var family: String,
    var order: String,
    var genus: String,
    var nutritions: Nutritions,
)

data class Nutritions(
    val calories: Double,
    val fat: Double,
    val sugar: Double,
    val carbohydrates: Double,
    val protein: Double
)