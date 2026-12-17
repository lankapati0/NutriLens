package com.akhilav.nutrilens.data.recommendation

data class IndianFoodRecommendation(
    val name: String,
    val description: String,
    val dietTypes: Set<String>,
    val glutenFree: Boolean,
    val dairyFree: Boolean,
    val proteinRich: Boolean
)

object IndianFoodCatalog{
    val foods = listOf(

        // Vegan foods
        IndianFoodRecommendation(
            name = "Moong Dal Chilla",
            description = "Protein-rich savoury pancakes made with moong dal.",
            dietTypes = setOf("VEGAN", "VEGETARIAN", "EGGETARIAN", "NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = true,
            proteinRich = true
        ),

        IndianFoodRecommendation(
            name = "Rajma",
            description = "Kidney bean curry served with rice.",
            dietTypes = setOf("VEGAN", "VEGETARIAN", "EGGETARIAN", "NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = true,
            proteinRich = true
        ),

        IndianFoodRecommendation(
            name = "Chana Masala",
            description = "Chickpea curry rich in plant protein.",
            dietTypes = setOf("VEGAN", "VEGETARIAN", "EGGETARIAN", "NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = true,
            proteinRich = true
        ),

        IndianFoodRecommendation(
            name = "Tofu Bhurji",
            description = "Indian-style scrambled tofu with vegetables and spices.",
            dietTypes = setOf("VEGAN", "VEGETARIAN", "EGGETARIAN", "NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = true,
            proteinRich = true
        ),

        // Vegetarian foods
        IndianFoodRecommendation(
            name = "Paneer Bhurji",
            description = "Crumbled paneer cooked with tomatoes and spices.",
            dietTypes = setOf("VEGETARIAN", "EGGETARIAN", "NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = false,
            proteinRich = true
        ),

        IndianFoodRecommendation(
            name = "Curd",
            description = "A simple source of protein and calcium.",
            dietTypes = setOf("VEGETARIAN", "EGGETARIAN", "NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = false,
            proteinRich = true
        ),

        // Eggetarian foods
        IndianFoodRecommendation(
            name = "Egg Bhurji",
            description = "Indian-style scrambled eggs with onions and tomatoes.",
            dietTypes = setOf("EGGETARIAN", "NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = true,
            proteinRich = true
        ),

        IndianFoodRecommendation(
            name = "Boiled Eggs",
            description = "A convenient source of high-quality protein.",
            dietTypes = setOf("EGGETARIAN", "NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = true,
            proteinRich = true
        ),

        // Non-vegetarian foods
        IndianFoodRecommendation(
            name = "Grilled Chicken",
            description = "Protein-rich chicken prepared with Indian spices.",
            dietTypes = setOf("NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = true,
            proteinRich = true
        ),

        IndianFoodRecommendation(
            name = "Fish Curry",
            description = "Indian-style fish curry served with rice.",
            dietTypes = setOf("NON_VEGETARIAN"),
            glutenFree = true,
            dairyFree = true,
            proteinRich = true
        )
    )
}