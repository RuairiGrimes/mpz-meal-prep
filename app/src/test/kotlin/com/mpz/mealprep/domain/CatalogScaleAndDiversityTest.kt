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
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogScaleAndDiversityTest {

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
  fun `catalog exceeds 300 distinct valid UK ingredients and 60 meal archetypes`() {
    val ingredients = DefaultIngredientCatalog.allIngredients
    val archetypes = DefaultMealArchetypes.allArchetypes

    assertTrue("Expected >= 300 ingredients, got ${ingredients.size}", ingredients.size >= 300)
    assertEquals("Ingredient IDs must be unique", ingredients.size, ingredients.map { it.id }.toSet().size)

    val proteinCount = ingredients.count { it.role == IngredientRole.PROTEIN }
    val carbCount = ingredients.count { it.role == IngredientRole.CARB }
    val vegCount = ingredients.count { it.role == IngredientRole.VEGETABLE }
    val flavorCount = ingredients.count { it.role == IngredientRole.FLAVOR_FAT }

    assertTrue("Expected >= 80 proteins, got $proteinCount", proteinCount >= 80)
    assertTrue("Expected >= 70 carbs, got $carbCount", carbCount >= 70)
    assertTrue("Expected >= 80 vegetables, got $vegCount", vegCount >= 80)
    assertTrue("Expected >= 70 flavor bases, got $flavorCount", flavorCount >= 70)

    ingredients.forEach { ing ->
      assertTrue("${ing.id} min <= default", ing.minGramsPerMeal <= ing.defaultGramsPerMeal)
      assertTrue("${ing.id} default <= max", ing.defaultGramsPerMeal <= ing.maxGramsPerMeal)
      assertTrue("${ing.id} kcal > 0", ing.kcalPer100g > 0.0)
      assertTrue("${ing.id} must be coldOk or hotOk", ing.coldOk || ing.hotOk)
    }

    assertTrue("Expected >= 60 archetypes, got ${archetypes.size}", archetypes.size >= 60)
    assertEquals("Archetype IDs must be unique", archetypes.size, archetypes.map { it.id }.toSet().size)

    // Verify every preferredFlavorId resolves to a real ingredient in the catalog
    archetypes.forEach { arch ->
      arch.preferredFlavorIds.forEach { flavorId ->
        assertTrue(
          "Archetype '${arch.id}' references missing flavor '$flavorId'",
          flavorId in DefaultIngredientCatalog.byId,
        )
      }
    }

    // Verify 4-store UK pricing covers all 300+ ingredients (1,200+ SKUs)
    assertEquals(ingredients.size * Supermarket.entries.size, DefaultUkSupermarketPricing.allPacks.size)
  }

  @Test
  fun `ten consecutive regenerations produce 40 distinct meals with broad variety and zero tuna`() {
    val constraints = MealConstraints(
      mealCount = 5,
      targetProteinG = 55,
      servingTemperature = ServingTemperature.HOT,
      freezerPreference = FreezerPreference.ANY,
      maxCostPerMealPence = 450,
      maxCookMinutes = 45,
      preferredSupermarket = Supermarket.TESCO,
    )

    val seenFingerprints = mutableSetOf<String>()
    val distinctProteins = mutableSetOf<String>()
    val distinctCarbs = mutableSetOf<String>()
    val distinctArchetypes = mutableSetOf<String>()

    val startNanos = System.nanoTime()
    repeat(10) { step ->
      val result = engine.generateFourMeals(
        rawConstraints = constraints,
        sessionShownFingerprints = seenFingerprints,
        regenerationStep = step,
      )
      assertEquals("Run $step should return 4 meals", 4, result.meals.size)
      result.meals.forEach { meal ->
        assertFalse("Meal ${meal.fingerprint} repeated within 10 regenerations", meal.fingerprint in seenFingerprints)
        assertFalse("Tuna must never appear in meal ${meal.name}", meal.allComponents.any { it.ingredient.isTuna })
        seenFingerprints.add(meal.fingerprint)
        distinctProteins.add(meal.primaryProtein.ingredient.id)
        distinctCarbs.add(meal.carb.ingredient.id)
        distinctArchetypes.add(meal.archetype.id)
      }
    }
    val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L

    assertEquals(40, seenFingerprints.size)
    assertTrue("Expected >= 12 distinct proteins across 40 meals, got ${distinctProteins.size}", distinctProteins.size >= 12)
    assertTrue("Expected >= 10 distinct carbs across 40 meals, got ${distinctCarbs.size}", distinctCarbs.size >= 10)
    assertTrue("Expected >= 15 distinct archetypes across 40 meals, got ${distinctArchetypes.size}", distinctArchetypes.size >= 15)
    assertTrue("10 full runs across 320+ ingredients should complete quickly (took ${elapsedMs}ms)", elapsedMs < 4000L)
  }

  @Test
  fun `cold no-reheat and must-be-freezable modes each deliver 20 unique meals across 5 regenerations`() {
    listOf(
      MealConstraints(servingTemperature = ServingTemperature.COLD, freezerPreference = FreezerPreference.ANY, targetProteinG = 45, maxCostPerMealPence = 450, maxCookMinutes = 30),
      MealConstraints(servingTemperature = ServingTemperature.HOT, freezerPreference = FreezerPreference.MUST_BE_FREEZABLE, targetProteinG = 60, maxCostPerMealPence = 425, maxCookMinutes = 45),
    ).forEach { constraints ->
      val seen = mutableSetOf<String>()
      repeat(5) { step ->
        val res = engine.generateFourMeals(constraints, seen, step)
        assertEquals(4, res.meals.size)
        res.meals.forEach { meal ->
          assertFalse(meal.fingerprint in seen)
          if (constraints.servingTemperature == ServingTemperature.COLD) assertTrue(meal.coldOk)
          if (constraints.freezerPreference == FreezerPreference.MUST_BE_FREEZABLE) assertTrue(meal.freezerOk)
          seen.add(meal.fingerprint)
        }
      }
      assertEquals(20, seen.size)
    }
  }

  @Test
  fun `all three tuna variants are blocked in swap options by default and allowed when un-excluded`() {
    val defaultConstraints = MealConstraints(servingTemperature = ServingTemperature.COLD)
    val meal = engine.generateFourMeals(defaultConstraints).meals.first()

    val defaultSwaps = swapService.getSwapCandidates(meal, IngredientRole.PROTEIN, defaultConstraints)
    assertTrue("Should offer 80+ protein swap options", defaultSwaps.size >= 80)
    assertEquals("Zero tuna items when excluded", 0, defaultSwaps.count { it.ingredient.isTuna })

    val allowingTuna = defaultConstraints.copy(excludedTags = emptySet())
    val swapsWithTuna = swapService.getSwapCandidates(meal, IngredientRole.PROTEIN, allowingTuna)
    assertEquals("All 3 tuna items available once un-excluded", 3, swapsWithTuna.count { it.ingredient.isTuna })
  }
}
