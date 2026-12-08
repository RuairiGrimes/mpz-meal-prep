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
import com.mpz.mealprep.domain.model.Supermarket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MealSwapServiceTest {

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
  private val byId = DefaultIngredientCatalog.byId

  @Test
  fun `swapping protein recalculates exact grams to maintain target protein and updates cost`() {
    val constraints = MealConstraints(
      mealCount = 5,
      targetProteinG = 60,
      servingTemperature = ServingTemperature.HOT,
      freezerPreference = FreezerPreference.MUST_BE_FREEZABLE,
      preferredSupermarket = Supermarket.TESCO,
    )
    val initialMeal = engine.generateFourMeals(constraints).meals.first()
    val replacementProtein =
      if (initialMeal.primaryProtein.ingredient.id == "tofu_extra_firm") {
        byId.getValue("chicken_breast")
      } else {
        byId.getValue("tofu_extra_firm")
      }

    val swapped = swapService.applySwap(initialMeal, IngredientRole.PROTEIN, replacementProtein, constraints)

    assertEquals(replacementProtein.id, swapped.primaryProtein.ingredient.id)
    assertTrue(
      "Swapped meal should stay close to 60g protein target (got ${swapped.perMealMacros.proteinG}g)",
      abs(swapped.perMealMacros.proteinG - 60.0) <= 4.0,
    )
    assertNotEquals(initialMeal.name, swapped.name)
  }

  @Test
  fun `swapping in non-freezable carb flags freezer compatibility warning`() {
    val constraints = MealConstraints(
      mealCount = 5,
      targetProteinG = 55,
      servingTemperature = ServingTemperature.HOT,
      freezerPreference = FreezerPreference.MUST_BE_FREEZABLE,
    )
    val initialMeal = engine.generateFourMeals(constraints).meals.first()
    assertTrue(initialMeal.freezerOk)

    val babyPotatoes = byId.getValue("baby_potatoes") // freezerOk = false
    val swapped = swapService.applySwap(initialMeal, IngredientRole.CARB, babyPotatoes, constraints)

    assertFalse("Swapping to baby potatoes should mark freezerOk=false", swapped.freezerOk)
    assertTrue(
      "Should add SWAP_FREEZER_WARNING note",
      swapped.constraintFitNotes.any { it.code == "SWAP_FREEZER_WARNING" },
    )
  }

  @Test
  fun `repricing for M&S vs Lidl updates cost and basket totals`() {
    val constraints = MealConstraints(mealCount = 5, targetProteinG = 55, preferredSupermarket = Supermarket.LIDL)
    val lidlMeal = engine.generateFourMeals(constraints).meals.first()
    val msMeal = swapService.repriceForSupermarket(lidlMeal, Supermarket.MS, constraints.copy(preferredSupermarket = Supermarket.MS))

    assertEquals(Supermarket.MS, msMeal.supermarket)
    assertTrue(msMeal.estimatedCostPerMealPence > lidlMeal.estimatedCostPerMealPence)
    assertTrue(msMeal.estimatedBasketTotalPence > lidlMeal.estimatedBasketTotalPence)
  }
}
