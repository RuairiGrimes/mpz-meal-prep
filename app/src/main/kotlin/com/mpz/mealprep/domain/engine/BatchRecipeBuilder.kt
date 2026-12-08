package com.mpz.mealprep.domain.engine

import com.mpz.mealprep.domain.model.BatchRecipe
import com.mpz.mealprep.domain.model.GeneratedMeal
import com.mpz.mealprep.domain.model.ServingTemperature

class BatchRecipeBuilder {

  fun build(
    meal: GeneratedMeal,
    servingTemperature: ServingTemperature,
  ): BatchRecipe {
    val count = meal.mealCount
    val proteinBatchG = meal.primaryProtein.batchGrams(count)
    val secondary = meal.secondaryProtein
    val carbBatchG = meal.carb.batchGrams(count)
    val vegBatchG = meal.vegetable.batchGrams(count)
    val flavorBatchG = meal.flavorBase.batchGrams(count)

    val steps = buildList {
      add(
        "Set out $count airtight meal-prep containers and weigh batch ingredients: " +
          "${proteinBatchG}g ${meal.primaryProtein.ingredient.name}, " +
          "${carbBatchG}g ${meal.carb.ingredient.name}, " +
          "${vegBatchG}g ${meal.vegetable.ingredient.name}, and " +
          "${flavorBatchG}g ${meal.flavorBase.ingredient.name}" +
          (if (secondary != null) " plus ${secondary.batchGrams(count)}g ${secondary.ingredient.name}." else "."),
      )

      if (meal.carb.ingredient.cookMinutes > 0) {
        add(
          "Prepare the carb base first: cook ${carbBatchG}g ${meal.carb.ingredient.name} " +
            "(~${meal.carb.ingredient.cookMinutes} mins) until tender, then drain/fluff to cool slightly.",
        )
      } else {
        add("Drain or portion ${carbBatchG}g ${meal.carb.ingredient.name} evenly across all $count containers.")
      }

      if (meal.primaryProtein.ingredient.cookMinutes > 0) {
        add(
          "Cook ${proteinBatchG}g ${meal.primaryProtein.ingredient.name} (~${meal.primaryProtein.ingredient.cookMinutes} mins) " +
            "using ${meal.archetype.cookingMethodSummary.replaceFirstChar { it.lowercase() }}",
        )
      } else {
        add(
          "Prep ${proteinBatchG}g ${meal.primaryProtein.ingredient.name} straight from chilled packs and divide into $count equal ${meal.primaryProtein.gramsPerMeal}g portions.",
        )
      }

      if (secondary != null) {
        val boosterAction =
          if (secondary.ingredient.cookMinutes > 0) {
            "Cook ${secondary.batchGrams(count)}g ${secondary.ingredient.name} (~${secondary.ingredient.cookMinutes} mins) and fold into the batch to lock in ${meal.targetProteinG}g protein/meal."
          } else {
            "Portion ${secondary.batchGrams(count)}g ${secondary.ingredient.name} (${secondary.gramsPerMeal}g per tub) alongside the main protein to reach ${meal.targetProteinG}g protein/meal."
          }
        add(boosterAction)
      }

      if (meal.vegetable.ingredient.cookMinutes > 0 && servingTemperature == ServingTemperature.HOT) {
        add(
          "Steam, roast, or stir-fry ${vegBatchG}g ${meal.vegetable.ingredient.name} (~${meal.vegetable.ingredient.cookMinutes} mins) until crisp-tender so they reheat without going soggy.",
        )
      } else {
        add(
          "Wash, chop, and portion ${vegBatchG}g ${meal.vegetable.ingredient.name} (${meal.vegetable.gramsPerMeal}g per container) for maximum crunch and freshness.",
        )
      }

      add(
        "Finish with ${flavorBatchG}g ${meal.flavorBase.ingredient.name} (${meal.flavorBase.gramsPerMeal}g/meal). " +
          if (servingTemperature == ServingTemperature.COLD) {
            "Keep dressing in mini pots or at the base of each box until ready to eat."
          } else {
            "Coat evenly, allow steam to escape for 10–15 mins, then seal lids."
          },
      )

      add(
        "Portion into $count equal meals (${meal.perMealMacros.proteinG.toInt()}g P · " +
          "${meal.perMealMacros.carbsG.toInt()}g C · ${meal.perMealMacros.fatG.toInt()}g F · " +
          "${meal.perMealMacros.kcal.toInt()} kcal each).",
      )
    }

    val freezeAdvice =
      if (meal.freezerOk) {
        meal.archetype.freezeGuidance
      } else {
        "Fridge-fresh meal: best stored chilled for 3–4 days rather than frozen to protect texture."
      }

    val reheatAdvice =
      if (servingTemperature == ServingTemperature.COLD) {
        "No reheating needed—eat chilled straight from the fridge."
      } else {
        meal.archetype.reheatGuidance
      }

    return BatchRecipe(
      id = "recipe_${meal.id}_x$count",
      mealName = meal.name,
      cuisineProfile = meal.archetype.cuisineProfile,
      mealCount = count,
      targetProteinG = meal.targetProteinG,
      servingTemperature = servingTemperature,
      freezerOk = meal.freezerOk,
      estimatedCookMinutes = meal.estimatedCookMinutes,
      perMealMacros = meal.perMealMacros,
      batchMacros = meal.batchMacros,
      components = meal.allComponents,
      prepSteps = steps,
      storageGuidance = meal.archetype.storageGuidance,
      reheatGuidance = reheatAdvice,
      freezeGuidance = freezeAdvice,
      constraintFitNotes = meal.constraintFitNotes,
    )
  }
}
