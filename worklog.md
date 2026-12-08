# MPZ (Meal Prep Zone) — Engineering Worklog

## Milestone 0: Architecture & Planning (2026-12-08)
- **Status**: Complete
- **Summary**:
  - Audited local Android environment: Android CLI `1.1.16717390`, SDK `android-34`/`android-36`/`android-37.0`, AVDs `medium_phone` and `Pixel_8_Pro`, JDK 17 (`C:\AndroidDev\jdk-17`) and Android Studio JBR 25.
  - Defined 3-layer Clean Architecture (`domain` pure Kotlin, `data` Room + catalog + exporter, `ui` Jetpack Compose + Material 3).
  - Locked core design invariants:
    - Root namespace & Application ID: `com.mpz.mealprep`, `minSdk = 26`, `targetSdk = 36`, `compileSdk = 37`.
    - Integer-pence (`Int`) UK supermarket pricing across **Lidl**, **Asda**, **Tesco**, and **M&S**, reporting both **Est. Cost per Meal** (amortized portion share) and **Est. Basket Total** (whole checkout packs via `ceil(batchGrams / packWeightG)`).
    - Automatic secondary protein blending for high-protein targets (`80g–100g`) so portions remain practical while hitting target protein accurately.
    - Hard exclusion guardrail with **Tuna** excluded by default in Room and domain defaults.
    - Extensible `NutritionalExtrasRegistry` supporting `Fibre Boost`, `Veggie Boost`, `Low Glycemic`, `High Satiety / Volume`, `Lean / Low Fat`, and `High Protein Density`.

---

