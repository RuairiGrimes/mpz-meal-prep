package com.mpz.mealprep.ui.screens

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.domain.model.BatchRecipe
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.ServingTemperature
import com.mpz.mealprep.domain.model.ShoppingList
import com.mpz.mealprep.domain.model.ShoppingListItem
import com.mpz.mealprep.domain.model.Supermarket
import com.mpz.mealprep.domain.model.formatGbp
import com.mpz.mealprep.ui.components.ConstraintFitNotesColumn
import com.mpz.mealprep.ui.components.GlassCard
import com.mpz.mealprep.ui.components.GlassSecondaryButton
import com.mpz.mealprep.ui.components.MacroSummaryGrid
import com.mpz.mealprep.ui.components.MealAttributeBadges
import com.mpz.mealprep.ui.components.PlatinumPrimaryButton
import com.mpz.mealprep.ui.components.SmallMetaBadge
import com.mpz.mealprep.ui.components.StoreSelectorRow
import com.mpz.mealprep.ui.state.MpzUiState
import com.mpz.mealprep.ui.theme.CyanContainer
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.GlacierContainer
import com.mpz.mealprep.ui.theme.GlassHighlightBorder
import com.mpz.mealprep.ui.theme.GlassSurfaceFill
import com.mpz.mealprep.ui.theme.IndigoContainer
import com.mpz.mealprep.ui.theme.InkOnPlatinum
import com.mpz.mealprep.ui.theme.ObsidianDeep
import com.mpz.mealprep.ui.theme.OnCyanContainer
import com.mpz.mealprep.ui.theme.OnGlacierContainer
import com.mpz.mealprep.ui.theme.OnIndigoContainer
import com.mpz.mealprep.ui.theme.PeriwinkleSecondary
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.SlateSilver

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinalRecipeScreen(
  uiState: MpzUiState,
  initialTab: Int,
  onSwitchSupermarket: (Supermarket) -> Unit,
  onRescaleMealCount: (Int) -> Unit,
  onToggleShoppingItem: (String) -> Unit,
  onSaveBoth: () -> Unit,
  onSaveRecipeOnly: () -> Unit,
  onSaveListOnly: () -> Unit,
  onBuildShareText: (includeJson: Boolean) -> String,
  onGoToMeals: () -> Unit,
  onClearStatus: () -> Unit,
) {
  var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
  var showSaveSheet by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(uiState.statusMessage) {
    val msg = uiState.statusMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      onClearStatus()
    }
  }

  val recipe = uiState.finalRecipe
  val shoppingList = uiState.finalShoppingList

  Box(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding(),
  ) {
    if (recipe == null && shoppingList == null) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        GlassCard(elevated = true, contentPadding = 24.dp) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "No Active Batch Plan Yet",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = PlatinumWhite,
            )
            Text(
              text = "Pick any of your 4 curated meals and tap Finalise to build your scaled recipe and UK supermarket shopping list.",
              style = MaterialTheme.typography.bodyMedium,
              color = SlateSilver,
            )
            Spacer(Modifier.height(4.dp))
            PlatinumPrimaryButton(
              text = "Browse 4 Curated Meals",
              onClick = onGoToMeals,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
      return@Box
    }

    Column(modifier = Modifier.fillMaxSize()) {
      // Top header with Share + Save actions
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "ACTIVE PREP PLAN",
            style = MaterialTheme.typography.labelSmall,
            color = CyanLiquid,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = if (selectedTab == 0) "Batch Recipe" else "UK Shopping List",
            style = MaterialTheme.typography.headlineMedium,
            color = PlatinumWhite,
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = {
              val shareText = onBuildShareText(false)
              if (shareText.isNotBlank()) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_SUBJECT, recipe?.mealName ?: shoppingList?.title ?: "MPZ Meal Prep")
                  putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(intent, "Share MPZ Meal Prep"))
              }
            },
          ) {
            Icon(Icons.Outlined.Share, contentDescription = "Share", tint = PlatinumWhite)
          }
          IconButton(onClick = { showSaveSheet = true }) {
            Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Save to Favourites", tint = CyanLiquid)
          }
        }
      }

      // Frosted glass segmented tab pill
      GlassTwoTabSwitch(
        leftLabel = "Batch Recipe (${recipe?.mealCount ?: shoppingList?.mealCount ?: 1}x)",
        rightLabel = "UK Shopping List",
        selectedTab = selectedTab,
        onSelect = { selectedTab = it },
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
      )

      if (selectedTab == 0 && recipe != null) {
        BatchRecipeTabContent(
          recipe = recipe,
          onRescaleMealCount = onRescaleMealCount,
          onSaveClick = { showSaveSheet = true },
        )
      } else if (shoppingList != null) {
        ShoppingListTabContent(
          uiState = uiState,
          shoppingList = shoppingList,
          onSwitchSupermarket = onSwitchSupermarket,
          onRescaleMealCount = onRescaleMealCount,
          onToggleItem = onToggleShoppingItem,
          onSaveClick = { showSaveSheet = true },
        )
      }
    }

    SnackbarHost(
      hostState = snackbarHostState,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 104.dp),
    )
  }

  if (showSaveSheet) {
    ModalBottomSheet(
      onDismissRequest = { showSaveSheet = false },
      containerColor = ObsidianDeep,
      contentColor = PlatinumWhite,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Save to Favourites",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = PlatinumWhite,
        )
        Text(
          text = "Save the batch recipe and UK supermarket shopping list together or independently.",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSilver,
        )
        Spacer(Modifier.height(4.dp))
        PlatinumPrimaryButton(
          text = "Save Recipe + Shopping List Together",
          onClick = {
            onSaveBoth()
            showSaveSheet = false
          },
          modifier = Modifier.fillMaxWidth(),
        )
        GlassSecondaryButton(
          text = "Save Recipe Only",
          onClick = {
            onSaveRecipeOnly()
            showSaveSheet = false
          },
          enabled = recipe != null,
          modifier = Modifier.fillMaxWidth(),
        )
        GlassSecondaryButton(
          text = "Save Shopping List Only",
          onClick = {
            onSaveListOnly()
            showSaveSheet = false
          },
          enabled = shoppingList != null,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
internal fun GlassTwoTabSwitch(
  leftLabel: String,
  rightLabel: String,
  selectedTab: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val outerShape = RoundedCornerShape(16.dp)
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(outerShape)
      .background(GlassSurfaceFill.copy(alpha = 0.60f), outerShape)
      .border(1.dp, GlassHighlightBorder.copy(alpha = 0.14f), outerShape)
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    listOf(leftLabel, rightLabel).forEachIndexed { idx, label ->
      val selected = idx == selectedTab
      val bg by animateColorAsState(
        targetValue = if (selected) PlatinumWhite else Color.Transparent,
        animationSpec = tween(200),
        label = "tab_bg",
      )
      val fg by animateColorAsState(
        targetValue = if (selected) InkOnPlatinum else SlateSilver,
        animationSpec = tween(200),
        label = "tab_fg",
      )
      val pillShape = RoundedCornerShape(12.dp)
      Box(
        modifier = Modifier
          .weight(1f)
          .clip(pillShape)
          .background(bg, pillShape)
          .clickable { onSelect(idx) }
          .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          color = fg,
        )
      }
    }
  }
}

