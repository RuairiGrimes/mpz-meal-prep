package com.mpz.mealprep.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.domain.model.Ingredient
import com.mpz.mealprep.domain.model.IngredientRole
import com.mpz.mealprep.domain.model.MealComponent
import com.mpz.mealprep.domain.model.SwapCandidate
import com.mpz.mealprep.domain.model.formatGbp
import com.mpz.mealprep.ui.components.ConstraintFitNotesColumn
import com.mpz.mealprep.ui.components.GlassCard
import com.mpz.mealprep.ui.components.MacroSummaryGrid
import com.mpz.mealprep.ui.components.MealAttributeBadges
import com.mpz.mealprep.ui.components.PlatinumPrimaryButton
import com.mpz.mealprep.ui.components.SmallMetaBadge
import com.mpz.mealprep.ui.components.formatMinutes
import com.mpz.mealprep.ui.state.MpzUiState
import com.mpz.mealprep.ui.theme.CyanContainer
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.GlacierContainer
import com.mpz.mealprep.ui.theme.GlassHighlightBorder
import com.mpz.mealprep.ui.theme.GlassSurfaceFill
import com.mpz.mealprep.ui.theme.InkOnPlatinum
import com.mpz.mealprep.ui.theme.ObsidianDeep
import com.mpz.mealprep.ui.theme.OnCyanContainer
import com.mpz.mealprep.ui.theme.OnGlacierContainer
import com.mpz.mealprep.ui.theme.OnWarningContainer
import com.mpz.mealprep.ui.theme.PeriwinkleSecondary
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.SlateSilver
import com.mpz.mealprep.ui.theme.WarningContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomiseMealScreen(
  uiState: MpzUiState,
  getSwapCandidates: (IngredientRole) -> List<SwapCandidate>,
  onApplySwap: (IngredientRole, Ingredient) -> Unit,
  onUndoSwap: () -> Unit,
  onResetMeal: () -> Unit,
  onFinaliseMeal: () -> Unit,
  onBack: () -> Unit,
) {
  val meal = uiState.selectedMeal
  var activeSwapRole by remember { mutableStateOf<IngredientRole?>(null) }

  Scaffold(
    containerColor = Color.Transparent,
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        title = { Text("Customise Meal", fontWeight = FontWeight.Bold, color = PlatinumWhite) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PlatinumWhite)
          }
        },
        actions = {
          if (uiState.previousMealForUndo != null) {
            IconButton(onClick = onUndoSwap) {
              Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo swap", tint = PlatinumWhite)
            }
          }
          if (meal != null && meal != uiState.originalSelectedMeal) {
            IconButton(onClick = onResetMeal) {
              Icon(Icons.Outlined.RestartAlt, contentDescription = "Reset to generated", tint = SlateSilver)
            }
          }
        },
      )
    },
    bottomBar = {
      if (meal != null) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
          PlatinumPrimaryButton(
            text = "Finalise · Build ${meal.mealCount}x Recipe & Shop List",
            onClick = onFinaliseMeal,
            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    },
  ) { innerPadding ->
    if (meal == null) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text("No meal selected. Go back and pick one of the 4 options.", color = SlateSilver)
      }
      return@Scaffold
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Live recalculated summary header
      item {
        GlassCard(elevated = true, highlightBorder = true, contentPadding = 18.dp) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = meal.archetype.cuisineProfile,
                  style = MaterialTheme.typography.labelMedium,
                  color = PeriwinkleSecondary,
                )
                Text(
                  text = meal.name,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = PlatinumWhite,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "${meal.estimatedCostPerMealPence.formatGbp()}/meal",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = CyanLiquid,
                )
                Text(
                  text = "${meal.supermarket.displayName} · ${meal.mealCount}x = ${meal.estimatedBasketTotalPence.formatGbp()}",
                  style = MaterialTheme.typography.labelSmall,
                  color = SlateSilver,
                )
              }
            }

            MacroSummaryGrid(macros = meal.perMealMacros)

            Text(
              text = "Target Protein: ${meal.targetProteinG}g -> Solved: ${meal.perMealMacros.proteinG}g/meal",
              style = MaterialTheme.typography.labelMedium,
              color = CyanLiquid,
            )

            MealAttributeBadges(
              cookMinutes = meal.estimatedCookMinutes,
              coldOk = meal.coldOk,
              hotOk = meal.hotOk,
              freezerOk = meal.freezerOk,
            )

            ConstraintFitNotesColumn(notes = meal.constraintFitNotes)
          }
        }
      }

      item {
        Text(
          text = "Tap any building block to swap & recalculate live",
          style = MaterialTheme.typography.labelLarge,
          color = SlateSilver,
        )
      }

      item {
        ComponentSlotCard(
          role = IngredientRole.PROTEIN,
          component = meal.primaryProtein,
          mealCount = meal.mealCount,
          secondaryBooster = meal.secondaryProtein,
          onSwapClick = { activeSwapRole = IngredientRole.PROTEIN },
        )
      }
      item {
        ComponentSlotCard(
          role = IngredientRole.CARB,
          component = meal.carb,
          mealCount = meal.mealCount,
          onSwapClick = { activeSwapRole = IngredientRole.CARB },
        )
      }
      item {
        ComponentSlotCard(
          role = IngredientRole.VEGETABLE,
          component = meal.vegetable,
          mealCount = meal.mealCount,
          onSwapClick = { activeSwapRole = IngredientRole.VEGETABLE },
        )
      }
      item {
        ComponentSlotCard(
          role = IngredientRole.FLAVOR_FAT,
          component = meal.flavorBase,
          mealCount = meal.mealCount,
          onSwapClick = { activeSwapRole = IngredientRole.FLAVOR_FAT },
        )
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }

  // Component Swap Bottom Sheet
  val swapRole = activeSwapRole
  if (swapRole != null && meal != null) {
    val allCandidates = remember(meal, swapRole, uiState.constraints) {
      getSwapCandidates(swapRole)
    }
    var swapQuery by remember(swapRole) { mutableStateOf("") }
    var compatibleOnly by remember(swapRole) { mutableStateOf(false) }

    val filteredCandidates = remember(allCandidates, swapQuery, compatibleOnly) {
      allCandidates.filter { candidate ->
        val matchesText =
          swapQuery.isBlank() ||
            candidate.ingredient.name.contains(swapQuery, ignoreCase = true)
        val matchesCompat =
          !compatibleOnly ||
            (!candidate.breaksTemperatureConstraint && !candidate.breaksFreezerConstraint)
        matchesText && matchesCompat
      }
    }

    ModalBottomSheet(
      onDismissRequest = { activeSwapRole = null },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
      containerColor = ObsidianDeep,
      contentColor = PlatinumWhite,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .padding(bottom = 24.dp),
      ) {
        Text(
          text = "Swap ${swapRole.label} (${filteredCandidates.size})",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = PlatinumWhite,
        )
        Text(
          text = "Excluded items (incl. all Tuna variants) are hidden. Weights recalculate live for ${meal.targetProteinG}g protein.",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSilver,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = swapQuery,
          onValueChange = { swapQuery = it },
          label = { Text("Search ${allCandidates.size} options (e.g. salmon, lentils, pesto)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyanLiquid,
            unfocusedBorderColor = GlassHighlightBorder.copy(alpha = 0.22f),
            focusedContainerColor = GlassSurfaceFill.copy(alpha = 0.55f),
            unfocusedContainerColor = GlassSurfaceFill.copy(alpha = 0.40f),
            focusedTextColor = PlatinumWhite,
            unfocusedTextColor = PlatinumWhite,
          ),
        )
        Spacer(Modifier.height(6.dp))
        FilterChip(
          selected = compatibleOnly,
          onClick = { compatibleOnly = !compatibleOnly },
          label = { Text("Strict temperature & freezer fit only") },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = PlatinumWhite,
            selectedLabelColor = InkOnPlatinum,
            containerColor = GlassSurfaceFill.copy(alpha = 0.55f),
            labelColor = SlateSilver,
          ),
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false),
        ) {
          items(filteredCandidates, key = { it.ingredient.id }) { candidate ->
            SwapCandidateRow(
              candidate = candidate,
              onSelect = {
                onApplySwap(swapRole, candidate.ingredient)
                activeSwapRole = null
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ComponentSlotCard(
  role: IngredientRole,
  component: MealComponent,
  mealCount: Int,
  secondaryBooster: MealComponent? = null,
  onSwapClick: () -> Unit,
) {
  GlassCard(onClick = onSwapClick, contentPadding = 16.dp) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = role.label.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = CyanLiquid,
          fontWeight = FontWeight.Bold,
        )
        val chipShape = RoundedCornerShape(999.dp)
        Row(
          modifier = Modifier
            .clip(chipShape)
            .background(Color.White.copy(alpha = 0.09f), chipShape)
            .border(1.dp, GlassHighlightBorder.copy(alpha = 0.18f), chipShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.SwapHoriz,
            contentDescription = null,
            tint = PlatinumWhite,
            modifier = Modifier.size(14.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = "Swap",
            style = MaterialTheme.typography.labelSmall,
            color = PlatinumWhite,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = component.ingredient.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = PlatinumWhite,
          )
          val m = component.perMealMacros
          Text(
            text = "${m.proteinG.toInt()}g P · ${m.carbsG.toInt()}g C · ${m.fatG.toInt()}g F · ${m.kcal.toInt()} kcal",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSilver,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "${component.gramsPerMeal}g / meal",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = PlatinumWhite,
          )
          Text(
            text = "${component.batchGrams(mealCount)}g batch (${mealCount}x)",
            style = MaterialTheme.typography.labelSmall,
            color = SlateSilver,
          )
        }
      }

      if (secondaryBooster != null) {
        val boostShape = RoundedCornerShape(12.dp)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(boostShape)
            .background(CyanContainer.copy(alpha = 0.65f), boostShape)
            .border(1.dp, CyanLiquid.copy(alpha = 0.35f), boostShape)
            .padding(horizontal = 12.dp, vertical = 9.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "+ Auto Protein Blend: ${secondaryBooster.ingredient.name}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = OnCyanContainer,
            )
            Text(
              text = "+${secondaryBooster.perMealMacros.proteinG.toInt()}g protein/meal to hit high target cleanly",
              style = MaterialTheme.typography.labelSmall,
              color = OnCyanContainer.copy(alpha = 0.85f),
            )
          }
          Text(
            text = "${secondaryBooster.gramsPerMeal}g/meal",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = CyanLiquid,
          )
        }
      }
    }
  }
}

