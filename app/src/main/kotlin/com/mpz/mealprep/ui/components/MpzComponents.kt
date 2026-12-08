package com.mpz.mealprep.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.domain.model.ConstraintFitNote
import com.mpz.mealprep.domain.model.ConstraintSeverity
import com.mpz.mealprep.domain.model.Macros
import com.mpz.mealprep.domain.model.Supermarket
import com.mpz.mealprep.ui.theme.CyanContainer
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.GlacierBlue
import com.mpz.mealprep.ui.theme.GlacierContainer
import com.mpz.mealprep.ui.theme.GlassHighlightBorder
import com.mpz.mealprep.ui.theme.GlassSurfaceFill
import com.mpz.mealprep.ui.theme.InkOnPlatinum
import com.mpz.mealprep.ui.theme.OnCyanContainer
import com.mpz.mealprep.ui.theme.OnGlacierContainer
import com.mpz.mealprep.ui.theme.OnWarningContainer
import com.mpz.mealprep.ui.theme.PeriwinkleSecondary
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.SlateSilver
import com.mpz.mealprep.ui.theme.WarningContainer

/**
 * Sleek frosted segmented pill switcher for Lidl, Asda, Tesco, and M&S.
 */
@Composable
fun StoreSelectorRow(
  selected: Supermarket,
  onSelect: (Supermarket) -> Unit,
  modifier: Modifier = Modifier,
) {
  val containerShape = RoundedCornerShape(16.dp)
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(containerShape)
      .background(GlassSurfaceFill.copy(alpha = 0.55f), containerShape)
      .border(1.dp, GlassHighlightBorder.copy(alpha = 0.14f), containerShape)
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Supermarket.entries.forEach { store ->
      val isSelected = store == selected
      val bg by animateColorAsState(
        targetValue = if (isSelected) PlatinumWhite else Color.Transparent,
        animationSpec = tween(200),
        label = "store_bg",
      )
      val fg by animateColorAsState(
        targetValue = if (isSelected) InkOnPlatinum else SlateSilver,
        animationSpec = tween(200),
        label = "store_fg",
      )
      val pillShape = RoundedCornerShape(12.dp)
      Box(
        modifier = Modifier
          .weight(1f)
          .clip(pillShape)
          .background(bg, pillShape)
          .clickable { onSelect(store) }
          .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = store.displayName,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
          color = fg,
        )
      }
    }
  }
}

/**
 * Frosted glass macro tiles with animated tabular values and subtle glacier accents.
 */
@Composable
fun MacroSummaryGrid(
  macros: Macros,
  modifier: Modifier = Modifier,
  highlightProtein: Boolean = true,
) {
  val animProtein by animateIntAsState(macros.proteinG.toInt(), tween(260), label = "p")
  val animCarbs by animateIntAsState(macros.carbsG.toInt(), tween(260), label = "c")
  val animFat by animateIntAsState(macros.fatG.toInt(), tween(260), label = "f")
  val animFibre by animateIntAsState(macros.fiberG.toInt(), tween(260), label = "fib")
  val animKcal by animateIntAsState(macros.kcal.toInt(), tween(260), label = "kcal")

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    MacroCell(
      label = "Protein",
      value = "${animProtein}g",
      accentColor = if (highlightProtein) CyanLiquid else PlatinumWhite,
      emphasized = highlightProtein,
      modifier = Modifier.weight(1f),
    )
    MacroCell(
      label = "Carbs",
      value = "${animCarbs}g",
      accentColor = PeriwinkleSecondary,
      modifier = Modifier.weight(1f),
    )
    MacroCell(
      label = "Fat",
      value = "${animFat}g",
      accentColor = PlatinumWhite,
      modifier = Modifier.weight(1f),
    )
    MacroCell(
      label = "Fibre",
      value = "${animFibre}g",
      accentColor = GlacierBlue,
      modifier = Modifier.weight(1f),
    )
    MacroCell(
      label = "Kcal",
      value = "$animKcal",
      accentColor = PlatinumWhite,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun MacroCell(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
  emphasized: Boolean = false,
) {
  val shape = RoundedCornerShape(12.dp)
  val bg =
    if (emphasized) GlacierContainer.copy(alpha = 0.72f)
    else Color.White.copy(alpha = 0.05f)
  val borderColor =
    if (emphasized) CyanLiquid.copy(alpha = 0.42f)
    else Color.White.copy(alpha = 0.10f)

  Column(
    modifier = modifier
      .clip(shape)
      .background(bg, shape)
      .border(1.dp, borderColor, shape)
      .padding(vertical = 8.dp, horizontal = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = accentColor,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = SlateSilver,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealAttributeBadges(
  cookMinutes: Int,
  coldOk: Boolean,
  hotOk: Boolean,
  freezerOk: Boolean,
  modifier: Modifier = Modifier,
) {
  FlowRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    SmallMetaBadge(
      icon = Icons.Outlined.Schedule,
      text = formatMinutes(cookMinutes),
    )
    if (hotOk && coldOk) {
      SmallMetaBadge(icon = Icons.Outlined.LocalFireDepartment, text = "Hot or Cold")
    } else if (hotOk) {
      SmallMetaBadge(icon = Icons.Outlined.LocalFireDepartment, text = "Hot · Reheat")
    } else if (coldOk) {
      SmallMetaBadge(icon = Icons.Outlined.AcUnit, text = "Cold · No-Reheat")
    }
    SmallMetaBadge(
      icon = Icons.Outlined.AcUnit,
      text = if (freezerOk) "Freezable" else "Fridge Fresh",
      containerColor = if (freezerOk) CyanContainer.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.07f),
      contentColor = if (freezerOk) OnCyanContainer else SlateSilver,
    )
  }
}

@Composable
fun SmallMetaBadge(
  icon: ImageVector? = null,
  text: String,
  containerColor: Color = Color.White.copy(alpha = 0.07f),
  contentColor: Color = PlatinumWhite.copy(alpha = 0.88f),
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
      )
    }
  }
}

@Composable
fun ConstraintFitNotesColumn(
  notes: List<ConstraintFitNote>,
  modifier: Modifier = Modifier,
) {
  if (notes.isEmpty()) return
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    notes.forEach { note ->
      val isWarning = note.severity == ConstraintSeverity.WARNING
      val bg = if (isWarning) WarningContainer.copy(alpha = 0.78f) else GlacierContainer.copy(alpha = 0.65f)
      val fg = if (isWarning) OnWarningContainer else OnGlacierContainer
      Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.28f)),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 11.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = if (isWarning) Icons.Outlined.WarningAmber else Icons.Outlined.Info,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = note.message,
            style = MaterialTheme.typography.bodySmall,
            color = fg,
          )
        }
      }
    }
  }
}

fun formatMinutes(minutes: Int): String {
  if (minutes < 60) return "${minutes}m"
  val h = minutes / 60
  val m = minutes % 60
  return if (m == 0) "${h}h" else "${h}h ${m}m"
}

fun formatMaxMinutes(minutes: Int): String = "≤ ${formatMinutes(minutes)}"
