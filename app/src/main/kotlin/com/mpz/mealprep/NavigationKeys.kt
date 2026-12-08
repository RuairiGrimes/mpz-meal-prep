package com.mpz.mealprep

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object SplashRoute : NavKey
@Serializable data object ConfiguratorRoute : NavKey
@Serializable data object NutritionalExtrasRoute : NavKey
@Serializable data object ExclusionsRoute : NavKey
@Serializable data object GeneratedMealsRoute : NavKey
@Serializable data object CustomiseMealRoute : NavKey
@Serializable data class FinalRecipeRoute(val initialTab: Int = 0) : NavKey
@Serializable data class FavouritesRoute(val initialTab: Int = 0) : NavKey
