package com.mpz.mealprep.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ConstraintSeverity {
  INFO,
  WARNING,
}

@Serializable
data class ConstraintFitNote(
  val code: String,
  val message: String,
  val severity: ConstraintSeverity = ConstraintSeverity.WARNING,
)

@Serializable
data class MealArchetype(
  val id: String,
  val titlePrefix: String,
  val cuisineProfile: String,
  val description: String,
  val coldOk: Boolean,
  val hotOk: Boolean,
  val freezerOk: Boolean,
  val compatibleFlavorTags: Set<String>,
  val preferredFlavorIds: Set<String>,
  val baseCookOverheadMinutes: Int,
  val cookingMethodSummary: String,
  val storageGuidance: String,
  val reheatGuidance: String,
  val freezeGuidance: String,
)

@Serializable
data class MealComponent(
  val ingredient: Ingredient,
  val gramsPerMeal: Int,
  val isSecondaryProteinBooster: Boolean = false,
) {
  val perMealMacros: Macros
    get() = ingredient.macrosForGrams(gramsPerMeal)

  fun batchGrams(mealCount: Int): Int = gramsPerMeal * mealCount
}

@Serializable
data class GeneratedMeal(
  val id: String,
  val name: String,
  val archetype: MealArchetype,
  val primaryProtein: MealComponent,
  val secondaryProtein: MealComponent? = null,
  val carb: MealComponent,
  val vegetable: MealComponent,
  val flavorBase: MealComponent,
  val perMealMacros: Macros,
  val batchMacros: Macros,
  val mealCount: Int,
  val targetProteinG: Int,
  val estimatedCookMinutes: Int,
  val coldOk: Boolean,
  val hotOk: Boolean,
  val freezerOk: Boolean,
  val supermarket: Supermarket,
  val estimatedCostPerMealPence: Int,
  val estimatedBasketTotalPence: Int,
  val storeComparisons: List<StoreCostComparison>,
  val constraintFitNotes: List<ConstraintFitNote> = emptyList(),
  val matchedExtras: Set<String> = emptySet(),
  val score: Double = 0.0,
) {
  val allComponents: List<MealComponent>
    get() = listOfNotNull(primaryProtein, secondaryProtein, carb, vegetable, flavorBase)

  val fingerprint: String
    get() = listOf(
      archetype.id,
      primaryProtein.ingredient.id,
      carb.ingredient.id,
      vegetable.ingredient.id,
      flavorBase.ingredient.id,
    ).joinToString("|")

  val totalGramsPerMeal: Int
    get() = allComponents.sumOf { it.gramsPerMeal }
}

@Serializable
data class BatchRecipe(
  val id: String,
  val mealName: String,
  val cuisineProfile: String,
  val mealCount: Int,
  val targetProteinG: Int,
  val servingTemperature: ServingTemperature,
  val freezerOk: Boolean,
  val estimatedCookMinutes: Int,
  val perMealMacros: Macros,
  val batchMacros: Macros,
  val components: List<MealComponent>,
  val prepSteps: List<String>,
  val storageGuidance: String,
  val reheatGuidance: String,
  val freezeGuidance: String,
  val constraintFitNotes: List<ConstraintFitNote>,
  val userNotes: String = "",
)

data class SwapCandidate(
  val ingredient: Ingredient,
  val isCurrent: Boolean,
  val projectedCostPerMealPence: Int,
  val costDeltaPence: Int,
  val projectedCookMinutes: Int,
  val breaksFreezerConstraint: Boolean,
  val breaksTemperatureConstraint: Boolean,
  val breaksBudgetConstraint: Boolean,
  val previewNote: String?,
)
