package com.mpz.mealprep.data

import com.mpz.mealprep.data.catalog.DefaultIngredientCatalog
import com.mpz.mealprep.data.catalog.DefaultMealArchetypes
import com.mpz.mealprep.data.catalog.DefaultUkSupermarketPricing
import com.mpz.mealprep.data.export.MpzExportSerializer
import com.mpz.mealprep.domain.engine.BatchRecipeBuilder
import com.mpz.mealprep.domain.engine.MacroPortionSolver
import com.mpz.mealprep.domain.engine.MealGenerationEngine
import com.mpz.mealprep.domain.engine.UkSupermarketCostCalculator
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.NutritionalExtrasRegistry
import com.mpz.mealprep.domain.model.Supermarket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MpzExportSerializerTest {

  private val serializer = MpzExportSerializer()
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
  private val recipeBuilder = BatchRecipeBuilder()

  @Test
  fun `exports and decodes JSON bundle cleanly and formats UK shopping text`() {
    val constraints = MealConstraints(mealCount = 4, targetProteinG = 60, preferredSupermarket = Supermarket.ASDA)
    val meal = engine.generateFourMeals(constraints).meals.first()
    val recipe = recipeBuilder.build(meal, constraints.servingTemperature)
    val shoppingList = costCalculator.buildShoppingList(
      id = "export_test",
      title = meal.name,
      components = meal.allComponents,
      mealCount = meal.mealCount,
      supermarket = Supermarket.ASDA,
    )

    val json = serializer.exportBundleJson(recipe, shoppingList)
    val decoded = serializer.decodeBundleJson(json)
    assertEquals(recipe.mealName, decoded.recipe?.mealName)
    assertEquals(shoppingList.estimatedBasketTotalPence, decoded.shoppingList?.estimatedBasketTotalPence)

    val text = serializer.formatCompletePrepAsText(recipe, shoppingList)
    assertTrue(text.contains("MPZ (Meal Prep Zone)"))
    assertTrue(text.contains("Supermarket: Asda"))
    assertTrue(text.contains("£"))
  }
}
