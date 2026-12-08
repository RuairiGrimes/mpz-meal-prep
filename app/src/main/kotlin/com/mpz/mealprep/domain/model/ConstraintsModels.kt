package com.mpz.mealprep.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ServingTemperature(val label: String, val subtitle: String) {
  COLD("Cold", "Salad / No-Reheat"),
  HOT("Hot", "Microwaveable / Reheatable"),
}

@Serializable
enum class FreezerPreference(val label: String, val shortLabel: String) {
  MUST_BE_FREEZABLE("Must be Freezable", "Freezable"),
  FRIDGE_FRESH_ONLY("Fridge / Fresh Only", "Fresh"),
  ANY("Any Storage", "Any"),
}

enum class CyclicalPreset(
  val title: String,
  val subtitle: String,
  val mealCount: Int,
  val targetProteinG: Int,
  val temperature: ServingTemperature,
  val freezerPreference: FreezerPreference,
  val maxCostPerMealPence: Int,
  val maxCookMinutes: Int,
  val extras: Set<String>,
) {
  WEEKDAY_HIGH_PROTEIN_LUNCHES(
    title = "Weekday Lunches",
    subtitle = "5 high-protein work lunches; keep dinners flexible",
    mealCount = 5,
    targetProteinG = 60,
    temperature = ServingTemperature.HOT,
    freezerPreference = FreezerPreference.ANY,
    maxCostPerMealPence = 350,
    maxCookMinutes = 45,
    extras = setOf(BuiltInExtraIds.HIGH_PROTEIN_DENSITY, BuiltInExtraIds.FIBRE_BOOST),
  ),
  FULL_WEEK_FREEZER_BATCH(
    title = "Full Week Batch",
    subtitle = "7 freezable high-protein tubs ready all week",
    mealCount = 7,
    targetProteinG = 55,
    temperature = ServingTemperature.HOT,
    freezerPreference = FreezerPreference.MUST_BE_FREEZABLE,
    maxCostPerMealPence = 300,
    maxCookMinutes = 60,
    extras = setOf(BuiltInExtraIds.VEGGIE_BOOST),
  ),
  NO_REHEAT_FRESH_SALADS(
    title = "Fresh Cold Prep",
    subtitle = "4 crisp no-reheat bowls for desk or travel days",
    mealCount = 4,
    targetProteinG = 45,
    temperature = ServingTemperature.COLD,
    freezerPreference = FreezerPreference.FRIDGE_FRESH_ONLY,
    maxCostPerMealPence = 375,
    maxCookMinutes = 25,
    extras = setOf(BuiltInExtraIds.HIGH_SATIETY_VOLUME, BuiltInExtraIds.LOW_GLYCEMIC),
  ),
  HIGH_PROTEIN_CUT(
    title = "90g Protein Power",
    subtitle = "5 ultra-high-protein portions with lean blending",
    mealCount = 5,
    targetProteinG = 90,
    temperature = ServingTemperature.HOT,
    freezerPreference = FreezerPreference.ANY,
    maxCostPerMealPence = 450,
    maxCookMinutes = 40,
    extras = setOf(BuiltInExtraIds.LEAN_LOW_FAT, BuiltInExtraIds.HIGH_PROTEIN_DENSITY),
  ),
}

@Serializable
data class MealConstraints(
  val mealCount: Int = 5,
  val targetProteinG: Int = 55,
  val servingTemperature: ServingTemperature = ServingTemperature.HOT,
  val freezerPreference: FreezerPreference = FreezerPreference.ANY,
  val maxCostPerMealPence: Int = 350,
  val maxCookMinutes: Int = 45,
  val selectedExtras: Set<String> = emptySet(),
  val excludedIngredientIds: Set<String> = emptySet(),
  val excludedTags: Set<String> = setOf("tuna"),
  val preferredSupermarket: Supermarket = Supermarket.TESCO,
) {
  fun normalized(): MealConstraints =
    copy(
      mealCount = mealCount.coerceIn(MIN_MEAL_COUNT, MAX_MEAL_COUNT),
      targetProteinG = targetProteinG.coerceIn(MIN_PROTEIN_G, MAX_PROTEIN_G),
      maxCostPerMealPence = maxCostPerMealPence.coerceIn(MIN_COST_PENCE, MAX_COST_PENCE),
      maxCookMinutes = maxCookMinutes.coerceIn(MIN_COOK_MINUTES, MAX_COOK_MINUTES),
    )

  companion object {
    const val MIN_MEAL_COUNT = 1
    const val MAX_MEAL_COUNT = 8
    const val MIN_PROTEIN_G = 20
    const val MAX_PROTEIN_G = 100
    const val MIN_COST_PENCE = 100
    const val MAX_COST_PENCE = 600
    const val MIN_COOK_MINUTES = 10
    const val MAX_COOK_MINUTES = 120
  }
}
