package com.mpz.mealprep.data.catalog

import com.mpz.mealprep.domain.model.AvailabilityTier
import com.mpz.mealprep.domain.model.Supermarket
import com.mpz.mealprep.domain.model.SupermarketPack
import kotlin.math.roundToInt

object DefaultUkSupermarketPricing {

  private data class CustomStoreOverride(
    val lidlWeightG: Int,
    val lidlPricePence: Int,
    val lidlLabel: String,
    val asdaWeightG: Int,
    val asdaPricePence: Int,
    val asdaLabel: String,
    val tescoWeightG: Int,
    val tescoPricePence: Int,
    val tescoLabel: String,
    val msWeightG: Int,
    val msPricePence: Int,
    val msLabel: String,
  )

  /**
   * Explicit UK retail pack overrides for high-frequency meal-prep staples where pack sizes
   * meaningfully differ across Lidl, Asda, Tesco, and M&S.
   */
  private val customOverrides: Map<String, CustomStoreOverride> =
    mapOf(
      "chicken_breast" to CustomStoreOverride(1000, 619, "1kg Birchwood pack", 650, 449, "650g pack", 650, 465, "650g pack", 520, 550, "520g Oakham Gold"),
      "cooked_chicken_strips" to CustomStoreOverride(300, 299, "300g cooked pack", 300, 325, "300g cooked pack", 300, 340, "300g roast strips", 260, 425, "260g roast chicken"),
      "turkey_mince_2" to CustomStoreOverride(500, 349, "500g 2% pack", 500, 385, "500g lean pack", 500, 400, "500g 2% pack", 450, 475, "450g lean turkey"),
      "beef_mince_5" to CustomStoreOverride(500, 379, "500g 5% mince", 500, 410, "500g 5% mince", 500, 425, "500g 5% mince", 500, 550, "500g Select Farms 5%"),
      "tofu_extra_firm" to CustomStoreOverride(280, 149, "280g block", 280, 175, "280g extra-firm block", 280, 190, "280g block", 280, 250, "280g Plant Kitchen"),
      "white_fish_cod" to CustomStoreOverride(500, 429, "500g frozen fillets", 480, 450, "480g fillets", 480, 475, "480g fillets", 400, 600, "400g Scottish fillets"),
      "king_prawns_cooked" to CustomStoreOverride(180, 249, "180g cooked pack", 180, 275, "180g cooked pack", 180, 295, "180g cooked pack", 165, 380, "165g Honduran prawns"),
      "whole_eggs" to CustomStoreOverride(660, 229, "12 pack (660g)", 660, 255, "12 pack (660g)", 660, 265, "12 pack (660g)", 330, 210, "6 pack free-range (330g)"),
      "egg_whites_liquid" to CustomStoreOverride(500, 249, "500g bottle", 500, 285, "500g bottle", 500, 300, "500g bottle", 500, 360, "500g free-range whites"),
      "greek_yogurt_0" to CustomStoreOverride(500, 119, "500g Milbona pot", 450, 150, "450g 0% pot", 450, 165, "450g 0% pot", 450, 220, "450g 0% Greek"),
      "cottage_cheese_low_fat" to CustomStoreOverride(300, 89, "300g tub", 300, 110, "300g tub", 300, 120, "300g tub", 300, 165, "300g fat-free tub"),
      "edamame_shelled" to CustomStoreOverride(450, 169, "450g frozen bag", 400, 185, "400g frozen bag", 400, 195, "400g frozen bag", 300, 240, "300g edamame pack"),
      "tuna_spring_water" to CustomStoreOverride(448, 299, "4 x 112g drained", 448, 330, "4 x 112g drained", 448, 350, "4 x 112g drained", 336, 390, "3 x 112g pole & line"),
      "basmati_rice" to CustomStoreOverride(1000, 145, "1kg bag", 1000, 165, "1kg bag", 1000, 175, "1kg bag", 1000, 250, "1kg aged basmati"),
      "microwave_rice_pouch" to CustomStoreOverride(250, 49, "250g pouch", 250, 65, "250g pouch", 250, 70, "250g pouch", 250, 125, "250g grain pouch"),
      "baby_potatoes" to CustomStoreOverride(1000, 109, "1kg bag", 1000, 125, "1kg bag", 1000, 130, "1kg bag", 750, 175, "750g Cornish/baby"),
      "broccoli" to CustomStoreOverride(375, 79, "375g head", 375, 82, "375g head", 375, 85, "375g head", 335, 130, "335g florets"),
      "gochujang_chili_garlic" to CustomStoreOverride(200, 189, "200g paste jar", 200, 215, "200g paste jar", 200, 230, "200g paste jar", 180, 290, "180g Korean chili paste"),
    )

  val allPacks: List<SupermarketPack> =
    DefaultIngredientCatalog.allEntries.flatMap { entry ->
      val id = entry.ingredient.id
      val custom = customOverrides[id]
      if (custom != null) {
        listOf(
          SupermarketPack(id, Supermarket.LIDL, custom.lidlWeightG, custom.lidlPricePence, custom.lidlLabel, entry.isPantryStaple, AvailabilityTier.CORE_STAPLE),
          SupermarketPack(id, Supermarket.ASDA, custom.asdaWeightG, custom.asdaPricePence, custom.asdaLabel, entry.isPantryStaple, AvailabilityTier.CORE_STAPLE),
          SupermarketPack(id, Supermarket.TESCO, custom.tescoWeightG, custom.tescoPricePence, custom.tescoLabel, entry.isPantryStaple, AvailabilityTier.CORE_STAPLE),
          SupermarketPack(id, Supermarket.MS, custom.msWeightG, custom.msPricePence, custom.msLabel, entry.isPantryStaple, AvailabilityTier.STANDARD),
        )
      } else {
        // Deterministic UK store-tier pricing derived from Tesco baseline pack
        val tescoPence = entry.tescoPackPricePence
        val lidlPence = (tescoPence * 0.87).roundToInt().coerceAtLeast(35)
        val asdaPence = (tescoPence * 0.95).roundToInt().coerceAtLeast(39)
        val msPence = (tescoPence * 1.32).roundToInt().coerceAtLeast(tescoPence + 25)

        listOf(
          SupermarketPack(id, Supermarket.LIDL, entry.basePackWeightG, lidlPence, entry.basePackLabel, entry.isPantryStaple, AvailabilityTier.CORE_STAPLE),
          SupermarketPack(id, Supermarket.ASDA, entry.basePackWeightG, asdaPence, entry.basePackLabel, entry.isPantryStaple, AvailabilityTier.CORE_STAPLE),
          SupermarketPack(id, Supermarket.TESCO, entry.basePackWeightG, tescoPence, entry.basePackLabel, entry.isPantryStaple, AvailabilityTier.CORE_STAPLE),
          SupermarketPack(id, Supermarket.MS, entry.basePackWeightG, msPence, "M&S ${entry.basePackLabel}", entry.isPantryStaple, AvailabilityTier.STANDARD),
        )
      }
    }

  private val lookup: Map<Pair<String, Supermarket>, SupermarketPack> =
    allPacks.associateBy { it.ingredientId to it.store }

  fun getPack(ingredientId: String, store: Supermarket): SupermarketPack =
    lookup[ingredientId to store]
      ?: error("Missing UK supermarket pricing for ingredient='$ingredientId' at store=$store")
}
