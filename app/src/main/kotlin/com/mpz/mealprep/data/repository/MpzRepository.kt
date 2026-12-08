package com.mpz.mealprep.data.repository

import com.mpz.mealprep.data.export.MpzExportSerializer
import com.mpz.mealprep.data.local.FavouriteRecipeEntity
import com.mpz.mealprep.data.local.FavouriteShoppingListEntity
import com.mpz.mealprep.data.local.MpzDatabase
import com.mpz.mealprep.data.local.UserExclusionEntity
import com.mpz.mealprep.data.local.UserPreferencesEntity
import com.mpz.mealprep.domain.model.BatchRecipe
import com.mpz.mealprep.domain.model.GeneratedMeal
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.ShoppingList
import com.mpz.mealprep.domain.model.Supermarket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class SavedFavouriteRecipe(
  val id: String,
  val meal: GeneratedMeal,
  val recipe: BatchRecipe,
  val supermarket: Supermarket,
  val savedAtEpochMs: Long,
)

data class SavedFavouriteShoppingList(
  val id: String,
  val linkedRecipeId: String?,
  val meal: GeneratedMeal?,
  val shoppingList: ShoppingList,
  val savedAtEpochMs: Long,
)

class MpzRepository(
  private val database: MpzDatabase,
  private val serializer: MpzExportSerializer,
) {
  private val recipeDao = database.favouriteRecipeDao()
  private val shoppingListDao = database.favouriteShoppingListDao()
  private val exclusionDao = database.userExclusionDao()
  private val preferencesDao = database.userPreferencesDao()

  suspend fun ensureSeeded() {
    exclusionDao.insertAllIgnore(MpzDatabase.defaultSeedExclusions)
  }

  fun observeFavouriteRecipes(): Flow<List<SavedFavouriteRecipe>> =
    recipeDao.observeAll().map { entities ->
      entities.mapNotNull { entity ->
        runCatching {
          SavedFavouriteRecipe(
            id = entity.id,
            meal = serializer.decodeMeal(entity.mealJson),
            recipe = serializer.decodeRecipe(entity.recipeJson),
            supermarket = Supermarket.entries.firstOrNull { it.name == entity.supermarketName } ?: Supermarket.TESCO,
            savedAtEpochMs = entity.savedAtEpochMs,
          )
        }.getOrNull()
      }
    }

  fun observeFavouriteShoppingLists(): Flow<List<SavedFavouriteShoppingList>> =
    shoppingListDao.observeAll().map { entities ->
      entities.mapNotNull { entity ->
        runCatching {
          SavedFavouriteShoppingList(
            id = entity.id,
            linkedRecipeId = entity.linkedRecipeId,
            meal = entity.mealJson?.let { serializer.decodeMeal(it) },
            shoppingList = serializer.decodeShoppingList(entity.shoppingListJson),
            savedAtEpochMs = entity.savedAtEpochMs,
          )
        }.getOrNull()
      }
    }

  fun observeExclusions(): Flow<List<UserExclusionEntity>> = exclusionDao.observeAll()

  fun observeSavedConstraints(): Flow<MealConstraints?> =
    preferencesDao.observe().map { entity ->
      entity?.let { runCatching { serializer.decodeConstraints(it.constraintsJson) }.getOrNull() }
    }

  suspend fun saveConstraints(constraints: MealConstraints) {
    preferencesDao.upsert(
      UserPreferencesEntity(
        id = 1,
        constraintsJson = serializer.encodeConstraints(constraints),
        updatedAtEpochMs = System.currentTimeMillis(),
      ),
    )
  }

  suspend fun setExclusion(
    type: String,
    value: String,
    displayName: String,
    isExcluded: Boolean,
  ) {
    val key = "${type.lowercase()}:$value"
    exclusionDao.upsert(
      UserExclusionEntity(
        key = key,
        type = type,
        value = value,
        displayName = displayName,
        isExcluded = isExcluded,
      ),
    )
  }

  suspend fun saveFavouriteRecipe(
    meal: GeneratedMeal,
    recipe: BatchRecipe,
    idOverride: String? = null,
  ): String {
    val id = idOverride ?: "fav_recipe_${meal.id}_${System.currentTimeMillis()}"
    recipeDao.upsert(
      FavouriteRecipeEntity(
        id = id,
        title = recipe.mealName,
        cuisineProfile = recipe.cuisineProfile,
        mealCount = recipe.mealCount,
        supermarketName = meal.supermarket.name,
        mealJson = serializer.encodeMeal(meal),
        recipeJson = serializer.encodeRecipe(recipe),
        savedAtEpochMs = System.currentTimeMillis(),
      ),
    )
    return id
  }

  suspend fun saveFavouriteShoppingList(
    shoppingList: ShoppingList,
    meal: GeneratedMeal?,
    linkedRecipeId: String? = null,
    idOverride: String? = null,
  ): String {
    val id = idOverride ?: "fav_list_${shoppingList.id}_${System.currentTimeMillis()}"
    shoppingListDao.upsert(
      FavouriteShoppingListEntity(
        id = id,
        linkedRecipeId = linkedRecipeId,
        title = shoppingList.title,
        supermarketName = shoppingList.supermarket.name,
        mealCount = shoppingList.mealCount,
        mealJson = meal?.let { serializer.encodeMeal(it) },
        shoppingListJson = serializer.encodeShoppingList(shoppingList.copy(id = id)),
        savedAtEpochMs = System.currentTimeMillis(),
      ),
    )
    return id
  }

  suspend fun deleteFavouriteRecipe(id: String) = recipeDao.deleteById(id)

  suspend fun deleteFavouriteShoppingList(id: String) = shoppingListDao.deleteById(id)
}
