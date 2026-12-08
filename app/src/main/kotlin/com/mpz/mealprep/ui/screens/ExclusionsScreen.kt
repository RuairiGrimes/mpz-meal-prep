package com.mpz.mealprep.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.data.local.UserExclusionEntity
import com.mpz.mealprep.domain.model.Ingredient
import com.mpz.mealprep.domain.model.IngredientRole
import com.mpz.mealprep.ui.components.GlassCard
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.GlassHighlightBorder
import com.mpz.mealprep.ui.theme.GlassSurfaceFill
import com.mpz.mealprep.ui.theme.InkOnPlatinum
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.SlateSilver

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExclusionsScreen(
  exclusions: List<UserExclusionEntity>,
  allIngredients: List<Ingredient>,
  excludedIngredientIds: Set<String>,
  onToggleTagExclusion: (tag: String, displayName: String, excluded: Boolean) -> Unit,
  onToggleIngredientExclusion: (Ingredient, Boolean) -> Unit,
  onBack: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedRole by remember { mutableStateOf<IngredientRole?>(null) }
  val tagExclusions = exclusions.filter { it.type == "TAG" }
  val filteredIngredients =
    remember(searchQuery, selectedRole, allIngredients) {
      allIngredients.filter { ingredient ->
        val matchesRole = selectedRole == null || ingredient.role == selectedRole
        val matchesQuery = searchQuery.isBlank() || ingredient.name.contains(searchQuery, ignoreCase = true)
        matchesRole && matchesQuery
      }
    }

  Scaffold(
    containerColor = Color.Transparent,
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        title = { Text("Ingredient Exclusions", fontWeight = FontWeight.Bold, color = PlatinumWhite) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PlatinumWhite)
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item {
        Text(
          text = "Hard guardrails: excluded ingredients are completely blocked from meal generation, secondary protein blending, and component swaps.",
          style = MaterialTheme.typography.bodyMedium,
          color = SlateSilver,
        )
      }

      item {
        Spacer(Modifier.height(4.dp))
        Text(
          text = "Dietary & Default Guardrails",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = PlatinumWhite,
        )
      }

      items(tagExclusions, key = { it.key }) { entity ->
        ExclusionRowCard(
          title = entity.displayName,
          subtitle = if (entity.value == "tuna") "Pre-excluded by default in MPZ" else "Blocks all ${entity.value.replace("_", " ")} items",
          checked = entity.isExcluded,
          onCheckedChange = { onToggleTagExclusion(entity.value, entity.displayName, it) },
        )
      }

      item {
        Spacer(Modifier.height(10.dp))
        Text(
          text = "Individual Ingredients (${filteredIngredients.size} of ${allIngredients.size})",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = PlatinumWhite,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          label = { Text("Search ${allIngredients.size} UK catalog ingredients") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyanLiquid,
            unfocusedBorderColor = GlassHighlightBorder.copy(alpha = 0.20f),
            focusedContainerColor = GlassSurfaceFill.copy(alpha = 0.55f),
            unfocusedContainerColor = GlassSurfaceFill.copy(alpha = 0.45f),
            focusedTextColor = PlatinumWhite,
            unfocusedTextColor = PlatinumWhite,
          ),
        )
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedRole == null,
            onClick = { selectedRole = null },
            label = { Text("All (${allIngredients.size})") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = PlatinumWhite,
              selectedLabelColor = InkOnPlatinum,
              containerColor = GlassSurfaceFill.copy(alpha = 0.55f),
              labelColor = SlateSilver,
            ),
          )
          IngredientRole.entries.forEach { role ->
            val count = allIngredients.count { it.role == role }
            FilterChip(
              selected = selectedRole == role,
              onClick = { selectedRole = if (selectedRole == role) null else role },
              label = { Text("${role.label.substringBefore(" ")} ($count)") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = PlatinumWhite,
                selectedLabelColor = InkOnPlatinum,
                containerColor = GlassSurfaceFill.copy(alpha = 0.55f),
                labelColor = SlateSilver,
              ),
            )
          }
        }
      }

      items(filteredIngredients, key = { it.id }) { ingredient ->
        val isExcluded = ingredient.id in excludedIngredientIds
        ExclusionRowCard(
          title = ingredient.name,
          subtitle = "${ingredient.role.label} · ${ingredient.proteinPer100g.toInt()}g P / 100g",
          checked = isExcluded,
          onCheckedChange = { onToggleIngredientExclusion(ingredient, it) },
        )
      }
    }
  }
}

@Composable
private fun ExclusionRowCard(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  GlassCard(highlightBorder = checked, contentPadding = 14.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = PlatinumWhite,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = SlateSilver,
        )
      }
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
          checkedThumbColor = InkOnPlatinum,
          checkedTrackColor = CyanLiquid,
          uncheckedThumbColor = SlateSilver,
          uncheckedTrackColor = Color.White.copy(alpha = 0.12f),
        ),
      )
    }
  }
}
