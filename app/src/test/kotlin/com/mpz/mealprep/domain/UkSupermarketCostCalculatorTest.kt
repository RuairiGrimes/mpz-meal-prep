package com.mpz.mealprep.domain

import com.mpz.mealprep.data.catalog.DefaultIngredientCatalog
import com.mpz.mealprep.data.catalog.DefaultUkSupermarketPricing
import com.mpz.mealprep.domain.engine.UkSupermarketCostCalculator
import com.mpz.mealprep.domain.model.MealComponent
import com.mpz.mealprep.domain.model.Supermarket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UkSupermarketCostCalculatorTest {

  private val calculator = UkSupermarketCostCalculator(DefaultUkSupermarketPricing::getPack)
  private val byId = DefaultIngredientCatalog.byId

  @Test
  fun `calculates exact UK supermarket pack counts using ceiling rounding`() {
    // 5 meals x 200g chicken = 1000g needed
    // Tesco pack = 650g -> ceil(1000 / 650) = 2 packs x £4.65 = £9.30 (930p)
    // Lidl pack = 1000g -> ceil(1000 / 1000) = 1 pack x £6.19 = £6.19 (619p)
    val chickenComp = MealComponent(byId.getValue("chicken_breast"), gramsPerMeal = 200)
    val riceComp = MealComponent(byId.getValue("basmati_rice"), gramsPerMeal = 75)
    val broccoliComp = MealComponent(byId.getValue("broccoli"), gramsPerMeal = 120)

    val tescoList = calculator.buildShoppingList(
      id = "t1",
      title = "Test Batch",
      components = listOf(chickenComp, riceComp, broccoliComp),
      mealCount = 5,
      supermarket = Supermarket.TESCO,
    )
    val lidlList = calculator.buildShoppingList(
      id = "l1",
      title = "Test Batch",
      components = listOf(chickenComp, riceComp, broccoliComp),
      mealCount = 5,
      supermarket = Supermarket.LIDL,
    )

    val tescoChicken = tescoList.items.first { it.ingredientId == "chicken_breast" }
    val lidlChicken = lidlList.items.first { it.ingredientId == "chicken_breast" }

    assertEquals(1000, tescoChicken.totalRequiredGrams)
    assertEquals(2, tescoChicken.packsToBuy)
    assertEquals(930, tescoChicken.basketLineCostPence)

    assertEquals(1000, lidlChicken.totalRequiredGrams)
    assertEquals(1, lidlChicken.packsToBuy)
    assertEquals(619, lidlChicken.basketLineCostPence)
  }

  @Test
  fun `compares all 4 UK supermarkets with Lidl cheaper than M&S`() {
    val components = listOf(
      MealComponent(byId.getValue("chicken_breast"), 180),
      MealComponent(byId.getValue("basmati_rice"), 75),
      MealComponent(byId.getValue("broccoli"), 125),
      MealComponent(byId.getValue("gochujang_chili_garlic"), 25),
    )

    val comparisons = calculator.compareAcrossAllStores(components, mealCount = 5)
    assertEquals(4, comparisons.size)

    val lidl = comparisons.first { it.supermarket == Supermarket.LIDL }
    val asda = comparisons.first { it.supermarket == Supermarket.ASDA }
    val tesco = comparisons.first { it.supermarket == Supermarket.TESCO }
    val ms = comparisons.first { it.supermarket == Supermarket.MS }

    assertTrue("Lidl per-meal cost should be cheaper than M&S", lidl.estimatedCostPerMealPence < ms.estimatedCostPerMealPence)
    assertTrue("Asda per-meal cost should be <= Tesco", asda.estimatedCostPerMealPence <= tesco.estimatedCostPerMealPence)
    assertTrue("Tesco basket should be cheaper than M&S", tesco.estimatedBasketTotalPence < ms.estimatedBasketTotalPence)
  }

  @Test
  fun `every ingredient in default catalog has pricing for all 4 UK supermarkets`() {
    DefaultIngredientCatalog.allIngredients.forEach { ingredient ->
      Supermarket.entries.forEach { store ->
        val pack = DefaultUkSupermarketPricing.getPack(ingredient.id, store)
        assertTrue(pack.packWeightG > 0)
        assertTrue(pack.packPricePence > 0)
      }
    }
  }
}
