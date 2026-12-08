package com.mpz.mealprep.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.domain.model.GeneratedMeal
import com.mpz.mealprep.domain.model.Supermarket
import com.mpz.mealprep.domain.model.formatGbp
import com.mpz.mealprep.ui.components.AnimatedGlassReveal
import com.mpz.mealprep.ui.components.ConstraintFitNotesColumn
import com.mpz.mealprep.ui.components.GlassCard
import com.mpz.mealprep.ui.components.GlassSecondaryButton
import com.mpz.mealprep.ui.components.MacroSummaryGrid
import com.mpz.mealprep.ui.components.MealAttributeBadges
import com.mpz.mealprep.ui.components.PlatinumPrimaryButton
import com.mpz.mealprep.ui.components.RestartPillButton
import com.mpz.mealprep.ui.components.SmallMetaBadge
import com.mpz.mealprep.ui.components.StoreSelectorRow
import com.mpz.mealprep.ui.components.formatMaxMinutes
import com.mpz.mealprep.ui.state.MpzUiState
import com.mpz.mealprep.ui.theme.CyanContainer
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.GlacierContainer
import com.mpz.mealprep.ui.theme.IndigoContainer
import com.mpz.mealprep.ui.theme.OnCyanContainer
import com.mpz.mealprep.ui.theme.OnGlacierContainer
import com.mpz.mealprep.ui.theme.OnIndigoContainer
import com.mpz.mealprep.ui.theme.OnWarningContainer
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.SlateSilver
import com.mpz.mealprep.ui.theme.WarningContainer

@Composable
fun GeneratedMealsScreen(
  uiState: MpzUiState,
  onSupermarketChange: (Supermarket) -> Unit,
  onRegenerate: () -> Unit,
  onSelectMeal: (GeneratedMeal) -> Unit,
  onBackToConfigurator: () -> Unit,
  onRestart: () -> Unit,
) {
  val result = uiState.generationResult
  val meals = result?.meals.orEmpty()
  val constraints = uiState.constraints

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "CURATED FOR YOUR CONSTRAINTS",
            style = MaterialTheme.typography.labelSmall,
            color = CyanLiquid,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "4 Tailored Meals",
            style = MaterialTheme.typography.headlineMedium,
            color = PlatinumWhite,
          )
          Text(
            text = "${constraints.mealCount}x · ${constraints.targetProteinG}g P · ${formatMaxMinutes(constraints.maxCookMinutes)} · ${constraints.preferredSupermarket.displayName}",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSilver,
          )
        }
        Spacer(Modifier.width(8.dp))
        RestartPillButton(onClick = onRestart)
      }
    }

    // Live UK Supermarket switcher
    item {
      StoreSelectorRow(
        selected = constraints.preferredSupermarket,
        onSelect = onSupermarketChange,
      )
    }

    // Action strip: Regenerate 4 + Adjust Sliders (equal size)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GlassSecondaryButton(
          text = "Sliders",
          onClick = onBackToConfigurator,
          leadingIcon = Icons.Rounded.Tune,
          height = 50.dp,
          modifier = Modifier.weight(1f),
        )
        PlatinumPrimaryButton(
          text = "Regenerate 4",
          onClick = onRegenerate,
          leadingIcon = Icons.Rounded.Refresh,
          height = 50.dp,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Tight constraint or cycle banner
    val summaryBanner = result?.summaryBanner
    if (!summaryBanner.isNullOrBlank()) {
      item {
        val isRelaxed = result.usedRelaxedConstraints
        val bg = if (isRelaxed) WarningContainer.copy(alpha = 0.78f) else GlacierContainer.copy(alpha = 0.70f)
        val fg = if (isRelaxed) OnWarningContainer else OnGlacierContainer
        Surface(
          color = bg,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, fg.copy(alpha = 0.28f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(13.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = fg,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(9.dp))
            Text(
              text = summaryBanner,
              style = MaterialTheme.typography.bodySmall,
              color = fg,
            )
          }
        }
      }
    }

    if (meals.isEmpty()) {
      item {
        GlassCard(contentPadding = 24.dp) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "No matching meals under active hard filters",
              style = MaterialTheme.typography.titleMedium,
              color = PlatinumWhite,
            )
            Text(
              text = "Loosen a dietary exclusion or adjust Cold / Hot / Freezable rules to unlock options.",
              style = MaterialTheme.typography.bodySmall,
              color = SlateSilver,
            )
          }
        }
      }
    } else {
      itemsIndexed(meals, key = { _, m -> m.fingerprint }) { idx, meal ->
        AnimatedGlassReveal(delayMillis = idx * 55) {
          MealOptionCard(
            meal = meal,
            extraTitlesById = uiState.availableExtras.associate { it.id to it.shortLabel },
            onClick = { onSelectMeal(meal) },
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MealOptionCard(
  meal: GeneratedMeal,
  extraTitlesById: Map<String, String>,
  onClick: () -> Unit,
) {
  GlassCard(
    elevated = true,
    onClick = onClick,
    contentPadding = 18.dp,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SmallMetaBadge(
          text = meal.archetype.cuisineProfile,
          containerColor = IndigoContainer.copy(alpha = 0.85f),
          contentColor = OnIndigoContainer,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "${meal.estimatedCostPerMealPence.formatGbp()}/meal",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = CyanLiquid,
          )
          Spacer(Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Customise",
            tint = SlateSilver,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = meal.name,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = PlatinumWhite,
        )
        val componentsLine = buildString {
          append("${meal.primaryProtein.gramsPerMeal}g ${meal.primaryProtein.ingredient.name}")
          meal.secondaryProtein?.let {
            append(" + ${it.gramsPerMeal}g ${it.ingredient.name}")
          }
          append(" · ${meal.carb.gramsPerMeal}g ${meal.carb.ingredient.name}")
          append(" · ${meal.vegetable.gramsPerMeal}g ${meal.vegetable.ingredient.name}")
        }
        Text(
          text = componentsLine,
          style = MaterialTheme.typography.bodySmall,
          color = SlateSilver,
        )
      }

      MacroSummaryGrid(macros = meal.perMealMacros)

      MealAttributeBadges(
        cookMinutes = meal.estimatedCookMinutes,
        coldOk = meal.coldOk,
        hotOk = meal.hotOk,
        freezerOk = meal.freezerOk,
      )

      if (meal.matchedExtras.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          meal.matchedExtras.forEach { extraId ->
            extraTitlesById[extraId]?.let { label ->
              SmallMetaBadge(
                text = label,
                containerColor = CyanContainer.copy(alpha = 0.78f),
                contentColor = OnCyanContainer,
              )
            }
          }
        }
      }

      ConstraintFitNotesColumn(notes = meal.constraintFitNotes)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${meal.supermarket.displayName} basket (${meal.mealCount}x): ${meal.estimatedBasketTotalPence.formatGbp()}",
          style = MaterialTheme.typography.labelMedium,
          color = SlateSilver,
        )
        Text(
          text = "Customise",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = PlatinumWhite,
        )
      }
    }
  }
}
