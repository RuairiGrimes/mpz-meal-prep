package com.mpz.mealprep.data.catalog

import com.mpz.mealprep.domain.model.MealArchetype

object DefaultMealArchetypes {

  private fun archetype(
    id: String,
    titlePrefix: String,
    cuisineProfile: String,
    description: String,
    coldOk: Boolean,
    hotOk: Boolean,
    freezerOk: Boolean,
    tags: Set<String>,
    preferredFlavors: Set<String>,
    overheadMin: Int,
    method: String,
    storage: String = "Store in airtight meal-prep tubs in the fridge for up to 4 days.",
    reheat: String = "Microwave for 2.5–3 mins with a splash of water until piping hot throughout.",
    freeze: String = if (freezerOk) {
      "Freezes cleanly in sealed portions for up to 2–3 months; thaw overnight in fridge before reheating."
    } else {
      "Fridge-fresh style: enjoy chilled or within 3–4 days rather than freezing to protect texture."
    },
  ): MealArchetype =
    MealArchetype(
      id = id,
      titlePrefix = titlePrefix,
      cuisineProfile = cuisineProfile,
      description = description,
      coldOk = coldOk,
      hotOk = hotOk,
      freezerOk = freezerOk,
      compatibleFlavorTags = tags,
      preferredFlavorIds = preferredFlavors,
      baseCookOverheadMinutes = overheadMin,
      cookingMethodSummary = method,
      storageGuidance = storage,
      reheatGuidance = if (!hotOk) "No reheating needed—designed to eat cold straight from the box." else reheat,
      freezeGuidance = freeze,
    )

