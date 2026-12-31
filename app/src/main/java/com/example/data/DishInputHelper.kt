package com.example.data

import java.text.Normalizer

object DishInputHelper {

    private val whitespaceRegex = Regex("[\\s\\u00A0\\u3000]+")
    private val zeroWidthRegex = Regex("[\\u200B\\u200C\\u200D\\uFEFF]")
    private val combiningMarksRegex = Regex("\\p{M}+")

    /**
     * Trims leading/trailing whitespace, removes invisible zero-width characters,
     * and collapses repeated spaces (including full-width spaces) into a single ASCII space.
     */
    fun normalizeDishInput(raw: String): String {
        return raw
            .replace(zeroWidthRegex, "")
            .replace(whitespaceRegex, " ")
            .trim()
    }

    /**
     * Rejects empty, whitespace-only, or punctuation/symbol-only inputs.
     * Allows Unicode letters (CJK, Hangul, Thai, Vietnamese, Japanese, Latin, etc.) and digits.
     */
    fun isMeaningfulDishInput(raw: String): Boolean {
        val normalized = normalizeDishInput(raw)
        return normalized.any { it.isLetterOrDigit() }
    }

    /**
     * Normalizes text for loose equality checks (case-insensitive, diacritics folded,
     * Vietnamese d-stroke mapped to 'd').
     */
    private fun foldForComparison(value: String): String {
        val normalized = normalizeDishInput(value)
            .lowercase()
            .replace('đ', 'd')
        val decomposed = Normalizer.normalize(normalized, Normalizer.Form.NFD)
        return decomposed.replace(combiningMarksRegex, "")
    }

    /**
     * Preserves the AI-corrected meal title instead of overwriting it with the user's raw typo.
     * When the typed input differs meaningfully from both the corrected title and originalName,
     * transparently appends a short note so the user knows what was inferred.
     */
    fun resolveAnalyzedDishDraft(
        rawInput: String,
        draft: MealAnalysisDraft,
        isEnglish: Boolean = false
    ): MealAnalysisDraft {
        val normalizedInput = normalizeDishInput(rawInput)
        val correctedTitle = normalizeDishInput(draft.title).ifBlank { normalizedInput }
        val normalizedOriginal = normalizeDishInput(draft.originalName)

        val foldedInput = foldForComparison(normalizedInput)
        val matchesTitle = foldedInput == foldForComparison(correctedTitle)
        val matchesOriginal = normalizedOriginal.isNotBlank() &&
            foldedInput == foldForComparison(normalizedOriginal)

        val shouldAnnotate = normalizedInput.isNotBlank() &&
            !matchesTitle &&
            !matchesOriginal &&
            !draft.notes.contains(normalizedInput, ignoreCase = true)

        val resolvedNotes = if (shouldAnnotate) {
            val correctionNote = if (isEnglish) {
                "Interpreted \"$normalizedInput\" as \"$correctedTitle\". Edit the title if needed."
            } else {
                "已依輸入「$normalizedInput」推測為「$correctedTitle」，如不符可直接修改。"
            }
            if (draft.notes.isBlank()) correctionNote else "$correctionNote\n${draft.notes.trim()}"
        } else {
            draft.notes
        }

        return draft.copy(
            title = correctedTitle,
            notes = resolvedNotes
        )
    }
}
