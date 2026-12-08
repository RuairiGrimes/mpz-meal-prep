package com.mpz.mealprep.domain.model

object BuiltInExtraIds {
  const val FIBRE_BOOST = "fibre_boost"
  const val VEGGIE_BOOST = "veggie_boost"
  const val LOW_GLYCEMIC = "low_glycemic"
  const val HIGH_SATIETY_VOLUME = "high_satiety_volume"
  const val LEAN_LOW_FAT = "lean_low_fat"
  const val HIGH_PROTEIN_DENSITY = "high_protein_density"
}

data class PortionModifierMultipliers(
  val carbMultiplier: Double = 1.0,
  val vegetableMultiplier: Double = 1.0,
  val flavorFatMultiplier: Double = 1.0,
)

interface NutritionalExtraDefinition {
  val id: String
  val title: String
  val shortLabel: String
  val description: String
  val portionMultipliers: PortionModifierMultipliers
    get() = PortionModifierMultipliers()

  /**
   * Evaluates how well a solved meal satisfies this nutritional extra.
   * Positive values reward matching meals; negative values penalize mismatches.
   */
  fun scoreAdjustment(meal: GeneratedMeal): Double

  /**
   * Returns true if the meal clearly meets this modifier's goal so UI badges can highlight it.
   */
  fun isSatisfiedBy(meal: GeneratedMeal): Boolean
}

