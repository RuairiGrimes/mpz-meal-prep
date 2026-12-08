package com.mpz.mealprep.domain

import com.mpz.mealprep.data.catalog.DefaultIngredientCatalog
import com.mpz.mealprep.data.catalog.DefaultMealArchetypes
import com.mpz.mealprep.domain.engine.MacroPortionSolver
import com.mpz.mealprep.domain.model.BuiltInExtraIds
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.NutritionalExtrasRegistry
import com.mpz.mealprep.domain.model.ServingTemperature
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MacroPortionSolverTest {

  private val registry = NutritionalExtrasRegistry()
  private val solver = MacroPortionSolver(registry)
  private val ingredients = DefaultIngredientCatalog.allIngredients
  private val byId = DefaultIngredientCatalog.byId
  private val archetype = DefaultMealArchetypes.allArchetypes.first { it.id == "gochujang_glaze_bowl" }

  @Test
  fun `solves protein targets from 20g to 100g accurately`() {
    val chicken = byId.getValue("chicken_breast")
    val rice = byId.getValue("basmati_rice")
    val broccoli = byId.getValue("broccoli")
    val glaze = byId.getValue("gochujang_chili_garlic")

    listOf(20, 45, 65, 85, 100).forEach { target ->
      val constraints = MealConstraints(
        mealCount = 5,
        targetProteinG = target,
        servingTemperature = ServingTemperature.HOT,
      )
      val solved = solver.solve(archetype, chicken, rice, broccoli, glaze, constraints, ingredients)

      val error = abs(solved.perMealMacros.proteinG - target)
      assertTrue(
        "Expected protein near ${target}g, got ${solved.perMealMacros.proteinG}g",
        error <= 6.0,
      )
      assertTrue(
        "Primary protein grams (${solved.primaryProtein.gramsPerMeal}g) must remain within realistic bounds",
        solved.primaryProtein.gramsPerMeal in chicken.minGramsPerMeal..chicken.maxGramsPerMeal,
      )
    }
  }

  @Test
  fun `automatically blends secondary protein booster for 95g target without exceeding max meat portion`() {
    val chicken = byId.getValue("chicken_breast")
    val rice = byId.getValue("basmati_rice")
    val broccoli = byId.getValue("broccoli")
    val glaze = byId.getValue("gochujang_chili_garlic")

    val constraints = MealConstraints(
      mealCount = 5,
      targetProteinG = 95,
      servingTemperature = ServingTemperature.HOT,
      excludedTags = setOf("tuna"),
    )
    val solved = solver.solve(archetype, chicken, rice, broccoli, glaze, constraints, ingredients)

    assertNotNull("Expected automatic secondary protein booster for 95g target", solved.secondaryProtein)
    assertTrue("Secondary booster must never be tuna", solved.secondaryProtein!!.ingredient.isTuna.not())
    assertTrue("Primary chicken should stay <= 300g", solved.primaryProtein.gramsPerMeal <= 300)
    assertTrue(
      "Combined protein (${solved.perMealMacros.proteinG}g) should be within 3g of 95g",
      abs(solved.perMealMacros.proteinG - 95.0) <= 3.0,
    )
  }

  @Test
  fun `batch macros scale linearly with meal count 1 to 8`() {
    val chicken = byId.getValue("chicken_breast")
    val rice = byId.getValue("basmati_rice")
    val broccoli = byId.getValue("broccoli")
    val glaze = byId.getValue("gochujang_chili_garlic")

    val solved5 = solver.solve(
      archetype, chicken, rice, broccoli, glaze,
      MealConstraints(mealCount = 5, targetProteinG = 60),
      ingredients,
    )
    val solved8 = solver.solve(
      archetype, chicken, rice, broccoli, glaze,
      MealConstraints(mealCount = 8, targetProteinG = 60),
      ingredients,
    )

    assertEquals(solved5.perMealMacros.kcal * 5, solved5.batchMacros.kcal, 5.0)
    assertEquals(solved8.perMealMacros.kcal * 8, solved8.batchMacros.kcal, 8.0)
    assertEquals(solved5.primaryProtein.gramsPerMeal * 8, solved8.primaryProtein.batchGrams(8))
  }

  @Test
  fun `veggie boost and lean low fat modifiers alter solved portions`() {
    val chicken = byId.getValue("chicken_breast")
    val rice = byId.getValue("basmati_rice")
    val broccoli = byId.getValue("broccoli")
    val dressing = byId.getValue("lemon_herb_olive_oil")

    val baseline = solver.solve(
      archetype, chicken, rice, broccoli, dressing,
      MealConstraints(targetProteinG = 55, selectedExtras = emptySet()),
      ingredients,
    )
    val boosted = solver.solve(
      archetype, chicken, rice, broccoli, dressing,
      MealConstraints(
        targetProteinG = 55,
        selectedExtras = setOf(BuiltInExtraIds.VEGGIE_BOOST, BuiltInExtraIds.LEAN_LOW_FAT),
      ),
      ingredients,
    )

    assertTrue(
      "Veggie boost should increase broccoli weight (${boosted.vegetable.gramsPerMeal}g vs ${baseline.vegetable.gramsPerMeal}g)",
      boosted.vegetable.gramsPerMeal > baseline.vegetable.gramsPerMeal,
    )
    assertTrue(
      "Lean modifier should reduce oil dressing grams (${boosted.flavorBase.gramsPerMeal}g vs ${baseline.flavorBase.gramsPerMeal}g)",
      boosted.flavorBase.gramsPerMeal <= baseline.flavorBase.gramsPerMeal,
    )
  }
}
