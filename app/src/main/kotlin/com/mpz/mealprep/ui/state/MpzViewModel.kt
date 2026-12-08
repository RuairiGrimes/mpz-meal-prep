package com.mpz.mealprep.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mpz.mealprep.MpzAppContainer
import com.mpz.mealprep.data.local.UserExclusionEntity
import com.mpz.mealprep.data.repository.SavedFavouriteRecipe
import com.mpz.mealprep.data.repository.SavedFavouriteShoppingList
import com.mpz.mealprep.domain.engine.MealGenerationResult
import com.mpz.mealprep.domain.model.BatchRecipe
import com.mpz.mealprep.domain.model.CyclicalPreset
import com.mpz.mealprep.domain.model.FreezerPreference
import com.mpz.mealprep.domain.model.GeneratedMeal
import com.mpz.mealprep.domain.model.Ingredient
import com.mpz.mealprep.domain.model.IngredientRole
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.NutritionalExtraDefinition
import com.mpz.mealprep.domain.model.ServingTemperature
import com.mpz.mealprep.domain.model.ShoppingList
import com.mpz.mealprep.domain.model.Supermarket
import com.mpz.mealprep.domain.model.SwapCandidate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MpzUiState(
  val constraints: MealConstraints = MealConstraints(),
  val availableExtras: List<NutritionalExtraDefinition> = emptyList(),
  val allIngredients: List<Ingredient> = emptyList(),
  val archetypeCount: Int = 0,
  val exclusions: List<UserExclusionEntity> = emptyList(),
  val generationResult: MealGenerationResult? = null,
  val sessionShownFingerprints: Set<String> = emptySet(),
  val regenerationStep: Int = 0,
  val selectedMeal: GeneratedMeal? = null,
  val originalSelectedMeal: GeneratedMeal? = null,
  val previousMealForUndo: GeneratedMeal? = null,
  val finalRecipe: BatchRecipe? = null,
  val finalShoppingList: ShoppingList? = null,
  val activeSavedListId: String? = null,
  val favouriteRecipes: List<SavedFavouriteRecipe> = emptyList(),
  val favouriteShoppingLists: List<SavedFavouriteShoppingList> = emptyList(),
  val statusMessage: String? = null,
) {
  val activeExcludedCount: Int
    get() = constraints.excludedTags.size + constraints.excludedIngredientIds.size

  val isTunaExcluded: Boolean
    get() = "tuna" in constraints.excludedTags || "tuna_spring_water" in constraints.excludedIngredientIds
}

