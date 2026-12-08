package com.mpz.mealprep.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.domain.model.NutritionalExtraDefinition
import com.mpz.mealprep.ui.components.GlassCard
import com.mpz.mealprep.ui.components.PlatinumPrimaryButton
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.InkOnPlatinum
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.SlateSilver

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionalExtrasScreen(
  availableExtras: List<NutritionalExtraDefinition>,
  selectedExtraIds: Set<String>,
  onToggleExtra: (String) -> Unit,
  onBack: () -> Unit,
) {
  Scaffold(
    containerColor = Color.Transparent,
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        title = { Text("Nutritional Extras", fontWeight = FontWeight.Bold, color = PlatinumWhite) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PlatinumWhite)
          }
        },
      )
    },
    bottomBar = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 14.dp),
      ) {
        PlatinumPrimaryButton(
          text = if (selectedExtraIds.isEmpty()) "Done (No Extras)" else "Apply ${selectedExtraIds.size} Nutritional Extras",
          onClick = onBack,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = "Select one or more nutrition modifiers. Each extra actively adjusts portion weights and meal ranking in the calculation engine.",
          style = MaterialTheme.typography.bodyMedium,
          color = SlateSilver,
        )
      }

      items(availableExtras, key = { it.id }) { extra ->
        val selected = extra.id in selectedExtraIds
        GlassCard(
          elevated = selected,
          highlightBorder = selected,
          onClick = { onToggleExtra(extra.id) },
          contentPadding = 16.dp,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = selected,
              onCheckedChange = { onToggleExtra(extra.id) },
              colors = CheckboxDefaults.colors(
                checkedColor = CyanLiquid,
                checkmarkColor = InkOnPlatinum,
                uncheckedColor = SlateSilver,
              ),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = extra.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = PlatinumWhite,
              )
              Spacer(Modifier.height(2.dp))
              Text(
                text = extra.description,
                style = MaterialTheme.typography.bodySmall,
                color = SlateSilver,
              )
            }
          }
        }
      }
    }
  }
}
