package com.mpz.mealprep.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.data.repository.SavedFavouriteRecipe
import com.mpz.mealprep.data.repository.SavedFavouriteShoppingList
import com.mpz.mealprep.domain.model.MealConstraints
import com.mpz.mealprep.domain.model.Supermarket
import com.mpz.mealprep.domain.model.formatGbp
import com.mpz.mealprep.ui.components.GlassCard
import com.mpz.mealprep.ui.components.GlassSecondaryButton
import com.mpz.mealprep.ui.components.MacroSummaryGrid
import com.mpz.mealprep.ui.components.PlatinumPrimaryButton
import com.mpz.mealprep.ui.components.StoreSelectorRow
import com.mpz.mealprep.ui.state.MpzUiState
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.PeriwinkleSecondary
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.RoseDanger
import com.mpz.mealprep.ui.theme.SlateSilver

@Composable
fun FavouritesScreen(
  uiState: MpzUiState,
  initialTab: Int,
  onOpenRecipe: (SavedFavouriteRecipe) -> Unit,
  onRecustomiseRecipe: (SavedFavouriteRecipe) -> Unit,
  onUpdateRecipeStoreAndBatch: (SavedFavouriteRecipe, Supermarket, Int) -> Unit,
  onDeleteRecipe: (String) -> Unit,
  onOpenShoppingList: (SavedFavouriteShoppingList) -> Unit,
  onUpdateListStoreAndBatch: (SavedFavouriteShoppingList, Supermarket, Int) -> Unit,
  onDeleteShoppingList: (String) -> Unit,
  onShareRecipeText: (SavedFavouriteRecipe) -> String,
  onShareListText: (SavedFavouriteShoppingList) -> String,
  onClearStatus: () -> Unit,
) {
  var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

  LaunchedEffect(uiState.statusMessage) {
    val msg = uiState.statusMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      onClearStatus()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding(),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
      ) {
        Text(
          text = "SAVED LIBRARY",
          style = MaterialTheme.typography.labelSmall,
          color = CyanLiquid,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Favourites",
          style = MaterialTheme.typography.headlineMedium,
          color = PlatinumWhite,
        )
      }

      GlassTwoTabSwitch(
        leftLabel = "Recipes (${uiState.favouriteRecipes.size})",
        rightLabel = "Shopping Lists (${uiState.favouriteShoppingLists.size})",
        selectedTab = selectedTab,
        onSelect = { selectedTab = it },
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
      )

      if (selectedTab == 0) {
        if (uiState.favouriteRecipes.isEmpty()) {
          EmptyFavouritesCard(
            title = "No saved favourite recipes yet",
            subtitle = "Finalise any meal prep and tap Save to keep it ready for quick re-customisation and UK supermarket switching.",
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            items(uiState.favouriteRecipes, key = { it.id }) { saved ->
              FavouriteRecipeCard(
                saved = saved,
                onOpen = { onOpenRecipe(saved) },
                onRecustomise = { onRecustomiseRecipe(saved) },
                onStoreChange = { store -> onUpdateRecipeStoreAndBatch(saved, store, saved.meal.mealCount) },
                onBatchChange = { count -> onUpdateRecipeStoreAndBatch(saved, saved.supermarket, count) },
                onShare = {
                  val text = onShareRecipeText(saved)
                  val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, saved.recipe.mealName)
                    putExtra(Intent.EXTRA_TEXT, text)
                  }
                  context.startActivity(Intent.createChooser(intent, "Share Recipe"))
                },
                onDelete = { onDeleteRecipe(saved.id) },
              )
            }
          }
        }
      } else {
        if (uiState.favouriteShoppingLists.isEmpty()) {
          EmptyFavouritesCard(
            title = "No saved UK shopping lists yet",
            subtitle = "Save a shopping list from any finalised meal to switch stores (Lidl, Asda, Tesco, M&S), rescale batch counts, and tick off aisles.",
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            items(uiState.favouriteShoppingLists, key = { it.id }) { saved ->
              FavouriteShoppingListCard(
                saved = saved,
                onOpen = { onOpenShoppingList(saved) },
                onStoreChange = { store -> onUpdateListStoreAndBatch(saved, store, saved.shoppingList.mealCount) },
                onBatchChange = { count -> onUpdateListStoreAndBatch(saved, saved.shoppingList.supermarket, count) },
                onShare = {
                  val text = onShareListText(saved)
                  val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, saved.shoppingList.title)
                    putExtra(Intent.EXTRA_TEXT, text)
                  }
                  context.startActivity(Intent.createChooser(intent, "Share Shopping List"))
                },
                onDelete = { onDeleteShoppingList(saved.id) },
              )
            }
          }
        }
      }
    }

    SnackbarHost(
      hostState = snackbarHostState,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 104.dp),
    )
  }
}

