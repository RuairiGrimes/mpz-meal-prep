package com.mpz.mealprep

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.mpz.mealprep.ui.components.GlassFloatingBottomBar
import com.mpz.mealprep.ui.components.MpzNavTab
import com.mpz.mealprep.ui.screens.ConfiguratorScreen
import com.mpz.mealprep.ui.screens.CustomiseMealScreen
import com.mpz.mealprep.ui.screens.ExclusionsScreen
import com.mpz.mealprep.ui.screens.FavouritesScreen
import com.mpz.mealprep.ui.screens.FinalRecipeScreen
import com.mpz.mealprep.ui.screens.GeneratedMealsScreen
import com.mpz.mealprep.ui.screens.NutritionalExtrasScreen
import com.mpz.mealprep.ui.screens.SplashScreen
import com.mpz.mealprep.ui.state.MpzViewModel

@Composable
fun MpzNavigation(
  viewModel: MpzViewModel,
) {
  val backStack = rememberNavBackStack(SplashRoute)
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  fun popBack() {
    if (backStack.size > 1) {
      backStack.removeLastOrNull()
    }
  }

  fun restartToSplash() {
    viewModel.restartFromScratch()
    backStack.clear()
    backStack.add(SplashRoute)
  }

  fun switchTopTab(tab: MpzNavTab) {
    val target: NavKey = when (tab) {
      MpzNavTab.PREP -> ConfiguratorRoute
      MpzNavTab.MEALS -> {
        if (uiState.generationResult == null) {
          viewModel.generateMeals(freshSession = true)
        }
        GeneratedMealsRoute
      }
      MpzNavTab.PLAN -> FinalRecipeRoute(initialTab = 0)
      MpzNavTab.SAVED -> FavouritesRoute(initialTab = 0)
    }
    if (backStack.lastOrNull() == target) return
    backStack.clear()
    if (target != ConfiguratorRoute) {
      backStack.add(ConfiguratorRoute)
    }
    backStack.add(target)
  }

  val currentRoute = backStack.lastOrNull()
  val activeBottomTab: MpzNavTab? = when (currentRoute) {
    is ConfiguratorRoute -> MpzNavTab.PREP
    is GeneratedMealsRoute -> MpzNavTab.MEALS
    is FinalRecipeRoute -> MpzNavTab.PLAN
    is FavouritesRoute -> MpzNavTab.SAVED
    else -> null
  }

  Box(modifier = Modifier.fillMaxSize()) {
    NavDisplay(
      backStack = backStack,
      onBack = { popBack() },
      transitionSpec = {
        (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
          scaleIn(initialScale = 0.97f, animationSpec = tween(260, easing = FastOutSlowInEasing)))
          .togetherWith(fadeOut(tween(180)))
      },
      popTransitionSpec = {
        fadeIn(tween(240)).togetherWith(fadeOut(tween(180)))
      },
      entryProvider =
        entryProvider {
          entry<SplashRoute> {
            SplashScreen(
              favouritesCount = uiState.favouriteRecipes.size + uiState.favouriteShoppingLists.size,
              ingredientCount = uiState.allIngredients.size,
              archetypeCount = uiState.archetypeCount,
              onStartPrep = {
                backStack.clear()
                backStack.add(ConfiguratorRoute)
              },
              onOpenFavourites = {
                backStack.clear()
                backStack.add(ConfiguratorRoute)
                backStack.add(FavouritesRoute(initialTab = 0))
              },
            )
          }

          entry<ConfiguratorRoute> {
            ConfiguratorScreen(
              uiState = uiState,
              onMealCountChange = viewModel::updateMealCount,
              onProteinChange = viewModel::updateTargetProtein,
              onTemperatureChange = viewModel::updateServingTemperature,
              onFreezerChange = viewModel::updateFreezerPreference,
              onMaxCostPenceChange = viewModel::updateMaxCostPence,
              onMaxCookMinutesChange = viewModel::updateMaxCookMinutes,
              onSupermarketChange = viewModel::updatePreferredSupermarket,
              onApplyPreset = viewModel::applyCyclicalPreset,
              onOpenExtras = { backStack.add(NutritionalExtrasRoute) },
              onOpenExclusions = { backStack.add(ExclusionsRoute) },
              onRestart = ::restartToSplash,
              onGenerateMeals = {
                viewModel.generateMeals(freshSession = true)
                backStack.add(GeneratedMealsRoute)
              },
            )
          }

          entry<NutritionalExtrasRoute> {
            NutritionalExtrasScreen(
              availableExtras = uiState.availableExtras,
              selectedExtraIds = uiState.constraints.selectedExtras,
              onToggleExtra = viewModel::toggleNutritionalExtra,
              onBack = { popBack() },
            )
          }

          entry<ExclusionsRoute> {
            ExclusionsScreen(
              exclusions = uiState.exclusions,
              allIngredients = uiState.allIngredients,
              excludedIngredientIds = uiState.constraints.excludedIngredientIds,
              onToggleTagExclusion = viewModel::toggleTagExclusion,
              onToggleIngredientExclusion = viewModel::toggleIngredientExclusion,
              onBack = { popBack() },
            )
          }

          entry<GeneratedMealsRoute> {
            GeneratedMealsScreen(
              uiState = uiState,
              onSupermarketChange = viewModel::updatePreferredSupermarket,
              onRegenerate = viewModel::regenerateMeals,
              onSelectMeal = { meal ->
                viewModel.selectMealForCustomisation(meal)
                backStack.add(CustomiseMealRoute)
              },
              onBackToConfigurator = { switchTopTab(MpzNavTab.PREP) },
              onRestart = ::restartToSplash,
            )
          }

          entry<CustomiseMealRoute> {
            CustomiseMealScreen(
              uiState = uiState,
              getSwapCandidates = viewModel::getSwapCandidates,
              onApplySwap = viewModel::applySwap,
              onUndoSwap = viewModel::undoLastSwap,
              onResetMeal = viewModel::resetMealToGenerated,
              onFinaliseMeal = {
                viewModel.finaliseSelectedMeal()
                backStack.add(FinalRecipeRoute(initialTab = 0))
              },
              onBack = { popBack() },
            )
          }

          entry<FinalRecipeRoute> { key ->
            FinalRecipeScreen(
              uiState = uiState,
              initialTab = key.initialTab,
              onSwitchSupermarket = viewModel::switchFinalSupermarket,
              onRescaleMealCount = viewModel::rescaleFinalMealCount,
              onUpdateRecipeNotes = viewModel::updateRecipeNotes,
              onToggleShoppingItem = viewModel::toggleShoppingItemChecked,
              onAddShoppingItem = viewModel::addShoppingListItem,
              onEditShoppingItem = viewModel::editShoppingListItem,
              onDeleteShoppingItem = viewModel::deleteShoppingListItem,
              onSaveBoth = viewModel::saveBothToFavourites,
              onSaveRecipeOnly = viewModel::saveRecipeOnlyToFavourites,
              onSaveListOnly = viewModel::saveShoppingListOnlyToFavourites,
              onBuildShareText = viewModel::buildShareTextForFinal,
              onGoToMeals = { switchTopTab(MpzNavTab.MEALS) },
              onRestart = ::restartToSplash,
              onClearStatus = viewModel::clearStatusMessage,
            )
          }

          entry<FavouritesRoute> { key ->
            FavouritesScreen(
              uiState = uiState,
              initialTab = key.initialTab,
              onOpenRecipe = { saved ->
                viewModel.openFavouriteRecipe(saved)
                backStack.add(FinalRecipeRoute(initialTab = 0))
              },
              onRecustomiseRecipe = { saved ->
                viewModel.recustomiseFavouriteRecipe(saved)
                backStack.add(CustomiseMealRoute)
              },
              onUpdateRecipeStoreAndBatch = viewModel::updateFavouriteRecipeStoreAndBatch,
              onDeleteRecipe = viewModel::deleteFavouriteRecipe,
              onOpenShoppingList = { saved ->
                viewModel.openFavouriteShoppingList(saved)
                backStack.add(FinalRecipeRoute(initialTab = 1))
              },
              onUpdateListStoreAndBatch = viewModel::updateFavouriteListStoreAndBatch,
              onDeleteShoppingList = viewModel::deleteFavouriteShoppingList,
              onShareRecipeText = { saved -> viewModel.formatRecipeShareText(saved.recipe) },
              onShareListText = { saved -> viewModel.formatShoppingListShareText(saved.shoppingList) },
              onClearStatus = viewModel::clearStatusMessage,
            )
          }
        },
    )

    // Floating 2026 Frosted-Glass Bottom Dock
    AnimatedVisibility(
      visible = activeBottomTab != null,
      enter = slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(220)),
      exit = slideOutVertically(tween(200)) { it } + fadeOut(tween(160)),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      GlassFloatingBottomBar(
        activeTab = activeBottomTab ?: MpzNavTab.PREP,
        savedCount = uiState.favouriteRecipes.size + uiState.favouriteShoppingLists.size,
        hasActivePlan = uiState.finalRecipe != null || uiState.finalShoppingList != null,
        onSelectTab = ::switchTopTab,
      )
    }
  }
}
