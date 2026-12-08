package com.mpz.mealprep.domain.engine

import com.mpz.mealprep.domain.model.ConstraintFitNote
import com.mpz.mealprep.domain.model.ConstraintSeverity
import com.mpz.mealprep.domain.model.FreezerPreference
import com.mpz.mealprep.domain.model.GeneratedMeal
import com.mpz.mealprep.domain.model.Ingredient
import com.mpz.mealprep.domain.model.IngredientRole
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.NutritionalExtrasRegistry
import com.mpz.mealprep.domain.model.ServingTemperature
import com.mpz.mealprep.domain.model.Supermarket
import com.mpz.mealprep.domain.model.SwapCandidate
import com.mpz.mealprep.domain.model.formatGbp

class MealSwapService(
  private val allIngredients: List<Ingredient>,
  private val solver: MacroPortionSolver,
  private val costCalculator: UkSupermarketCostCalculator,
  private val extrasRegistry: NutritionalExtrasRegistry,
) {

  fun getSwapCandidates(
    currentMeal: GeneratedMeal,
    role: IngredientRole,
    constraints: MealConstraints,
  ): List<SwapCandidate> {
    val normalized = constraints.normalized()
    val currentIngredientId =
      when (role) {
        IngredientRole.PROTEIN -> currentMeal.primaryProtein.ingredient.id
        IngredientRole.CARB -> currentMeal.carb.ingredient.id
        IngredientRole.VEGETABLE -> currentMeal.vegetable.ingredient.id
        IngredientRole.FLAVOR_FAT -> currentMeal.flavorBase.ingredient.id
      }

    // Hard exclusion guardrail: excluded ingredients (including all Tuna variants by default) are NEVER offered as swaps
    val eligible =
      allIngredients.filter { ingredient ->
        ingredient.role == role &&
          !ingredient.isExcludedBy(normalized.excludedIngredientIds, normalized.excludedTags)
      }

    val preFilteredBoosters = solver.filterEligibleBoosters(allIngredients, normalized, strictCompatibility = true)
    val multipliers = extrasRegistry.combinedMultipliers(normalized.selectedExtras)

    return eligible.map { candidate ->
      val newPrimary = if (role == IngredientRole.PROTEIN) candidate else currentMeal.primaryProtein.ingredient
      val newCarb = if (role == IngredientRole.CARB) candidate else currentMeal.carb.ingredient
      val newVeg = if (role == IngredientRole.VEGETABLE) candidate else currentMeal.vegetable.ingredient
      val newFlavor = if (role == IngredientRole.FLAVOR_FAT) candidate else currentMeal.flavorBase.ingredient

      val solved =
        solver.solve(
          archetype = currentMeal.archetype,
          primaryProtein = newPrimary,
          carb = newCarb,
          vegetable = newVeg,
          flavorBase = newFlavor,
          constraints = normalized,
          allIngredients = allIngredients,
          strictSecondaryCompatibility = true,
          preFilteredBoosters = preFilteredBoosters,
          preComputedMultipliers = multipliers,
        )

      val storeCost =
        costCalculator.estimateStoreCost(
          components = solved.allComponents,
          mealCount = normalized.mealCount,
          supermarket = currentMeal.supermarket,
        )

      val coldOk = currentMeal.archetype.coldOk && solved.allComponents.all { it.ingredient.coldOk }
      val hotOk = currentMeal.archetype.hotOk && solved.allComponents.all { it.ingredient.hotOk }
      val freezerOk = currentMeal.archetype.freezerOk && solved.allComponents.all { it.ingredient.freezerOk }

      val costDelta = storeCost.estimatedCostPerMealPence - currentMeal.estimatedCostPerMealPence
      val breaksFreezer =
        normalized.freezerPreference == FreezerPreference.MUST_BE_FREEZABLE && !freezerOk
      val breaksTemp =
        when (normalized.servingTemperature) {
          ServingTemperature.COLD -> !coldOk
          ServingTemperature.HOT -> !hotOk
        }
      val breaksBudget = storeCost.estimatedCostPerMealPence > normalized.maxCostPerMealPence

      val note =
        when {
          breaksTemp -> "Not ideal for ${normalized.servingTemperature.label.lowercase()} prep"
          breaksFreezer -> "Reduces freezer suitability"
          breaksBudget -> "Exceeds ${normalized.maxCostPerMealPence.formatGbp()}/meal cap"
          else -> null
        }

      SwapCandidate(
        ingredient = candidate,
        isCurrent = candidate.id == currentIngredientId,
        projectedCostPerMealPence = storeCost.estimatedCostPerMealPence,
        costDeltaPence = costDelta,
        projectedCookMinutes = solved.estimatedCookMinutes,
        breaksFreezerConstraint = breaksFreezer,
        breaksTemperatureConstraint = breaksTemp,
        breaksBudgetConstraint = breaksBudget,
        previewNote = note,
      )
    }.sortedWith(
      compareByDescending<SwapCandidate> { it.isCurrent }
        .thenBy { it.breaksTemperatureConstraint }
        .thenBy { it.breaksFreezerConstraint }
        .thenBy { it.breaksBudgetConstraint }
        .thenBy { it.projectedCostPerMealPence },
    )
  }

  fun applySwap(
    currentMeal: GeneratedMeal,
    role: IngredientRole,
    replacement: Ingredient,
    constraints: MealConstraints,
  ): GeneratedMeal {
    val normalized = constraints.normalized()
    require(!replacement.isExcludedBy(normalized.excludedIngredientIds, normalized.excludedTags)) {
      "Cannot swap in excluded ingredient '${replacement.name}'"
    }

    val newPrimary = if (role == IngredientRole.PROTEIN) replacement else currentMeal.primaryProtein.ingredient
    val newCarb = if (role == IngredientRole.CARB) replacement else currentMeal.carb.ingredient
    val newVeg = if (role == IngredientRole.VEGETABLE) replacement else currentMeal.vegetable.ingredient
    val newFlavor = if (role == IngredientRole.FLAVOR_FAT) replacement else currentMeal.flavorBase.ingredient

    val solved =
      solver.solve(
        archetype = currentMeal.archetype,
        primaryProtein = newPrimary,
        carb = newCarb,
        vegetable = newVeg,
        flavorBase = newFlavor,
        constraints = normalized,
        allIngredients = allIngredients,
        strictSecondaryCompatibility = true,
      )

    val storeComparisons =
      costCalculator.compareAcrossAllStores(
        components = solved.allComponents,
        mealCount = normalized.mealCount,
      )
    val activeStore = currentMeal.supermarket
    val activeCost = storeComparisons.first { it.supermarket == activeStore }

    val coldOk = currentMeal.archetype.coldOk && solved.allComponents.all { it.ingredient.coldOk }
    val hotOk = currentMeal.archetype.hotOk && solved.allComponents.all { it.ingredient.hotOk }
    val freezerOk = currentMeal.archetype.freezerOk && solved.allComponents.all { it.ingredient.freezerOk }

    val notes =
      MealGenerationEngine.buildConstraintFitNotes(
        constraints = normalized,
        actualProteinG = solved.perMealMacros.proteinG,
        costPerMealPence = activeCost.estimatedCostPerMealPence,
        cookMinutes = solved.estimatedCookMinutes,
        hasSecondaryBooster = solved.secondaryProtein != null,
        secondaryName = solved.secondaryProtein?.ingredient?.name,
      ).toMutableList()

    if (normalized.freezerPreference == FreezerPreference.MUST_BE_FREEZABLE && !freezerOk) {
      notes.add(
        ConstraintFitNote(
          code = "SWAP_FREEZER_WARNING",
          message = "${replacement.name} is best kept fridge-fresh rather than frozen",
          severity = ConstraintSeverity.WARNING,
        ),
      )
    }

    val tempMismatch =
      (normalized.servingTemperature == ServingTemperature.COLD && !coldOk) ||
        (normalized.servingTemperature == ServingTemperature.HOT && !hotOk)
    if (tempMismatch) {
      notes.add(
        ConstraintFitNote(
          code = "SWAP_TEMP_WARNING",
          message = "${replacement.name} is better suited for ${if (normalized.servingTemperature == ServingTemperature.COLD) "hot" else "cold"} prep",
          severity = ConstraintSeverity.WARNING,
        ),
      )
    }

    val updatedName = MealGenerationEngine.buildMealName(currentMeal.archetype, newPrimary, newCarb)
    val selectedExtraDefs = extrasRegistry.resolveSelected(normalized.selectedExtras)

    val provisional =
      currentMeal.copy(
        name = updatedName,
        primaryProtein = solved.primaryProtein,
        secondaryProtein = solved.secondaryProtein,
        carb = solved.carb,
        vegetable = solved.vegetable,
        flavorBase = solved.flavorBase,
        perMealMacros = solved.perMealMacros,
        batchMacros = solved.batchMacros,
        mealCount = normalized.mealCount,
        targetProteinG = normalized.targetProteinG,
        estimatedCookMinutes = solved.estimatedCookMinutes,
        coldOk = coldOk,
        hotOk = hotOk,
        freezerOk = freezerOk,
        estimatedCostPerMealPence = activeCost.estimatedCostPerMealPence,
        estimatedBasketTotalPence = activeCost.estimatedBasketTotalPence,
        storeComparisons = storeComparisons,
        constraintFitNotes = notes,
      )

    val matchedExtras =
      selectedExtraDefs.filter { it.isSatisfiedBy(provisional) }.map { it.id }.toSet()

    return provisional.copy(matchedExtras = matchedExtras)
  }

  fun repriceForSupermarket(
    meal: GeneratedMeal,
    supermarket: Supermarket,
    constraints: MealConstraints? = null,
  ): GeneratedMeal {
    val comparisons =
      costCalculator.compareAcrossAllStores(
        components = meal.allComponents,
        mealCount = meal.mealCount,
      )
    val chosen = comparisons.first { it.supermarket == supermarket }
    val updatedNotes =
      if (constraints != null) {
        MealGenerationEngine.buildConstraintFitNotes(
          constraints = constraints.normalized(),
          actualProteinG = meal.perMealMacros.proteinG,
          costPerMealPence = chosen.estimatedCostPerMealPence,
          cookMinutes = meal.estimatedCookMinutes,
          hasSecondaryBooster = meal.secondaryProtein != null,
          secondaryName = meal.secondaryProtein?.ingredient?.name,
        )
      } else {
        meal.constraintFitNotes
      }

    return meal.copy(
      supermarket = supermarket,
      estimatedCostPerMealPence = chosen.estimatedCostPerMealPence,
      estimatedBasketTotalPence = chosen.estimatedBasketTotalPence,
      storeComparisons = comparisons,
      constraintFitNotes = updatedNotes,
    )
  }

  fun rescaleMealCount(
    meal: GeneratedMeal,
    newMealCount: Int,
    supermarket: Supermarket = meal.supermarket,
  ): GeneratedMeal {
    val safeCount = newMealCount.coerceIn(MealConstraints.MIN_MEAL_COUNT, MealConstraints.MAX_MEAL_COUNT)
    val comparisons =
      costCalculator.compareAcrossAllStores(
        components = meal.allComponents,
        mealCount = safeCount,
      )
    val chosen = comparisons.first { it.supermarket == supermarket }
    val updatedCook =
      solver.estimateBatchCookMinutes(
        archetype = meal.archetype,
        primary = meal.primaryProtein.ingredient,
        secondary = meal.secondaryProtein?.ingredient,
        carb = meal.carb.ingredient,
        veg = meal.vegetable.ingredient,
        flavor = meal.flavorBase.ingredient,
        mealCount = safeCount,
      )
    return meal.copy(
      mealCount = safeCount,
      batchMacros = (meal.perMealMacros * safeCount).rounded(),
      supermarket = supermarket,
      estimatedCostPerMealPence = chosen.estimatedCostPerMealPence,
      estimatedBasketTotalPence = chosen.estimatedBasketTotalPence,
      storeComparisons = comparisons,
      estimatedCookMinutes = updatedCook,
    )
  }
}
