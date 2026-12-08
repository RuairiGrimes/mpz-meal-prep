package com.mpz.mealprep.data.export

import com.mpz.mealprep.domain.model.BatchRecipe
import com.mpz.mealprep.domain.model.GeneratedMeal
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.ShoppingList
import com.mpz.mealprep.domain.model.formatGbp
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class MpzExportBundle(
  val app: String = "MPZ (Meal Prep Zone)",
  val schemaVersion: Int = 1,
  val recipe: BatchRecipe? = null,
  val shoppingList: ShoppingList? = null,
)

class MpzExportSerializer(
  private val json: Json = defaultJson,
) {
  fun encodeMeal(meal: GeneratedMeal): String = json.encodeToString(meal)
  fun decodeMeal(raw: String): GeneratedMeal = json.decodeFromString(raw)

  fun encodeRecipe(recipe: BatchRecipe): String = json.encodeToString(recipe)
  fun decodeRecipe(raw: String): BatchRecipe = json.decodeFromString(raw)

  fun encodeShoppingList(list: ShoppingList): String = json.encodeToString(list)
  fun decodeShoppingList(raw: String): ShoppingList = json.decodeFromString(raw)

  fun encodeConstraints(constraints: MealConstraints): String = json.encodeToString(constraints)
  fun decodeConstraints(raw: String): MealConstraints = json.decodeFromString(raw)

  fun exportBundleJson(recipe: BatchRecipe?, shoppingList: ShoppingList?): String =
    json.encodeToString(MpzExportBundle(recipe = recipe, shoppingList = shoppingList))

  fun decodeBundleJson(raw: String): MpzExportBundle = json.decodeFromString(raw)

  fun formatRecipeAsText(recipe: BatchRecipe): String = buildString {
    appendLine("MPZ (Meal Prep Zone) — Batch Recipe")
    appendLine("======================================")
    appendLine(recipe.mealName)
    appendLine("${recipe.cuisineProfile} · ${recipe.mealCount} meals · ~${recipe.estimatedCookMinutes} mins")
    appendLine(
      "Per Meal: ${recipe.perMealMacros.proteinG.toInt()}g P | ${recipe.perMealMacros.carbsG.toInt()}g C | " +
        "${recipe.perMealMacros.fatG.toInt()}g F | ${recipe.perMealMacros.fiberG.toInt()}g Fibre | ${recipe.perMealMacros.kcal.toInt()} kcal",
    )
    appendLine(
      "Batch Total (${recipe.mealCount}x): ${recipe.batchMacros.proteinG.toInt()}g P | ${recipe.batchMacros.carbsG.toInt()}g C | " +
        "${recipe.batchMacros.fatG.toInt()}g F | ${recipe.batchMacros.kcal.toInt()} kcal",
    )
    appendLine()
    appendLine("Ingredients (Batch / Per Meal):")
    recipe.components.forEach { c ->
      val boostTag = if (c.isSecondaryProteinBooster) " [Protein Booster]" else ""
      appendLine("- ${c.batchGrams(recipe.mealCount)}g ${c.ingredient.name}$boostTag (${c.gramsPerMeal}g/meal)")
    }
    appendLine()
    appendLine("Batch Prep Steps:")
    recipe.prepSteps.forEachIndexed { index, step ->
      appendLine("${index + 1}. $step")
    }
    appendLine()
    appendLine("Storage: ${recipe.storageGuidance}")
    appendLine("Reheating: ${recipe.reheatGuidance}")
    appendLine("Freezing: ${recipe.freezeGuidance}")
    if (recipe.userNotes.isNotBlank()) {
      appendLine()
      appendLine("Personal Notes:")
      appendLine(recipe.userNotes.trim())
    }
  }.trimEnd()

  fun formatShoppingListAsText(list: ShoppingList): String = buildString {
    appendLine("MPZ (Meal Prep Zone) — UK Shopping List")
    appendLine("======================================")
    appendLine("${list.title} (${list.mealCount} meals)")
    appendLine("Supermarket: ${list.supermarket.displayName}")
    appendLine("Est. Cost per Meal: ${list.estimatedCostPerMealPence.formatGbp()}")
    appendLine("Est. Basket Total: ${list.estimatedBasketTotalPence.formatGbp()}")
    appendLine()
    list.groupedByAisle.forEach { (aisle, aisleItems) ->
      appendLine("[${aisle.label}]")
      aisleItems.forEach { item ->
        val box = if (item.checked) "[x]" else "[ ]"
        val line =
          if (item.isCustom || item.totalRequiredGrams <= 0) {
            "$box ${item.ingredientName} — ${item.packsToBuy}x ${item.packLabel} (${item.basketLineCostPence.formatGbp()})"
          } else {
            "$box ${item.ingredientName} — ${item.totalRequiredGrams}g needed -> " +
              "${item.packsToBuy}x ${item.packLabel} (${item.basketLineCostPence.formatGbp()})"
          }
        appendLine(line)
      }
      appendLine()
    }
  }.trimEnd()

  fun formatCompletePrepAsText(recipe: BatchRecipe, list: ShoppingList): String =
    "${formatRecipeAsText(recipe)}\n\n${formatShoppingListAsText(list)}"

  companion object {
    val defaultJson = Json {
      prettyPrint = true
      ignoreUnknownKeys = true
      encodeDefaults = true
    }
  }
}
