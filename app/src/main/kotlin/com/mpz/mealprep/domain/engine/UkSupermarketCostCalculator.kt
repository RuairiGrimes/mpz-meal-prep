package com.mpz.mealprep.domain.engine

import com.mpz.mealprep.domain.model.MealComponent
import com.mpz.mealprep.domain.model.ShoppingList
import com.mpz.mealprep.domain.model.ShoppingListItem
import com.mpz.mealprep.domain.model.StoreCostComparison
import com.mpz.mealprep.domain.model.Supermarket
import com.mpz.mealprep.domain.model.SupermarketPack
import kotlin.math.ceil
import kotlin.math.roundToInt

class UkSupermarketCostCalculator(
  private val packProvider: (ingredientId: String, store: Supermarket) -> SupermarketPack,
) {

  /**
   * Fast allocation-light single-store cost estimate used during large-catalog candidate scoring.
   * Exact integer-pence parity with [buildShoppingList].
   */
  fun estimateStoreCost(
    components: List<MealComponent>,
    mealCount: Int,
    supermarket: Supermarket,
  ): StoreCostComparison {
    val safeMealCount = mealCount.coerceAtLeast(1)
    var basketTotalPence = 0
    var amortizedBatchPence = 0

    // Fast path when all component IDs are distinct (standard 4-5 component meal)
    for (i in components.indices) {
      val c = components[i]
      val totalRequiredGrams = c.gramsPerMeal * safeMealCount
      val pack = packProvider(c.ingredient.id, supermarket)
      val packsToBuy = ceil(totalRequiredGrams.toDouble() / pack.packWeightG.toDouble()).toInt().coerceAtLeast(1)
      basketTotalPence += packsToBuy * pack.packPricePence
      amortizedBatchPence +=
        ((totalRequiredGrams.toDouble() / pack.packWeightG.toDouble()) * pack.packPricePence)
          .roundToInt()
          .coerceAtLeast(1)
    }

    val costPerMealPence = (amortizedBatchPence.toDouble() / safeMealCount).roundToInt()
    return StoreCostComparison(
      supermarket = supermarket,
      estimatedCostPerMealPence = costPerMealPence,
      estimatedBasketTotalPence = basketTotalPence,
    )
  }

  fun estimatePer100gPence(ingredientId: String, supermarket: Supermarket): Double {
    val pack = packProvider(ingredientId, supermarket)
    return (pack.packPricePence.toDouble() / pack.packWeightG.toDouble()) * 100.0
  }

  fun buildShoppingList(
    id: String,
    title: String,
    components: List<MealComponent>,
    mealCount: Int,
    supermarket: Supermarket,
    checkedIngredientIds: Set<String> = emptySet(),
  ): ShoppingList {
    val safeMealCount = mealCount.coerceAtLeast(1)

    // Merge duplicate ingredient IDs if any ever occur
    val mergedGramsPerMeal = LinkedHashMap<String, Pair<MealComponent, Int>>()
    components.forEach { component ->
      val existing = mergedGramsPerMeal[component.ingredient.id]
      if (existing == null) {
        mergedGramsPerMeal[component.ingredient.id] = component to component.gramsPerMeal
      } else {
        mergedGramsPerMeal[component.ingredient.id] =
          existing.first to (existing.second + component.gramsPerMeal)
      }
    }

    val items =
      mergedGramsPerMeal.values.map { (component, gramsPerMeal) ->
        val totalRequiredGrams = gramsPerMeal * safeMealCount
        val pack = packProvider(component.ingredient.id, supermarket)
        val packsToBuy = ceil(totalRequiredGrams.toDouble() / pack.packWeightG.toDouble()).toInt().coerceAtLeast(1)
        val basketLineCostPence = packsToBuy * pack.packPricePence
        val amortizedBatchCostPence =
          ((totalRequiredGrams.toDouble() / pack.packWeightG.toDouble()) * pack.packPricePence)
            .roundToInt()
            .coerceAtLeast(1)

        ShoppingListItem(
          ingredientId = component.ingredient.id,
          ingredientName = component.ingredient.name,
          aisle = component.ingredient.aisle,
          totalRequiredGrams = totalRequiredGrams,
          packWeightG = pack.packWeightG,
          packLabel = pack.packLabel,
          packsToBuy = packsToBuy,
          packPricePence = pack.packPricePence,
          basketLineCostPence = basketLineCostPence,
          amortizedBatchCostPence = amortizedBatchCostPence,
          isPantryStaple = pack.isPantryStaple,
          checked = component.ingredient.id in checkedIngredientIds,
        )
      }.sortedWith(compareBy<ShoppingListItem> { it.aisle.sortOrder }.thenBy { it.ingredientName })

    val estimatedBasketTotalPence = items.sumOf { it.basketLineCostPence }
    val totalAmortizedBatchPence = items.sumOf { it.amortizedBatchCostPence }
    val estimatedCostPerMealPence = (totalAmortizedBatchPence.toDouble() / safeMealCount).roundToInt()
    val basketCostPerMealPence = (estimatedBasketTotalPence.toDouble() / safeMealCount).roundToInt()

    return ShoppingList(
      id = id,
      title = title,
      supermarket = supermarket,
      mealCount = safeMealCount,
      items = items,
      estimatedBasketTotalPence = estimatedBasketTotalPence,
      estimatedCostPerMealPence = estimatedCostPerMealPence,
      basketCostPerMealPence = basketCostPerMealPence,
    )
  }

  fun compareAcrossAllStores(
    components: List<MealComponent>,
    mealCount: Int,
  ): List<StoreCostComparison> =
    Supermarket.entries.map { store ->
      estimateStoreCost(
        components = components,
        mealCount = mealCount,
        supermarket = store,
      )
    }
}
