package com.mpz.mealprep.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.ui.components.AnimatedGlassReveal
import com.mpz.mealprep.ui.components.GlassCard
import com.mpz.mealprep.ui.components.GlassSecondaryButton
import com.mpz.mealprep.ui.components.PlatinumPrimaryButton
import com.mpz.mealprep.ui.theme.CobaltPrimary
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.GlacierBlue
import com.mpz.mealprep.ui.theme.GlassHighlightBorder
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.SlateSilver

@Composable
fun SplashScreen(
  favouritesCount: Int,
  ingredientCount: Int,
  archetypeCount: Int,
  onStartPrep: () -> Unit,
  onOpenFavourites: () -> Unit,
) {
  val pulseTransition = rememberInfiniteTransition(label = "logo_pulse")
  val emblemScale by pulseTransition.animateFloat(
    initialValue = 0.97f,
    targetValue = 1.03f,
    animationSpec = infiniteRepeatable(
      animation = tween(2800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "emblem_scale",
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .safeDrawingPadding()
      .padding(horizontal = 24.dp, vertical = 28.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Top glass emblem header
    AnimatedGlassReveal(delayMillis = 0) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        val badgeShape = RoundedCornerShape(16.dp)
        Box(
          modifier = Modifier
            .size(52.dp)
            .scale(emblemScale)
            .clip(badgeShape)
            .background(
              Brush.linearGradient(
                colors = listOf(CobaltPrimary, CyanLiquid),
              ),
              badgeShape,
            )
            .border(1.2.dp, GlassHighlightBorder.copy(alpha = 0.45f), badgeShape),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "MPZ",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = PlatinumWhite,
          )
        }
        Spacer(Modifier.width(14.dp))
        Column {
          Text(
            text = "Meal Prep Zone",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = PlatinumWhite,
          )
          Text(
            text = "UK Macro & Grocery Engine",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSilver,
          )
        }
      }
    }

    // Center editorial hero & frosted glass feature card
    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
      AnimatedGlassReveal(delayMillis = 80) {
        Text(
          text = "Create This Week's Perfect Meal Prep",
          style = MaterialTheme.typography.displaySmall,
          color = PlatinumWhite,
        )
      }

      AnimatedGlassReveal(delayMillis = 160) {
        GlassCard(elevated = true, highlightBorder = true, contentPadding = 20.dp) {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SplashFeatureRow(
              icon = Icons.Outlined.Tune,
              title = "Constraint-Satisfying Macro Solver",
              subtitle = "Hits 20g–100g protein/meal with automatic lean protein blending.",
            )
            SplashFeatureRow(
              icon = Icons.Outlined.RestaurantMenu,
              title = "$ingredientCount UK Ingredients · $archetypeCount Culinary Styles",
              subtitle = "Swap any component live with instant macro, time & cost updates.",
            )
            SplashFeatureRow(
              icon = Icons.Outlined.ShoppingBasket,
              title = "Lidl · Asda · Tesco · M&S Trolley Math",
              subtitle = "Pack-mapped aisle lists with per-meal and checkout basket totals.",
            )
          }
        }
      }
    }

    // Sleek 2026 Revolut-style Platinum CTA + Glass Secondary CTA
    AnimatedGlassReveal(delayMillis = 240) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PlatinumPrimaryButton(
          text = "Start Meal Prep Configurator",
          onClick = onStartPrep,
          trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
          modifier = Modifier.fillMaxWidth(),
        )
        GlassSecondaryButton(
          text = if (favouritesCount > 0) "Saved Favourites ($favouritesCount)" else "Saved Favourites",
          onClick = onOpenFavourites,
          leadingIcon = Icons.Outlined.BookmarkBorder,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun SplashFeatureRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Row(verticalAlignment = Alignment.Top) {
    val iconShape = RoundedCornerShape(12.dp)
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(iconShape)
        .background(Color.White.copy(alpha = 0.08f), iconShape)
        .border(1.dp, GlacierBlue.copy(alpha = 0.30f), iconShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = CyanLiquid,
        modifier = Modifier.size(19.dp),
      )
    }
    Spacer(Modifier.width(12.dp))
    Column {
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
  }
}
