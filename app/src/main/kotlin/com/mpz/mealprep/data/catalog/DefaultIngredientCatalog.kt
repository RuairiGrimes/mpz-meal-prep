package com.mpz.mealprep.data.catalog

import com.mpz.mealprep.domain.model.Ingredient

object DefaultIngredientCatalog {

  internal val allEntries: List<CatalogEntry> =
    ProteinCatalog.entries +
      CarbCatalog.entries +
      VegetableCatalog.entries +
      FlavorCatalog.entries

  val allIngredients: List<Ingredient> = allEntries.map { it.ingredient }

  val byId: Map<String, Ingredient> = allIngredients.associateBy { it.id }

  init {
    require(byId.size == allIngredients.size) {
      val dupes = allIngredients.groupBy { it.id }.filterValues { it.size > 1 }.keys
      "Duplicate ingredient IDs detected in catalog: $dupes"
    }
  }
}
