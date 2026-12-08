package com.mpz.mealprep.domain.model

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
enum class IngredientRole(val label: String) {
  PROTEIN("Protein Source"),
  CARB("Carb Source"),
  VEGETABLE("Vegetable Source"),
  FLAVOR_FAT("Flavor & Sauce / Fat Base"),
}

@Serializable
enum class AisleCategory(val label: String, val sortOrder: Int) {
  MEAT_FISH_ALT("Meat, Fish & Plant Protein", 1),
  PRODUCE("Fresh Fruit & Veg", 2),
  DAIRY_EGGS("Dairy & Eggs", 3),
  CUPBOARD_GRAINS("Rice, Grains & Pulses", 4),
  SAUCES_SPICES("Sauces, Oils & Spices", 5),
  FROZEN_OTHER("Chilled & Other", 6),
}

@Serializable
enum class GlycemicTier(val label: String) {
  LOW("Low GI"),
  MEDIUM("Medium GI"),
  HIGH("High GI"),
}

@Serializable
data class Macros(
  val proteinG: Double,
  val carbsG: Double,
  val fatG: Double,
  val fiberG: Double,
  val kcal: Double,
) {
  operator fun plus(other: Macros): Macros =
    Macros(
      proteinG = proteinG + other.proteinG,
      carbsG = carbsG + other.carbsG,
      fatG = fatG + other.fatG,
      fiberG = fiberG + other.fiberG,
      kcal = kcal + other.kcal,
    )

  operator fun times(multiplier: Int): Macros =
    Macros(
      proteinG = proteinG * multiplier,
      carbsG = carbsG * multiplier,
      fatG = fatG * multiplier,
      fiberG = fiberG * multiplier,
      kcal = kcal * multiplier,
    )

  val proteinDensityRatio: Double
    get() = if (kcal <= 0.0) 0.0 else (proteinG * 4.0) / kcal

  fun rounded(): Macros =
    Macros(
      proteinG = (proteinG * 10.0).roundToInt() / 10.0,
      carbsG = (carbsG * 10.0).roundToInt() / 10.0,
      fatG = (fatG * 10.0).roundToInt() / 10.0,
      fiberG = (fiberG * 10.0).roundToInt() / 10.0,
      kcal = kcal.roundToInt().toDouble(),
    )

  companion object {
    val ZERO = Macros(0.0, 0.0, 0.0, 0.0, 0.0)
  }
}

@Serializable
data class Ingredient(
  val id: String,
  val name: String,
  val role: IngredientRole,
  val aisle: AisleCategory,
  val proteinPer100g: Double,
  val carbsPer100g: Double,
  val fatPer100g: Double,
  val fiberPer100g: Double,
  val kcalPer100g: Double,
  val minGramsPerMeal: Int,
  val defaultGramsPerMeal: Int,
  val maxGramsPerMeal: Int,
  val roundingStepG: Int = 5,
  val isTuna: Boolean = false,
  val exclusionTags: Set<String> = emptySet(),
  val coldOk: Boolean = true,
  val hotOk: Boolean = true,
  val freezerOk: Boolean = true,
  val glycemicTier: GlycemicTier = GlycemicTier.LOW,
  val prepMinutes: Int = 3,
  val cookMinutes: Int = 10,
  val flavorTags: Set<String> = emptySet(),
  val canBeSecondaryProteinBooster: Boolean = false,
  val unitHint: String? = null,
) {
  fun macrosForGrams(grams: Int): Macros {
    val factor = grams / 100.0
    return Macros(
      proteinG = proteinPer100g * factor,
      carbsG = carbsPer100g * factor,
      fatG = fatPer100g * factor,
      fiberG = fiberPer100g * factor,
      kcal = kcalPer100g * factor,
    )
  }

  fun isExcludedBy(excludedIngredientIds: Set<String>, excludedTags: Set<String>): Boolean {
    if (id in excludedIngredientIds) return true
    if (isTuna && "tuna" in excludedTags) return true
    return exclusionTags.any { it in excludedTags }
  }
}
