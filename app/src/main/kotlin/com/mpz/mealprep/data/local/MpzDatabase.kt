package com.mpz.mealprep.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    FavouriteRecipeEntity::class,
    FavouriteShoppingListEntity::class,
    UserExclusionEntity::class,
    UserPreferencesEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class MpzDatabase : RoomDatabase() {
  abstract fun favouriteRecipeDao(): FavouriteRecipeDao
  abstract fun favouriteShoppingListDao(): FavouriteShoppingListDao
  abstract fun userExclusionDao(): UserExclusionDao
  abstract fun userPreferencesDao(): UserPreferencesDao

  companion object {
    const val DB_NAME = "mpz_meal_prep.db"

    val defaultSeedExclusions: List<UserExclusionEntity> =
      listOf(
        // Tuna is pre-configured as excluded by default (toggleable in Exclusions screen)
        UserExclusionEntity("tag:tuna", "TAG", "tuna", "Tuna (Default Guardrail)", isExcluded = true),
        UserExclusionEntity("tag:fish", "TAG", "fish", "All Fish", isExcluded = false),
        UserExclusionEntity("tag:shellfish", "TAG", "shellfish", "Shellfish / Prawns", isExcluded = false),
        UserExclusionEntity("tag:dairy", "TAG", "dairy", "Dairy (Yogurt / Cottage Cheese)", isExcluded = false),
        UserExclusionEntity("tag:eggs", "TAG", "eggs", "Eggs & Egg Whites", isExcluded = false),
        UserExclusionEntity("tag:soy", "TAG", "soy", "Soy (Tofu / Edamame / Soy Sauce)", isExcluded = false),
        UserExclusionEntity("tag:gluten", "TAG", "gluten", "Gluten (Pasta / Wraps / Oats)", isExcluded = false),
        UserExclusionEntity("tag:nuts", "TAG", "nuts", "Tree Nuts (Almonds / Pesto / Romesco)", isExcluded = false),
        UserExclusionEntity("tag:peanuts", "TAG", "peanuts", "Peanuts (Satay / Peanut Sauce)", isExcluded = false),
        UserExclusionEntity("tag:sesame", "TAG", "sesame", "Sesame & Tahini", isExcluded = false),
        UserExclusionEntity("tag:pork", "TAG", "pork", "Pork, Bacon & Gammon", isExcluded = false),
        UserExclusionEntity("tag:red_meat", "TAG", "red_meat", "Red Meat (Beef / Lamb / Pork / Venison)", isExcluded = false),
        UserExclusionEntity("tag:poultry", "TAG", "poultry", "Poultry (Chicken / Turkey / Duck)", isExcluded = false),
      )

    fun create(context: Context): MpzDatabase =
      Room.databaseBuilder(
        context.applicationContext,
        MpzDatabase::class.java,
        DB_NAME,
      ).build()
  }
}
