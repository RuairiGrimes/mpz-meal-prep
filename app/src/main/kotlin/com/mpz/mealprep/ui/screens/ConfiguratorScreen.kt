package com.mpz.mealprep.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.domain.model.CyclicalPreset
import com.mpz.mealprep.domain.model.FreezerPreference
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.ServingTemperature
import com.mpz.mealprep.domain.model.Supermarket
import com.mpz.mealprep.domain.model.formatGbp
import com.mpz.mealprep.ui.components.GlassCard
import com.mpz.mealprep.ui.components.PlatinumPrimaryButton
import com.mpz.mealprep.ui.components.RestartPillButton
import com.mpz.mealprep.ui.components.SmallMetaBadge
import com.mpz.mealprep.ui.components.StoreSelectorRow
import com.mpz.mealprep.ui.components.formatMaxMinutes
import com.mpz.mealprep.ui.components.formatMinutes
import com.mpz.mealprep.ui.state.MpzUiState
import com.mpz.mealprep.ui.theme.CyanContainer
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.GlacierBlue
import com.mpz.mealprep.ui.theme.GlacierContainer
import com.mpz.mealprep.ui.theme.GlassHighlightBorder
import com.mpz.mealprep.ui.theme.GlassSurfaceFill
import com.mpz.mealprep.ui.theme.InkOnPlatinum
import com.mpz.mealprep.ui.theme.OnCyanContainer
import com.mpz.mealprep.ui.theme.OnGlacierContainer
import com.mpz.mealprep.ui.theme.PeriwinkleSecondary
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.SlateSilver
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfiguratorScreen(
  uiState: MpzUiState,
  onMealCountChange: (Int) -> Unit,
  onProteinChange: (Int) -> Unit,
  onTemperatureChange: (ServingTemperature) -> Unit,
  onFreezerChange: (FreezerPreference) -> Unit,
  onMaxCostPenceChange: (Int) -> Unit,
  onMaxCookMinutesChange: (Int) -> Unit,
  onSupermarketChange: (Supermarket) -> Unit,
  onApplyPreset: (CyclicalPreset) -> Unit,
  onOpenExtras: () -> Unit,
  onOpenExclusions: () -> Unit,
  onRestart: () -> Unit,
  onGenerateMeals: () -> Unit,
) {
  val constraints = uiState.constraints

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Editorial Header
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
            text = "MPZ",
            style = MaterialTheme.typography.labelMedium,
            color = CyanLiquid,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Configure Your Week",
            style = MaterialTheme.typography.headlineMedium,
            color = PlatinumWhite,
          )
          Text(
            text = "${uiState.allIngredients.size} UK ingredients · ${uiState.archetypeCount} culinary styles",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSilver,
          )
        }
        Spacer(Modifier.width(8.dp))
        RestartPillButton(onClick = onRestart)
      }
    }

    // Quick Cyclical Prep Presets
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Quick Prep Patterns",
          style = MaterialTheme.typography.labelLarge,
          color = SlateSilver,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CyclicalPreset.entries.forEach { preset ->
            val chipShape = RoundedCornerShape(999.dp)
            Box(
              modifier = Modifier
                .clip(chipShape)
                .background(GlassSurfaceFill.copy(alpha = 0.65f), chipShape)
                .border(1.dp, GlassHighlightBorder.copy(alpha = 0.16f), chipShape)
                .clickable { onApplyPreset(preset) }
                .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
              Text(
                text = preset.title,
                style = MaterialTheme.typography.labelMedium,
                color = PlatinumWhite,
              )
            }
          }
        }
      }
    }

    // 1. Meal Count (1–8)
    item {
      GlassConfiguratorCard(
        title = "Meal Count",
        valueBadge = "${constraints.mealCount} ${if (constraints.mealCount == 1) "meal" else "meals"}",
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GlassCircleIconButton(
            icon = Icons.Rounded.Remove,
            contentDescription = "Decrease meals",
            enabled = constraints.mealCount > MealConstraints.MIN_MEAL_COUNT,
            onClick = { onMealCountChange(constraints.mealCount - 1) },
          )
          GlassSlider(
            value = constraints.mealCount.toFloat(),
            onValueChange = { onMealCountChange(it.roundToInt()) },
            valueRange = MealConstraints.MIN_MEAL_COUNT.toFloat()..MealConstraints.MAX_MEAL_COUNT.toFloat(),
            steps = MealConstraints.MAX_MEAL_COUNT - MealConstraints.MIN_MEAL_COUNT - 1,
            modifier = Modifier.weight(1f),
          )
          GlassCircleIconButton(
            icon = Icons.Rounded.Add,
            contentDescription = "Increase meals",
            enabled = constraints.mealCount < MealConstraints.MAX_MEAL_COUNT,
            onClick = { onMealCountChange(constraints.mealCount + 1) },
          )
        }
        Text(
          text = "Scale weekday lunches or a full 8-portion weekly batch.",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSilver,
        )
      }
    }

    // 2. Protein per Meal (20g–100g)
    item {
      GlassConfiguratorCard(
        title = "Protein per Meal",
        valueBadge = "${constraints.targetProteinG}g",
      ) {
        GlassSlider(
          value = constraints.targetProteinG.toFloat(),
          onValueChange = { raw ->
            val snapped = ((raw / 5f).roundToInt() * 5)
              .coerceIn(MealConstraints.MIN_PROTEIN_G, MealConstraints.MAX_PROTEIN_G)
            onProteinChange(snapped)
          },
          valueRange = MealConstraints.MIN_PROTEIN_G.toFloat()..MealConstraints.MAX_PROTEIN_G.toFloat(),
          steps = 15,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("20g", style = MaterialTheme.typography.labelSmall, color = SlateSilver)
          Text("60g", style = MaterialTheme.typography.labelSmall, color = SlateSilver)
          Text("100g", style = MaterialTheme.typography.labelSmall, color = SlateSilver)
        }
        if (constraints.targetProteinG >= 75) {
          Spacer(Modifier.height(6.dp))
          Text(
            text = "High-protein target: automatically blends complementary lean proteins so portions stay realistic.",
            style = MaterialTheme.typography.bodySmall,
            color = CyanLiquid,
          )
        }
      }
    }

    // 3. Serving Temperature & 4. Freezable
    item {
      GlassConfiguratorCard(title = "Serving Style & Storage") {
        Text(
          text = "Serving Temperature",
          style = MaterialTheme.typography.labelMedium,
          color = SlateSilver,
        )
        Spacer(Modifier.height(8.dp))
        GlassSegmentedPillRow(
          items = ServingTemperature.entries,
          selected = constraints.servingTemperature,
          labelOf = { if (it == ServingTemperature.COLD) "Cold · Salad" else "Hot · Reheat" },
          onSelect = onTemperatureChange,
        )

        Spacer(Modifier.height(14.dp))
        Text(
          text = "Freezer Suitability",
          style = MaterialTheme.typography.labelMedium,
          color = SlateSilver,
        )
        Spacer(Modifier.height(8.dp))
        GlassSegmentedPillRow(
          items = FreezerPreference.entries,
          selected = constraints.freezerPreference,
          labelOf = { it.shortLabel },
          onSelect = onFreezerChange,
        )
      }
    }

    // 5. Cost per Meal (£1.00–£6.00) & Preferred UK Supermarket
    item {
      GlassConfiguratorCard(
        title = "Max Cost per Meal",
        valueBadge = "≤ ${constraints.maxCostPerMealPence.formatGbp()}",
      ) {
        GlassSlider(
          value = constraints.maxCostPerMealPence.toFloat(),
          onValueChange = { raw ->
            val snapped = ((raw / 25f).roundToInt() * 25)
              .coerceIn(MealConstraints.MIN_COST_PENCE, MealConstraints.MAX_COST_PENCE)
            onMaxCostPenceChange(snapped)
          },
          valueRange = MealConstraints.MIN_COST_PENCE.toFloat()..MealConstraints.MAX_COST_PENCE.toFloat(),
          steps = 19,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("≤ £1.00", style = MaterialTheme.typography.labelSmall, color = SlateSilver)
          Text("≤ £3.50", style = MaterialTheme.typography.labelSmall, color = SlateSilver)
          Text("≤ £6.00", style = MaterialTheme.typography.labelSmall, color = SlateSilver)
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.LocalGroceryStore,
            contentDescription = null,
            tint = CyanLiquid,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = "${constraints.preferredSupermarket.displayName} · ${constraints.preferredSupermarket.valueProfile}",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSilver,
          )
        }
        Spacer(Modifier.height(8.dp))
        StoreSelectorRow(
          selected = constraints.preferredSupermarket,
          onSelect = onSupermarketChange,
        )
      }
    }

    // 6. Max Time to Cook (≤ 10m – ≤ 2h) — crystal clear <= semantics
    item {
      GlassConfiguratorCard(
        title = "Time to Cook (Max)",
        valueBadge = formatMaxMinutes(constraints.maxCookMinutes),
      ) {
        GlassSlider(
          value = constraints.maxCookMinutes.toFloat(),
          onValueChange = { raw ->
            val snapped = ((raw / 5f).roundToInt() * 5)
              .coerceIn(MealConstraints.MIN_COOK_MINUTES, MealConstraints.MAX_COOK_MINUTES)
            onMaxCookMinutesChange(snapped)
          },
          valueRange = MealConstraints.MIN_COOK_MINUTES.toFloat()..MealConstraints.MAX_COOK_MINUTES.toFloat(),
          steps = 21,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("≤ 10m", style = MaterialTheme.typography.labelSmall, color = SlateSilver)
          Text("≤ 1h", style = MaterialTheme.typography.labelSmall, color = SlateSilver)
          Text("≤ 2h", style = MaterialTheme.typography.labelSmall, color = SlateSilver)
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = "Filters for recipes taking ${formatMinutes(constraints.maxCookMinutes)} or less (prep + cook).",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSilver,
        )
      }
    }

    // 7. Nutritional Extras Card
    item {
      GlassCard(onClick = onOpenExtras, contentPadding = 16.dp) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Outlined.AutoAwesome,
              contentDescription = null,
              tint = CyanLiquid,
            )
            Spacer(Modifier.width(12.dp))
            Column {
              Text(
                text = "Nutritional Extras",
                style = MaterialTheme.typography.titleMedium,
                color = PlatinumWhite,
              )
              Text(
                text = if (constraints.selectedExtras.isEmpty()) {
                  "Fibre Boost, Veggie Boost, Low GI, Satiety & more"
                } else {
                  "${constraints.selectedExtras.size} active modifiers shaping meal scoring"
                },
                style = MaterialTheme.typography.bodySmall,
                color = SlateSilver,
              )
            }
          }
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = SlateSilver,
          )
        }

        if (constraints.selectedExtras.isNotEmpty()) {
          Spacer(Modifier.height(10.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            uiState.availableExtras
              .filter { it.id in constraints.selectedExtras }
              .forEach { extra ->
                SmallMetaBadge(
                  text = extra.title,
                  containerColor = CyanContainer.copy(alpha = 0.78f),
                  contentColor = OnCyanContainer,
                )
              }
          }
        }
      }
    }

    // 8. Dietary & Ingredient Exclusions Card
    item {
      GlassCard(onClick = onOpenExclusions, contentPadding = 16.dp) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Outlined.Block,
              contentDescription = null,
              tint = PeriwinkleSecondary,
            )
            Spacer(Modifier.width(12.dp))
            Column {
              Text(
                text = "Dietary & Ingredient Exclusions",
                style = MaterialTheme.typography.titleMedium,
                color = PlatinumWhite,
              )
              val summary =
                when {
                  uiState.isTunaExcluded && uiState.activeExcludedCount == 1 ->
                    "Tuna excluded by default · Blocked across all meals & swaps"
                  uiState.activeExcludedCount > 0 ->
                    "${uiState.activeExcludedCount} hard exclusions active" +
                      if (uiState.isTunaExcluded) " (incl. Tuna)" else ""
                  else -> "No ingredients excluded"
                }
              Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = SlateSilver,
              )
            }
          }
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = SlateSilver,
          )
        }
      }
    }

    // Primary CTA neatly positioned above the floating glass dock
    item {
      Spacer(Modifier.height(4.dp))
      PlatinumPrimaryButton(
        text = "Generate 4 Meal Options",
        onClick = onGenerateMeals,
        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun GlassConfiguratorCard(
  title: String,
  valueBadge: String? = null,
  content: @Composable () -> Unit,
) {
  GlassCard(contentPadding = 16.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = PlatinumWhite,
      )
      if (valueBadge != null) {
        SmallMetaBadge(
          text = valueBadge,
          containerColor = GlacierContainer.copy(alpha = 0.85f),
          contentColor = OnGlacierContainer,
        )
      }
    }
    Spacer(Modifier.height(10.dp))
    content()
  }
}

