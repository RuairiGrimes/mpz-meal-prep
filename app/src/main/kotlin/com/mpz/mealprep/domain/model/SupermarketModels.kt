package com.mpz.mealprep.domain.model

import kotlinx.serialization.Serializable
import java.util.Locale

@Serializable
enum class Supermarket(val displayName: String, val valueProfile: String) {
  LIDL("Lidl", "Everyday value & large packs"),
  ASDA("Asda", "Budget mainstream UK packs"),
  TESCO("Tesco", "Wide UK range & Clubcard staples"),
  MS("M&S", "Premium quality & curated cuts"),
}

@Serializable
enum class AvailabilityTier {
  CORE_STAPLE,
  STANDARD,
  SPECIALTY,
}

@Serializable
data class SupermarketPack(
  val ingredientId: String,
  val store: Supermarket,
  val packWeightG: Int,
  val packPricePence: Int,
  val packLabel: String,
  val isPantryStaple: Boolean = false,
  val availability: AvailabilityTier = AvailabilityTier.CORE_STAPLE,
)

@Serializable
data class ShoppingListItem(
  val ingredientId: String,
  val ingredientName: String,
  val aisle: AisleCategory,
  val totalRequiredGrams: Int,
  val packWeightG: Int,
  val packLabel: String,
  val packsToBuy: Int,
  val packPricePence: Int,
  val basketLineCostPence: Int,
  val amortizedBatchCostPence: Int,
  val isPantryStaple: Boolean,
  val checked: Boolean = false,
  val isCustom: Boolean = false,
)

@Serializable
data class ShoppingList(
  val id: String,
  val title: String,
  val supermarket: Supermarket,
  val mealCount: Int,
  val items: List<ShoppingListItem>,
  val estimatedBasketTotalPence: Int,
  val estimatedCostPerMealPence: Int,
  val basketCostPerMealPence: Int,
) {
  val groupedByAisle: Map<AisleCategory, List<ShoppingListItem>>
    get() = items.groupBy { it.aisle }.toSortedMap(compareBy { it.sortOrder })

  fun recalculateTotals(): ShoppingList {
    val safeMeals = mealCount.coerceAtLeast(1)
    val basketTotal = items.sumOf { it.basketLineCostPence }
    val amortizedTotal = items.sumOf { it.amortizedBatchCostPence }
    return copy(
      estimatedBasketTotalPence = basketTotal,
      estimatedCostPerMealPence = (amortizedTotal + safeMeals / 2) / safeMeals,
      basketCostPerMealPence = (basketTotal + safeMeals / 2) / safeMeals,
    )
  }
}

@Serializable
data class StoreCostComparison(
  val supermarket: Supermarket,
  val estimatedCostPerMealPence: Int,
  val estimatedBasketTotalPence: Int,
)

fun Int.formatGbp(): String {
  val pounds = this / 100.0
  return String.format(Locale.UK, "£%.2f", pounds)
}