## Milestone 1: Project Scaffold, Docs & Gradle Setup (2026-12-08)
- **Status**: Complete
- **Actions**:
  - Scaffolded native Android project in `c:\MyProjects\MPZ II` via `android create empty-activity` (AGP `9.0.1`, Kotlin `2.3.20`, Gradle `9.1.0`, Compose BOM `2026.03.01`, Navigation 3 `1.0.1`).
  - Created `AGENTS.md` and `worklog.md`.
  - Configured `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, and `gradle.properties` with Room `2.8.4` + KSP `2.3.6`, `kotlinx-serialization-json` `1.8.1`, and `material-icons-extended`.

---

## Milestone 2: Pure-Kotlin Domain Models, UK Catalog & Calculation Engine (2026-12-08)
- **Status**: Complete
- **Actions**:
  - Created pure-Kotlin domain models (`IngredientModels.kt`, `SupermarketModels.kt`, `ConstraintsModels.kt`, `MealModels.kt`, `NutritionalExtras.kt`).
  - Authored structured UK retail & culinary catalog:
    - `DefaultIngredientCatalog.kt`: 39 curated ingredients across Protein, Carb, Vegetable, and Flavor/Fat roles (including `tuna_spring_water` with `isTuna = true` to enforce and test the default exclusion guardrail).
    - `DefaultUkSupermarketPricing.kt`: Store-specific pack weights, pack labels, pantry-staple flags, and integer-pence GBP pricing for **Lidl**, **Asda**, **Tesco**, and **M&S** across all ingredients.
    - `DefaultMealArchetypes.kt`: 12 culinary archetypes spanning Cold/Hot and Freezable/Fridge-Fresh prep profiles.
  - Implemented deterministic engine components:
    - `MacroPortionSolver.kt`: Exact `20g–100g` protein portion solver with `5g` kitchen rounding and automatic secondary protein booster blending.
    - `UkSupermarketCostCalculator.kt`: Pack rounding, aisle grouping, per-meal & checkout basket totals, and 4-store comparison.
    - `MealGenerationEngine.kt`: Hard filters (exclusions, Cold/Hot, Freezable), soft scoring via `NutritionalExtrasRegistry`, honest tight-constraint fallback with `ConstraintFitNote` badges, 4-meal diversity maximization, and anti-repeat session regeneration.
    - `MealSwapService.kt`: Non-excluded swap candidates, instant recalculation, compatibility warnings, supermarket re-pricing, and batch rescaling.
    - `BatchRecipeBuilder.kt`: Scaled `1–8` meal prep steps, storage, reheating, and freezing guidance.

---

## Milestone 3: Room Persistence, Export Serializer & Jetpack Compose UI (2026-12-08)
- **Status**: Complete
- **Actions**:
  - Built Room database (`MpzDatabase`, `Entities.kt`, `Daos.kt`) storing Favourite Recipes, Favourite Shopping Lists, User Exclusions (seeded with `tag:tuna` active on first launch), and User Preferences.
  - Built `MpzRepository.kt`, `MpzExportSerializer.kt` (JSON round-trip + formatted plain-text share sheet export), and `MpzApplication.kt` container.
  - Built UK culinary Material 3 theme (`Color.kt`, `Type.kt`, `Theme.kt`), reusable components (`MpzComponents.kt`), `MpzViewModel.kt`, Navigation 3 graph (`NavigationKeys.kt`, `Navigation.kt`), and all 8 screens:
    - `SplashScreen` ("Create this week's perfect meal prep")
    - `ConfiguratorScreen` (`1–8` meals, `20g–100g` protein, Cold/Hot, Freezable, `£1.00–£6.00`, `10m–2h`, UK store selector, cyclical presets)
    - `NutritionalExtrasScreen`
    - `ExclusionsScreen`
    - `GeneratedMealsScreen` (4 curated options, store switcher, Regenerate)
    - `CustomiseMealScreen` (live slot swaps & recalculation bottom sheet)
    - `FinalRecipeScreen` (Batch Recipe + aisle-grouped UK Shopping List, interactive check-off, Save to Favourites, Share)
    - `FavouritesScreen` (Favourite Recipes & Shopping Lists with re-customise, live store & batch count switch, share, delete)

---

## Milestone 4: Verification & Test Fixes (2026-12-08)
- **Status**: Complete
- **Verification Run 1**:
  - Command: `$env:JAVA_HOME = "C:\AndroidDev\jdk-17"; .\gradlew.bat testDebugUnitTest assembleDebug`
  - Result: `assembleDebug` succeeded; 18/19 unit tests passed. `MacroPortionSolverTest` caught an overshoot at the `20g` protein lower bound (`28.9g` due to `80g` minimum portion on `chicken_breast`).
  - Fix: Lowered light-portion `minGramsPerMeal` bounds on dense proteins (`40g–60g`) so `20g` targets solve accurately without overshoot; removed two redundant Kotlin safe-call warnings in `GeneratedMealsScreen.kt` and added `android.suppressUnsupportedCompileSdk=37.0` to `gradle.properties`.
- **Verification Run 2**:
  - Command: `$env:JAVA_HOME = "C:\AndroidDev\jdk-17"; .\gradlew.bat testDebugUnitTest assembleDebug --console=plain`
  - Result: **BUILD SUCCESSFUL** — 19/19 JUnit unit tests passed (0 failures, 0 errors), 0 Kotlin compiler warnings, debug APK built at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Milestone 5: Massive Catalog Expansion (326 Ingredients, 64 Archetypes, 1,304 UK SKUs) (2026-12-08)
- **Status**: Complete
- **Summary**:
  - Refactored `data/catalog/` into modular catalogs to keep JVM bytecode compact and maintainable:
    - `ProteinCatalog.kt`: **90** UK proteins (poultry, beef/pork/lamb/venison, fish/seafood incl. 3 Tuna variants strictly tagged `isTuna = true`, eggs/dairy, and plant/soy/mycoprotein/legume sources).
    - `CarbCatalog.kt`: **76** UK carbs (dry & microwave rice pouches, potatoes/roots, pulses/beans/lentils, ancient grains/couscous/oats, wholewheat/legume pastas, noodles, wraps & flatbreads).
    - `VegetableCatalog.kt`: **85** UK vegetables (crucifers/brassicas, salad leaves, peppers/squash/fruiting veg, pods/stems/roots, mushrooms, prepped/frozen UK medleys & fermented veg).
    - `FlavorCatalog.kt`: **75** UK sauces, glazes, dressings, spice pastes & healthy fat bases across East/SE Asian, Mediterranean/Greek/Levantine, Italian/European Bistro, Mexican/Latin/Caribbean, South Asian, and UK Everyday styles.
    - **Total**: **326 distinct UK ingredients** (up from 39) and **1,304 UK supermarket pack SKUs** across **Lidl**, **Asda**, **Tesco**, and **M&S**.
  - Expanded `DefaultMealArchetypes.kt` from 12 to **64 distinct culinary meal archetypes** across 20+ global and UK prep styles (Hot Freezable, Hot Fresh, Cold No-Reheat, and Flexible Hot/Cold).
  - Optimized `MealGenerationEngine`, `MacroPortionSolver`, `UkSupermarketCostCalculator`, and `MealSwapService`:
    - Pre-filtered secondary booster pool & single-store `estimateStoreCost(...)` during candidate search, deferring full 4-store comparison to the final 4 chosen meals.
    - Deterministic constraint-aware ingredient pre-ranking + regeneration rotation windows so 10+ consecutive **Regenerate** clicks explore the full 326-ingredient / 64-archetype space without repeats in milliseconds.
  - Upgraded UI for large-catalog ergonomics:
    - Added instant search & "Strict temperature & freezer fit only" filter chip to the Swap bottom sheet in `CustomiseMealScreen`.
    - Added role filter chips (`All`, `Protein`, `Carb`, `Veg`, `Flavor`) to `ExclusionsScreen` and expanded default allergen/dietary tag toggles (`nuts`, `sesame`, `pork`).
    - Added dynamic catalog count summary on `SplashScreen`.
- **Verification Run 3**:
  - Command: `$env:JAVA_HOME = "C:\AndroidDev\jdk-17"; .\gradlew.bat testDebugUnitTest assembleDebug --console=plain`
  - Result: **BUILD SUCCESSFUL** — **23/23 JUnit tests passed** (including `CatalogScaleAndDiversityTest` confirming 326 unique ingredients, 64 archetypes, 1,304 UK SKUs, 40 unique non-repeating meals across 10 regenerations, 20 unique Cold & Freezable meals each, and all 3 Tuna variants blocked by default), 0 compiler warnings, debug APK built cleanly.

---

## Milestone 6: 2026 Revolut-Inspired Glass UI Redesign, Bottom Dock, New App Icon & Signed Release APK (2026-12-08)
- **Status**: Complete
- **Summary**:
  - **2026 Frosted-Glass Design System**: Replaced the previous green/orange palette completely with an obsidian midnight & liquid glacier cobalt/cyan/periwinkle aesthetic (`Color.kt`, `Type.kt`, `Theme.kt`, `themes.xml`) featuring Revolut-style platinum-white pill CTAs (`PlatinumPrimaryButton`) and translucent frosted `GlassCard` surfaces with specular top-edge gradient borders and spring press micro-interactions.
  - **Animated Ambient Mesh Background & Sleek Transitions**: Implemented `AnimatedMeshBackground` (60fps drifting radial cobalt, glacier cyan, indigo, and silver-violet light fields) hosted at the root in `MainActivity.kt` so it glides seamlessly beneath all screens, paired with smooth `NavDisplay` fade+scale transitions, staggered `AnimatedGlassReveal` card entrances, and animated macro counters.
  - **Floating Frosted-Glass Bottom Navigation Bar**: Added `GlassFloatingBottomBar` (`Prep`, `Meals`, `Plan`, `Saved`) hovering above the system gesture bar with spring-animated active pill highlights and badge dots.
  - **Max Cook Time (`≤`) Clarity**: Updated the Time to Cook configurator card to **"Time to Cook (Max)"** with `≤ 45m` badge, `≤ 10m` / `≤ 1h` / `≤ 2h` ticks, and explicit *"Filters for recipes taking X or less (prep + cook)"* copy.
  - **New 2026 App Icon**: Generated a visionOS-style frosted-glass MPZ geometric bowl & lid emblem over midnight obsidian/cobalt glow and installed it across `drawable-nodpi/ic_launcher_art.png`, `mipmap-anydpi-v26/ic_launcher*.xml`, and all `mdpi`–`xxxhdpi` PNG densities.
  - **Signed Release APK**: Created local PKCS12 release keystore (`app/mpz-release.jks`, gitignored) and configured `signingConfigs.release` in `app/build.gradle.kts`.
- **Verification Run 4**:
  - Command: `$env:JAVA_HOME = "C:\AndroidDev\jdk-17"; .\gradlew.bat testDebugUnitTest assembleRelease --console=plain`
  - Result: **BUILD SUCCESSFUL** — 23/23 unit tests passed, `lintVitalRelease` passed, 0 Kotlin compiler warnings, signed release APK generated at `app/build/outputs/apk/release/app-release.apk`.

---

## Milestone 7: UI Polish, Plus Jakarta Sans Typography, Peanuts Exclusion & GitHub Actions Release Pipeline (2026-12-08)
- **Status**: Complete
- **Summary**:
  - **Equal-Sized Action Buttons**: Updated `PlatinumPrimaryButton` and `GlassSecondaryButton` in `GlassDesignSystem.kt` with configurable `height` and balanced horizontal `contentPadding` (`14.dp`) + single-line ellipsis safety. Matched **Regenerate 4** to **Sliders** (`weight(1f)`, `50.dp` height) in `GeneratedMealsScreen.kt`, and fixed **Re-customise** text wrapping while matching **Open Recipe** to the exact same size (`weight(1f)`, `50.dp` height) in `FavouritesScreen.kt`.
  - **Title Case & Splash Cleanup**: Removed the subtitle paragraph under the hero headline on `SplashScreen.kt`, capitalized each word in `"Create This Week's Perfect Meal Prep"`, and updated `ConfiguratorScreen.kt` heading to `"Configure Your Week"`.
  - **Peanuts Dietary Exclusion**: Added dedicated `tag:peanuts` (`Peanuts (Satay / Peanut Sauce)`) guardrail in `MpzDatabase.defaultSeedExclusions`, updated `MpzRepository.ensureSeeded()` to run `insertAllIgnore` unconditionally so existing installs receive new guardrails without resetting user toggles, and added unit test coverage in `ExclusionAndFilterTest.kt`.
  - **Application-Wide Typography**: Bundled static **Plus Jakarta Sans** TTF weights (`Regular`, `Medium`, `SemiBold`, `Bold`, `ExtraBold`) in `app/src/main/res/font/` and wired `PlusJakartaSans` across all 15 Material 3 text styles in `Type.kt`.
  - **GitHub Repository & Release APK Pipeline**: Added `.github/workflows/release-apk.yml` to run unit tests, build a signed release APK (decoding `MPZ_KEYSTORE_BASE64` secret when configured or generating an ephemeral CI keystore otherwise), upload `mpz-release-apk` artifact, and publish GitHub Releases on `v*` tags.
- **Verification Run 5**:
  - Command: `$env:JAVA_HOME = "C:\AndroidDev\jdk-17"; .\gradlew.bat testDebugUnitTest assembleDebug assembleRelease --console=plain`
  - Result: **BUILD SUCCESSFUL** — 24/24 unit tests passed, `lintVitalRelease` passed, 0 Kotlin compiler warnings, debug & signed release APKs built cleanly.

---

## Milestone 8: Restart to Splash, Editable Shopping List Items & Recipe Notes (2026-12-08)
- **Status**: Complete
- **Summary**:
  - **Restart From Scratch**: Added `restartFromScratch()` in `MpzViewModel.kt` (resets sliders, presets, active meals, and recipe/list state while preserving saved Favourites and dietary Exclusions) and `restartToSplash()` in `Navigation.kt`. Added frosted-glass `RestartPillButton` to `ConfiguratorScreen.kt` and `GeneratedMealsScreen.kt`, and a Restart action icon in `FinalRecipeScreen.kt`.
  - **Recipe Notes**: Added backward-compatible `userNotes: String = ""` to `BatchRecipe`, live-editable **Recipe Notes** card on `FinalRecipeScreen.kt`, auto-persistence for saved Favourite recipes, and plain-text/JSON export support in `MpzExportSerializer.kt`.
  - **Add / Edit / Delete Shopping List Items**: Added `isCustom: Boolean = false` to `ShoppingListItem`, `recalculateTotals()` on `ShoppingList`, `addShoppingListItem` / `editShoppingListItem` / `deleteShoppingListItem` in `MpzViewModel.kt` (preserving custom items across supermarket switches and batch rescaling), and a frosted-glass `ShoppingItemEditorSheet` bottom sheet in `FinalRecipeScreen.kt`.
  - **Unit Tests**: Added `recipe notes and custom shopping list items round-trip and recalculate totals` in `MpzExportSerializerTest.kt`.
- **Verification Run 6**:
  - Command: `$env:JAVA_HOME = "C:\AndroidDev\jdk-17"; .\gradlew.bat testDebugUnitTest assembleRelease --console=plain`
  - Result: **BUILD SUCCESSFUL** — 25/25 unit tests passed, `lintVitalRelease` passed, 0 Kotlin compiler warnings, signed local release APK generated at `app/build/outputs/apk/release/app-release.apk`.