class MpzViewModel(
  private val container: MpzAppContainer,
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    MpzUiState(
      availableExtras = container.extrasRegistry.getAll(),
      allIngredients = container.allIngredients,
      archetypeCount = container.allArchetypes.size,
    ),
  )
  val uiState: StateFlow<MpzUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      container.repository.ensureSeeded()

      val savedConstraints = container.repository.observeSavedConstraints().first()
      if (savedConstraints != null) {
        _uiState.update { it.copy(constraints = savedConstraints.normalized()) }
      }

      combine(
        container.repository.observeExclusions(),
        container.repository.observeFavouriteRecipes(),
        container.repository.observeFavouriteShoppingLists(),
      ) { exclusions, favRecipes, favLists ->
        Triple(exclusions, favRecipes, favLists)
      }.collect { (exclusions, favRecipes, favLists) ->
        val excludedTags = exclusions.filter { it.type == "TAG" && it.isExcluded }.map { it.value }.toSet()
        val excludedIds = exclusions.filter { it.type == "INGREDIENT" && it.isExcluded }.map { it.value }.toSet()
        _uiState.update { state ->
          state.copy(
            exclusions = exclusions,
            constraints = state.constraints.copy(
              excludedTags = excludedTags,
              excludedIngredientIds = excludedIds,
            ),
            favouriteRecipes = favRecipes,
            favouriteShoppingLists = favLists,
          )
        }
      }
    }
  }

  // ==================== Configurator Actions ====================

  fun updateMealCount(count: Int) = updateConstraints {
    it.copy(mealCount = count.coerceIn(MealConstraints.MIN_MEAL_COUNT, MealConstraints.MAX_MEAL_COUNT))
  }

  fun updateTargetProtein(proteinG: Int) = updateConstraints {
    it.copy(targetProteinG = proteinG.coerceIn(MealConstraints.MIN_PROTEIN_G, MealConstraints.MAX_PROTEIN_G))
  }

  fun updateServingTemperature(temperature: ServingTemperature) = updateConstraints {
    it.copy(servingTemperature = temperature)
  }

  fun updateFreezerPreference(preference: FreezerPreference) = updateConstraints {
    it.copy(freezerPreference = preference)
  }

  fun updateMaxCostPence(pence: Int) = updateConstraints {
    it.copy(maxCostPerMealPence = pence.coerceIn(MealConstraints.MIN_COST_PENCE, MealConstraints.MAX_COST_PENCE))
  }

  fun updateMaxCookMinutes(minutes: Int) = updateConstraints {
    it.copy(maxCookMinutes = minutes.coerceIn(MealConstraints.MIN_COOK_MINUTES, MealConstraints.MAX_COOK_MINUTES))
  }

  fun updatePreferredSupermarket(supermarket: Supermarket) {
    updateConstraints { it.copy(preferredSupermarket = supermarket) }
    // Re-price currently displayed generated options & active meal immediately
    _uiState.update { state ->
      val updatedResult = state.generationResult?.let { res ->
        res.copy(
          meals = res.meals.map { meal ->
            container.swapService.repriceForSupermarket(meal, supermarket, state.constraints.copy(preferredSupermarket = supermarket))
          },
        )
      }
      val updatedSelected = state.selectedMeal?.let { meal ->
        container.swapService.repriceForSupermarket(meal, supermarket, state.constraints.copy(preferredSupermarket = supermarket))
      }
      state.copy(
        generationResult = updatedResult,
        selectedMeal = updatedSelected,
      )
    }
  }

  fun toggleNutritionalExtra(extraId: String) = updateConstraints { current ->
    val next =
      if (extraId in current.selectedExtras) current.selectedExtras - extraId
      else current.selectedExtras + extraId
    current.copy(selectedExtras = next)
  }

  fun applyCyclicalPreset(preset: CyclicalPreset) = updateConstraints { current ->
    current.copy(
      mealCount = preset.mealCount,
      targetProteinG = preset.targetProteinG,
      servingTemperature = preset.temperature,
      freezerPreference = preset.freezerPreference,
      maxCostPerMealPence = preset.maxCostPerMealPence,
      maxCookMinutes = preset.maxCookMinutes,
      selectedExtras = preset.extras,
    )
  }

  fun toggleTagExclusion(tag: String, displayName: String, excluded: Boolean) {
    viewModelScope.launch {
      container.repository.setExclusion(type = "TAG", value = tag, displayName = displayName, isExcluded = excluded)
    }
  }

  fun toggleIngredientExclusion(ingredient: Ingredient, excluded: Boolean) {
    viewModelScope.launch {
      container.repository.setExclusion(
        type = "INGREDIENT",
        value = ingredient.id,
        displayName = ingredient.name,
        isExcluded = excluded,
      )
    }
  }

  private fun updateConstraints(transform: (MealConstraints) -> MealConstraints) {
    val updated = transform(_uiState.value.constraints).normalized()
    _uiState.update { it.copy(constraints = updated) }
    viewModelScope.launch {
      container.repository.saveConstraints(updated)
    }
  }

  // ==================== Generation & Regeneration ====================

  fun generateMeals(freshSession: Boolean = true) {
    val state = _uiState.value
    val priorFingerprints = if (freshSession) emptySet() else state.sessionShownFingerprints
    val nextStep = if (freshSession) 0 else state.regenerationStep + 1

    val result = container.generationEngine.generateFourMeals(
      rawConstraints = state.constraints,
      sessionShownFingerprints = priorFingerprints,
      regenerationStep = nextStep,
    )

    val updatedFingerprints =
      if (result.sessionPoolCycled) {
        result.meals.map { it.fingerprint }.toSet()
      } else {
        priorFingerprints + result.meals.map { it.fingerprint }
      }

    _uiState.update {
      it.copy(
        generationResult = result,
        sessionShownFingerprints = updatedFingerprints,
        regenerationStep = nextStep,
      )
    }
  }

  fun regenerateMeals() = generateMeals(freshSession = false)

  // ==================== Customise & Component Swaps ====================

  fun selectMealForCustomisation(meal: GeneratedMeal) {
    _uiState.update {
      it.copy(
        selectedMeal = meal,
        originalSelectedMeal = meal,
        previousMealForUndo = null,
        activeSavedListId = null,
      )
    }
  }

  fun getSwapCandidates(role: IngredientRole): List<SwapCandidate> {
    val state = _uiState.value
    val meal = state.selectedMeal ?: return emptyList()
    return container.swapService.getSwapCandidates(meal, role, state.constraints)
  }

  fun applySwap(role: IngredientRole, replacement: Ingredient) {
    val state = _uiState.value
    val current = state.selectedMeal ?: return
    val updated = container.swapService.applySwap(current, role, replacement, state.constraints)
    _uiState.update {
      it.copy(
        selectedMeal = updated,
        previousMealForUndo = current,
      )
    }
  }

  fun undoLastSwap() {
    _uiState.update { state ->
      val prev = state.previousMealForUndo ?: return@update state
      state.copy(selectedMeal = prev, previousMealForUndo = null)
    }
  }

  fun resetMealToGenerated() {
    _uiState.update { state ->
      val orig = state.originalSelectedMeal ?: return@update state
      state.copy(selectedMeal = orig, previousMealForUndo = state.selectedMeal)
    }
  }

  // ==================== Finalise Recipe & UK Shopping List ====================

  fun finaliseSelectedMeal() {
    val state = _uiState.value
    val meal = state.selectedMeal ?: return
    val recipe = container.batchRecipeBuilder.build(meal, state.constraints.servingTemperature)
    val shoppingList = container.costCalculator.buildShoppingList(
      id = "list_${meal.id}_x${meal.mealCount}_${meal.supermarket.name}",
      title = meal.name,
      components = meal.allComponents,
      mealCount = meal.mealCount,
      supermarket = meal.supermarket,
    )
    _uiState.update {
      it.copy(
        finalRecipe = recipe,
        finalShoppingList = shoppingList,
        activeSavedListId = null,
      )
    }
  }

  fun switchFinalSupermarket(supermarket: Supermarket) {
    val state = _uiState.value
    val meal = state.selectedMeal
    val currentList = state.finalShoppingList ?: return
    val checkedIds = currentList.items.filter { it.checked }.map { it.ingredientId }.toSet()

    val updatedMeal = meal?.let {
      container.swapService.repriceForSupermarket(it, supermarket, state.constraints.copy(preferredSupermarket = supermarket))
    }
    val components = updatedMeal?.allComponents ?: return
    val updatedList = container.costCalculator.buildShoppingList(
      id = currentList.id,
      title = currentList.title,
      components = components,
      mealCount = currentList.mealCount,
      supermarket = supermarket,
      checkedIngredientIds = checkedIds,
    )

    _uiState.update {
      it.copy(
        selectedMeal = updatedMeal,
        finalShoppingList = updatedList,
      )
    }
    persistActiveSavedListIfLinked(updatedList, updatedMeal)
  }

  fun rescaleFinalMealCount(newMealCount: Int) {
    val state = _uiState.value
    val meal = state.selectedMeal ?: return
    val currentList = state.finalShoppingList
    val checkedIds = currentList?.items?.filter { it.checked }?.map { it.ingredientId }?.toSet() ?: emptySet()

    val rescaledMeal = container.swapService.rescaleMealCount(meal, newMealCount, meal.supermarket)
    val updatedRecipe = container.batchRecipeBuilder.build(rescaledMeal, state.constraints.servingTemperature)
    val updatedList = container.costCalculator.buildShoppingList(
      id = currentList?.id ?: "list_${rescaledMeal.id}_x$newMealCount",
      title = rescaledMeal.name,
      components = rescaledMeal.allComponents,
      mealCount = rescaledMeal.mealCount,
      supermarket = rescaledMeal.supermarket,
      checkedIngredientIds = checkedIds,
    )

    _uiState.update {
      it.copy(
        selectedMeal = rescaledMeal,
        finalRecipe = updatedRecipe,
        finalShoppingList = updatedList,
      )
    }
    persistActiveSavedListIfLinked(updatedList, rescaledMeal)
  }

  fun toggleShoppingItemChecked(ingredientId: String) {
    val state = _uiState.value
    val currentList = state.finalShoppingList ?: return
    val updatedItems =
      currentList.items.map { item ->
        if (item.ingredientId == ingredientId) item.copy(checked = !item.checked) else item
      }
    val updatedList = currentList.copy(items = updatedItems)
    _uiState.update { it.copy(finalShoppingList = updatedList) }
    persistActiveSavedListIfLinked(updatedList, state.selectedMeal)
  }

  private fun persistActiveSavedListIfLinked(list: ShoppingList, meal: GeneratedMeal?) {
    val savedId = _uiState.value.activeSavedListId ?: return
    viewModelScope.launch {
      container.repository.saveFavouriteShoppingList(
        shoppingList = list,
        meal = meal,
        idOverride = savedId,
      )
    }
  }

  // ==================== Favourites Persistence & Actions ====================

  fun saveBothToFavourites() {
    val state = _uiState.value
    val meal = state.selectedMeal ?: return
    val recipe = state.finalRecipe ?: return
    val shoppingList = state.finalShoppingList ?: return
    viewModelScope.launch {
      val recipeId = container.repository.saveFavouriteRecipe(meal, recipe)
      val listId = container.repository.saveFavouriteShoppingList(shoppingList, meal, linkedRecipeId = recipeId)
      _uiState.update {
        it.copy(
          activeSavedListId = listId,
          statusMessage = "Saved recipe & ${shoppingList.supermarket.displayName} shopping list to Favourites",
        )
      }
    }
  }

  fun saveRecipeOnlyToFavourites() {
    val state = _uiState.value
    val meal = state.selectedMeal ?: return
    val recipe = state.finalRecipe ?: return
    viewModelScope.launch {
      container.repository.saveFavouriteRecipe(meal, recipe)
      _uiState.update { it.copy(statusMessage = "Saved recipe to Favourites") }
    }
  }

  fun saveShoppingListOnlyToFavourites() {
    val state = _uiState.value
    val meal = state.selectedMeal
    val shoppingList = state.finalShoppingList ?: return
    viewModelScope.launch {
      val listId = container.repository.saveFavouriteShoppingList(shoppingList, meal)
      _uiState.update {
        it.copy(
          activeSavedListId = listId,
          statusMessage = "Saved ${shoppingList.supermarket.displayName} shopping list to Favourites",
        )
      }
    }
  }

  fun openFavouriteRecipe(saved: SavedFavouriteRecipe) {
    val shoppingList = container.costCalculator.buildShoppingList(
      id = "list_${saved.id}",
      title = saved.recipe.mealName,
      components = saved.meal.allComponents,
      mealCount = saved.meal.mealCount,
      supermarket = saved.supermarket,
    )
    _uiState.update {
      it.copy(
        selectedMeal = saved.meal,
        originalSelectedMeal = saved.meal,
        previousMealForUndo = null,
        finalRecipe = saved.recipe,
        finalShoppingList = shoppingList,
        activeSavedListId = null,
      )
    }
  }

  fun openFavouriteShoppingList(saved: SavedFavouriteShoppingList) {
    val meal = saved.meal
    val recipe = meal?.let {
      container.batchRecipeBuilder.build(
        it,
        if (it.hotOk) ServingTemperature.HOT else ServingTemperature.COLD,
      )
    }
    _uiState.update {
      it.copy(
        selectedMeal = meal,
        originalSelectedMeal = meal,
        previousMealForUndo = null,
        finalRecipe = recipe,
        finalShoppingList = saved.shoppingList,
        activeSavedListId = saved.id,
      )
    }
  }

  fun recustomiseFavouriteRecipe(saved: SavedFavouriteRecipe) {
    _uiState.update { state ->
      state.copy(
        constraints = state.constraints.copy(
          mealCount = saved.meal.mealCount,
          targetProteinG = saved.meal.targetProteinG,
          preferredSupermarket = saved.supermarket,
        ),
        selectedMeal = saved.meal,
        originalSelectedMeal = saved.meal,
        previousMealForUndo = null,
        activeSavedListId = null,
      )
    }
  }

  fun updateFavouriteRecipeStoreAndBatch(
    saved: SavedFavouriteRecipe,
    supermarket: Supermarket,
    mealCount: Int,
  ) {
    val rescaled = container.swapService.rescaleMealCount(saved.meal, mealCount, supermarket)
    val updatedRecipe = container.batchRecipeBuilder.build(rescaled, saved.recipe.servingTemperature)
    viewModelScope.launch {
      container.repository.saveFavouriteRecipe(
        meal = rescaled,
        recipe = updatedRecipe,
        idOverride = saved.id,
      )
    }
  }

  fun updateFavouriteListStoreAndBatch(
    saved: SavedFavouriteShoppingList,
    supermarket: Supermarket,
    mealCount: Int,
  ) {
    val meal = saved.meal ?: return
    val checkedIds = saved.shoppingList.items.filter { it.checked }.map { it.ingredientId }.toSet()
    val rescaled = container.swapService.rescaleMealCount(meal, mealCount, supermarket)
    val rebuilt = container.costCalculator.buildShoppingList(
      id = saved.id,
      title = saved.shoppingList.title,
      components = rescaled.allComponents,
      mealCount = rescaled.mealCount,
      supermarket = supermarket,
      checkedIngredientIds = checkedIds,
    )
    viewModelScope.launch {
      container.repository.saveFavouriteShoppingList(
        shoppingList = rebuilt,
        meal = rescaled,
        linkedRecipeId = saved.linkedRecipeId,
        idOverride = saved.id,
      )
    }
  }

  fun deleteFavouriteRecipe(id: String) {
    viewModelScope.launch {
      container.repository.deleteFavouriteRecipe(id)
      _uiState.update { it.copy(statusMessage = "Removed favourite recipe") }
    }
  }

  fun deleteFavouriteShoppingList(id: String) {
    viewModelScope.launch {
      container.repository.deleteFavouriteShoppingList(id)
      _uiState.update { it.copy(statusMessage = "Removed favourite shopping list") }
    }
  }

  // ==================== Export Helpers ====================

  fun buildShareTextForFinal(includeJson: Boolean = false): String {
    val state = _uiState.value
    val recipe = state.finalRecipe
    val list = state.finalShoppingList
    return when {
      includeJson -> container.exportSerializer.exportBundleJson(recipe, list)
      recipe != null && list != null -> container.exportSerializer.formatCompletePrepAsText(recipe, list)
      recipe != null -> container.exportSerializer.formatRecipeAsText(recipe)
      list != null -> container.exportSerializer.formatShoppingListAsText(list)
      else -> ""
    }
  }

  fun formatRecipeShareText(recipe: BatchRecipe): String =
    container.exportSerializer.formatRecipeAsText(recipe)

  fun formatShoppingListShareText(list: ShoppingList): String =
    container.exportSerializer.formatShoppingListAsText(list)

  fun clearStatusMessage() {
    _uiState.update { it.copy(statusMessage = null) }
  }

  companion object {
    fun factory(container: MpzAppContainer): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MpzViewModel(container) as T
      }
  }
}