@Composable
private fun SwapCandidateRow(
  candidate: SwapCandidate,
  onSelect: () -> Unit,
) {
  val deltaText =
    when {
      candidate.isCurrent -> "Current"
      candidate.costDeltaPence == 0 -> "Same cost"
      candidate.costDeltaPence > 0 -> "+${candidate.costDeltaPence.formatGbp()}/meal"
      else -> "-${(-candidate.costDeltaPence).formatGbp()}/meal"
    }

  GlassCard(
    elevated = candidate.isCurrent,
    highlightBorder = candidate.isCurrent,
    onClick = onSelect,
    contentPadding = 14.dp,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = candidate.ingredient.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = PlatinumWhite,
          )
          Text(
            text = "${candidate.ingredient.proteinPer100g.toInt()}g P/100g · ${formatMinutes(candidate.projectedCookMinutes)} total · ${candidate.projectedCostPerMealPence.formatGbp()}/meal",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSilver,
          )
        }
        SmallMetaBadge(
          text = deltaText,
          containerColor = if (candidate.costDeltaPence <= 0) GlacierContainer.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.08f),
          contentColor = if (candidate.costDeltaPence <= 0) OnGlacierContainer else SlateSilver,
        )
      }

      if (candidate.previewNote != null) {
        SmallMetaBadge(
          text = candidate.previewNote,
          containerColor = WarningContainer.copy(alpha = 0.85f),
          contentColor = OnWarningContainer,
        )
      }
    }
  }
}
