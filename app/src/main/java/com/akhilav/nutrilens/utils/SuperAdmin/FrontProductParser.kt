package com.akhilav.nutrilens.utils.SuperAdmin

import com.akhilav.nutrilens.utils.parser.IngredientTextLine


data class FrontProductData(
    val productName: String?,
    val brand: String?
)

object FrontProductParser {

    private val ignoredMarkers = listOf(
        "BEST BEFORE",
        "MRP",
        "PRICE",
        "NET WEIGHT",
        "NET QTY",
        "MANUFACTURED BY",
        "MANUFACTURED FOR",
        "MARKETED BY",
        "MANUFACTURER",
        "INGREDIENTS",
        "NUTRITION",
        "ALLERGEN",
        "FSSAI",
        "CUSTOMER CARE",
        "TOLL FREE",
        "WWW.",
        "HTTP",
        "PRODUCT OF",
        "COUNTRY OF ORIGIN"
    )

    fun parse(lines: List<IngredientTextLine>): FrontProductData? {

        lines.sortedBy { it.top }.forEachIndexed { index, line ->
        }

        val cleanedLines = lines
            .sortedBy { it.top }
            .map { it.text.trim() }
            .filter { it.isNotBlank() }
            .filterNot { line ->
                val upper = line.uppercase()

                ignoredMarkers.any { upper.contains(it) } ||
                        line.matches(Regex("""^[₹$]?\s*[\d,.]+$""")) ||
                        line.matches(Regex("""^\d+(\.\d+)?\s*(G|KG|ML|L)$""", RegexOption.IGNORE_CASE))
            }

        if (cleanedLines.isEmpty()) return null

        // Temporary conservative extraction:
        // Keep the first eligible line as the product name.
        val productName = if (cleanedLines.size > 1) {
            cleanedLines.firstOrNull()
        } else {
            null
        }

        val brand = if (cleanedLines.size == 1) {
            cleanedLines.firstOrNull()
        } else {
            null
        }
        return FrontProductData(
            productName = productName,
            brand = brand
        )
    }
}
