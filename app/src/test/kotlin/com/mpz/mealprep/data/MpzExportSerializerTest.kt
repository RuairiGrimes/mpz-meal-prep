package com.mpz.mealprep.data

import com.mpz.mealprep.data.catalog.DefaultIngredientCatalog
import com.mpz.mealprep.data.catalog.DefaultMealArchetypes
import com.mpz.mealprep.data.catalog.DefaultUkSupermarketPricing
import com.mpz.mealprep.data.export.MpzExportSerializer
import com.mpz.mealprep.domain.engine.BatchRecipeBuilder
import com.mpz.mealprep.domain.engine.MacroPortionSolver
import com.mpz.mealprep.domain.engine.MealGenerationEngine
import com.mpz.mealprep.domain.engine.UkSupermarketCostCalculator
import com.mpz.mealprep.domain.model.AisleCategory
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.NutritionalExtrasRegistry
import com.mpz.mealprep.domain.model.ShoppingListItem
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

  @Test
  fun `recipe notes and custom shopping list items round-trip and recalculate totals`() {
    val constraints = MealConstraints(mealCount = 5, targetProteinG = 55, preferredSupermarket = Supermarket.TESCO)
    val meal = engine.generateFourMeals(constraints).meals.first()
    val recipe = recipeBuilder.build(meal, constraints.servingTemperature)
      .copy(userNotes = "Air fry chicken at 195C for 14 mins; add extra smoked paprika.")
    val baseList = costCalculator.buildShoppingList(
      id = "custom_items_test",
      title = meal.name,
      components = meal.allComponents,
      mealCount = meal.mealCount,
      supermarket = Supermarket.TESCO,
    )
    val customItem = ShoppingListItem(
      ingredientId = "custom_foil_trays",
      ingredientName = "Meal Prep Foil Trays",
      aisle = AisleCategory.CUPBOARD_GRAINS,
      totalRequiredGrams = 0,
      packWeightG = 0,
      packLabel = "5-pack",
      packsToBuy = 2,
      packPricePence = 150,
      basketLineCostPence = 300,
      amortizedBatchCostPence = 300,
      isPantryStaple = false,
      checked = false,
      isCustom = true,
    )
    val updatedList = baseList.copy(items = baseList.items + customItem).recalculateTotals()
    assertEquals(baseList.estimatedBasketTotalPence + 300, updatedList.estimatedBasketTotalPence)

    val json = serializer.exportBundleJson(recipe, updatedList)
    val decoded = serializer.decodeBundleJson(json)
    assertEquals(recipe.userNotes, decoded.recipe?.userNotes)
    assertTrue(decoded.shoppingList?.items?.any { it.ingredientId == "custom_foil_trays" && it.isCustom } == true)

    val text = serializer.formatCompletePrepAsText(recipe, updatedList)
    assertTrue(text.contains("Personal Notes:"))
    assertTrue(text.contains("Air fry chicken at 195C"))
    assertTrue(text.contains("Meal Prep Foil Trays — 2x 5-pack (£3.00)"))
  }
}
