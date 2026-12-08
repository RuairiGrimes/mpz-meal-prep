package com.mpz.mealprep.domain.engine

import com.mpz.mealprep.domain.model.BuiltInExtraIds
import com.mpz.mealprep.domain.model.ConstraintFitNote
import com.mpz.mealprep.domain.model.ConstraintSeverity
import com.mpz.mealprep.domain.model.FreezerPreference
import com.mpz.mealprep.domain.model.GeneratedMeal
import com.mpz.mealprep.domain.model.GlycemicTier
import com.mpz.mealprep.domain.model.Ingredient
import com.mpz.mealprep.domain.model.IngredientRole
import com.mpz.mealprep.domain.model.MealArchetype
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.NutritionalExtraDefinition
import com.mpz.mealprep.domain.model.NutritionalExtrasRegistry
import com.mpz.mealprep.domain.model.ServingTemperature
import com.mpz.mealprep.domain.model.formatGbp
import kotlin.math.abs

data class MealGenerationResult(
  val meals: List<GeneratedMeal>,
  val usedRelaxedConstraints: Boolean,
  val sessionPoolCycled: Boolean,
  val summaryBanner: String? = null,
)

class MealGenerationEngine(
  private val allIngredients: List<Ingredient>,
  private val allArchetypes: List<MealArchetype>,
  private val solver: MacroPortionSolver,
  private val costCalculator: UkSupermarketCostCalculator,
  private val extrasRegistry: NutritionalExtrasRegistry,
) {

  fun generateFourMeals(
    rawConstraints: MealConstraints,
    sessionShownFingerprints: Set<String> = emptySet(),
    regenerationStep: Int = 0,
  ): MealGenerationResult {
    val constraints = rawConstraints.normalized()

    // 1. Apply hard guardrails: Exclusions (e.g. Tuna), Serving Temperature, and Freezable rules.
    val eligibleIngredients = allIngredients.filter { ingredient ->
      !ingredient.isExcludedBy(constraints.excludedIngredientIds, constraints.excludedTags) &&
        matchesHardTemperature(ingredient, constraints.servingTemperature) &&
        matchesHardFreezer(ingredient, constraints.freezerPreference)
    }

    val eligibleArchetypes = allArchetypes.filter { archetype ->
      matchesHardTemperature(archetype, constraints.servingTemperature) &&
        matchesHardFreezer(archetype, constraints.freezerPreference)
    }

    val proteins = eligibleIngredients.filter { it.role == IngredientRole.PROTEIN && !isBoosterOnlyPrimary(it) }
    val carbs = eligibleIngredients.filter { it.role == IngredientRole.CARB }
    val vegetables = eligibleIngredients.filter { it.role == IngredientRole.VEGETABLE }
    val flavors = eligibleIngredients.filter { it.role == IngredientRole.FLAVOR_FAT }

    if (eligibleArchetypes.isEmpty() || proteins.isEmpty() || carbs.isEmpty() || vegetables.isEmpty() || flavors.isEmpty()) {
      return MealGenerationResult(
        meals = emptyList(),
        usedRelaxedConstraints = true,
        sessionPoolCycled = false,
        summaryBanner = "No meals match the active hard exclusions and temperature/freezer rules. Relax an exclusion or storage filter to see options.",
      )
    }

    // 2. Synthesize culinarily coherent candidates efficiently across the full 300+ catalog & 64+ archetypes
    val allCandidates = buildCandidates(
      archetypes = eligibleArchetypes,
      proteins = proteins,
      carbs = carbs,
      vegetables = vegetables,
      flavors = flavors,
      constraints = constraints,
      regenerationStep = regenerationStep,
    )

    // 3. Separate strict-fit candidates from relaxed tight-constraint candidates
    val strictCandidates = allCandidates.filter { candidate ->
      candidate.estimatedCostPerMealPence <= constraints.maxCostPerMealPence &&
        candidate.estimatedCookMinutes <= constraints.maxCookMinutes &&
        abs(candidate.perMealMacros.proteinG - constraints.targetProteinG) <= 5.0
    }

    val usedRelaxed = strictCandidates.size < DESIRED_OPTION_COUNT
    val rankedPool =
      if (!usedRelaxed) {
        strictCandidates.sortedByDescending { it.score }
      } else {
        (strictCandidates.sortedByDescending { it.score } +
          allCandidates
            .filterNot { it in strictCandidates }
            .sortedByDescending { it.score })
          .distinctBy { it.fingerprint }
      }

    // 4. Anti-repeat filtering across regenerations
    val unseenCandidates = rankedPool.filterNot { it.fingerprint in sessionShownFingerprints }
    val poolCycled = unseenCandidates.size < DESIRED_OPTION_COUNT && sessionShownFingerprints.isNotEmpty()
    val selectionPool =
      if (unseenCandidates.size >= DESIRED_OPTION_COUNT) {
        unseenCandidates
      } else {
        val remainingNeeded = rankedPool.filter { it.fingerprint in sessionShownFingerprints }
        val rotated =
          if (remainingNeeded.isEmpty()) {
            emptyList()
          } else {
            val offset = (regenerationStep * DESIRED_OPTION_COUNT) % remainingNeeded.size
            remainingNeeded.drop(offset) + remainingNeeded.take(offset)
          }
        (unseenCandidates + rotated).distinctBy { it.fingerprint }
      }

    // 5. Select 4 diverse meals and enrich ONLY the final 4 with full 4-store UK comparisons
    val selected =
      selectDiverseTopFour(selectionPool, regenerationStep).map { meal ->
        val fullComparisons =
          costCalculator.compareAcrossAllStores(
            components = meal.allComponents,
            mealCount = meal.mealCount,
          )
        val active = fullComparisons.first { it.supermarket == meal.supermarket }
        meal.copy(
          estimatedCostPerMealPence = active.estimatedCostPerMealPence,
          estimatedBasketTotalPence = active.estimatedBasketTotalPence,
          storeComparisons = fullComparisons,
        )
      }

    val banner =
      when {
        usedRelaxed ->
          "Tight constraints detected (e.g., ${constraints.targetProteinG}g protein, ${constraints.maxCostPerMealPence.formatGbp()}/meal, ${constraints.maxCookMinutes}m). Showing the closest honest matches with exact macros and UK prices."
        poolCycled ->
          "Refreshed from your full matching meal catalog with new combinations."
        else -> null
      }

    return MealGenerationResult(
      meals = selected,
      usedRelaxedConstraints = usedRelaxed,
      sessionPoolCycled = poolCycled,
      summaryBanner = banner,
    )
  }

  private fun buildCandidates(
    archetypes: List<MealArchetype>,
    proteins: List<Ingredient>,
    carbs: List<Ingredient>,
    vegetables: List<Ingredient>,
    flavors: List<Ingredient>,
    constraints: MealConstraints,
    regenerationStep: Int,
  ): List<GeneratedMeal> {
    val results = ArrayList<GeneratedMeal>(512)
    val selectedExtraDefs = extrasRegistry.resolveSelected(constraints.selectedExtras)
    val multipliers = extrasRegistry.combinedMultipliers(constraints.selectedExtras)
    val preFilteredBoosters = solver.filterEligibleBoosters(allIngredients, constraints, strictCompatibility = true)

    // Pre-compute fast single-ingredient affinity scores against current constraints
    val proteinPrior = proteins.associateWith { scoreIngredientPrior(it, constraints, regenerationStep) }
    val carbPrior = carbs.associateWith { scoreIngredientPrior(it, constraints, regenerationStep) }
    val vegPrior = vegetables.associateWith { scoreIngredientPrior(it, constraints, regenerationStep) }
    val flavorPrior = flavors.associateWith { scoreIngredientPrior(it, constraints, regenerationStep) }

    // Rotate archetype exploration deterministically across regenerations while covering wide cuisine variety
    val orderedArchetypes =
      if (archetypes.size <= MAX_ARCHETYPES_PER_RUN) {
        archetypes
      } else {
        val offset = (regenerationStep * 7) % archetypes.size
        val rotated = archetypes.drop(offset) + archetypes.take(offset)
        rotated.take(MAX_ARCHETYPES_PER_RUN)
      }

    for (archetype in orderedArchetypes) {
      val matchingFlavors =
        flavors
          .filter { it.id in archetype.preferredFlavorIds || sharesFlavorTag(it, archetype) }
          .ifEmpty { flavors }
          .sortedByDescending { flavor ->
            (if (flavor.id in archetype.preferredFlavorIds) 25.0 else 0.0) +
              (flavorPrior[flavor] ?: 0.0)
          }
          .take(1)

      val matchingProteins =
        proteins
          .filter { sharesFlavorTag(it, archetype) }
          .ifEmpty { proteins }
          .sortedByDescending { protein ->
            tagOverlap(protein, archetype) * 3.0 + (proteinPrior[protein] ?: 0.0)
          }
          .let { ranked -> pickRotatedWindow(ranked, windowSize = 6, step = regenerationStep) }

      val matchingCarbs =
        carbs
          .filter { sharesFlavorTag(it, archetype) }
          .ifEmpty { carbs }
          .sortedByDescending { carb ->
            tagOverlap(carb, archetype) * 3.0 + (carbPrior[carb] ?: 0.0)
          }
          .let { ranked -> pickRotatedWindow(ranked, windowSize = 3, step = regenerationStep) }

      val matchingVeggies =
        vegetables
          .filter { sharesFlavorTag(it, archetype) }
          .ifEmpty { vegetables }
          .sortedByDescending { veg ->
            tagOverlap(veg, archetype) * 2.5 + (vegPrior[veg] ?: 0.0)
          }
          .let { ranked -> pickRotatedWindow(ranked, windowSize = 2, step = regenerationStep) }

      for (flavor in matchingFlavors) {
        for (protein in matchingProteins) {
          for (carb in matchingCarbs) {
            for (veg in matchingVeggies) {
              val solved =
                solver.solve(
                  archetype = archetype,
                  primaryProtein = protein,
                  carb = carb,
                  vegetable = veg,
                  flavorBase = flavor,
                  constraints = constraints,
                  allIngredients = allIngredients,
                  strictSecondaryCompatibility = true,
                  preFilteredBoosters = preFilteredBoosters,
                  preComputedMultipliers = multipliers,
                )

              val activeStoreCost =
                costCalculator.estimateStoreCost(
                  components = solved.allComponents,
                  mealCount = constraints.mealCount,
                  supermarket = constraints.preferredSupermarket,
                )

              val coldOk = archetype.coldOk && solved.allComponents.all { it.ingredient.coldOk }
              val hotOk = archetype.hotOk && solved.allComponents.all { it.ingredient.hotOk }
              val freezerOk = archetype.freezerOk && solved.allComponents.all { it.ingredient.freezerOk }

              val mealName = buildMealName(archetype, protein, carb)
              val fitNotes = buildConstraintFitNotes(
                constraints = constraints,
                actualProteinG = solved.perMealMacros.proteinG,
                costPerMealPence = activeStoreCost.estimatedCostPerMealPence,
                cookMinutes = solved.estimatedCookMinutes,
                hasSecondaryBooster = solved.secondaryProtein != null,
                secondaryName = solved.secondaryProtein?.ingredient?.name,
              )

              val provisionalMeal =
                GeneratedMeal(
                  id = "${archetype.id}_${protein.id}_${carb.id}_${veg.id}_${flavor.id}",
                  name = mealName,
                  archetype = archetype,
                  primaryProtein = solved.primaryProtein,
                  secondaryProtein = solved.secondaryProtein,
                  carb = solved.carb,
                  vegetable = solved.vegetable,
                  flavorBase = solved.flavorBase,
                  perMealMacros = solved.perMealMacros,
                  batchMacros = solved.batchMacros,
                  mealCount = constraints.mealCount,
                  targetProteinG = constraints.targetProteinG,
                  estimatedCookMinutes = solved.estimatedCookMinutes,
                  coldOk = coldOk,
                  hotOk = hotOk,
                  freezerOk = freezerOk,
                  supermarket = constraints.preferredSupermarket,
                  estimatedCostPerMealPence = activeStoreCost.estimatedCostPerMealPence,
                  estimatedBasketTotalPence = activeStoreCost.estimatedBasketTotalPence,
                  storeComparisons = listOf(activeStoreCost),
                  constraintFitNotes = fitNotes,
                )

              val matchedExtras =
                selectedExtraDefs.filter { it.isSatisfiedBy(provisionalMeal) }.map { it.id }.toSet()
              val totalScore =
                scoreCandidate(
                  meal = provisionalMeal,
                  constraints = constraints,
                  selectedExtraDefs = selectedExtraDefs,
                )

              results.add(
                provisionalMeal.copy(
                  matchedExtras = matchedExtras,
                  score = totalScore,
                ),
              )
            }
          }
        }
      }
    }

    return results.distinctBy { it.fingerprint }
  }

  private fun scoreIngredientPrior(
    ingredient: Ingredient,
    constraints: MealConstraints,
    regenerationStep: Int,
  ): Double {
    var score = 0.0
    val pencePer100g = costCalculator.estimatePer100gPence(ingredient.id, constraints.preferredSupermarket)

    // Budget awareness: favour economical items when budget is tight
    if (constraints.maxCostPerMealPence <= 275) {
      score -= (pencePer100g / 18.0).coerceAtMost(24.0)
    } else {
      score -= (pencePer100g / 60.0).coerceAtMost(8.0)
    }

    // Cook time awareness
    if (ingredient.cookMinutes <= constraints.maxCookMinutes - 5) {
      score += 8.0
    } else if (ingredient.cookMinutes > constraints.maxCookMinutes) {
      score -= 18.0
    }

    // Nutritional extra affinities for fast pre-selection
    val extras = constraints.selectedExtras
    if (BuiltInExtraIds.LOW_GLYCEMIC in extras && ingredient.role == IngredientRole.CARB) {
      score += when (ingredient.glycemicTier) {
        GlycemicTier.LOW -> 22.0
        GlycemicTier.MEDIUM -> 2.0
        GlycemicTier.HIGH -> -20.0
      }
    }
    if (BuiltInExtraIds.FIBRE_BOOST in extras) {
      score += ingredient.fiberPer100g * 2.5
    }
    if (BuiltInExtraIds.LEAN_LOW_FAT in extras) {
      score -= ingredient.fatPer100g * 1.4
    }
    if (BuiltInExtraIds.HIGH_PROTEIN_DENSITY in extras && ingredient.role == IngredientRole.PROTEIN) {
      score += ingredient.proteinPer100g * 0.9 - ingredient.fatPer100g * 0.8
    }
    if (constraints.targetProteinG >= 75 && ingredient.role == IngredientRole.PROTEIN) {
      score += ingredient.proteinPer100g * 0.7
    }

    // Gentle deterministic rotation bonus on regenerations so the full 320+ catalog rotates naturally
    if (regenerationStep > 0) {
      val hashMix = ((ingredient.id.hashCode() * 31 + regenerationStep * 17) and 0xF)
      score += hashMix * 1.35
    }
    return score
  }

  private fun pickRotatedWindow(
    ranked: List<Ingredient>,
    windowSize: Int,
    step: Int,
  ): List<Ingredient> {
    if (ranked.size <= windowSize) return ranked
    if (step == 0) return ranked.take(windowSize)
    // Always keep top 2 elite fits + rotated slice from the broader ranked pool
    val eliteCount = (windowSize / 2).coerceAtLeast(1)
    val elite = ranked.take(eliteCount)
    val rest = ranked.drop(eliteCount)
    val needed = windowSize - elite.size
    val offset = ((step - 1) * needed) % rest.size
    val rotatedSlice = (rest.drop(offset) + rest.take(offset)).take(needed)
    return elite + rotatedSlice
  }

  private fun sharesFlavorTag(ingredient: Ingredient, archetype: MealArchetype): Boolean {
    for (tag in ingredient.flavorTags) {
      if (tag in archetype.compatibleFlavorTags) return true
    }
    return false
  }

  private fun tagOverlap(ingredient: Ingredient, archetype: MealArchetype): Int {
    var count = 0
    for (tag in ingredient.flavorTags) {
      if (tag in archetype.compatibleFlavorTags) count++
    }
    return count
  }

  private fun scoreCandidate(
    meal: GeneratedMeal,
    constraints: MealConstraints,
    selectedExtraDefs: List<NutritionalExtraDefinition>,
  ): Double {
    var score = 100.0

    val proteinError = abs(meal.perMealMacros.proteinG - constraints.targetProteinG)
    score -= proteinError * 4.5
    if (proteinError <= 2.0) score += 12.0

    val costDiffPence = meal.estimatedCostPerMealPence - constraints.maxCostPerMealPence
    if (costDiffPence <= 0) {
      score += 18.0 + (abs(costDiffPence) / 40.0).coerceAtMost(8.0)
    } else {
      score -= 25.0 + (costDiffPence / 4.0)
    }

    val timeDiff = meal.estimatedCookMinutes - constraints.maxCookMinutes
    if (timeDiff <= 0) {
      score += 14.0
    } else {
      score -= 22.0 + (timeDiff * 3.0)
    }

    if (meal.flavorBase.ingredient.id in meal.archetype.preferredFlavorIds) {
      score += 14.0
    }
    val synergyTags =
      tagOverlap(meal.primaryProtein.ingredient, meal.archetype) +
        tagOverlap(meal.carb.ingredient, meal.archetype) +
        tagOverlap(meal.vegetable.ingredient, meal.archetype)
    score += synergyTags * 2.5

    if (constraints.freezerPreference == FreezerPreference.FRIDGE_FRESH_ONLY && !meal.freezerOk) {
      score += 12.0
    }

    selectedExtraDefs.forEach { extra ->
      score += extra.scoreAdjustment(meal)
    }

    return score
  }

  private fun selectDiverseTopFour(
    pool: List<GeneratedMeal>,
    regenerationStep: Int,
  ): List<GeneratedMeal> {
    if (pool.size <= DESIRED_OPTION_COUNT) return pool

    val chosen = mutableListOf<GeneratedMeal>()
    val remaining = pool.toMutableList()

    while (chosen.size < DESIRED_OPTION_COUNT && remaining.isNotEmpty()) {
      val nextBest =
        remaining.maxByOrNull { candidate ->
          var adjusted = candidate.score
          val sameProteinCount = chosen.count { it.primaryProtein.ingredient.id == candidate.primaryProtein.ingredient.id }
          val sameCarbCount = chosen.count { it.carb.ingredient.id == candidate.carb.ingredient.id }
          val sameArchetypeCount = chosen.count { it.archetype.id == candidate.archetype.id }
          val sameCuisineCount = chosen.count { it.archetype.cuisineProfile == candidate.archetype.cuisineProfile }
          val sameFlavorCount = chosen.count { it.flavorBase.ingredient.id == candidate.flavorBase.ingredient.id }
          val sameVegCount = chosen.count { it.vegetable.ingredient.id == candidate.vegetable.ingredient.id }

          adjusted -= sameProteinCount * 42.0
          adjusted -= sameArchetypeCount * 38.0
          adjusted -= sameCuisineCount * 18.0
          adjusted -= sameCarbCount * 20.0
          adjusted -= sameFlavorCount * 18.0
          adjusted -= sameVegCount * 10.0

          val hashJitter = ((candidate.fingerprint.hashCode() + regenerationStep * 31) and 0x7) * 0.25
          adjusted + hashJitter
        } ?: break

      chosen.add(nextBest)
      remaining.remove(nextBest)
    }

    return chosen
  }

  private fun isBoosterOnlyPrimary(ingredient: Ingredient): Boolean =
    ingredient.id in BOOSTER_ONLY_IDS

  private fun matchesHardTemperature(ingredient: Ingredient, temp: ServingTemperature): Boolean =
    when (temp) {
      ServingTemperature.COLD -> ingredient.coldOk
      ServingTemperature.HOT -> ingredient.hotOk
    }

  private fun matchesHardTemperature(archetype: MealArchetype, temp: ServingTemperature): Boolean =
    when (temp) {
      ServingTemperature.COLD -> archetype.coldOk
      ServingTemperature.HOT -> archetype.hotOk
    }

  private fun matchesHardFreezer(ingredient: Ingredient, pref: FreezerPreference): Boolean =
    when (pref) {
      FreezerPreference.MUST_BE_FREEZABLE -> ingredient.freezerOk
      FreezerPreference.FRIDGE_FRESH_ONLY, FreezerPreference.ANY -> true
    }

  private fun matchesHardFreezer(archetype: MealArchetype, pref: FreezerPreference): Boolean =
    when (pref) {
      FreezerPreference.MUST_BE_FREEZABLE -> archetype.freezerOk
      FreezerPreference.FRIDGE_FRESH_ONLY, FreezerPreference.ANY -> true
    }

  companion object {
    const val DESIRED_OPTION_COUNT = 4
    private const val MAX_ARCHETYPES_PER_RUN = 24

    private val BOOSTER_ONLY_IDS = setOf(
      "egg_whites_liquid",
      "edamame_shelled",
      "hemp_hearts",
      "roasted_pumpkin_seeds",
      "nutritional_yeast",
      "unflavoured_pea_protein_blend",
      "parmesan_grated",
      "beef_bresaola",
      "smoked_turkey_rashers",
      "bacon_medallions",
      "tofu_silken_firm",
    )

    fun buildMealName(archetype: MealArchetype, primaryProtein: Ingredient, carb: Ingredient): String {
      val shortProtein =
        primaryProtein.name
          .replace(" (Ready-Cooked)", "")
          .replace(" (Skin Trimmed)", "")
          .replace(" (Trimmed)", "")
          .replace(" (Rehydrated)", "")
          .replace(" (High-Protein)", "")
          .replace("2% Fat ", "")
          .replace("3% Fat ", "")
          .replace("5% Fat ", "")
          .replace("5% Lean ", "")
          .replace("Extra-Lean 3% ", "")
          .replace("0% Fat ", "")
          .replace("Low-Fat ", "")
          .replace("Reduced-Fat ", "")
          .replace("Extra-Firm ", "")
          .replace("Free-Range ", "")
          .replace("Ready-Peeled ", "")
          .replace("Ready-Baked ", "")
          .replace("Cooked ", "")
          .replace("Tinned ", "")
          .replace(" in Spring Water", "")
          .replace(" in Brine", "")
          .replace(" in Tomato Sauce", "")
      val shortCarb =
        carb.name
          .replace(" (Dry)", "")
          .replace(" (Drained)", "")
          .replace(" (Cubed)", "")
          .replace(" (Quick-Prep)", "")
          .replace(" (High-Protein)", "")
          .replace(" (GF High-Protein)", "")
          .replace(" (GF)", "")
          .replace("Tinned ", "")
          .replace("Wholegrain Microwave ", "")
          .replace("Microwave ", "")
          .replace("Ready-to-Eat ", "")
          .replace("Prepped ", "")
          .replace("Wholewheat ", "")
          .replace("Wholemeal ", "")
          .replace(" Pouch", "")
          .replace(" Ready", "")
      return "${archetype.titlePrefix} $shortProtein & $shortCarb"
    }

    fun buildConstraintFitNotes(
      constraints: MealConstraints,
      actualProteinG: Double,
      costPerMealPence: Int,
      cookMinutes: Int,
      hasSecondaryBooster: Boolean,
      secondaryName: String?,
    ): List<ConstraintFitNote> {
      val notes = mutableListOf<ConstraintFitNote>()

      val costOver = costPerMealPence - constraints.maxCostPerMealPence
      if (costOver > 0) {
        notes.add(
          ConstraintFitNote(
            code = "COST_OVER",
            message = "${costOver.formatGbp()} over ${constraints.maxCostPerMealPence.formatGbp()} target (${constraints.targetProteinG}g protein)",
            severity = ConstraintSeverity.WARNING,
          ),
        )
      }

      val timeOver = cookMinutes - constraints.maxCookMinutes
      if (timeOver > 0) {
        notes.add(
          ConstraintFitNote(
            code = "TIME_OVER",
            message = "${cookMinutes}m prep+cook (+${timeOver}m over ${constraints.maxCookMinutes}m limit)",
            severity = ConstraintSeverity.WARNING,
          ),
        )
      }

      val proteinShortfall = constraints.targetProteinG - actualProteinG
      if (proteinShortfall > 4.0) {
        notes.add(
          ConstraintFitNote(
            code = "PROTEIN_SHORTFALL",
            message = "Reaches ${actualProteinG.toInt()}g of ${constraints.targetProteinG}g protein within realistic portion bounds",
            severity = ConstraintSeverity.WARNING,
          ),
        )
      }

      if (hasSecondaryBooster && secondaryName != null) {
        notes.add(
          ConstraintFitNote(
            code = "PROTEIN_BLEND",
            message = "Auto-blended with $secondaryName to hit ${constraints.targetProteinG}g protein realistically",
            severity = ConstraintSeverity.INFO,
          ),
        )
      }

      return notes
    }
  }
}