@Composable
private fun BatchRecipeTabContent(
  recipe: BatchRecipe,
  onRescaleMealCount: (Int) -> Unit,
  onSaveClick: () -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 120.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      GlassCard(elevated = true, highlightBorder = true, contentPadding = 18.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = recipe.cuisineProfile,
            style = MaterialTheme.typography.labelMedium,
            color = PeriwinkleSecondary,
          )
          Text(
            text = recipe.mealName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = PlatinumWhite,
          )
          MealAttributeBadges(
            cookMinutes = recipe.estimatedCookMinutes,
            coldOk = recipe.servingTemperature == ServingTemperature.COLD,
            hotOk = recipe.servingTemperature == ServingTemperature.HOT,
            freezerOk = recipe.freezerOk,
          )
          BatchCountStepperRow(mealCount = recipe.mealCount, onChange = onRescaleMealCount)
          Text(
            text = "Per-Meal Macros",
            style = MaterialTheme.typography.labelMedium,
            color = SlateSilver,
          )
          MacroSummaryGrid(macros = recipe.perMealMacros)
          Text(
            text = "Batch Total (${recipe.mealCount}x): ${recipe.batchMacros.proteinG.toInt()}g P · ${recipe.batchMacros.carbsG.toInt()}g C · ${recipe.batchMacros.fatG.toInt()}g F · ${recipe.batchMacros.fiberG.toInt()}g Fibre · ${recipe.batchMacros.kcal.toInt()} kcal",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSilver,
          )
          ConstraintFitNotesColumn(notes = recipe.constraintFitNotes)
        }
      }
    }

    item {
      GlassCard(contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Exact Batch Weights (${recipe.mealCount} meals)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PlatinumWhite,
          )
          recipe.components.forEachIndexed { idx, comp ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = comp.ingredient.name + if (comp.isSecondaryProteinBooster) " (Protein Blend)" else "",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                  color = PlatinumWhite,
                )
                Text(
                  text = "${comp.gramsPerMeal}g per meal",
                  style = MaterialTheme.typography.bodySmall,
                  color = SlateSilver,
                )
              }
              Text(
                text = "${comp.batchGrams(recipe.mealCount)}g",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CyanLiquid,
              )
            }
            if (idx < recipe.components.lastIndex) {
              HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
            }
          }
        }
      }
    }

    item {
      Text(
        text = "Batch-Prep Cooking Steps",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = PlatinumWhite,
      )
    }

    itemsIndexed(recipe.prepSteps) { index, step ->
      GlassCard(contentPadding = 14.dp) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
        ) {
          SmallMetaBadge(
            text = "${index + 1}",
            containerColor = PlatinumWhite,
            contentColor = InkOnPlatinum,
          )
          Spacer(Modifier.width(12.dp))
          Text(
            text = step,
            style = MaterialTheme.typography.bodyMedium,
            color = PlatinumWhite.copy(alpha = 0.92f),
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    item {
      GlassCard(contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Storage, Reheating & Freezing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PlatinumWhite)
          Text("Storage: ${recipe.storageGuidance}", style = MaterialTheme.typography.bodySmall, color = SlateSilver)
          Text("Reheating: ${recipe.reheatGuidance}", style = MaterialTheme.typography.bodySmall, color = SlateSilver)
          Text("Freezing: ${recipe.freezeGuidance}", style = MaterialTheme.typography.bodySmall, color = SlateSilver)
        }
      }
    }

    item {
      PlatinumPrimaryButton(
        text = "Save to Favourites",
        onClick = onSaveClick,
        leadingIcon = Icons.Outlined.BookmarkAdd,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun ShoppingListTabContent(
  uiState: MpzUiState,
  shoppingList: ShoppingList,
  onSwitchSupermarket: (Supermarket) -> Unit,
  onRescaleMealCount: (Int) -> Unit,
  onToggleItem: (String) -> Unit,
  onSaveClick: () -> Unit,
) {
  val grouped = remember(shoppingList) { shoppingList.groupedByAisle.entries.toList() }
  val storeComparisons = uiState.selectedMeal?.storeComparisons.orEmpty()

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 120.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      GlassCard(elevated = true, highlightBorder = true, contentPadding = 18.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "UK Supermarket Pricing",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PlatinumWhite,
          )
          StoreSelectorRow(
            selected = shoppingList.supermarket,
            onSelect = onSwitchSupermarket,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            val tileShape = RoundedCornerShape(14.dp)
            Column(
              modifier = Modifier
                .weight(1f)
                .clip(tileShape)
                .background(GlacierContainer.copy(alpha = 0.78f), tileShape)
                .border(1.dp, CyanLiquid.copy(alpha = 0.30f), tileShape)
                .padding(14.dp),
            ) {
              Text("Est. Cost / Meal", style = MaterialTheme.typography.labelSmall, color = OnGlacierContainer)
              Text(
                text = shoppingList.estimatedCostPerMealPence.formatGbp(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = PlatinumWhite,
              )
            }
            Column(
              modifier = Modifier
                .weight(1f)
                .clip(tileShape)
                .background(IndigoContainer.copy(alpha = 0.78f), tileShape)
                .border(1.dp, PeriwinkleSecondary.copy(alpha = 0.30f), tileShape)
                .padding(14.dp),
            ) {
              Text("Est. Basket Total", style = MaterialTheme.typography.labelSmall, color = OnIndigoContainer)
              Text(
                text = shoppingList.estimatedBasketTotalPence.formatGbp(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = PlatinumWhite,
              )
            }
          }

          if (uiState.selectedMeal != null) {
            BatchCountStepperRow(mealCount = shoppingList.mealCount, onChange = onRescaleMealCount)
          }

          if (storeComparisons.isNotEmpty()) {
            val cheapest = storeComparisons.minByOrNull { it.estimatedBasketTotalPence }
            if (cheapest != null) {
              Text(
                text = "Best basket value: ${cheapest.supermarket.displayName} (${cheapest.estimatedBasketTotalPence.formatGbp()} total · ${cheapest.estimatedCostPerMealPence.formatGbp()}/meal)",
                style = MaterialTheme.typography.bodySmall,
                color = CyanLiquid,
              )
            }
          }
        }
      }
    }

    grouped.forEach { (aisle, aisleItems) ->
      item(key = "header_${aisle.name}") {
        Text(
          text = aisle.label.uppercase(),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = CyanLiquid,
          modifier = Modifier.padding(top = 6.dp),
        )
      }
      items(aisleItems, key = { it.ingredientId }) { item ->
        ShoppingItemRow(item = item, onToggle = { onToggleItem(item.ingredientId) })
      }
    }

    item {
      Spacer(Modifier.height(4.dp))
      PlatinumPrimaryButton(
        text = "Save to Favourites",
        onClick = onSaveClick,
        leadingIcon = Icons.Outlined.BookmarkAdd,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun ShoppingItemRow(
  item: ShoppingListItem,
  onToggle: () -> Unit,
) {
  GlassCard(
    elevated = !item.checked,
    onClick = onToggle,
    contentPadding = 12.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Checkbox(
        checked = item.checked,
        onCheckedChange = { onToggle() },
        colors = CheckboxDefaults.colors(
          checkedColor = CyanLiquid,
          checkmarkColor = InkOnPlatinum,
          uncheckedColor = SlateSilver,
        ),
      )
      Spacer(Modifier.width(6.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.ingredientName,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = if (item.checked) SlateSilver else PlatinumWhite,
          textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None,
        )
        Text(
          text = "${item.totalRequiredGrams}g needed -> ${item.packsToBuy}x ${item.packLabel}",
          style = MaterialTheme.typography.bodySmall,
          color = SlateSilver,
        )
        if (item.isPantryStaple) {
          Text(
            text = "Cupboard staple (tick off if already at home)",
            style = MaterialTheme.typography.labelSmall,
            color = CyanLiquid.copy(alpha = 0.85f),
          )
        }
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = item.basketLineCostPence.formatGbp(),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = PlatinumWhite,
        )
        Text(
          text = "${item.packPricePence.formatGbp()}/pack",
          style = MaterialTheme.typography.labelSmall,
          color = SlateSilver,
        )
      }
    }
  }
}

@Composable
private fun BatchCountStepperRow(
  mealCount: Int,
  onChange: (Int) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "Batch Scale",
      style = MaterialTheme.typography.labelLarge,
      color = SlateSilver,
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      SmallGlassStepperButton(
        icon = Icons.Rounded.Remove,
        enabled = mealCount > MealConstraints.MIN_MEAL_COUNT,
        onClick = { onChange(mealCount - 1) },
      )
      Text(
        text = "$mealCount ${if (mealCount == 1) "meal" else "meals"}",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = PlatinumWhite,
      )
      SmallGlassStepperButton(
        icon = Icons.Rounded.Add,
        enabled = mealCount < MealConstraints.MAX_MEAL_COUNT,
        onClick = { onChange(mealCount + 1) },
      )
    }
  }
}

@Composable
internal fun SmallGlassStepperButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  enabled: Boolean,
  onClick: () -> Unit,
) {
  Box(
    modifier = Modifier
      .size(32.dp)
      .clip(CircleShape)
      .background(Color.White.copy(alpha = if (enabled) 0.11f else 0.04f), CircleShape)
      .border(1.dp, GlassHighlightBorder.copy(alpha = if (enabled) 0.22f else 0.07f), CircleShape)
      .clickable(enabled = enabled, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (enabled) PlatinumWhite else SlateSilver.copy(alpha = 0.4f),
      modifier = Modifier.size(15.dp),
    )
  }
}
