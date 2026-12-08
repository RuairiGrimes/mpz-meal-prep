package com.mpz.mealprep.domain

import com.mpz.mealprep.data.catalog.DefaultIngredientCatalog
import com.mpz.mealprep.data.catalog.DefaultMealArchetypes
import com.mpz.mealprep.data.catalog.DefaultUkSupermarketPricing
import com.mpz.mealprep.domain.engine.MacroPortionSolver
import com.mpz.mealprep.domain.engine.MealGenerationEngine
import com.mpz.mealprep.domain.engine.MealSwapService
import com.mpz.mealprep.domain.engine.UkSupermarketCostCalculator
import com.mpz.mealprep.domain.model.FreezerPreference
import com.mpz.mealprep.domain.model.IngredientRole
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.NutritionalExtrasRegistry
import com.mpz.mealprep.domain.model.ServingTemperature
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExclusionAndFilterTest {

  private val registry = NutritionalExtrasRegistry()
  private val solver = MacroPortionSolver(registry)
  private val costCalculator = UkSupermarketCostCalculator(DefaultUkSupermarketPricing::getPack)
  private val engine = MealGenerationEngine(
    allIngredients = DefaultIngredientCatalog.allIngredients,
    allArchetypes = DefaultMealArchetypes.allArchetypes,
    solver = solver,
    costCalculator = costCalculator,
    extrasRegistry = registry,
  )
  private val swapService = MealSwapService(
    allIngredients = DefaultIngredientCatalog.allIngredients,
    solver = solver,
    costCalculator = costCalculator,
    extrasRegistry = registry,
  )

  @Test
  fun `tuna is excluded by default across generation, secondary boosters, and swaps`() {
    val defaultConstraints = MealConstraints(
      mealCount = 5,
      targetProteinG = 90,
      servingTemperature = ServingTemperature.COLD,
      freezerPreference = FreezerPreference.ANY,
    )
    assertTrue("Default constraints must exclude tuna", "tuna" in defaultConstraints.excludedTags)

    val result = engine.generateFourMeals(defaultConstraints)
    assertTrue("Should generate meals without tuna", result.meals.isNotEmpty())
    result.meals.forEach { meal ->
      assertFalse(
        "Tuna must never appear in generated meal components",
        meal.allComponents.any { it.ingredient.isTuna },
      )
      val proteinSwaps = swapService.getSwapCandidates(meal, IngredientRole.PROTEIN, defaultConstraints)
      assertFalse(
        "Tuna must never appear in swap options when excluded",
        proteinSwaps.any { it.ingredient.isTuna },
      )
    }
  }

  @Test
  fun `toggling tuna exclusion off allows tuna in swap candidates`() {
    val constraintsAllowingTuna = MealConstraints(
      servingTemperature = ServingTemperature.COLD,
      excludedTags = emptySet(),
    )
    val generated = engine.generateFourMeals(constraintsAllowingTuna)
    assertTrue(generated.meals.isNotEmpty())

    val swaps = swapService.getSwapCandidates(generated.meals.first(), IngredientRole.PROTEIN, constraintsAllowingTuna)
    assertTrue(
      "Tuna should appear in swap options once explicitly un-excluded",
      swaps.any { it.ingredient.isTuna },
    )
  }

  @Test
  fun `custom dairy and red meat exclusions block matching ingredients`() {
    val constraints = MealConstraints(
      targetProteinG = 85,
      servingTemperature = ServingTemperature.HOT,
      excludedTags = setOf("tuna", "dairy", "red_meat"),
    )
    val result = engine.generateFourMeals(constraints)
    assertTrue(result.meals.isNotEmpty())
    result.meals.forEach { meal ->
      meal.allComponents.forEach { comp ->
        assertFalse("Dairy excluded", "dairy" in comp.ingredient.exclusionTags)
        assertFalse("Red meat excluded", "red_meat" in comp.ingredient.exclusionTags)
        assertFalse("Tuna excluded", comp.ingredient.isTuna)
      }
    }
  }

  @Test
  fun `peanuts exclusion blocks peanut ingredients from generation and swaps`() {
    val constraints = MealConstraints(
      targetProteinG = 55,
      servingTemperature = ServingTemperature.HOT,
      excludedTags = setOf("tuna", "peanuts"),
    )
    val result = engine.generateFourMeals(constraints)
    assertTrue(result.meals.isNotEmpty())
    result.meals.forEach { meal ->
      assertFalse(
        "Peanut ingredients must never appear when peanuts are excluded",
        meal.allComponents.any { "peanuts" in it.ingredient.exclusionTags },
      )
      val flavorSwaps = swapService.getSwapCandidates(meal, IngredientRole.FLAVOR_FAT, constraints)
      assertFalse(
        "Peanut sauces must never appear in swap candidates when peanuts are excluded",
        flavorSwaps.any { "peanuts" in it.ingredient.exclusionTags },
      )
    }
  }

  @Test
  fun `cold and must be freezable hard rules are strictly enforced`() {
    val coldConstraints = MealConstraints(
      servingTemperature = ServingTemperature.COLD,
      freezerPreference = FreezerPreference.ANY,
      targetProteinG = 50,
    )
    val coldResult = engine.generateFourMeals(coldConstraints)
    assertTrue(coldResult.meals.size == 4)
    coldResult.meals.forEach { meal ->
      assertTrue("Cold meal must be coldOk", meal.coldOk)
      assertTrue(meal.allComponents.all { it.ingredient.coldOk })
    }

    val freezerConstraints = MealConstraints(
      servingTemperature = ServingTemperature.HOT,
      freezerPreference = FreezerPreference.MUST_BE_FREEZABLE,
      targetProteinG = 60,
    )
    val freezerResult = engine.generateFourMeals(freezerConstraints)
    assertTrue(freezerResult.meals.size == 4)
    freezerResult.meals.forEach { meal ->
      assertTrue("Freezable meal must be freezerOk", meal.freezerOk)
      assertTrue(meal.allComponents.all { it.ingredient.freezerOk })
    }
  }
}
