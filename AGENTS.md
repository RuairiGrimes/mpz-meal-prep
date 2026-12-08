# AGENTS.md — MPZ (Meal Prep Zone) Engineering Guide

This repository contains **MPZ (Meal Prep Zone)**, a native Android meal-prep generation, customization, and UK grocery shopping application (`com.mpz.mealprep`).

## 1. Architecture & Layer Rules

MPZ follows a strict 3-layer Clean Architecture under `app/src/main/kotlin/com/mpz/mealprep/`:

- **`domain/` (Pure Kotlin — ZERO Android imports)**
  - `domain/model/`: Immutable, `@Serializable` domain models (`Ingredient`, `Supermarket`, `SupermarketPack`, `MealArchetype`, `GeneratedMeal`, `MealConstraints`, `NutritionalExtrasRegistry`, `ShoppingList`, `BatchRecipe`).
  - `domain/engine/`: Deterministic, side-effect-free calculation engine:
    - `MacroPortionSolver`: Solves exact ingredient gram weights for `20g–100g` target protein per meal, with automatic secondary protein blending for high-protein targets (`80g–100g`).
    - `UkSupermarketCostCalculator`: Maps batch ingredient gram totals (`1–8` meals) into realistic UK supermarket pack counts across **Lidl**, **Tesco**, **M&S**, and **Asda** using integer **pence (`Int`)** to avoid floating-point drift.
    - `MealGenerationEngine`: Hard-filters exclusions, temperature, and freezer rules; scores nutritional extras; gracefully handles tight constraints with transparent `ConstraintFitNote` badges; curates 4 diverse meals with anti-repeat session history.
    - `MealSwapService`: Lists eligible non-excluded swap options per component slot and recalculates weights, macros, cost, cook time, and compatibility flags immediately.
    - `BatchRecipeBuilder`: Scales ingredients (`1–8` meals) and synthesizes practical prep steps, storage, reheating, and freezing guidance.
- **`data/` (Catalog, Local Persistence & Export)**
  - `data/catalog/`: Modular curated UK ingredient catalog (`ProteinCatalog`, `CarbCatalog`, `VegetableCatalog`, `FlavorCatalog` — **326 distinct UK ingredients**, including 3 Tuna variants tagged `isTuna = true`), **64 culinary meal archetypes**, and **1,304 UK supermarket SKUs** across Lidl, Asda, Tesco, and M&S.
  - `data/local/`: Room database (`MpzDatabase`) storing Favourite Recipes, Favourite Shopping Lists, User Exclusions (pre-seeded with **Tuna** excluded by default), and User Preferences.
  - `data/repository/`: Reactive `Flow`-backed repositories (`CatalogRepository`, `MpzRepository`).
  - `data/export/`: `MpzExportSerializer` supporting JSON round-trip and formatted plain-text export for Android Share Sheet.
- **`ui/` (Jetpack Compose + Material 3 + StateFlow ViewModels)**
  - `ui/theme/`: 2026 Revolut-inspired frosted-glass Obsidian Midnight & Liquid Glacier theme (midnight obsidian `#060912` animated ambient cobalt/cyan/indigo mesh backdrop, frosted glass surfaces with specular borders, platinum-white primary pill CTAs, tabular numerals for macros & GBP prices — zero green/orange).
  - `ui/state/`: `MpzViewModel` single-source-of-truth state holder with unidirectional data flow.
  - `ui/navigation/`: Navigation across Splash, Configurator, Nutritional Extras, Exclusions, 4 Generated Meals, Customise Meal, Final Batch Recipe & UK Shopping List, and Favourites.
  - `ui/screens/` & `ui/components/`: Stateless Compose screens and reusable macro/store/constraint components.

## 2. Non-Negotiable Domain Invariants

1. **Deterministic Engine**: No randomness without an explicit seed/step counter; identical inputs + history produce reproducible outputs.
2. **Hard Exclusion Guardrails**: Excluded ingredients or tags (with **`tuna`** excluded by default) MUST NEVER appear as primary proteins, secondary protein boosters, carbs, vegetables, flavor bases, or swap candidates.
3. **Exact Macro & Currency Math**:
   - All GBP (`£`) calculations use integer **pence (`Int`)** internally.
   - Macros are always recomputed from the final rounded gram weights (`5g` kitchen steps)—never fabricated or desynchronized from displayed weights.
   - Report both **Est. Cost per Meal** (amortized portion cost for pantry staples + fresh pack share) and **Est. Basket Total** (whole UK packs purchased at checkout).
4. **Honest Tight-Constraint Handling**: When constraints conflict (e.g., `100g` protein + `£1.50/meal` + `10 mins`), NEVER invent fake prices/macros or fail silently. Rank closest viable meals and surface clear `ConstraintFitNote` badges.
5. **Extensible Nutritional Extras**: All nutritional modifiers must register through `NutritionalExtrasRegistry` rather than hardcoded scattered conditionals.

## 3. Build, Test & Run Commands (Windows)

> **JDK Note**: System `PATH` may point to JDK 27 while `JAVA_HOME` may have a trailing `\bin\`. Always set `JAVA_HOME` explicitly to JDK 17 (`C:\AndroidDev\jdk-17`) or Android Studio JBR (`C:\Program Files\Android\Android Studio\jbr`) when invoking Gradle:

```powershell
$env:JAVA_HOME = "C:\AndroidDev\jdk-17"
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

To run on a connected Android emulator (e.g., `Pixel_8_Pro` or `medium_phone`):
```powershell
android emulator start Pixel_8_Pro
android run
```

## 4. Engineering Workflow Rules

- **Update `worklog.md`** at every completed milestone, architectural decision, or verification run.
- **Keep `domain/` pure Kotlin** — never introduce `android.*` imports into `domain/`.
- **Test before claiming done**: Run `.\gradlew.bat testDebugUnitTest assembleDebug` after any code change and confirm all unit tests pass with zero compilation errors.
