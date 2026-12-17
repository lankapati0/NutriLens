package com.akhilav.nutrilens.utils.parser


object IngredientLabelParser {

    private val packagingMarkers = listOf(
        "MANUFACTURER AND MARKETED BY",
        "MARKETED BY","NUTONALIMFORMATION",
        "MANUFACTURER BY",
        "AFTER OPENING",
        "STORE IN A COOL",
        "STORE IN COOL",
        "STORE IN A DRY",
        "STORE IN COOL AND DRY",
        "KEEP IN A COOL",
        "KEEP IN A DRY",
        "AIRTIGHT CONTAINER",
        "TRANSFER CONTENTS",
        "REFRIGERATE AFTER OPENING",
        "CONSUME WITHIN",
        "MANUFACTURED BY",
        "MANUFACTURED FOR",
        "MANUFACTURING DATE",
        "MFG DATE",
        "MFG BY",
        "PACKED BY",
        "MARKETED BY",
        "BEST BEFORE",
        "USE BY",
        "EXPIRY DATE",
        "EXPIRATION DATE",
        "FSSAI",
        "LIC NO",
        "LICENSE NO",
        "CUSTOMER CARE",
        "TOLL FREE",
        "STORE IN",
        "STORAGE",
        "GUARANTEE",
        "QUALITY ASSURANCE",
        "NET WEIGHT",
        "BATCH NO",
        "BATCH NUMBER",
        "MRP",
        "PRICE",
        "PRICE",
        "INGREDIENTS MAY VARY",
        "NUTRITION FACTS",
        "NUTRITION INFORMATION",
        "NUTRITIONAL INFORMATION",
        "ALLERGEN INFORMATION",
        "ALLERGEN WARNING",
        "ALLERGY ADVICE",
        "PREPARED IN",
        "COUNTRY OF ORIGIN",
        "PRODUCT OF",
        "IMPORTER",
        "PACKAGED FOR",
        "CONTACT",
        "WEBSITE",
        "WWW.",
        "MONTHS FROM MANUFACTURE",
        "MONTHS EROM MANUFACTURE",
        "EROM MANUFACTURE"
    )

    private fun findPackagingStart(text: String): Int {
        val upperText = text.uppercase()

        return packagingMarkers
            .map { upperText.indexOf(it) }
            .filter { it >= 0 }
            .minOrNull() ?: text.length
    }

    fun parse(
        lines: List<IngredientTextLine>
    ): IngredientLabelData? {

        val fullText = lines
            .sortedBy { it.top }
            .filterNot { line ->
                val value = line.text.trim().lowercase()

                value.matches(
                    Regex("""^[a-z0-9_-]{5,}\.? (jpg|jpeg|png|webp)$""")
                ) ||
                        value.matches(
                            Regex("""^[a-z0-9_-]{5,}\.?(jpg|jpeg|png|webp)$""")
                        ) ||
                        value in listOf(
                    "open with",
                    "com"
                )
            }
            .joinToString("\n") { it.text }
            .replace(Regex("[ \t]+"), " ")
            .trim()

        val upperText = fullText.uppercase()

        val ingredientsHeader = listOf(
            "INGREDIENTS", "NGREDIENTS", "INGREDNENTS", "NGREDNENTS"
        ).firstOrNull {
            upperText.contains(it)
        }

        val ingredientsStart = ingredientsHeader?.let {
            upperText.indexOf(it)
        } ?: -1

        if (ingredientsStart == -1) return null

        val contentStart = ingredientsStart +
                (ingredientsHeader?.length ?: 0)

        val mayContainStart = upperText.indexOf("MAY CONTAIN", contentStart)

        val containsStart = generateSequence(
            upperText.indexOf("CONTAINS", contentStart)
        ) { previous ->
            upperText.indexOf("CONTAINS", previous + "CONTAINS".length)
        }.firstOrNull { index ->
            !upperText.startsWith("MAY CONTAIN", index - 4) &&
                    !upperText.startsWith(
                        "CONTAINS PERMITTED NATURAL COLOUR",
                        index
                    )
        } ?: -1

        val nextSectionMarkers = listOf(
            "NUTRITION FACTS",
            "ALLERGEN ADVICE",
            "NUTRITION INFORMATION",
            "NUTRITIONAL INFORMATION",
            "ALLERGEN INFORMATION",
            "ALLERGEN WARNING",
            "ALLERGY ADVICE",
            "STORAGE INSTRUCTIONS",
            "DIRECTIONS FOR USE",
            "PREPARATION INSTRUCTIONS"
        )

        val nextSectionStart = nextSectionMarkers
            .map { upperText.indexOf(it, contentStart) }
            .filter { it >= 0 }
            .minOrNull() ?: -1


        val packagingStart = findPackagingStart(
            fullText.substring(contentStart)
        ) + contentStart

        val boundaries = listOf(
            containsStart,
            mayContainStart,
            nextSectionStart,
            packagingStart
        ).filter {
            it >= contentStart
        }

        val ingredientsEnd = boundaries.minOrNull()
            ?: fullText.length

        val ingredientsRaw = fullText
            .substring(contentStart, ingredientsEnd)
            .trim()
            .trimStart(':', '-', ' ')
            .trimEnd('.', ':', ';')

        val ingredients = buildList {
            val current = StringBuilder()
            var parenthesisDepth = 0

            ingredientsRaw.forEach { character ->
                when (character) {
                    '(' -> {
                        parenthesisDepth++
                        current.append(character)
                    }

                    ')' -> {
                        parenthesisDepth =
                            (parenthesisDepth - 1).coerceAtLeast(0)
                        current.append(character)
                    }

                    ',' -> {
                        if (parenthesisDepth == 0) {
                            if (current.isNotBlank()) {
                                add(current.toString().trim())
                            }
                            current.clear()
                        } else {
                            current.append(character)
                        }
                    }
                    else -> current.append(character)
                }
            }

            if (current.isNotBlank()) {
                add(current.toString().trim())
            }
        }.joinToString("\n")

        fun extractStatement(
            start: Int,
            nextStart: Int
        ): String? {
            if (start < 0 || start >= fullText.length) {
                return null
            }

            val end = listOf(
                nextStart,
                packagingStart,
                fullText.length
            ).filter {
                it > start
            }.minOrNull() ?: fullText.length

            return fullText
                .substring(start, end)
                .trim()
                .takeIf { it.isNotBlank() }
        }

        val containsStatement = extractStatement(
            containsStart,
            if(mayContainStart > containsStart) mayContainStart else -1
        )

        val mayContainStatement = extractStatement(
            mayContainStart,
            -1
        )
        fun correctAllergenOcr(text: String?): String? {
            return text
                ?.replace(Regex("\\bSOIDS\\b", RegexOption.IGNORE_CASE), "SOLIDS")
                ?.trim()
        }


        if (
            ingredients.isBlank() &&
            containsStatement == null &&
            mayContainStatement == null
        ) {
            return null
        }

        return IngredientLabelData(
            ingredientsText = ingredients,
            containsStatement = correctAllergenOcr(containsStatement),
            mayContainStatement = correctAllergenOcr(mayContainStatement),
        )
    }
}
