package com.mpz.mealprep

import android.app.Application
import com.mpz.mealprep.data.catalog.DefaultIngredientCatalog
import com.mpz.mealprep.data.catalog.DefaultMealArchetypes
import com.mpz.mealprep.data.catalog.DefaultUkSupermarketPricing
import com.mpz.mealprep.data.export.MpzExportSerializer
import com.mpz.mealprep.data.local.MpzDatabase
import com.mpz.mealprep.data.repository.MpzRepository
import com.mpz.mealprep.domain.engine.BatchRecipeBuilder
import com.mpz.mealprep.domain.engine.MacroPortionSolver
import com.mpz.mealprep.domain.engine.MealGenerationEngine
import com.mpz.mealprep.domain.engine.MealSwapService
import com.mpz.mealprep.domain.engine.UkSupermarketCostCalculator
import com.mpz.mealprep.domain.model.NutritionalExtrasRegistry

class MpzAppContainer(application: Application) {
  val extrasRegistry = NutritionalExtrasRegistry()
  val allIngredients = DefaultIngredientCatalog.allIngredients
  val allArchetypes = DefaultMealArchetypes.allArchetypes

  val costCalculator = UkSupermarketCostCalculator { ingredientId, store ->
    DefaultUkSupermarketPricing.getPack(ingredientId, store)
  }
  val portionSolver = MacroPortionSolver(extrasRegistry)
  val generationEngine = MealGenerationEngine(
    allIngredients = allIngredients,
    allArchetypes = allArchetypes,
    solver = portionSolver,
    costCalculator = costCalculator,
    extrasRegistry = extrasRegistry,
  )
  val swapService = MealSwapService(
    allIngredients = allIngredients,
    solver = portionSolver,
    costCalculator = costCalculator,
    extrasRegistry = extrasRegistry,
  )
  val batchRecipeBuilder = BatchRecipeBuilder()
  val exportSerializer = MpzExportSerializer()

  private val database: MpzDatabase = MpzDatabase.create(application)
  val repository = MpzRepository(database, exportSerializer)
}

class MpzApplication : Application() {
  lateinit var appContainer: MpzAppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    appContainer = MpzAppContainer(this)
  }
}