class NutritionalExtrasRegistry(
  initialExtras: List<NutritionalExtraDefinition> = defaultBuiltInExtras(),
) {
  private val extrasById = LinkedHashMap<String, NutritionalExtraDefinition>()

  init {
    initialExtras.forEach { register(it) }
  }

  fun register(extra: NutritionalExtraDefinition) {
    extrasById[extra.id] = extra
  }

  fun getAll(): List<NutritionalExtraDefinition> = extrasById.values.toList()

  fun getById(id: String): NutritionalExtraDefinition? = extrasById[id]

  fun resolveSelected(ids: Set<String>): List<NutritionalExtraDefinition> =
    ids.mapNotNull { extrasById[it] }

  fun combinedMultipliers(selectedIds: Set<String>): PortionModifierMultipliers {
    var carb = 1.0
    var veg = 1.0
    var flavor = 1.0
    resolveSelected(selectedIds).forEach { extra ->
      val m = extra.portionMultipliers
      carb *= m.carbMultiplier
      veg *= m.vegetableMultiplier
      flavor *= m.flavorFatMultiplier
    }
    return PortionModifierMultipliers(
      carbMultiplier = carb.coerceIn(0.75, 1.35),
      vegetableMultiplier = veg.coerceIn(0.85, 1.65),
      flavorFatMultiplier = flavor.coerceIn(0.60, 1.15),
    )
  }

  companion object {
    fun defaultBuiltInExtras(): List<NutritionalExtraDefinition> =
      listOf(
        object : NutritionalExtraDefinition {
          override val id = BuiltInExtraIds.FIBRE_BOOST
          override val title = "Fibre Boost"
          override val shortLabel = "Fibre+"
          override val description = "Prioritises lentils, beans, chickpeas, and high-fibre greens (>= 8g fibre/meal)."
          override val portionMultipliers = PortionModifierMultipliers(carbMultiplier = 1.10, vegetableMultiplier = 1.20)
          override fun scoreAdjustment(meal: GeneratedMeal): Double {
            val fibre = meal.perMealMacros.fiberG
            return when {
              fibre >= 10.0 -> 28.0
              fibre >= 8.0 -> 20.0
              fibre >= 6.0 -> 8.0
              else -> -12.0
            }
          }
          override fun isSatisfiedBy(meal: GeneratedMeal): Boolean = meal.perMealMacros.fiberG >= 8.0
        },
        object : NutritionalExtraDefinition {
          override val id = BuiltInExtraIds.VEGGIE_BOOST
          override val title = "Veggie Boost"
          override val shortLabel = "Veg+"
          override val description = "Scales vegetable portions up by ~40% and favours nutrient-dense greens & crucifers."
          override val portionMultipliers = PortionModifierMultipliers(vegetableMultiplier = 1.40)
          override fun scoreAdjustment(meal: GeneratedMeal): Double {
            val vegG = meal.vegetable.gramsPerMeal
            val fibreBonus = if (meal.vegetable.ingredient.fiberPer100g >= 2.5) 8.0 else 2.0
            return when {
              vegG >= 160 -> 22.0 + fibreBonus
              vegG >= 120 -> 14.0 + fibreBonus
              else -> 2.0
            }
          }
          override fun isSatisfiedBy(meal: GeneratedMeal): Boolean = meal.vegetable.gramsPerMeal >= 135
        },
        object : NutritionalExtraDefinition {
          override val id = BuiltInExtraIds.LOW_GLYCEMIC
          override val title = "Low Glycemic"
          override val shortLabel = "Low GI"
          override val description = "Selects slow-release carbs (lentils, chickpeas, quinoa, beans) for steady energy."
          override fun scoreAdjustment(meal: GeneratedMeal): Double =
            when (meal.carb.ingredient.glycemicTier) {
              GlycemicTier.LOW -> 28.0
              GlycemicTier.MEDIUM -> 4.0
              GlycemicTier.HIGH -> -22.0
            }
          override fun isSatisfiedBy(meal: GeneratedMeal): Boolean =
            meal.carb.ingredient.glycemicTier == GlycemicTier.LOW
        },
        object : NutritionalExtraDefinition {
          override val id = BuiltInExtraIds.HIGH_SATIETY_VOLUME
          override val title = "High Satiety / Volume"
          override val shortLabel = "High Volume"
          override val description = "Maximises plate volume per calorie using crisp vegetables, potatoes, and high fibre."
          override val portionMultipliers = PortionModifierMultipliers(vegetableMultiplier = 1.35)
          override fun scoreAdjustment(meal: GeneratedMeal): Double {
            val kcal = meal.perMealMacros.kcal.coerceAtLeast(1.0)
            val gramsPer100Kcal = (meal.totalGramsPerMeal / kcal) * 100.0
            return when {
              gramsPer100Kcal >= 95.0 -> 26.0
              gramsPer100Kcal >= 80.0 -> 16.0
              gramsPer100Kcal >= 68.0 -> 6.0
              else -> -8.0
            }
          }
          override fun isSatisfiedBy(meal: GeneratedMeal): Boolean {
            val kcal = meal.perMealMacros.kcal.coerceAtLeast(1.0)
            return (meal.totalGramsPerMeal / kcal) * 100.0 >= 80.0
          }
        },
        object : NutritionalExtraDefinition {
          override val id = BuiltInExtraIds.LEAN_LOW_FAT
          override val title = "Lean / Low Fat"
          override val shortLabel = "Lean"
          override val description = "Trims added oils and favours ultra-lean proteins (<= 14g fat/meal)."
          override val portionMultipliers = PortionModifierMultipliers(flavorFatMultiplier = 0.70)
          override fun scoreAdjustment(meal: GeneratedMeal): Double {
            val fat = meal.perMealMacros.fatG
            return when {
              fat <= 10.0 -> 26.0
              fat <= 14.0 -> 16.0
              fat <= 18.0 -> 4.0
              else -> -16.0
            }
          }
          override fun isSatisfiedBy(meal: GeneratedMeal): Boolean = meal.perMealMacros.fatG <= 14.0
        },
        object : NutritionalExtraDefinition {
          override val id = BuiltInExtraIds.HIGH_PROTEIN_DENSITY
          override val title = "High Protein Density"
          override val shortLabel = "Protein Dense"
          override val description = "Optimises protein-to-calorie efficiency (>= 38% calories from protein)."
          override val portionMultipliers = PortionModifierMultipliers(carbMultiplier = 0.85, flavorFatMultiplier = 0.85)
          override fun scoreAdjustment(meal: GeneratedMeal): Double {
            val ratio = meal.perMealMacros.proteinDensityRatio
            return when {
              ratio >= 0.45 -> 28.0
              ratio >= 0.38 -> 18.0
              ratio >= 0.30 -> 6.0
              else -> -12.0
            }
          }
          override fun isSatisfiedBy(meal: GeneratedMeal): Boolean =
            meal.perMealMacros.proteinDensityRatio >= 0.38
        },
      )
  }
}
