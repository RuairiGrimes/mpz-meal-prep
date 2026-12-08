package com.mpz.mealprep.data.catalog

import com.mpz.mealprep.domain.model.AisleCategory
import com.mpz.mealprep.domain.model.GlycemicTier

internal object FlavorCatalog {
  private val f = CatalogBuilders

  val entries: List<CatalogEntry> = listOf(
    // ===== EAST & SOUTH-EAST ASIAN (14) =====
    f.flavor("gochujang_chili_garlic", "Gochujang & Chili-Garlic Glaze", 4.0, 36.0, 5.0, 2.0, 205.0, 15, 25, 40, 200, 230, "200g paste jar", gi = GlycemicTier.MEDIUM, flavors = setOf("asian", "spicy", "savory")),
    f.flavor("sesame_ginger_soy", "Sesame, Ginger & Light Soy Glaze", 6.0, 11.0, 14.0, 0.6, 194.0, 15, 25, 35, 250, 210, "250ml soy & sesame base", excl = setOf("soy", "sesame"), flavors = setOf("asian", "savory", "zesty", "fresh")),
    f.flavor("teriyaki_mirin_glaze", "Japanese Teriyaki & Ginger Glaze", 5.0, 28.0, 1.5, 0.5, 145.0, 15, 30, 45, 250, 200, "250ml bottle", excl = setOf("soy", "gluten"), gi = GlycemicTier.MEDIUM, flavors = setOf("asian", "savory", "zesty")),
    f.flavor("sweet_chili_lime", "Thai Sweet Chilli & Lime Dressing", 1.0, 38.0, 0.5, 0.8, 162.0, 15, 25, 40, 250, 150, "250ml bottle", gi = GlycemicTier.MEDIUM, cookM = 1, flavors = setOf("asian", "spicy", "zesty", "fresh")),
    f.flavor("black_bean_garlic_sauce", "Cantonese Black Bean & Garlic Sauce", 3.5, 12.0, 3.0, 1.8, 92.0, 30, 50, 80, 240, 145, "240g jar", excl = setOf("soy"), coldOk = false, cookM = 4, pantry = false, flavors = setOf("asian", "savory")),
    f.flavor("thai_green_coconut", "Thai Green Curry & Light Coconut Base", 2.2, 7.5, 8.5, 1.2, 116.0, 40, 75, 120, 350, 185, "350g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("asian", "spicy", "zesty", "creamy")),
    f.flavor("thai_red_lemongrass", "Thai Red Curry & Lemongrass Base", 2.4, 8.0, 8.0, 1.4, 114.0, 40, 75, 120, 350, 185, "350g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("asian", "spicy", "zesty", "creamy")),
    f.flavor("thai_massaman_spice", "Fragrant Massaman Curry Sauce", 2.5, 10.0, 7.5, 1.5, 118.0, 40, 75, 120, 350, 195, "350g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("asian", "savory", "spicy", "creamy")),
    f.flavor("vietnamese_nuoc_cham", "Vietnamese Lime, Garlic & Chilli Dressing", 2.5, 16.0, 0.5, 0.4, 79.0, 15, 30, 45, 250, 185, "250ml bottle", cookM = 0, flavors = setOf("asian", "fresh", "zesty", "spicy")),
    f.flavor("miso_ginger_glaze", "White Miso, Ginger & Rice Vinegar Glaze", 8.5, 18.0, 4.5, 2.5, 148.0, 15, 25, 40, 200, 235, "200g paste tub", excl = setOf("soy"), flavors = setOf("asian", "savory", "zesty", "fresh")),
    f.flavor("szechuan_chili_garlic", "Szechuan Peppercorn & Garlic Wok Sauce", 3.0, 14.0, 9.0, 1.5, 149.0, 20, 35, 55, 220, 175, "220g jar", excl = setOf("soy"), coldOk = false, cookM = 3, flavors = setOf("asian", "spicy", "savory")),
    f.flavor("hoisin_five_spice", "Hoisin & Chinese Five-Spice Glaze", 3.2, 34.0, 3.0, 1.8, 176.0, 15, 25, 40, 250, 185, "250g jar", excl = setOf("soy"), gi = GlycemicTier.MEDIUM, flavors = setOf("asian", "savory", "smoky")),
    f.flavor("satay_peanut_lime", "Light Peanut Satay & Lime Sauce", 8.0, 14.0, 15.0, 2.5, 223.0, 20, 35, 55, 220, 195, "220g jar", excl = setOf("nuts", "peanuts"), flavors = setOf("asian", "creamy", "spicy", "zesty")),
    f.flavor("yuzu_ponzu_sesame", "Yuzu Citrus Ponzu & Toasted Sesame", 4.5, 10.0, 6.0, 0.5, 112.0, 15, 25, 40, 200, 250, "200ml bottle", excl = setOf("soy", "sesame"), cookM = 0, flavors = setOf("asian", "fresh", "zesty")),

    // ===== MEDITERRANEAN, GREEK & LEVANTINE (15) =====
    f.flavor("lemon_herb_olive_oil", "Lemon, Oregano & Olive Oil Dressing", 0.5, 3.0, 42.0, 0.5, 390.0, 10, 15, 25, 250, 275, "250ml oil + lemon", cookM = 0, flavors = setOf("mediterranean", "zesty", "herby", "fresh")),
    f.flavor("green_basil_pesto", "Reduced-Fat Green Basil Pesto", 4.8, 6.5, 24.0, 2.0, 260.0, 15, 25, 40, 190, 150, "190g jar", excl = setOf("dairy", "nuts"), cookM = 1, flavors = setOf("mediterranean", "herby", "savory", "fresh")),
    f.flavor("red_pepper_pesto", "Roasted Red Pepper & Tomato Pesto", 3.5, 11.0, 18.0, 2.4, 220.0, 15, 30, 45, 190, 150, "190g jar", excl = setOf("dairy", "nuts"), cookM = 1, flavors = setOf("mediterranean", "savory", "smoky", "herby")),
    f.flavor("harissa_roasted_garlic", "Rose Harissa & Roasted Garlic Paste", 2.8, 12.0, 16.0, 3.5, 205.0, 10, 20, 35, 170, 215, "170g jar", flavors = setOf("mediterranean", "spicy", "smoky", "zesty")),
    f.flavor("zaatar_lemon_oil", "Za'atar, Sumac & Lemon Olive Oil", 2.0, 8.0, 36.0, 3.0, 364.0, 10, 15, 25, 180, 235, "180ml herb oil", excl = setOf("sesame"), cookM = 0, flavors = setOf("mediterranean", "herby", "zesty", "fresh")),
    f.flavor("pomegranate_sumac_dressing", "Pomegranate Molasses & Sumac Vinaigrette", 0.5, 26.0, 14.0, 0.5, 232.0, 10, 20, 30, 220, 225, "220ml bottle", cookM = 0, flavors = setOf("mediterranean", "fresh", "zesty", "herby")),
    f.flavor("tzatziki_mint_yogurt", "Greek Cucumber & Mint Tzatziki", 4.5, 4.2, 4.0, 0.6, 71.0, 25, 45, 70, 200, 130, "200g tub", aisle = AisleCategory.DAIRY_EGGS, excl = setOf("dairy"), hotOk = false, freezerOk = false, cookM = 0, pantry = false, flavors = setOf("mediterranean", "fresh", "creamy", "herby", "zesty")),
    f.flavor("yogurt_tahini_herb", "Lemon-Herb Yogurt & Tahini Dressing", 8.0, 5.5, 13.0, 1.2, 171.0, 20, 35, 55, 250, 185, "250g herb yogurt-tahini", aisle = AisleCategory.DAIRY_EGGS, excl = setOf("dairy", "sesame"), hotOk = false, freezerOk = false, cookM = 0, pantry = false, flavors = setOf("creamy", "mediterranean", "fresh", "herby", "zesty")),
    f.flavor("chermoula_coriander_oil", "Moroccan Chermoula Herb & Cumin Oil", 2.0, 5.0, 34.0, 2.0, 334.0, 10, 15, 25, 180, 215, "180g jar", cookM = 1, flavors = setOf("mediterranean", "herby", "zesty", "spicy", "fresh")),
    f.flavor("greek_red_wine_vinaigrette", "Greek Red Wine Vinegar & Oregano Dressing", 0.4, 4.5, 22.0, 0.3, 218.0, 10, 20, 30, 250, 145, "250ml bottle", cookM = 0, flavors = setOf("mediterranean", "fresh", "zesty", "herby")),
    f.flavor("romesco_pepper_almond", "Spanish Roasted Pepper Romesco Sauce", 3.5, 9.5, 16.0, 2.6, 196.0, 20, 35, 55, 200, 225, "200g jar", excl = setOf("nuts"), flavors = setOf("mediterranean", "smoky", "savory", "herby")),
    f.flavor("sundried_tomato_balsamic", "Sun-Dried Tomato & Balsamic Glaze", 2.4, 18.0, 14.0, 2.2, 208.0, 15, 25, 40, 190, 185, "190g jar", flavors = setOf("mediterranean", "savory", "herby", "fresh")),
    f.flavor("olive_tapenade_lemon", "Black Olive Tapenade & Lemon Zest", 1.8, 4.0, 24.0, 3.2, 239.0, 10, 20, 30, 170, 210, "170g jar", cookM = 0, flavors = setOf("mediterranean", "savory", "zesty", "herby")),
    f.flavor("preserved_lemon_parsley", "Preserved Lemon, Garlic & Parsley Dressing", 1.2, 5.5, 28.0, 1.2, 279.0, 10, 18, 30, 180, 230, "180g jar", cookM = 0, flavors = setOf("mediterranean", "zesty", "herby", "fresh")),
    f.flavor("hummus_light_lemon", "Reduced-Fat Lemon & Coriander Houmous", 7.2, 13.5, 11.0, 4.5, 182.0, 25, 45, 70, 200, 125, "200g tub", aisle = AisleCategory.FROZEN_OTHER, excl = setOf("sesame"), freezerOk = false, cookM = 0, pantry = false, flavors = setOf("mediterranean", "creamy", "fresh", "herby", "zesty")),

    // ===== ITALIAN & EUROPEAN BISTRO (13) =====
    f.flavor("garlic_basil_tomato_ragu", "Savory Garlic-Basil Tomato Ragù", 2.0, 8.0, 3.5, 1.8, 72.0, 40, 75, 120, 500, 125, "500g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("savory", "mediterranean", "herby")),
    f.flavor("spicy_arrabbiata_sauce", "Spicy Chilli & Garlic Arrabbiata Sauce", 2.0, 7.8, 3.2, 1.9, 68.0, 40, 75, 120, 350, 145, "350g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("mediterranean", "spicy", "savory")),
    f.flavor("puttanesca_tomato_olive", "Olive, Caper & Garlic Puttanesca Sauce", 2.2, 7.2, 4.8, 2.0, 81.0, 40, 75, 120, 350, 175, "350g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("mediterranean", "savory", "zesty")),
    f.flavor("garlic_dijon_mustard", "Roasted Garlic & Dijon Pan Sauce", 3.0, 7.0, 15.0, 1.5, 175.0, 15, 25, 40, 200, 145, "200g Dijon & garlic jar", flavors = setOf("savory", "herby", "creamy", "zesty")),
    f.flavor("honey_wholegrain_mustard", "Wholegrain Honey-Mustard Dressing", 2.8, 20.0, 14.0, 1.6, 217.0, 15, 25, 35, 250, 140, "250ml bottle", gi = GlycemicTier.MEDIUM, cookM = 0, flavors = setOf("savory", "herby", "fresh", "zesty")),
    f.flavor("peppercorn_light_sauce", "Cracked Black Peppercorn Light Sauce", 2.5, 6.5, 5.5, 0.6, 86.0, 35, 60, 95, 200, 165, "200g pouch", excl = setOf("dairy"), coldOk = false, cookM = 4, pantry = false, flavors = setOf("savory", "creamy", "smoky")),
    f.flavor("tarragon_lemon_light", "French Tarragon & Lemon Light Sauce", 2.2, 5.5, 6.0, 0.5, 85.0, 30, 55, 85, 200, 175, "200g pouch", excl = setOf("dairy"), coldOk = false, freezerOk = false, cookM = 4, pantry = false, flavors = setOf("herby", "creamy", "zesty", "savory")),
    f.flavor("balsamic_shallot_glaze", "Aged Balsamic & Roasted Shallot Glaze", 1.0, 32.0, 1.0, 0.5, 141.0, 10, 20, 30, 250, 185, "250ml bottle", gi = GlycemicTier.MEDIUM, cookM = 1, flavors = setOf("mediterranean", "savory", "fresh", "herby")),
    f.flavor("mushroom_thyme_gravy", "Rich Mushroom & Thyme Umami Gravy", 2.0, 5.2, 2.2, 0.8, 49.0, 40, 70, 110, 350, 150, "350g pouch", coldOk = false, cookM = 4, pantry = false, flavors = setOf("savory", "herby")),
    f.flavor("french_dijon_vinaigrette", "Classic French Dijon-Shallot Vinaigrette", 1.0, 4.0, 24.0, 0.4, 236.0, 10, 20, 30, 250, 135, "250ml bottle", cookM = 0, flavors = setOf("fresh", "herby", "zesty", "savory")),
    f.flavor("paprika_stroganoff_light", "Smoked Paprika Light Stroganoff Sauce", 2.8, 7.2, 6.0, 0.8, 94.0, 40, 70, 110, 350, 175, "350g jar", excl = setOf("dairy"), coldOk = false, freezerOk = false, cookM = 5, pantry = false, flavors = setOf("savory", "creamy", "smoky")),
    f.flavor("tomato_mascarpone_light", "Light Tomato & Herb Mascarpone Sauce", 2.4, 8.2, 6.2, 1.4, 98.0, 40, 70, 110, 350, 165, "350g jar", excl = setOf("dairy"), coldOk = false, cookM = 5, pantry = false, flavors = setOf("mediterranean", "creamy", "savory", "herby")),
    f.flavor("rosemary_garlic_rapeseed", "Cold-Pressed Garlic & Rosemary Rapeseed Oil", 0.2, 1.0, 52.0, 0.4, 473.0, 8, 12, 20, 250, 240, "250ml bottle", cookM = 0, flavors = setOf("savory", "herby", "mediterranean", "fresh")),

    // ===== MEXICAN, LATIN & CARIBBEAN (12) =====
    f.flavor("smoky_fajita_lime", "Smoky Paprika, Cumin & Lime Base", 3.5, 16.0, 18.0, 4.0, 240.0, 10, 20, 30, 160, 160, "160g spice & lime kit", flavors = setOf("mexican", "smoky", "zesty", "spicy")),
    f.flavor("chipotle_adobo_glaze", "Smoky Chipotle Chilli & Lime Paste", 2.8, 18.0, 8.0, 3.2, 155.0, 15, 25, 40, 190, 195, "190g jar", flavors = setOf("mexican", "smoky", "spicy", "zesty")),
    f.flavor("tomatillo_salsa_verde", "Zesty Green Tomatillo & Lime Salsa Verde", 1.2, 6.5, 1.2, 1.8, 42.0, 30, 55, 90, 260, 165, "260g jar", cookM = 0, pantry = false, flavors = setOf("mexican", "fresh", "zesty", "spicy")),
    f.flavor("chunky_coriander_salsa", "Chunky Tomato, Jalapeño & Coriander Salsa", 1.4, 6.0, 0.5, 1.6, 34.0, 35, 65, 100, 300, 125, "300g jar", cookM = 0, pantry = false, flavors = setOf("mexican", "fresh", "zesty", "spicy", "smoky")),
    f.flavor("peruvian_aji_verde", "Peruvian Aji Verde Coriander-Lime Crema", 4.5, 6.0, 11.0, 1.5, 141.0, 20, 35, 55, 200, 195, "200g tub", aisle = AisleCategory.DAIRY_EGGS, excl = setOf("dairy"), freezerOk = false, cookM = 0, pantry = false, flavors = setOf("mexican", "fresh", "herby", "zesty", "spicy", "creamy")),
    f.flavor("argentinian_chimichurri", "Argentinian Parsley, Oregano & Garlic Chimichurri", 1.8, 4.5, 34.0, 2.0, 331.0, 10, 18, 28, 180, 225, "180g jar", cookM = 0, flavors = setOf("herby", "zesty", "savory", "mexican", "smoky", "fresh")),
    f.flavor("jamaican_jerk_marinade", "Jamaican Jerk Allspice, Thyme & Lime Paste", 2.6, 14.0, 8.5, 3.0, 143.0, 15, 25, 40, 240, 185, "240g jar", flavors = setOf("caribbean", "spicy", "smoky", "zesty")),
    f.flavor("caribbean_mango_chili", "Caribbean Mango, Scotch Bonnet & Lime Glaze", 1.0, 28.0, 1.5, 1.2, 130.0, 15, 28, 45, 250, 185, "250ml bottle", gi = GlycemicTier.MEDIUM, flavors = setOf("caribbean", "spicy", "zesty", "fresh")),
    f.flavor("smoky_bbq_cider", "Reduced-Sugar Hickory Smoky BBQ Glaze", 1.5, 22.0, 0.8, 1.0, 101.0, 20, 35, 55, 350, 140, "350g bottle", flavors = setOf("smoky", "savory", "mexican")),
    f.flavor("cajun_blackened_oil", "Cajun Blackened Paprika & Garlic Base", 3.8, 15.0, 20.0, 4.2, 255.0, 10, 18, 28, 160, 165, "160g spice-oil kit", flavors = setOf("smoky", "spicy", "savory", "mexican", "caribbean")),
    f.flavor("cuban_mojo_citrus", "Cuban Mojo Orange, Lime & Cumin Marinade", 1.2, 9.0, 14.0, 0.8, 167.0, 15, 30, 45, 250, 195, "250ml bottle", cookM = 1, flavors = setOf("caribbean", "mexican", "zesty", "fresh", "herby")),
    f.flavor("taco_spiced_tomato", "Spiced Cumin & Oregano Taco Simmer Sauce", 2.2, 9.5, 2.8, 2.0, 72.0, 40, 70, 110, 350, 140, "350g jar", coldOk = false, cookM = 4, pantry = false, flavors = setOf("mexican", "smoky", "spicy", "savory")),

    // ===== SOUTH ASIAN & MIDDLE EASTERN (12) =====
    f.flavor("spiced_masala_tomato", "Spiced Garam Masala & Ginger Base", 2.5, 11.0, 9.0, 2.4, 135.0, 30, 50, 80, 360, 160, "360g spiced tomato jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("indian", "spicy", "savory", "smoky")),
    f.flavor("tikka_masala_light", "Light Tikka Masala Yogurt-Tomato Sauce", 2.8, 9.5, 5.2, 1.8, 96.0, 45, 80, 125, 400, 165, "400g jar", excl = setOf("dairy"), coldOk = false, cookM = 5, pantry = false, flavors = setOf("indian", "creamy", "spicy", "savory")),
    f.flavor("madras_hot_curry", "Fiery Tomato & Tamarind Madras Sauce", 2.4, 8.8, 5.8, 2.2, 97.0, 45, 80, 125, 400, 160, "400g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("indian", "spicy", "savory")),
    f.flavor("rogan_josh_kashmiri", "Kashmiri Rogan Josh Tomato-Cardamom Base", 2.2, 8.5, 5.5, 2.0, 92.0, 45, 80, 125, 400, 160, "400g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("indian", "spicy", "savory", "smoky")),
    f.flavor("korma_light_coconut", "Light Coconut & Coriander Korma Sauce", 2.0, 9.0, 6.2, 1.2, 100.0, 45, 80, 125, 400, 165, "400g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("indian", "creamy", "savory")),
    f.flavor("bhuna_onion_coriander", "Caramelised Onion & Coriander Bhuna Sauce", 2.3, 9.0, 5.0, 2.2, 90.0, 45, 80, 125, 400, 160, "400g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("indian", "savory", "spicy")),
    f.flavor("tandoori_spiced_yogurt", "Tandoori Smoked Paprika & Yogurt Marinade", 5.5, 6.0, 3.8, 1.2, 80.0, 25, 45, 70, 250, 175, "250g jar", excl = setOf("dairy"), cookM = 2, pantry = false, flavors = setOf("indian", "smoky", "spicy", "creamy")),
    f.flavor("sri_lankan_pepper_curry", "Sri Lankan Roasted Black Pepper & Curry Leaf Base", 2.5, 8.2, 6.8, 2.4, 104.0, 40, 75, 115, 350, 195, "350g jar", coldOk = false, cookM = 5, pantry = false, flavors = setOf("indian", "spicy", "smoky", "zesty")),
    f.flavor("shawarma_garlic_lemon", "Middle Eastern Shawarma Spice & Garlic Oil", 3.2, 12.0, 22.0, 3.2, 259.0, 10, 18, 28, 170, 185, "170g paste jar", flavors = setOf("mediterranean", "smoky", "savory", "zesty", "herby")),
    f.flavor("baharat_warm_tomato", "Levantine Baharat Warm Spice & Tomato Glaze", 2.5, 13.0, 8.0, 2.5, 134.0, 20, 35, 55, 200, 195, "200g jar", flavors = setOf("mediterranean", "savory", "smoky", "spicy")),
    f.flavor("ras_el_hanout_citrus", "Ras el Hanout & Preserved Lemon Glaze", 2.8, 15.0, 12.0, 3.0, 179.0, 15, 25, 40, 180, 210, "180g jar", flavors = setOf("mediterranean", "spicy", "zesty", "smoky")),
    f.flavor("mango_cumin_chutney_glaze", "Spiced Mango, Cumin & Lime Dressing", 1.2, 34.0, 1.0, 1.5, 150.0, 15, 25, 40, 230, 155, "230g jar", gi = GlycemicTier.MEDIUM, cookM = 1, flavors = setOf("indian", "zesty", "fresh", "spicy")),

    // ===== UK EVERYDAY & FITNESS STAPLES (9) =====
    f.flavor("peri_peri_lemon_herb", "Peri-Peri Lemon & Herb Chilli Marinade", 1.5, 7.5, 4.0, 1.2, 72.0, 20, 35, 55, 260, 175, "260g bottle", flavors = setOf("zesty", "herby", "spicy", "fresh", "smoky")),
    f.flavor("peri_peri_hot_garlic", "Hot Garlic Peri-Peri Sauce", 1.4, 6.2, 3.5, 1.4, 62.0, 20, 35, 55, 250, 180, "250ml bottle", flavors = setOf("spicy", "zesty", "smoky")),
    f.flavor("sriracha_honey_lime", "Sriracha, Lime & Touch-of-Honey Glaze", 1.6, 26.0, 1.2, 1.2, 121.0, 15, 25, 40, 250, 185, "250ml bottle", gi = GlycemicTier.MEDIUM, flavors = setOf("asian", "spicy", "zesty", "fresh")),
    f.flavor("buffalo_cayenne_garlic", "Frank's-Style Buffalo Cayenne & Garlic Sauce", 1.2, 3.0, 1.5, 0.8, 30.0, 20, 35, 55, 250, 175, "250ml bottle", flavors = setOf("spicy", "smoky", "zesty", "savory")),
    f.flavor("ranch_herb_yogurt_light", "Light Buttermilk & Chive Ranch Dressing", 4.0, 6.5, 9.0, 0.4, 123.0, 20, 35, 55, 250, 145, "250ml bottle", excl = setOf("dairy"), freezerOk = false, cookM = 0, flavors = setOf("creamy", "fresh", "herby", "smoky")),
    f.flavor("caesar_light_parmesan", "Light Parmesan, Lemon & Garlic Caesar Dressing", 3.5, 5.5, 11.0, 0.3, 135.0, 20, 30, 50, 250, 145, "250ml bottle", excl = setOf("dairy", "eggs"), hotOk = false, freezerOk = false, cookM = 0, flavors = setOf("creamy", "fresh", "savory", "zesty")),
    f.flavor("garlic_herb_light_melt", "Light Garlic & Chive Soft Cheese Melt", 7.8, 4.5, 10.5, 0.4, 144.0, 20, 35, 55, 180, 135, "180g tub", aisle = AisleCategory.DAIRY_EGGS, excl = setOf("dairy"), freezerOk = false, cookM = 2, pantry = false, flavors = setOf("creamy", "herby", "savory", "fresh")),
    f.flavor("avocado_lime_crema", "Smashed Avocado, Lime & Coriander Dressing", 2.0, 5.0, 16.0, 4.2, 172.0, 20, 35, 55, 160, 195, "160g tub", aisle = AisleCategory.PRODUCE, hotOk = false, freezerOk = false, cookM = 0, pantry = false, flavors = setOf("mexican", "fresh", "creamy", "zesty", "herby")),
    f.flavor("balsamic_rosemary_oil", "Balsamic Vinegar & Wild Rosemary Drizzle", 0.5, 14.0, 18.0, 0.4, 220.0, 10, 20, 30, 250, 165, "250ml bottle", cookM = 0, flavors = setOf("mediterranean", "herby", "fresh", "savory")),
  )
}