@Composable
private fun GlassSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  valueRange: ClosedFloatingPointRange<Float>,
  steps: Int,
  modifier: Modifier = Modifier,
) {
  Slider(
    value = value,
    onValueChange = onValueChange,
    valueRange = valueRange,
    steps = steps,
    modifier = modifier,
    colors = SliderDefaults.colors(
      thumbColor = PlatinumWhite,
      activeTrackColor = CyanLiquid,
      inactiveTrackColor = Color.White.copy(alpha = 0.14f),
      activeTickColor = Color.Transparent,
      inactiveTickColor = Color.Transparent,
    ),
  )
}

@Composable
private fun GlassCircleIconButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  enabled: Boolean,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .size(38.dp)
      .clip(CircleShape)
      .background(Color.White.copy(alpha = if (enabled) 0.10f else 0.04f), CircleShape)
      .border(1.dp, GlassHighlightBorder.copy(alpha = if (enabled) 0.22f else 0.07f), CircleShape)
      .clickable(enabled = enabled, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = if (enabled) PlatinumWhite else SlateSilver.copy(alpha = 0.4f),
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
private fun <T> GlassSegmentedPillRow(
  items: List<T>,
  selected: T,
  labelOf: (T) -> String,
  onSelect: (T) -> Unit,
) {
  val containerShape = RoundedCornerShape(14.dp)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(containerShape)
      .background(Color.White.copy(alpha = 0.05f), containerShape)
      .border(1.dp, GlassHighlightBorder.copy(alpha = 0.12f), containerShape)
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    items.forEach { item ->
      val isSelected = item == selected
      val bg by animateColorAsState(
        targetValue = if (isSelected) PlatinumWhite else Color.Transparent,
        animationSpec = tween(200),
        label = "seg_bg",
      )
      val fg by animateColorAsState(
        targetValue = if (isSelected) InkOnPlatinum else SlateSilver,
        animationSpec = tween(200),
        label = "seg_fg",
      )
      val pillShape = RoundedCornerShape(10.dp)
      Box(
        modifier = Modifier
          .weight(1f)
          .clip(pillShape)
          .background(bg, pillShape)
          .clickable { onSelect(item) }
          .padding(vertical = 9.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = labelOf(item),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
          color = fg,
        )
      }
    }
  }
}
