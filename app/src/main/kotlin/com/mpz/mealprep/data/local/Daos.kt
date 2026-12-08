package com.mpz.mealprep.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavouriteRecipeDao {
  @Query("SELECT * FROM favourite_recipes ORDER BY savedAtEpochMs DESC")
  fun observeAll(): Flow<List<FavouriteRecipeEntity>>

  @Query("SELECT * FROM favourite_recipes WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): FavouriteRecipeEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: FavouriteRecipeEntity)

  @Query("DELETE FROM favourite_recipes WHERE id = :id")
  suspend fun deleteById(id: String)
}

@Dao
interface FavouriteShoppingListDao {
  @Query("SELECT * FROM favourite_shopping_lists ORDER BY savedAtEpochMs DESC")
  fun observeAll(): Flow<List<FavouriteShoppingListEntity>>

  @Query("SELECT * FROM favourite_shopping_lists WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): FavouriteShoppingListEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: FavouriteShoppingListEntity)

  @Query("DELETE FROM favourite_shopping_lists WHERE id = :id")
  suspend fun deleteById(id: String)
}

@Dao
interface UserExclusionDao {
  @Query("SELECT * FROM user_exclusions ORDER BY type DESC, displayName ASC")
  fun observeAll(): Flow<List<UserExclusionEntity>>

  @Query("SELECT COUNT(*) FROM user_exclusions")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: UserExclusionEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAllIgnore(entities: List<UserExclusionEntity>)
}

@Dao
interface UserPreferencesDao {
  @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
  fun observe(): Flow<UserPreferencesEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: UserPreferencesEntity)
}
