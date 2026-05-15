package com.example.gandha_siri.utils

import kotlin.math.roundToInt

object MaturityCalculator {
    const val TARGET_GIRTH_CM = 60f
    const val ANNUAL_GROWTH_RATE_CM = 1.5f
    const val TARGET_AGE_YEARS = 15

    fun estimatedAgeYears(girthCm: Float): Int {
        return (girthCm / ANNUAL_GROWTH_RATE_CM).roundToInt().coerceAtLeast(0)
    }

    fun yearsToMaturity(girthCm: Float): Int {
        if (girthCm >= TARGET_GIRTH_CM) return 0
        return ((TARGET_GIRTH_CM - girthCm) / ANNUAL_GROWTH_RATE_CM).roundToInt().coerceAtLeast(0)
    }

    fun readablePrediction(girthCm: Float): String {
        val yearsLeft = yearsToMaturity(girthCm)
        return if (yearsLeft <= 0) {
            "Girth reached target! Heartwood is mature; prepare legal inspection before harvest."
        } else {
            "Formula: (Target $TARGET_GIRTH_CM - Current $girthCm) / $ANNUAL_GROWTH_RATE_CM cm/year\nEstimated time to commercial maturity: ~$yearsLeft years."
        }
    }

    fun heartwoodPercent(girthCm: Float): Int {
        return heartwoodPercent(girthCm, estimatedAgeYears(girthCm))
    }

    fun heartwoodPercent(girthCm: Float, ageYears: Int): Int {
        val girthScore = (girthCm / TARGET_GIRTH_CM).coerceIn(0f, 1f)
        val ageScore = (ageYears.toFloat() / TARGET_AGE_YEARS).coerceIn(0f, 1f)
        return ((girthScore * 0.65f + ageScore * 0.35f) * 100f)
            .roundToInt()
            .coerceIn(0, 100)
    }

    fun readablePrediction(girthCm: Float, ageYears: Int): String {
        val girthYearsLeft = yearsToMaturity(girthCm)
        val ageYearsLeft = (TARGET_AGE_YEARS - ageYears).coerceAtLeast(0)
        val yearsLeft = maxOf(girthYearsLeft, ageYearsLeft)
        return if (yearsLeft <= 0) {
            "Girth and age have reached the target range. Prepare records for legal inspection before harvest."
        } else {
            "Formula: 65% girth progress + 35% age progress.\nEstimated time to commercial maturity: ~$yearsLeft years."
        }
    }
}