  val allArchetypes: List<MealArchetype> = listOf(
    // ===== EAST & SOUTH-EAST ASIAN (14) =====
    archetype("gochujang_glaze_bowl", "Gochujang Chili-Garlic", "Korean-Inspired", "Sticky spicy-savory glaze over crisp greens and hearty grains.", true, true, true, setOf("asian", "spicy", "savory"), setOf("gochujang_chili_garlic"), 4, "Pan-sear protein, glaze with gochujang-garlic paste, and toss with crisp greens."),
    archetype("sesame_ginger_stirfry", "Sesame Ginger Wok", "East Asian", "Bright ginger-sesame wok glaze with snappy high-volume vegetables.", true, true, true, setOf("asian", "zesty", "savory", "fresh"), setOf("sesame_ginger_soy"), 3, "High-heat stir-fry protein and veg, finishing in sesame-ginger light soy glaze."),
    archetype("teriyaki_bento_box", "Teriyaki Glazed Bento", "Japanese", "Glossy mirin-ginger teriyaki protein box with clean grains and greens.", true, true, true, setOf("asian", "savory", "zesty"), setOf("teriyaki_mirin_glaze"), 4, "Sear protein until golden, reduce teriyaki glaze around it, and pack bento-style."),
    archetype("thai_green_curry_box", "Thai Green Coconut Curry", "Thai", "Fragrant green chilli, lemongrass and light coconut batch curry.", false, true, true, setOf("asian", "spicy", "zesty", "creamy"), setOf("thai_green_coconut"), 5, "Simmer protein and vegetables in aromatic Thai green curry sauce until tender."),
    archetype("thai_red_curry_pot", "Thai Red Lemongrass Curry", "Thai", "Warming red curry with crisp veg and steamed grains.", false, true, true, setOf("asian", "spicy", "zesty", "creamy"), setOf("thai_red_lemongrass"), 5, "Braise protein in Thai red lemongrass sauce, folding greens in at the end."),
    archetype("massaman_spiced_bowl", "Fragrant Massaman Pot", "Thai", "Rich cinnamon-spiced Massaman style curry built for deep batch flavor.", false, true, true, setOf("asian", "savory", "spicy", "creamy"), setOf("thai_massaman_spice"), 5, "Slow-simmer protein and carb/veg in fragrant Massaman spice sauce."),
    archetype("cantonese_black_bean_wok", "Cantonese Black Bean & Garlic", "Chinese", "Savory fermented black bean and garlic wok stir-fry.", false, true, true, setOf("asian", "savory"), setOf("black_bean_garlic_sauce"), 4, "Flash-fry protein and crunchy veg, coating thoroughly in black bean garlic sauce."),
    archetype("szechuan_pepper_wok", "Szechuan Chilli-Garlic Wok", "Szechuan", "Tingly Szechuan peppercorn and garlic high-heat prep box.", false, true, true, setOf("asian", "spicy", "savory"), setOf("szechuan_chili_garlic"), 4, "Wok-sear protein and vegetables in fiery Szechuan chili-garlic glaze."),
    archetype("hoisin_five_spice_box", "Five-Spice Hoisin Glaze", "Chinese Bistro", "Aromatic five-spice and hoisin glazed batch bowl.", true, true, true, setOf("asian", "savory", "smoky"), setOf("hoisin_five_spice"), 4, "Roast or pan-glaze protein with five-spice hoisin and crisp greens."),
    archetype("miso_umami_grain_bowl", "Miso Ginger Umami", "Japanese", "Deep savory white miso and ginger glaze over nutrient-dense greens.", true, true, true, setOf("asian", "savory", "zesty", "fresh"), setOf("miso_ginger_glaze"), 3, "Brush protein with white miso-ginger glaze, roast or sear, and portion cleanly."),
    archetype("satay_lime_protein_box", "Peanut Satay & Lime", "South-East Asian", "Creamy light satay and fresh lime over crisp veg and protein.", true, true, true, setOf("asian", "creamy", "spicy", "zesty"), setOf("satay_peanut_lime"), 4, "Cook protein and crisp vegetables, coating in warm light satay-lime sauce."),
    archetype("sriracha_honey_glaze_bowl", "Sriracha Honey-Lime", "Asian Fusion", "Sweet-heat sriracha lime glazed protein and crunchy veg.", true, true, true, setOf("asian", "spicy", "zesty", "fresh"), setOf("sriracha_honey_lime"), 3, "Pan-glaze protein in sriracha-lime reduction and serve over batch carb."),
    archetype("vietnamese_lemongrass_salad", "Vietnamese Nuoc Cham Bowl", "Vietnamese Cold Prep", "Vibrant no-reheat noodle/grain box with bright lime-garlic dressing.", true, false, false, setOf("asian", "fresh", "zesty", "spicy"), setOf("vietnamese_nuoc_cham"), 2, "Combine chilled protein, crisp veg, and carb; drizzle zesty nuoc cham before eating."),
    archetype("yuzu_ponzu_poke_box", "Yuzu Ponzu Chilled Poke", "Japanese Cold Prep", "Fresh citrus-ponzu chilled protein bowl packed with crisp textures.", true, false, false, setOf("asian", "fresh", "zesty"), setOf("yuzu_ponzu_sesame"), 2, "Assemble chilled protein, grain base, and crisp vegetables with yuzu ponzu."),

    // ===== MEDITERRANEAN, GREEK & LEVANTINE (14) =====
    archetype("mediterranean_lemon_herb_box", "Mediterranean Lemon-Herb", "Mediterranean", "Zesty oregano, lemon, and olive oil paired with vibrant greens.", true, true, true, setOf("mediterranean", "zesty", "herby", "fresh"), setOf("lemon_herb_olive_oil"), 3, "Batch-roast or sear protein and veg, finishing with lemon-oregano dressing."),
    archetype("rose_harissa_med_bowl", "Rose Harissa & Garlic", "North African", "Smoky floral harissa glaze with tender veg and hearty carbs.", true, true, true, setOf("mediterranean", "spicy", "smoky", "zesty"), setOf("harissa_roasted_garlic"), 4, "Coat protein and veg in rose harissa paste and batch-roast until charred at edges."),
    archetype("zaatar_sumac_traybake", "Za'atar & Sumac Roasted", "Levantine", "Toasted za'atar herb crust and tangy sumac over roasted veg.", true, true, true, setOf("mediterranean", "herby", "zesty", "fresh"), setOf("zaatar_lemon_oil"), 4, "Roast protein and vegetables tossed in za'atar-lemon oil on one sheet pan."),
    archetype("chermoula_herb_bowl", "Moroccan Chermoula Herb", "Moroccan", "Coriander, cumin, and citrus chermoula marinade over grains/pulses.", true, true, true, setOf("mediterranean", "herby", "zesty", "spicy"), setOf("chermoula_coriander_oil"), 4, "Pan-cook protein in fragrant chermoula herb oil and fold over grains and veg."),
    archetype("romesco_chargrilled_box", "Spanish Romesco Traybake", "Spanish", "Smoky roasted red pepper romesco paired with charred veg.", true, true, true, setOf("mediterranean", "smoky", "savory", "herby"), setOf("romesco_pepper_almond"), 4, "Roast protein and veg until golden, serving with generous romesco sauce."),
    archetype("shawarma_spiced_grain_box", "Spiced Shawarma Grain Bowl", "Middle Eastern", "Warm cumin-coriander shawarma protein with bright greens.", true, true, true, setOf("mediterranean", "smoky", "savory", "zesty"), setOf("shawarma_garlic_lemon"), 4, "Sear shawarma-spiced protein on high heat and portion over carbs and veg."),
    archetype("baharat_warm_spice_pot", "Levantine Baharat Tomato", "Levantine", "Aromatic warm baharat spice and tomato batch skillet.", false, true, true, setOf("mediterranean", "savory", "smoky", "spicy"), setOf("baharat_warm_tomato"), 4, "Simmer protein and veg in warm baharat tomato glaze until rich."),
    archetype("ras_el_hanout_tagine", "Ras el Hanout Tagine Box", "Moroccan", "Fragrant spiced Moroccan tagine-style prep with slow-release carbs.", false, true, true, setOf("mediterranean", "spicy", "zesty", "smoky"), setOf("ras_el_hanout_citrus"), 5, "Braise protein and vegetables in ras el hanout citrus glaze."),
    archetype("crisp_tahini_salad_bowl", "Herb Yogurt-Tahini Salad", "Levantine Cold Prep", "Cool high-volume no-reheat bowl with lemon-herb yogurt-tahini.", true, false, false, setOf("creamy", "fresh", "mediterranean", "herby", "zesty"), setOf("yogurt_tahini_herb"), 2, "Layer chilled carb, crisp veg, and protein; pack tahini-yogurt dressing separately."),
    archetype("greek_tzatziki_mezze_box", "Greek Tzatziki Mezze", "Greek Cold Prep", "Chilled high-protein Greek bowl finished with mint-cucumber tzatziki.", true, false, false, setOf("mediterranean", "fresh", "creamy", "herby", "zesty"), setOf("tzatziki_mint_yogurt"), 2, "Portion chilled protein, carb, and Greek veg with a dollop of cool tzatziki."),
    archetype("zesty_med_protein_salad", "Zesty Mediterranean Crunch", "Mediterranean Cold Prep", "Zero-reheat crisp salad bowl with bright oregano-lemon vinaigrette.", true, false, false, setOf("mediterranean", "zesty", "fresh", "herby"), setOf("greek_red_wine_vinaigrette", "lemon_herb_olive_oil"), 2, "Assemble chilled protein, drained pulses/grains, and crunchy veg with vinaigrette."),
    archetype("pomegranate_sumac_cold_bowl", "Pomegranate & Sumac Grain", "Levantine Cold Prep", "Jewel-bright pomegranate molasses and herb grain salad.", true, false, false, setOf("mediterranean", "fresh", "zesty", "herby"), setOf("pomegranate_sumac_dressing"), 2, "Toss chilled grains, herbs, crisp veg, and protein in pomegranate-sumac dressing."),
    archetype("houmous_med_deli_box", "Lemon Houmous Deli Box", "Mediterranean Cold Prep", "Creamy light houmous protein platter with crunchy veg and pulses.", true, false, false, setOf("mediterranean", "creamy", "fresh", "herby"), setOf("hummus_light_lemon"), 2, "Pack chilled protein, veg, and carb beside creamy lemon-coriander houmous."),
    archetype("tapenade_preserved_lemon_box", "Olive Tapenade & Citrus", "Provençal", "Savoury olive tapenade and preserved lemon over lean protein.", true, true, true, setOf("mediterranean", "savory", "zesty", "herby"), setOf("olive_tapenade_lemon", "preserved_lemon_parsley"), 3, "Cook protein and veg, finishing with punchy tapenade or preserved lemon dressing."),

    // ===== ITALIAN & EUROPEAN BISTRO (12) =====
    archetype("savory_garlic_tomato_ragu", "Garlic-Basil Tomato Ragù", "Italian", "Rich slow-simmered tomato and basil sauce built for batch reheating.", false, true, true, setOf("savory", "mediterranean", "herby"), setOf("garlic_basil_tomato_ragu"), 5, "Brown protein, simmer in garlic-basil ragù with veg, and portion over carbs."),
    archetype("spicy_arrabbiata_box", "Fiery Chili Arrabbiata", "Italian", "Punchy chili-garlic tomato sauce built for high-protein pasta or grains.", false, true, true, setOf("mediterranean", "spicy", "savory"), setOf("spicy_arrabbiata_sauce"), 4, "Simmer protein and vegetables in spicy arrabbiata sauce and combine with carb."),
    archetype("puttanesca_olive_caper_pot", "Olive & Caper Puttanesca", "Southern Italian", "Briny olive, caper, and rich tomato skillet.", false, true, true, setOf("mediterranean", "savory", "zesty"), setOf("puttanesca_tomato_olive"), 4, "Cook protein directly in puttanesca tomato sauce with batch vegetables."),
    archetype("basil_pesto_protein_box", "Green Basil Pesto", "Italian", "Fresh herbaceous basil pesto tossed through protein, veg, and pasta/grains.", true, true, true, setOf("mediterranean", "herby", "savory", "fresh"), setOf("green_basil_pesto"), 3, "Cook protein and carb, then fold through reduced-fat green basil pesto off heat."),
    archetype("red_pepper_pesto_bowl", "Roasted Pepper Pesto", "Italian", "Smoky sweet red pepper pesto coating tender protein and greens.", true, true, true, setOf("mediterranean", "savory", "smoky", "herby"), setOf("red_pepper_pesto"), 3, "Pan-cook protein and veg, stirring through roasted red pepper pesto."),
    archetype("sundried_tomato_balsamic_box", "Sun-Dried Tomato & Balsamic", "Tuscan", "Intense sun-dried tomato and sweet balsamic glaze over greens.", true, true, true, setOf("mediterranean", "savory", "herby", "fresh"), setOf("sundried_tomato_balsamic", "balsamic_shallot_glaze"), 3, "Sear protein and veg, glazing with sun-dried tomato and balsamic reduction."),
    archetype("garlic_dijon_bistro_skillet", "Garlic & Dijon Bistro", "Modern British / Bistro", "Savory roasted garlic and Dijon pan sauce with hearty batch vegetables.", true, true, true, setOf("savory", "herby", "creamy", "zesty"), setOf("garlic_dijon_mustard"), 4, "Sauté protein and vegetables until golden, deglazing with garlic-Dijon pan sauce."),
    archetype("honey_mustard_traybake", "Wholegrain Honey-Mustard", "British Bistro", "Sweet-tangy wholegrain mustard glaze for roasted or chilled meal prep.", true, true, true, setOf("savory", "herby", "fresh", "zesty"), setOf("honey_wholegrain_mustard"), 3, "Glaze protein and veg with honey-wholegrain mustard and portion neatly."),
    archetype("peppercorn_steakhouse_box", "Cracked Peppercorn Bistro", "Steakhouse Prep", "Savoury light black peppercorn sauce over lean protein and veg.", false, true, true, setOf("savory", "creamy", "smoky"), setOf("peppercorn_light_sauce"), 4, "Sear protein hard, rest and slice, then spoon cracked peppercorn light sauce over."),
    archetype("paprika_stroganoff_skillet", "Smoked Paprika Stroganoff", "Central European", "Velvety light paprika stroganoff with mushrooms or greens.", false, true, false, setOf("savory", "creamy", "smoky"), setOf("paprika_stroganoff_light"), 4, "Brown protein and veg, then gently warm through light paprika stroganoff sauce."),
    archetype("mushroom_thyme_comfort_pot", "Mushroom & Thyme Gravy", "Modern British", "Earthy thyme-infused umami gravy over high-protein comfort prep.", false, true, true, setOf("savory", "herby"), setOf("mushroom_thyme_gravy"), 4, "Sear protein, simmer with vegetables in mushroom-thyme gravy, and serve over carb."),
    archetype("french_dijon_salad_box", "French Bistro Dijon Salad", "French Cold Prep", "Crisp Parisian-style chilled protein box with shallot-Dijon vinaigrette.", true, false, false, setOf("fresh", "herby", "zesty", "savory"), setOf("french_dijon_vinaigrette", "balsamic_rosemary_oil"), 2, "Layer chilled greens, carb, and protein; dress with Dijon-shallot vinaigrette."),

    // ===== MEXICAN, LATIN & CARIBBEAN (10) =====
    archetype("smoky_fajita_prep_bowl", "Smoky Fajita & Lime", "Tex-Mex", "Charred peppers, smoky paprika-cumin seasoning, and bright lime.", true, true, true, setOf("mexican", "smoky", "zesty", "spicy"), setOf("smoky_fajita_lime"), 4, "Sear spiced protein with veg on high heat and portion over carbs with lime."),
    archetype("chipotle_burrito_bowl", "Chipotle Adobo Burrito Bowl", "Mexican", "Deep smoky chipotle glaze over high-fibre beans/grains and protein.", true, true, true, setOf("mexican", "smoky", "spicy", "zesty"), setOf("chipotle_adobo_glaze"), 4, "Glaze cooked protein in chipotle adobo paste and assemble burrito-bowl style."),
    archetype("spiced_taco_skillet_box", "Spiced Taco Simmer Bowl", "Tex-Mex", "Hearty cumin-oregano spiced taco prep built for freezing and reheating.", false, true, true, setOf("mexican", "smoky", "spicy", "savory"), setOf("taco_spiced_tomato"), 4, "Brown protein with taco simmer sauce and veg; portion over rice or beans."),
    archetype("jamaican_jerk_prep_box", "Jamaican Jerk & Lime", "Caribbean", "Bold allspice, thyme, and citrus jerk marinade with vibrant veg.", true, true, true, setOf("caribbean", "spicy", "smoky", "zesty"), setOf("jamaican_jerk_marinade"), 4, "Roast or griddle jerk-marinated protein with batch veg and carb."),
    archetype("caribbean_mango_chili_bowl", "Caribbean Mango-Chilli", "Caribbean", "Sweet-spicy tropical mango and lime glazed protein prep.", true, true, true, setOf("caribbean", "spicy", "zesty", "fresh"), setOf("caribbean_mango_chili"), 3, "Sear protein, glaze in mango-chilli reduction, and pair with crunchy veg."),
    archetype("cajun_blackened_skillet", "Cajun Blackened Spice", "Louisiana / Cajun", "Smoky Cajun blackened protein with crisp peppers and grains.", true, true, true, setOf("smoky", "spicy", "savory", "mexican", "caribbean"), setOf("cajun_blackened_oil"), 4, "Dust and pan-sear protein in Cajun spice base with batch veg."),
    archetype("cuban_mojo_citrus_box", "Cuban Mojo Citrus & Cumin", "Cuban", "Zesty orange-lime-garlic mojo marinade over lean protein and beans.", true, true, true, setOf("caribbean", "mexican", "zesty", "fresh", "herby"), setOf("cuban_mojo_citrus"), 3, "Marinate and pan-cook protein in bright mojo citrus sauce."),
    archetype("argentinian_chimichurri_plate", "Chimichurri Charred Plate", "South American", "Fresh garlic-parsley-oregano chimichurri spooned over seared protein.", true, true, true, setOf("herby", "zesty", "savory", "mexican", "smoky", "fresh"), setOf("argentinian_chimichurri"), 3, "Sear protein and veg cleanly, finishing with vibrant herb chimichurri."),
    archetype("salsa_verde_cold_box", "Salsa Verde & Bean Cold Box", "Fresh Mexican Cold Prep", "Zero-reheat high-fibre bowl dressed in zesty green salsa verde.", true, false, false, setOf("mexican", "fresh", "zesty", "spicy"), setOf("tomatillo_salsa_verde", "chunky_coriander_salsa"), 2, "Combine chilled protein, pulses/grains, and crisp veg; top with fresh salsa verde."),
    archetype("peruvian_aji_verde_cold_bowl", "Peruvian Aji Verde Bowl", "Latin Cold Prep", "Cool herb-lime crema over chilled protein, grains, and crunchy veg.", true, false, false, setOf("mexican", "fresh", "herby", "zesty", "creamy"), setOf("peruvian_aji_verde", "avocado_lime_crema"), 2, "Layer chilled protein, veg, and carb with aji verde or avocado-lime crema."),

    // ===== SOUTH ASIAN (7) =====
    archetype("spiced_masala_power_box", "Spiced Garam Masala", "South Asian", "Warm garam masala, ginger, and tomato gravy packed with protein.", false, true, true, setOf("indian", "spicy", "savory", "smoky"), setOf("spiced_masala_tomato"), 5, "Simmer protein and vegetables in aromatic masala tomato base alongside batch carb."),
    archetype("tikka_masala_batch_pot", "Light Tikka Masala", "British-Indian", "Creamy-spiced light tikka masala engineered for macro-friendly batch prep.", false, true, true, setOf("indian", "creamy", "spicy", "savory"), setOf("tikka_masala_light"), 5, "Brown protein, simmer in light tikka masala sauce with greens, and box up."),
    archetype("fiery_madras_prep_box", "Fiery Tamarind Madras", "South Indian", "Tangy, bold tamarind-chilli Madras curry that freezes brilliantly.", false, true, true, setOf("indian", "spicy", "savory"), setOf("madras_hot_curry"), 5, "Cook protein and vegetables in fiery Madras sauce over rice or lentils."),
    archetype("kashmiri_rogan_josh_pot", "Kashmiri Rogan Josh", "North Indian", "Aromatic cardamom and rich tomato rogan josh batch curry.", false, true, true, setOf("indian", "spicy", "savory", "smoky"), setOf("rogan_josh_kashmiri"), 5, "Simmer protein in Kashmiri rogan josh sauce until deeply flavored."),
    archetype("bhuna_coriander_curry_box", "Caramelised Onion Bhuna", "South Asian", "Thick, clingy spiced onion-coriander bhuna curry ideal for lunchboxes.", false, true, true, setOf("indian", "savory", "spicy"), setOf("bhuna_onion_coriander"), 5, "Cook protein in rich bhuna sauce so it packs cleanly without leaking."),
    archetype("tandoori_spiced_traybake", "Tandoori Smoked Spice", "North Indian", "Charred tandoori-spiced protein with vibrant veg and grains.", true, true, true, setOf("indian", "smoky", "spicy", "creamy"), setOf("tandoori_spiced_yogurt", "mango_cumin_chutney_glaze"), 4, "Roast or griddle tandoori-marinated protein with veg until lightly charred."),
    archetype("sri_lankan_pepper_pot", "Sri Lankan Black Pepper Curry", "Sri Lankan", "Bold roasted black pepper and curry leaf coconut-tomato pot.", false, true, true, setOf("indian", "spicy", "smoky", "zesty"), setOf("sri_lankan_pepper_curry", "korma_light_coconut"), 5, "Simmer protein and crisp veg in roasted black pepper Sri Lankan curry."),

    // ===== UK HIGH-PROTEIN FITNESS & EVERYDAY CLASSICS (7) =====
    archetype("peri_peri_grill_box", "Peri-Peri Flame Grill", "UK High-Street Prep", "Zesty lemon-herb or hot garlic peri-peri glazed protein prep.", true, true, true, setOf("zesty", "herby", "spicy", "smoky", "fresh"), setOf("peri_peri_lemon_herb", "peri_peri_hot_garlic"), 3, "Grill or pan-sear protein in peri-peri marinade and portion with carb and veg."),
    archetype("smoky_bbq_prep_box", "Smoky Hickory BBQ Box", "Smokehouse Prep", "Low-sugar smoky BBQ glazed protein with crisp batch veg.", true, true, true, setOf("smoky", "savory", "mexican"), setOf("smoky_bbq_cider"), 3, "Cook protein and glaze in smoky hickory BBQ sauce over batch carb."),
    archetype("buffalo_cayenne_skillet", "Buffalo Cayenne Skillet", "High-Protein Prep", "Low-calorie punchy buffalo cayenne glaze for ultra-lean protein prep.", true, true, true, setOf("spicy", "smoky", "zesty", "savory"), setOf("buffalo_cayenne_garlic"), 3, "Toss seared protein and crunchy veg in fiery cayenne-garlic buffalo glaze."),
    archetype("caesar_light_crunch_box", "Crisp Light Caesar Salad", "Bistro Cold Prep", "Crunchy zero-reheat high-protein Caesar box.", true, false, false, setOf("creamy", "fresh", "savory", "zesty"), setOf("caesar_light_parmesan"), 2, "Combine chilled protein, crisp greens, and carb; drizzle light Caesar before eating."),
    archetype("ranch_herb_cold_bowl", "Herb Ranch Protein Crunch", "Fresh Cold Prep", "Cool buttermilk-chive ranch dressed protein salad bowl.", true, false, false, setOf("creamy", "fresh", "herby", "smoky"), setOf("ranch_herb_yogurt_light"), 2, "Pack chilled protein, crisp veg, and carb with light ranch dressing on the side."),
    archetype("creamy_garlic_greens_bowl", "Creamy Garlic-Herb Melt", "Comfort High-Protein", "Velvety light garlic-chive soft cheese folded through hot protein and greens.", false, true, false, setOf("creamy", "herby", "savory"), setOf("garlic_herb_light_melt", "tomato_mascarpone_light", "tarragon_lemon_light"), 4, "Sauté protein and greens, melting light garlic-herb sauce through at the end."),
    archetype("asian_crunch_slaw_box", "Sweet Chilli & Ginger Slaw", "Pan-Asian Cold Prep", "Crunchy shredded veg and chilled protein in sweet chilli-lime glaze.", true, false, false, setOf("asian", "fresh", "zesty", "spicy"), setOf("sweet_chili_lime", "sesame_ginger_soy"), 2, "Toss chilled protein, carb, and crisp slaw veg in sweet chilli-lime dressing."),
  )
}
