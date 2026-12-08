package com.mpz.mealprep.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favourite_recipes")
data class FavouriteRecipeEntity(
  @PrimaryKey val id: String,
  val title: String,
  val cuisineProfile: String,
  val mealCount: Int,
  val supermarketName: String,
  val mealJson: String,
  val recipeJson: String,
  val savedAtEpochMs: Long,
)

@Entity(tableName = "favourite_shopping_lists")
data class FavouriteShoppingListEntity(
  @PrimaryKey val id: String,
  val linkedRecipeId: String?,
  val title: String,
  val supermarketName: String,
  val mealCount: Int,
  val mealJson: String?,
  val shoppingListJson: String,
  val savedAtEpochMs: Long,
)

@Entity(tableName = "user_exclusions")
data class UserExclusionEntity(
  @PrimaryKey val key: String,
  val type: String, // "TAG" or "INGREDIENT"
  val value: String,
  val displayName: String,
  val isExcluded: Boolean,
)

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
  @PrimaryKey val id: Int = 1,
  val constraintsJson: String,
  val updatedAtEpochMs: Long,
)