@Composable
private fun FavouriteRecipeCard(
  saved: SavedFavouriteRecipe,
  onOpen: () -> Unit,
  onRecustomise: () -> Unit,
  onStoreChange: (Supermarket) -> Unit,
  onBatchChange: (Int) -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
) {
  GlassCard(elevated = true, contentPadding = 16.dp) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = saved.recipe.cuisineProfile,
            style = MaterialTheme.typography.labelMedium,
            color = PeriwinkleSecondary,
          )
          Text(
            text = saved.recipe.mealName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PlatinumWhite,
          )
        }
        Row {
          IconButton(onClick = onShare) {
            Icon(Icons.Outlined.Share, contentDescription = "Share", tint = PlatinumWhite)
          }
          IconButton(onClick = onDelete) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = RoseDanger.copy(alpha = 0.85f))
          }
        }
      }

      MacroSummaryGrid(macros = saved.meal.perMealMacros)

      StoreSelectorRow(selected = saved.supermarket, onSelect = onStoreChange)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${saved.meal.estimatedCostPerMealPence.formatGbp()}/meal · Basket ${saved.meal.estimatedBasketTotalPence.formatGbp()}",
          style = MaterialTheme.typography.labelLarge,
          color = CyanLiquid,
        )
        MiniBatchStepper(mealCount = saved.meal.mealCount, onChange = onBatchChange)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GlassSecondaryButton(
          text = "Re-customise",
          onClick = onRecustomise,
          leadingIcon = Icons.Outlined.Edit,
          height = 50.dp,
          modifier = Modifier.weight(1f),
        )
        PlatinumPrimaryButton(
          text = "Open Recipe",
          onClick = onOpen,
          height = 50.dp,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun FavouriteShoppingListCard(
  saved: SavedFavouriteShoppingList,
  onOpen: () -> Unit,
  onStoreChange: (Supermarket) -> Unit,
  onBatchChange: (Int) -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
) {
  val list = saved.shoppingList
  val checkedCount = list.items.count { it.checked }

  GlassCard(elevated = true, contentPadding = 16.dp) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = list.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PlatinumWhite,
          )
          Text(
            text = "$checkedCount / ${list.items.size} items ticked · ${list.supermarket.displayName}",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSilver,
          )
        }
        Row {
          IconButton(onClick = onShare) {
            Icon(Icons.Outlined.Share, contentDescription = "Share", tint = PlatinumWhite)
          }
          IconButton(onClick = onDelete) {
            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = RoseDanger.copy(alpha = 0.85f))
          }
        }
      }

      if (saved.meal != null) {
        StoreSelectorRow(selected = list.supermarket, onSelect = onStoreChange)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Basket ${list.estimatedBasketTotalPence.formatGbp()} (${list.estimatedCostPerMealPence.formatGbp()}/meal)",
          style = MaterialTheme.typography.labelLarge,
          color = CyanLiquid,
        )
        if (saved.meal != null) {
          MiniBatchStepper(mealCount = list.mealCount, onChange = onBatchChange)
        }
      }

      PlatinumPrimaryButton(
        text = "Open Shopping Checklist",
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun MiniBatchStepper(
  mealCount: Int,
  onChange: (Int) -> Unit,
) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    SmallGlassStepperButton(
      icon = Icons.Rounded.Remove,
      enabled = mealCount > MealConstraints.MIN_MEAL_COUNT,
      onClick = { onChange(mealCount - 1) },
    )
    Text("${mealCount}x", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = PlatinumWhite)
    SmallGlassStepperButton(
      icon = Icons.Rounded.Add,
      enabled = mealCount < MealConstraints.MAX_MEAL_COUNT,
      onClick = { onChange(mealCount + 1) },
    )
  }
}

@Composable
private fun EmptyFavouritesCard(
  title: String,
  subtitle: String,
) {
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PlatinumWhite)
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = SlateSilver,
        )
      }
    }
  }
}
