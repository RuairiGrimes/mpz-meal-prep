package com.mpz.mealprep.domain.engine

import com.mpz.mealprep.domain.model.FreezerPreference
import com.mpz.mealprep.domain.model.Ingredient
import com.mpz.mealprep.domain.model.Macros
import com.mpz.mealprep.domain.model.MealArchetype
import com.mpz.mealprep.domain.model.MealComponent
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.NutritionalExtrasRegistry
import com.mpz.mealprep.domain.model.PortionModifierMultipliers
import com.mpz.mealprep.domain.model.ServingTemperature
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

data class SolvedPortions(
  val primaryProtein: MealComponent,
  val secondaryProtein: MealComponent?,
  val carb: MealComponent,
  val vegetable: MealComponent,
  val flavorBase: MealComponent,
  val perMealMacros: Macros,
  val batchMacros: Macros,
  val estimatedCookMinutes: Int,
) {
  val allComponents: List<MealComponent>
    get() = listOfNotNull(primaryProtein, secondaryProtein, carb, vegetable, flavorBase)
}

class MacroPortionSolver(
  private val extrasRegistry: NutritionalExtrasRegistry,
) {

  fun filterEligibleBoosters(
    allIngredients: List<Ingredient>,
    constraints: MealConstraints,
    strictCompatibility: Boolean = true,
  ): List<Ingredient> =
    allIngredients.filter { candidate ->
      candidate.canBeSecondaryProteinBooster &&
        !candidate.isExcludedBy(constraints.excludedIngredientIds, constraints.excludedTags) &&
        (!strictCompatibility || matchesTempAndFreezer(candidate, constraints))
    }

  fun solve(
    archetype: MealArchetype,
    primaryProtein: Ingredient,
    carb: Ingredient,
    vegetable: Ingredient,
    flavorBase: Ingredient,
    constraints: MealConstraints,
    allIngredients: List<Ingredient>,
    strictSecondaryCompatibility: Boolean = true,
    preFilteredBoosters: List<Ingredient>? = null,
    preComputedMultipliers: PortionModifierMultipliers? = null,
  ): SolvedPortions {
    val normalized = constraints.normalized()
    val multipliers = preComputedMultipliers ?: extrasRegistry.combinedMultipliers(normalized.selectedExtras)

    // 1. Determine base portions for carb, vegetable, and flavor/fat base
    val carbG = scaleAndClamp(carb, multipliers.carbMultiplier)
    val vegG = scaleAndClamp(vegetable, multipliers.vegetableMultiplier)
    val flavorG = scaleAndClamp(flavorBase, multipliers.flavorFatMultiplier)

    val carbComponent = MealComponent(carb, carbG)
    val vegComponent = MealComponent(vegetable, vegG)
    val flavorComponent = MealComponent(flavorBase, flavorG)

    val baselineProteinG =
      carbComponent.perMealMacros.proteinG +
        vegComponent.perMealMacros.proteinG +
        flavorComponent.perMealMacros.proteinG

    // 2. Solve primary protein grams to hit targetProteinG within realistic portion bounds
    val targetProtein = normalized.targetProteinG.toDouble()
    val remainingForPrimary = (targetProtein - baselineProteinG).coerceAtLeast(0.0)
    var primaryG = solveGramsForProtein(primaryProtein, remainingForPrimary)

    val primaryProteinContributed = primaryProtein.macrosForGrams(primaryG).proteinG
    val shortfallAfterPrimary = targetProtein - (baselineProteinG + primaryProteinContributed)

    // 3. Automatically blend a compatible non-excluded secondary protein booster when pushing
    //    toward high targets (e.g. 75g–100g protein/meal) so portions stay practical and realistic.
    var secondaryComponent: MealComponent? = null
    if (shortfallAfterPrimary > 3.0) {
      val boosterPool = preFilteredBoosters
        ?: filterEligibleBoosters(allIngredients, normalized, strictSecondaryCompatibility)
      val booster = selectBestSecondaryBooster(
        primaryProtein = primaryProtein,
        archetype = archetype,
        boosterPool = boosterPool,
      )
      if (booster != null) {
        val boosterG = solveGramsForProtein(booster, shortfallAfterPrimary)
        secondaryComponent = MealComponent(
          ingredient = booster,
          gramsPerMeal = boosterG,
          isSecondaryProteinBooster = true,
        )

        // Fine-tune primary protein by small steps if booster's minGrams caused slight overshoot
        val combinedProtein =
          baselineProteinG +
            primaryProtein.macrosForGrams(primaryG).proteinG +
            secondaryComponent.perMealMacros.proteinG
        val diff = targetProtein - combinedProtein
        if (abs(diff) >= 1.5 && primaryProtein.proteinPer100g > 0.0) {
          val adjustedTargetForPrimary =
            (targetProtein - baselineProteinG - secondaryComponent.perMealMacros.proteinG)
              .coerceAtLeast(0.0)
          primaryG = solveGramsForProtein(primaryProtein, adjustedTargetForPrimary)
        }
      }
    }

    val primaryComponent = MealComponent(primaryProtein, primaryG)
    val allComponents = listOfNotNull(primaryComponent, secondaryComponent, carbComponent, vegComponent, flavorComponent)

    val perMealMacros =
      allComponents
        .fold(Macros.ZERO) { acc, component -> acc + component.perMealMacros }
        .rounded()
    val batchMacros = (perMealMacros * normalized.mealCount).rounded()
    val cookMinutes = estimateBatchCookMinutes(
      archetype = archetype,
      primary = primaryProtein,
      secondary = secondaryComponent?.ingredient,
      carb = carb,
      veg = vegetable,
      flavor = flavorBase,
      mealCount = normalized.mealCount,
    )

    return SolvedPortions(
      primaryProtein = primaryComponent,
      secondaryProtein = secondaryComponent,
      carb = carbComponent,
      vegetable = vegComponent,
      flavorBase = flavorComponent,
      perMealMacros = perMealMacros,
      batchMacros = batchMacros,
      estimatedCookMinutes = cookMinutes,
    )
  }

  private fun selectBestSecondaryBooster(
    primaryProtein: Ingredient,
    archetype: MealArchetype,
    boosterPool: List<Ingredient>,
  ): Ingredient? {
    var best: Ingredient? = null
    var bestScore = Double.NEGATIVE_INFINITY

    for (candidate in boosterPool) {
      if (candidate.id == primaryProtein.id) continue
      var score = candidate.proteinPer100g * 1.6
      var flavorOverlap = 0
      for (tag in candidate.flavorTags) {
        if (tag in archetype.compatibleFlavorTags) flavorOverlap++
      }
      score += flavorOverlap * 6.0
      if (candidate.fatPer100g <= 3.5) score += 10.0
      if (candidate.cookMinutes <= 5) score += 4.0
      if (candidate.freezerOk) score += 3.0
      if (candidate.aisle != primaryProtein.aisle) score += 5.0
      // Prefer real food boosters over concentrated protein powder unless protein shortfall is huge
      if (candidate.id == "unflavoured_pea_protein_blend") score -= 35.0

      if (score > bestScore) {
        bestScore = score
        best = candidate
      }
    }
    return best
  }

  private fun matchesTempAndFreezer(ingredient: Ingredient, constraints: MealConstraints): Boolean {
    val tempOk =
      when (constraints.servingTemperature) {
        ServingTemperature.COLD -> ingredient.coldOk
        ServingTemperature.HOT -> ingredient.hotOk
      }
    val freezerOk =
      when (constraints.freezerPreference) {
        FreezerPreference.MUST_BE_FREEZABLE -> ingredient.freezerOk
        FreezerPreference.FRIDGE_FRESH_ONLY, FreezerPreference.ANY -> true
      }
    return tempOk && freezerOk
  }

  private fun scaleAndClamp(ingredient: Ingredient, multiplier: Double): Int {
    val scaled = (ingredient.defaultGramsPerMeal * multiplier).roundToInt()
    return roundToStep(
      value = scaled.coerceIn(ingredient.minGramsPerMeal, ingredient.maxGramsPerMeal),
      step = ingredient.roundingStepG,
      min = ingredient.minGramsPerMeal,
      max = ingredient.maxGramsPerMeal,
    )
  }

  private fun solveGramsForProtein(ingredient: Ingredient, neededProteinG: Double): Int {
    if (ingredient.proteinPer100g <= 0.0) return ingredient.minGramsPerMeal
    val rawGrams = ((neededProteinG / ingredient.proteinPer100g) * 100.0).roundToInt()
    val clamped = rawGrams.coerceIn(ingredient.minGramsPerMeal, ingredient.maxGramsPerMeal)
    return roundToStep(
      value = clamped,
      step = ingredient.roundingStepG,
      min = ingredient.minGramsPerMeal,
      max = ingredient.maxGramsPerMeal,
    )
  }

  private fun roundToStep(value: Int, step: Int, min: Int, max: Int): Int {
    if (step <= 1) return value.coerceIn(min, max)
    val rounded = ((value.toDouble() / step).roundToInt()) * step
    return rounded.coerceIn(min, max)
  }

  fun estimateBatchCookMinutes(
    archetype: MealArchetype,
    primary: Ingredient,
    secondary: Ingredient?,
    carb: Ingredient,
    veg: Ingredient,
    flavor: Ingredient,
    mealCount: Int,
  ): Int {
    val parallelMainCook = max(primary.cookMinutes, carb.cookMinutes)
    val secondaryCook = if (secondary != null && secondary.cookMinutes > 0) (secondary.cookMinutes / 2) else 0
    val vegOverlap = (veg.cookMinutes / 2)
    val prepTime = (primary.prepMinutes + veg.prepMinutes + flavor.prepMinutes) / 2
    val batchScaleOverhead = if (mealCount >= 6) 3 else 0
    return (parallelMainCook + secondaryCook + vegOverlap + prepTime + archetype.baseCookOverheadMinutes + batchScaleOverhead)
      .coerceAtLeast(6)
  }
}
