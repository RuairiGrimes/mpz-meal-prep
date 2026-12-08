package com.mpz.mealprep.domain

import com.mpz.mealprep.data.catalog.DefaultIngredientCatalog
import com.mpz.mealprep.data.catalog.DefaultMealArchetypes
import com.mpz.mealprep.data.catalog.DefaultUkSupermarketPricing
import com.mpz.mealprep.domain.engine.MacroPortionSolver
import com.mpz.mealprep.domain.engine.MealGenerationEngine
import com.mpz.mealprep.domain.engine.UkSupermarketCostCalculator
import com.mpz.mealprep.domain.model.BuiltInExtraIds
import com.mpz.mealprep.domain.model.GeneratedMeal
import com.mpz.mealprep.domain.model.GlycemicTier
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.NutritionalExtraDefinition
import com.mpz.mealprep.domain.model.NutritionalExtrasRegistry
import com.mpz.mealprep.domain.model.ServingTemperature
import com.mpz.mealprep.domain.model.Supermarket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MealGenerationEngineTest {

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

  @Test
  fun `generates 4 distinct options and avoids immediate repeats on regenerate`() {
    val constraints = MealConstraints(
      mealCount = 5,
      targetProteinG = 55,
      servingTemperature = ServingTemperature.HOT,
      maxCostPerMealPence = 400,
      maxCookMinutes = 45,
      preferredSupermarket = Supermarket.TESCO,
    )

    val firstRun = engine.generateFourMeals(constraints, sessionShownFingerprints = emptySet(), regenerationStep = 0)
    assertEquals(4, firstRun.meals.size)
    assertEquals(4, firstRun.meals.map { it.fingerprint }.toSet().size)

    val firstFingerprints = firstRun.meals.map { it.fingerprint }.toSet()
    val secondRun = engine.generateFourMeals(constraints, sessionShownFingerprints = firstFingerprints, regenerationStep = 1)
    assertEquals(4, secondRun.meals.size)

    val overlap = secondRun.meals.map { it.fingerprint }.toSet().intersect(firstFingerprints)
    assertTrue("Regenerate should avoid immediate repeats from session history (overlap=$overlap)", overlap.isEmpty())
  }

  @Test
  fun `handles tight slider combination honestly with constraint fit notes`() {
    val tightConstraints = MealConstraints(
      mealCount = 5,
      targetProteinG = 100,
      servingTemperature = ServingTemperature.HOT,
      maxCostPerMealPence = 150, // £1.50/meal is tight for 100g protein
      maxCookMinutes = 10,
      preferredSupermarket = Supermarket.LIDL,
    )

    val result = engine.generateFourMeals(tightConstraints)
    assertEquals(4, result.meals.size)
    assertTrue("Tight constraints should mark relaxed mode", result.usedRelaxedConstraints)
    assertTrue("Should surface clear summary explanation", !result.summaryBanner.isNullOrBlank())
    result.meals.forEach { meal ->
      assertTrue(
        "Each tight-constraint meal should surface honest fit notes",
        meal.constraintFitNotes.isNotEmpty(),
      )
      // Verify prices and macros remain real and positive (never fabricated)
      assertTrue(meal.estimatedCostPerMealPence > 0)
      assertTrue(meal.perMealMacros.proteinG >= 60.0)
    }
  }

  @Test
  fun `low glycemic extra prioritizes low GI carbs`() {
    val constraints = MealConstraints(
      mealCount = 5,
      targetProteinG = 50,
      servingTemperature = ServingTemperature.HOT,
      maxCostPerMealPence = 450,
      maxCookMinutes = 45,
      selectedExtras = setOf(BuiltInExtraIds.LOW_GLYCEMIC),
    )

    val result = engine.generateFourMeals(constraints)
    assertEquals(4, result.meals.size)
    val lowGiCount = result.meals.count { it.carb.ingredient.glycemicTier == GlycemicTier.LOW }
    assertTrue("Expected majority of generated meals to use Low GI carbs, got $lowGiCount/4", lowGiCount >= 3)
  }

  @Test
  fun `nutritional extras registry supports registering custom future modifiers`() {
    val customRegistry = NutritionalExtrasRegistry()
    val initialSize = customRegistry.getAll().size
    val customExtra = object : NutritionalExtraDefinition {
      override val id = "under_550_kcal"
      override val title = "Under 550 kcal"
      override val shortLabel = "<550 kcal"
      override val description = "Prefers lighter calorie prep boxes under 550 kcal."
      override fun scoreAdjustment(meal: GeneratedMeal): Double =
        if (meal.perMealMacros.kcal <= 550.0) 25.0 else -10.0
      override fun isSatisfiedBy(meal: GeneratedMeal): Boolean = meal.perMealMacros.kcal <= 550.0
    }
    customRegistry.register(customExtra)

    assertEquals(initialSize + 1, customRegistry.getAll().size)
    assertNotEquals(null, customRegistry.getById("under_550_kcal"))
  }
}
