package com.mpz.mealprep.data.catalog

import com.mpz.mealprep.domain.model.AisleCategory

internal object VegetableCatalog {
  private val v = CatalogBuilders

  val entries: List<CatalogEntry> = listOf(
    // ===== CRUCIFERS & BRASSICAS (13) =====
    v.veg("broccoli", "Broccoli Florets", 2.8, 4.5, 0.4, 3.0, 34.0, 80, 125, 220, 375, 85, "375g head", cookM = 6, flavors = setOf("asian", "mediterranean", "savory", "herby", "zesty", "spicy", "creamy", "indian")),
    v.veg("tenderstem_broccoli", "Tenderstem Broccoli", 3.4, 3.8, 0.5, 3.6, 33.0, 75, 115, 200, 200, 165, "200g pack", cookM = 5, flavors = setOf("asian", "mediterranean", "herby", "zesty", "savory", "creamy")),
    v.veg("cauliflower_florets", "Cauliflower Florets", 2.0, 4.2, 0.3, 2.5, 27.0, 80, 130, 230, 500, 115, "500g head", cookM = 8, flavors = setOf("indian", "spicy", "smoky", "creamy", "savory", "mediterranean")),
    v.veg("cauliflower_rice", "Prepped Cauliflower Rice", 2.0, 3.6, 0.3, 2.4, 25.0, 100, 150, 250, 300, 135, "300g pack", prepM = 1, cookM = 4, flavors = setOf("asian", "indian", "mexican", "spicy", "smoky", "zesty")),
    v.veg("savoy_cabbage", "Shredded Savoy Cabbage", 2.0, 4.2, 0.2, 3.1, 27.0, 80, 130, 230, 600, 80, "600g head", cookM = 5, flavors = setOf("asian", "spicy", "mexican", "smoky", "zesty", "fresh", "savory")),
    v.veg("red_cabbage_slaw", "Crunchy Red Cabbage", 1.5, 5.2, 0.2, 2.8, 30.0, 80, 130, 220, 500, 75, "500g head", cookM = 4, flavors = setOf("fresh", "mexican", "caribbean", "asian", "zesty", "smoky", "creamy")),
    v.veg("white_cabbage", "Crisp White Cabbage", 1.3, 4.8, 0.2, 2.5, 26.0, 80, 135, 230, 700, 75, "700g head", cookM = 5, flavors = setOf("asian", "caribbean", "fresh", "zesty", "savory", "mexican")),
    v.veg("hispi_sweetheart_cabbage", "Sweetheart / Hispi Cabbage", 1.8, 4.4, 0.2, 2.9, 27.0, 80, 130, 220, 400, 105, "400g head", cookM = 5, flavors = setOf("savory", "herby", "asian", "mediterranean", "zesty")),
    v.veg("brussels_sprouts", "Trimmed Brussels Sprouts", 3.4, 5.2, 0.4, 4.1, 42.0, 80, 125, 210, 400, 110, "400g bag", coldOk = false, cookM = 10, flavors = setOf("savory", "herby", "smoky", "asian")),
    v.veg("curly_kale", "Shredded Curly Kale", 3.3, 4.4, 0.8, 4.1, 40.0, 60, 100, 180, 200, 100, "200g bag", cookM = 5, flavors = setOf("mediterranean", "herby", "savory", "zesty", "fresh", "indian")),
    v.veg("cavolo_nero", "Cavolo Nero (Tuscan Kale)", 3.5, 4.0, 0.7, 4.2, 38.0, 60, 100, 180, 200, 125, "200g pack", cookM = 6, flavors = setOf("mediterranean", "savory", "herby", "zesty")),
    v.veg("pak_choi", "Baby Pak Choi / Bok Choy", 1.5, 2.2, 0.2, 1.2, 15.0, 80, 130, 220, 250, 125, "250g 2-pack", cookM = 4, flavors = setOf("asian", "spicy", "zesty", "savory", "fresh")),
    v.veg("purple_sprouting_broccoli", "Purple Sprouting Broccoli", 3.2, 3.6, 0.5, 3.8, 32.0, 75, 115, 200, 200, 165, "200g pack", cookM = 5, flavors = setOf("mediterranean", "asian", "herby", "zesty", "savory")),

    // ===== LEAFY & SALAD GREENS (14) =====
    v.veg("baby_spinach", "Baby Spinach", 2.9, 1.6, 0.4, 2.2, 23.0, 60, 100, 180, 240, 110, "240g bag", prepM = 1, cookM = 3, flavors = setOf("mediterranean", "savory", "herby", "creamy", "fresh", "zesty", "spicy", "indian")),
    v.veg("wild_rocket", "Peppery Wild Rocket", 2.6, 2.1, 0.7, 1.6, 25.0, 50, 85, 150, 100, 115, "100g bag", hotOk = false, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("mediterranean", "fresh", "herby", "zesty", "creamy")),
    v.veg("watercress_spinach_rocket", "Watercress, Spinach & Rocket Mix", 2.7, 1.8, 0.5, 1.9, 22.0, 60, 95, 170, 120, 125, "120g bag", hotOk = false, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("fresh", "mediterranean", "zesty", "herby", "creamy")),
    v.veg("salad_greens_cucumber", "Crisp Salad Greens & Cucumber", 1.3, 2.4, 0.2, 1.6, 17.0, 90, 140, 240, 320, 145, "320g salad + cucumber", hotOk = false, freezerOk = false, prepM = 2, cookM = 0, flavors = setOf("fresh", "mediterranean", "zesty", "creamy", "mexican", "herby", "asian", "caribbean")),
    v.veg("romaine_cos_lettuce", "Crunchy Romaine Lettuce", 1.2, 2.0, 0.2, 2.1, 16.0, 80, 130, 220, 300, 95, "300g 2-pack", hotOk = false, freezerOk = false, prepM = 2, cookM = 0, flavors = setOf("fresh", "creamy", "mediterranean", "mexican", "zesty", "herby")),
    v.veg("little_gem_lettuce", "Little Gem Lettuce Hearts", 1.3, 2.1, 0.2, 1.9, 16.0, 80, 125, 210, 260, 95, "260g 2-pack", hotOk = false, freezerOk = false, prepM = 2, cookM = 0, flavors = setOf("fresh", "creamy", "zesty", "mediterranean", "asian")),
    v.veg("bistro_salad_bag", "Mixed Bistro Salad Leaves", 1.6, 2.5, 0.3, 1.8, 19.0, 70, 115, 200, 160, 120, "160g bag", hotOk = false, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("fresh", "mediterranean", "herby", "zesty", "creamy")),
    v.veg("lambs_lettuce_pea_shoots", "Lamb's Lettuce & Pea Shoots", 2.4, 2.4, 0.4, 2.0, 22.0, 60, 95, 160, 100, 135, "100g bag", hotOk = false, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("fresh", "herby", "zesty", "asian", "mediterranean")),
    v.veg("spring_greens", "Shredded British Spring Greens", 2.4, 3.5, 0.4, 3.2, 28.0, 80, 125, 220, 400, 100, "400g bag", coldOk = false, cookM = 5, flavors = setOf("savory", "herby", "asian", "indian")),
    v.veg("swiss_chard", "Rainbow Swiss Chard", 1.8, 3.2, 0.2, 2.1, 21.0, 75, 120, 200, 200, 145, "200g pack", coldOk = false, cookM = 5, flavors = setOf("mediterranean", "savory", "herby", "zesty")),
    v.veg("crunchy_rainbow_slaw", "Crunchy Carrot, Cabbage & Onion Slaw (Undressed)", 1.3, 6.2, 0.2, 3.0, 32.0, 85, 135, 230, 300, 115, "300g bag", freezerOk = false, prepM = 1, cookM = 2, flavors = setOf("fresh", "mexican", "caribbean", "asian", "smoky", "zesty", "creamy")),
    v.veg("italian_leaf_salad", "Italian Leaf & Radicchio Mix", 1.5, 2.4, 0.3, 1.7, 18.0, 70, 115, 195, 140, 125, "140g bag", hotOk = false, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("mediterranean", "fresh", "herby", "zesty")),
    v.veg("baby_leaf_herb_salad", "Baby Leaf & Fresh Herb Salad", 1.8, 2.2, 0.3, 1.8, 19.0, 70, 115, 195, 120, 130, "120g bag", hotOk = false, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("fresh", "herby", "mediterranean", "zesty", "creamy")),
    v.veg("iceberg_crispy_mix", "Crispy Iceberg & Sweetcorn Salad", 1.4, 5.2, 0.4, 1.7, 30.0, 90, 140, 230, 260, 115, "260g bag", hotOk = false, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("fresh", "mexican", "creamy", "zesty", "smoky")),

    // ===== PEPPERS, SQUASH & FRUITING VEG (15) =====
    v.veg("mixed_peppers", "Mixed Bell Peppers", 1.0, 5.5, 0.2, 2.1, 28.0, 80, 125, 210, 500, 175, "3 pack (500g)", prepM = 4, cookM = 7, flavors = setOf("mexican", "smoky", "mediterranean", "asian", "zesty", "fresh", "spicy", "caribbean", "indian")),
    v.veg("sweet_romano_peppers", "Sweet Pointed Romano Peppers", 1.1, 6.0, 0.2, 2.2, 30.0, 80, 125, 210, 250, 150, "250g 2-pack", prepM = 3, cookM = 6, flavors = setOf("mediterranean", "mexican", "smoky", "fresh", "zesty")),
    v.veg("courgettes", "Sliced Courgettes", 1.3, 2.6, 0.3, 1.2, 18.0, 85, 135, 230, 500, 135, "500g 3-pack", cookM = 7, flavors = setOf("mediterranean", "savory", "herby", "asian", "mexican", "indian", "spicy")),
    v.veg("courgetti_spirals", "Prepped Courgette Spaghetti (Courgetti)", 1.3, 2.6, 0.3, 1.2, 18.0, 90, 150, 250, 250, 165, "250g pack", freezerOk = false, prepM = 1, cookM = 3, flavors = setOf("mediterranean", "savory", "herby", "asian", "fresh", "creamy")),
    v.veg("aubergine_diced", "Roasted Aubergine Cubes", 1.0, 4.5, 0.2, 3.0, 24.0, 85, 135, 230, 320, 110, "320g whole", coldOk = false, cookM = 16, flavors = setOf("mediterranean", "indian", "asian", "spicy", "smoky", "savory")),
    v.veg("cherry_tomatoes", "Sweet Cherry Tomatoes", 0.9, 3.9, 0.2, 1.3, 21.0, 80, 125, 210, 330, 120, "330g punnet", freezerOk = false, prepM = 2, cookM = 4, flavors = setOf("mediterranean", "fresh", "herby", "zesty", "mexican", "creamy")),
    v.veg("vine_tomatoes", "Ripe Vine Tomatoes", 0.9, 3.6, 0.2, 1.2, 20.0, 85, 130, 220, 450, 145, "450g pack", freezerOk = false, prepM = 2, cookM = 5, flavors = setOf("mediterranean", "fresh", "herby", "zesty", "mexican", "indian")),
    v.veg("chopped_tomatoes", "Chopped Tomatoes / Passata", 1.2, 3.8, 0.2, 1.4, 23.0, 100, 140, 220, 400, 52, "400g tin", aisle = AisleCategory.CUPBOARD_GRAINS, coldOk = false, prepM = 1, cookM = 8, pantry = true, flavors = setOf("savory", "mediterranean", "mexican", "smoky", "spicy", "herby", "indian")),
    v.veg("plum_tomatoes_tin", "Italian Peeled Plum Tomatoes", 1.1, 3.7, 0.2, 1.3, 22.0, 100, 140, 220, 400, 55, "400g tin", aisle = AisleCategory.CUPBOARD_GRAINS, coldOk = false, prepM = 1, cookM = 8, pantry = true, flavors = setOf("mediterranean", "savory", "indian", "spicy", "smoky")),
    v.veg("cucumber_diced", "Crisp Cucumber", 0.7, 2.2, 0.1, 0.7, 14.0, 80, 130, 220, 350, 89, "350g whole", hotOk = false, freezerOk = false, prepM = 2, cookM = 0, flavors = setOf("fresh", "mediterranean", "zesty", "asian", "creamy", "herby", "mexican")),
    v.veg("sweetcorn_kernels", "Tinned Naturally Sweet Corn", 2.9, 13.5, 1.2, 2.4, 80.0, 70, 110, 180, 285, 70, "340g tin (285g drained)", aisle = AisleCategory.CUPBOARD_GRAINS, prepM = 1, cookM = 2, pantry = true, flavors = setOf("mexican", "smoky", "caribbean", "fresh", "zesty", "asian")),
    v.veg("baby_corn", "Crunchy Baby Corn", 2.5, 4.5, 0.3, 2.2, 31.0, 75, 115, 190, 130, 115, "130g pack", cookM = 4, flavors = setOf("asian", "spicy", "zesty", "fresh")),
    v.veg("sugar_snap_peas", "Sweet Sugar Snap Peas", 2.8, 6.2, 0.2, 2.8, 42.0, 75, 115, 195, 160, 125, "160g pack", cookM = 3, flavors = setOf("asian", "fresh", "zesty", "mediterranean", "herby")),
    v.veg("okra_bhindi", "Fresh Okra (Bhindi)", 1.9, 4.5, 0.2, 3.2, 33.0, 80, 125, 200, 200, 165, "200g pack", coldOk = false, cookM = 9, flavors = setOf("indian", "spicy", "caribbean", "smoky")),
    v.veg("roasted_red_peppers_jar", "Chargrilled Red Peppers (Jar, Drained)", 1.1, 5.2, 0.4, 1.8, 30.0, 70, 110, 180, 290, 175, "290g drained jar", aisle = AisleCategory.CUPBOARD_GRAINS, prepM = 1, cookM = 2, pantry = true, flavors = setOf("mediterranean", "smoky", "mexican", "fresh", "herby", "savory")),

    // ===== PODS, STEMS & ROOTS (16) =====
    v.veg("green_beans", "Fine Green Beans", 1.8, 5.0, 0.2, 3.4, 31.0, 80, 120, 210, 220, 105, "220g pack", prepM = 2, cookM = 6, flavors = setOf("asian", "mediterranean", "herby", "zesty", "savory", "indian")),
    v.veg("mangetout", "Crisp Mangetout", 3.0, 5.5, 0.2, 3.0, 38.0, 75, 115, 195, 160, 130, "160g pack", prepM = 1, cookM = 3, flavors = setOf("asian", "fresh", "zesty", "mediterranean")),
    v.veg("garden_peas_frozen", "Frozen Garden Peas", 5.4, 10.5, 0.6, 5.5, 76.0, 75, 120, 200, 900, 145, "900g frozen bag", aisle = AisleCategory.FROZEN_OTHER, prepM = 1, cookM = 4, flavors = setOf("savory", "herby", "indian", "asian", "creamy", "fresh")),
    v.veg("petit_pois_frozen", "Frozen Sweet Petit Pois", 5.6, 10.0, 0.5, 5.2, 74.0, 75, 120, 200, 700, 180, "700g frozen bag", aisle = AisleCategory.FROZEN_OTHER, prepM = 1, cookM = 3, flavors = setOf("savory", "herby", "mediterranean", "creamy", "asian", "fresh")),
    v.veg("broad_beans_frozen", "Frozen Broad Beans", 7.5, 11.0, 0.7, 6.5, 88.0, 75, 120, 190, 500, 185, "500g frozen bag", aisle = AisleCategory.FROZEN_OTHER, prepM = 1, cookM = 5, flavors = setOf("mediterranean", "herby", "fresh", "zesty", "savory")),
    v.veg("asparagus_tips", "British Asparagus Tips", 2.4, 2.2, 0.2, 2.1, 22.0, 75, 110, 180, 125, 200, "125g pack", cookM = 5, flavors = setOf("mediterranean", "herby", "zesty", "savory", "creamy", "asian")),
    v.veg("carrots_batons", "Sweet Carrot Batons", 0.7, 7.5, 0.2, 3.0, 35.0, 80, 125, 210, 1000, 69, "1kg bag", cookM = 8, flavors = setOf("asian", "savory", "indian", "mediterranean", "fresh", "herby")),
    v.veg("celery_sticks", "Crunchy Celery Sticks", 0.7, 1.5, 0.2, 1.6, 12.0, 70, 115, 200, 350, 75, "350g head", freezerOk = false, prepM = 2, cookM = 3, flavors = setOf("fresh", "savory", "mediterranean", "creamy", "zesty")),
    v.veg("fennel_bulb", "Sliced Fresh Fennel", 1.2, 4.2, 0.2, 3.1, 25.0, 75, 120, 200, 300, 145, "300g bulb", cookM = 8, flavors = setOf("mediterranean", "zesty", "herby", "fresh", "savory")),
    v.veg("beetroot_cooked", "Ready-Cooked Beetroot (Vac-Pack)", 1.7, 8.2, 0.1, 2.6, 43.0, 80, 125, 200, 500, 115, "500g pack", freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("fresh", "mediterranean", "herby", "zesty", "creamy")),
    v.veg("radishes_sliced", "Crisp Red Radishes", 0.7, 2.0, 0.1, 1.6, 14.0, 65, 110, 180, 240, 75, "240g bag", hotOk = false, freezerOk = false, prepM = 2, cookM = 0, flavors = setOf("fresh", "mexican", "asian", "zesty", "mediterranean")),
    v.veg("leeks_sliced", "Sliced British Leeks", 1.5, 6.2, 0.3, 2.2, 34.0, 80, 125, 210, 500, 125, "500g pack", coldOk = false, cookM = 8, flavors = setOf("savory", "herby", "creamy", "mediterranean")),
    v.veg("red_onions_sliced", "Caramelised / Sliced Red Onions", 1.2, 8.0, 0.1, 2.2, 39.0, 65, 105, 175, 1000, 110, "1kg bag", cookM = 7, flavors = setOf("mexican", "mediterranean", "indian", "smoky", "caribbean", "savory", "fresh")),
    v.veg("spring_onions_bunch", "Crisp Spring Onions", 1.8, 5.2, 0.2, 2.6, 30.0, 50, 85, 150, 100, 69, "100g bunch", freezerOk = false, prepM = 2, cookM = 2, flavors = setOf("asian", "mexican", "caribbean", "fresh", "zesty", "spicy")),
    v.veg("celeriac_cubes", "Roasted Celeriac Cubes", 1.5, 5.8, 0.3, 4.2, 35.0, 85, 135, 220, 600, 140, "600g root", coldOk = false, cookM = 16, flavors = setOf("savory", "herby", "creamy")),
    v.veg("runner_beans", "Sliced Runner Beans", 1.6, 4.0, 0.2, 3.2, 26.0, 80, 125, 210, 220, 135, "220g pack", cookM = 6, flavors = setOf("savory", "herby", "mediterranean", "asian")),

    // ===== MUSHROOMS & UMAMI VEG (8) =====
    v.veg("chestnut_mushrooms", "Chestnut Mushrooms", 3.1, 1.8, 0.4, 1.8, 24.0, 80, 125, 210, 300, 115, "300g punnet", coldOk = false, cookM = 8, flavors = setOf("savory", "herby", "creamy", "asian", "smoky", "mediterranean")),
    v.veg("button_mushrooms", "White Button Mushrooms", 2.8, 1.6, 0.4, 1.5, 22.0, 80, 125, 210, 300, 105, "300g punnet", coldOk = false, cookM = 7, flavors = setOf("savory", "herby", "creamy", "mediterranean", "asian")),
    v.veg("portobello_mushrooms", "Meaty Portobello Mushrooms", 3.0, 2.0, 0.4, 1.9, 25.0, 80, 130, 210, 250, 145, "250g pack", coldOk = false, cookM = 9, flavors = setOf("savory", "smoky", "herby", "mediterranean")),
    v.veg("shiitake_mushrooms", "Umami Shiitake Mushrooms", 2.6, 4.5, 0.5, 2.5, 34.0, 70, 110, 180, 125, 175, "125g punnet", coldOk = false, cookM = 7, flavors = setOf("asian", "savory", "spicy", "herby")),
    v.veg("oyster_mushrooms", "King / Oyster Mushrooms", 3.3, 3.8, 0.4, 2.3, 33.0, 75, 115, 190, 150, 185, "150g pack", coldOk = false, cookM = 7, flavors = setOf("asian", "savory", "herby", "smoky")),
    v.veg("artichoke_hearts_water", "Artichoke Hearts in Water (Drained)", 2.8, 5.0, 0.2, 5.0, 42.0, 75, 115, 185, 240, 200, "240g drained tin", aisle = AisleCategory.CUPBOARD_GRAINS, prepM = 1, cookM = 2, pantry = true, flavors = setOf("mediterranean", "herby", "zesty", "fresh", "savory")),
    v.veg("bamboo_water_chestnuts", "Sliced Bamboo Shoots & Water Chestnuts", 1.8, 7.5, 0.2, 2.4, 42.0, 75, 115, 185, 225, 145, "225g drained tin", aisle = AisleCategory.CUPBOARD_GRAINS, prepM = 1, cookM = 3, pantry = true, flavors = setOf("asian", "spicy", "zesty", "fresh")),
    v.veg("hearts_of_palm", "Tinned Hearts of Palm", 2.5, 4.2, 0.5, 2.4, 34.0, 75, 115, 185, 220, 215, "220g drained tin", aisle = AisleCategory.CUPBOARD_GRAINS, freezerOk = false, prepM = 1, cookM = 0, pantry = true, flavors = setOf("fresh", "mediterranean", "mexican", "zesty")),

    // ===== UK PREPPED MEDLEYS, FROZEN VEG & FERMENTED (19) =====
    v.veg("stir_fry_veg_mix", "Crunchy Asian Stir-Fry Veg Bag", 2.0, 5.2, 0.3, 2.6, 33.0, 90, 145, 240, 320, 130, "320g prepped bag", prepM = 1, cookM = 4, flavors = setOf("asian", "spicy", "zesty", "fresh", "savory")),
    v.veg("med_roasting_veg_tray", "Mediterranean Roasting Veg Mix", 1.4, 6.2, 0.3, 2.4, 35.0, 90, 145, 240, 400, 185, "400g tray", prepM = 1, cookM = 16, flavors = setOf("mediterranean", "herby", "smoky", "savory", "zesty")),
    v.veg("fajita_pepper_onion_mix", "Prepped Fajita Pepper & Red Onion Strips", 1.1, 6.2, 0.2, 2.1, 32.0, 90, 140, 230, 300, 165, "300g prepped bag", prepM = 1, cookM = 6, flavors = setOf("mexican", "smoky", "spicy", "caribbean", "zesty")),
    v.veg("steam_bag_greens", "Microwave Steam-Bag Broccoli, Peas & Corn", 3.5, 7.5, 0.5, 3.6, 52.0, 90, 135, 220, 540, 180, "4 x 135g steam bags", aisle = AisleCategory.FROZEN_OTHER, prepM = 1, cookM = 3, flavors = setOf("savory", "herby", "asian", "zesty", "fresh")),
    v.veg("frozen_sliced_peppers", "Frozen Mixed Sliced Peppers", 1.0, 5.2, 0.2, 2.0, 27.0, 85, 135, 220, 500, 130, "500g frozen bag", aisle = AisleCategory.FROZEN_OTHER, coldOk = false, prepM = 1, cookM = 6, flavors = setOf("mexican", "smoky", "mediterranean", "asian", "spicy", "indian")),
    v.veg("frozen_green_beans", "Frozen Cut Green Beans", 1.9, 4.8, 0.2, 3.4, 30.0, 85, 130, 220, 900, 125, "900g frozen bag", aisle = AisleCategory.FROZEN_OTHER, prepM = 1, cookM = 5, flavors = setOf("asian", "mediterranean", "herby", "savory", "indian")),
    v.veg("frozen_spinach_pellets", "Frozen Chopped Spinach", 2.9, 1.6, 0.4, 2.4, 24.0, 80, 125, 210, 900, 150, "900g frozen bag", aisle = AisleCategory.FROZEN_OTHER, coldOk = false, prepM = 1, cookM = 4, flavors = setOf("indian", "mediterranean", "savory", "creamy", "herby")),
    v.veg("frozen_med_chargrilled", "Frozen Chargrilled Mediterranean Veg", 1.6, 6.0, 1.5, 2.5, 46.0, 90, 140, 230, 600, 225, "600g frozen bag", aisle = AisleCategory.FROZEN_OTHER, prepM = 1, cookM = 7, flavors = setOf("mediterranean", "herby", "smoky", "savory", "zesty")),
    v.veg("frozen_asian_wok_mix", "Frozen Asian Wok Veg Medley", 2.2, 5.8, 0.4, 2.8, 37.0, 90, 145, 240, 600, 185, "600g frozen bag", aisle = AisleCategory.FROZEN_OTHER, coldOk = false, prepM = 1, cookM = 6, flavors = setOf("asian", "spicy", "zesty", "savory")),
    v.veg("frozen_broccoli_florets", "Frozen Broccoli Florets", 2.8, 4.2, 0.4, 3.0, 33.0, 85, 135, 230, 900, 145, "900g frozen bag", aisle = AisleCategory.FROZEN_OTHER, coldOk = false, prepM = 1, cookM = 5, flavors = setOf("asian", "savory", "herby", "mediterranean", "creamy")),
    v.veg("frozen_cauliflower_florets", "Frozen Cauliflower Florets", 2.0, 4.0, 0.3, 2.5, 27.0, 85, 135, 230, 900, 140, "900g frozen bag", aisle = AisleCategory.FROZEN_OTHER, coldOk = false, prepM = 1, cookM = 6, flavors = setOf("indian", "spicy", "creamy", "savory")),
    v.veg("frozen_peas_sweetcorn", "Frozen Peas & Sweetcorn Mix", 4.2, 12.0, 0.8, 4.2, 76.0, 80, 125, 200, 900, 150, "900g frozen bag", aisle = AisleCategory.FROZEN_OTHER, prepM = 1, cookM = 4, flavors = setOf("mexican", "caribbean", "savory", "asian", "fresh")),
    v.veg("frozen_mixed_veg", "Frozen Mixed Veg (Peas, Carrots, Beans, Corn)", 3.0, 9.2, 0.5, 3.8, 56.0, 85, 135, 220, 1000, 125, "1kg frozen bag", aisle = AisleCategory.FROZEN_OTHER, prepM = 1, cookM = 5, flavors = setOf("savory", "indian", "asian", "herby")),
    v.veg("fermented_kimchi", "Traditional Spicy Kimchi (Fermented Cabbage)", 2.0, 3.8, 0.5, 2.4, 28.0, 60, 100, 165, 300, 275, "300g jar", aisle = AisleCategory.FROZEN_OTHER, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("asian", "spicy", "zesty", "fresh")),
    v.veg("fermented_sauerkraut", "Raw Fermented Sauerkraut", 1.2, 3.2, 0.2, 2.8, 22.0, 65, 110, 175, 400, 225, "400g jar", aisle = AisleCategory.FROZEN_OTHER, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("savory", "herby", "fresh", "zesty")),
    v.veg("pickled_red_cabbage_slaw", "Tangy Pickled Red Cabbage & Carrot", 1.2, 7.5, 0.2, 2.6, 37.0, 65, 105, 170, 340, 125, "340g jar", aisle = AisleCategory.CUPBOARD_GRAINS, freezerOk = false, prepM = 1, cookM = 0, pantry = true, flavors = setOf("mexican", "caribbean", "fresh", "zesty", "mediterranean")),
    v.veg("greek_tomato_cucumber_mix", "Diced Tomato, Cucumber & Red Onion Mix", 1.0, 3.6, 0.2, 1.3, 21.0, 90, 140, 230, 300, 165, "300g deli prep", hotOk = false, freezerOk = false, prepM = 1, cookM = 0, flavors = setOf("mediterranean", "fresh", "herby", "zesty", "creamy")),
    v.veg("mexican_corn_pepper_mix", "Charred Corn, Pepper & Coriander Salad Mix", 2.1, 9.5, 0.8, 2.5, 56.0, 85, 130, 210, 260, 175, "260g prep pack", freezerOk = false, prepM = 1, cookM = 2, flavors = setOf("mexican", "smoky", "caribbean", "fresh", "zesty")),
    v.veg("roasted_beet_carrot_medley", "Roasted Beetroot & Carrot Ribbons", 1.2, 7.8, 0.2, 2.8, 39.0, 85, 130, 210, 300, 165, "300g pack", freezerOk = false, prepM = 1, cookM = 2, flavors = setOf("mediterranean", "fresh", "herby", "zesty", "creamy")),
  )
}
