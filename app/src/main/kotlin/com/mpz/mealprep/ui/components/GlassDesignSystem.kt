package com.mpz.mealprep.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mpz.mealprep.ui.theme.CyanLiquid
import com.mpz.mealprep.ui.theme.GlacierBlue
import com.mpz.mealprep.ui.theme.GlassHighlightBorder
import com.mpz.mealprep.ui.theme.GlassSurfaceElevated
import com.mpz.mealprep.ui.theme.GlassSurfaceFill
import com.mpz.mealprep.ui.theme.InkOnPlatinum
import com.mpz.mealprep.ui.theme.MeshCobalt
import com.mpz.mealprep.ui.theme.MeshGlacier
import com.mpz.mealprep.ui.theme.MeshIndigo
import com.mpz.mealprep.ui.theme.MeshSilverViolet
import com.mpz.mealprep.ui.theme.ObsidianBase
import com.mpz.mealprep.ui.theme.ObsidianDeep
import com.mpz.mealprep.ui.theme.PlatinumWhite
import com.mpz.mealprep.ui.theme.SlateSilver
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Revolut-inspired animated liquid mesh backdrop with softly drifting cobalt,
 * glacier cyan, and indigo radial light fields over deep midnight obsidian.
 */
@Composable
fun AnimatedMeshBackground(
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "mesh_bg")
  val phase by transition.animateFloat(
    initialValue = 0f,
    targetValue = (2.0 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 18000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "mesh_phase",
  )
  val breathe by transition.animateFloat(
    initialValue = 0.88f,
    targetValue = 1.12f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "mesh_breathe",
  )

  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(ObsidianDeep, ObsidianBase, Color(0xFF04070E)),
        ),
      ),
  ) {
    val w = size.width
    val h = size.height

    // Orb 1: Deep luminous cobalt drifting upper-left
    val c1 = Offset(
      x = w * (0.20f + 0.14f * cos(phase)),
      y = h * (0.14f + 0.08f * sin(phase)),
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(MeshCobalt.copy(alpha = 0.28f), Color.Transparent),
        center = c1,
        radius = w * 0.88f * breathe,
      ),
      radius = w * 0.88f * breathe,
      center = c1,
    )

    // Orb 2: Liquid glacier cyan drifting mid-right
    val c2 = Offset(
      x = w * (0.86f + 0.12f * sin(phase * 0.85f)),
      y = h * (0.36f + 0.10f * cos(phase * 0.9f)),
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(MeshGlacier.copy(alpha = 0.18f), Color.Transparent),
        center = c2,
        radius = w * 0.76f,
      ),
      radius = w * 0.76f,
      center = c2,
    )

    // Orb 3: Soft liquid indigo anchoring lower-left
    val c3 = Offset(
      x = w * (0.24f + 0.16f * sin(phase * 0.7f + 1.4f)),
      y = h * (0.80f + 0.09f * cos(phase * 0.7f)),
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(MeshIndigo.copy(alpha = 0.22f), Color.Transparent),
        center = c3,
        radius = w * 0.85f * breathe,
      ),
      radius = w * 0.85f * breathe,
      center = c3,
    )

    // Orb 4: Whisper-soft silver-violet highlight top-right
    val c4 = Offset(
      x = w * (0.78f + 0.10f * cos(phase + 2.1f)),
      y = h * (0.09f + 0.06f * sin(phase + 1.2f)),
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(MeshSilverViolet.copy(alpha = 0.15f), Color.Transparent),
        center = c4,
        radius = w * 0.55f,
      ),
      radius = w * 0.55f,
      center = c4,
    )
  }
}

/**
 * Translucent frosted-glass surface with layered top specular sheen, subtle white
 * gradient hairline border, and spring press feedback when clickable.
 */
@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(22.dp),
  elevated: Boolean = false,
  highlightBorder: Boolean = false,
  onClick: (() -> Unit)? = null,
  contentPadding: Dp = 18.dp,
  content: @Composable ColumnScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (onClick != null && isPressed) 0.98f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "glass_press_scale",
  )

  val baseColor = if (elevated) GlassSurfaceElevated else GlassSurfaceFill
  val fillBrush = Brush.verticalGradient(
    colors = listOf(
      baseColor.copy(alpha = if (elevated) 0.78f else 0.64f),
      ObsidianDeep.copy(alpha = if (elevated) 0.72f else 0.56f),
    ),
  )
  val borderBrush = Brush.linearGradient(
    colors = if (highlightBorder) {
      listOf(
        GlacierBlue.copy(alpha = 0.75f),
        CyanLiquid.copy(alpha = 0.35f),
        GlassHighlightBorder.copy(alpha = 0.10f),
      )
    } else {
      listOf(
        GlassHighlightBorder.copy(alpha = 0.22f),
        GlassHighlightBorder.copy(alpha = 0.08f),
        GlassHighlightBorder.copy(alpha = 0.03f),
      )
    },
  )

  val baseMod = modifier
    .scale(scale)
    .clip(shape)
    .background(fillBrush, shape)
    .border(
      width = if (highlightBorder) 1.3.dp else 1.dp,
      brush = borderBrush,
      shape = shape,
    )
    .let { mod ->
      if (onClick != null) {
        mod.clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
      } else {
        mod
      }
    }

  Column(
    modifier = baseMod.padding(contentPadding),
    content = content,
  )
}

/**
 * Signature 2026 Revolut-style luminous platinum white pill primary CTA.
 */
@Composable
fun PlatinumPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
  trailingIcon: ImageVector? = null,
  height: Dp = 54.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.height(height),
    shape = RoundedCornerShape(999.dp),
    contentPadding = contentPadding,
    colors = ButtonDefaults.buttonColors(
      containerColor = PlatinumWhite,
      contentColor = InkOnPlatinum,
      disabledContainerColor = PlatinumWhite.copy(alpha = 0.28f),
      disabledContentColor = InkOnPlatinum.copy(alpha = 0.5f),
    ),
  ) {
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(6.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
    )
    if (trailingIcon != null) {
      Spacer(Modifier.width(6.dp))
      Icon(imageVector = trailingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
    }
  }
}

@Composable
fun GlassSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
  height: Dp = 50.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
) {
  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.height(height),
    shape = RoundedCornerShape(999.dp),
    contentPadding = contentPadding,
    border = BorderStroke(1.dp, GlassHighlightBorder.copy(alpha = 0.20f)),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = GlassSurfaceFill.copy(alpha = 0.45f),
      contentColor = PlatinumWhite,
    ),
  ) {
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(17.dp))
      Spacer(Modifier.width(6.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/**
 * Compact frosted-glass pill button for restarting the flow back to the Splash Screen.
 */
@Composable
fun RestartPillButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val pillShape = RoundedCornerShape(999.dp)
  Row(
    modifier = modifier
      .clip(pillShape)
      .background(GlassSurfaceFill.copy(alpha = 0.55f), pillShape)
      .border(1.dp, GlassHighlightBorder.copy(alpha = 0.20f), pillShape)
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.RestartAlt,
      contentDescription = "Restart from scratch",
      tint = CyanLiquid,
      modifier = Modifier.size(16.dp),
    )
    Text(
      text = "Restart",
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = PlatinumWhite,
      maxLines = 1,
      softWrap = false,
    )
  }
}

/**
 * Smooth staggered entrance animation for glass cards.
 */
@Composable
fun AnimatedGlassReveal(
  delayMillis: Int = 0,
  content: @Composable () -> Unit,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    visible = true
  }
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(durationMillis = 320, delayMillis = delayMillis)) +
      slideInVertically(
        animationSpec = tween(durationMillis = 360, delayMillis = delayMillis, easing = FastOutSlowInEasing),
        initialOffsetY = { it / 10 },
      ),
  ) {
    content()
  }
}

enum class MpzNavTab(
  val label: String,
  val activeIcon: ImageVector,
  val inactiveIcon: ImageVector,
) {
  PREP("Prep", Icons.Rounded.Tune, Icons.Outlined.Tune),
  MEALS("Meals", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
  PLAN("Plan", Icons.AutoMirrored.Rounded.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
  SAVED("Saved", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder),
}

/**
 * Floating 2026 Frosted-Glass Bottom Dock with spring-animated pill selector.
 */
@Composable
fun GlassFloatingBottomBar(
  activeTab: MpzNavTab,
  savedCount: Int,
  hasActivePlan: Boolean,
  onSelectTab: (MpzNavTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    val dockShape = RoundedCornerShape(30.dp)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(dockShape)
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0xFF162038).copy(alpha = 0.88f),
              Color(0xFF0C1324).copy(alpha = 0.92f),
            ),
          ),
          dockShape,
        )
        .border(
          width = 1.dp,
          brush = Brush.linearGradient(
            colors = listOf(
              GlassHighlightBorder.copy(alpha = 0.28f),
              GlacierBlue.copy(alpha = 0.16f),
              GlassHighlightBorder.copy(alpha = 0.06f),
            ),
          ),
          shape = dockShape,
        )
        .padding(horizontal = 6.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MpzNavTab.entries.forEach { tab ->
        val selected = tab == activeTab
        val pillColor by animateColorAsState(
          targetValue = if (selected) PlatinumWhite.copy(alpha = 0.14f) else Color.Transparent,
          animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
          label = "dock_pill_bg",
        )
        val contentColor by animateColorAsState(
          targetValue = if (selected) PlatinumWhite else SlateSilver,
          animationSpec = tween(200),
          label = "dock_ink",
        )
        val iconScale by animateFloatAsState(
          targetValue = if (selected) 1.08f else 0.96f,
          animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
          label = "dock_scale",
        )
        val showBadgeDot =
          (tab == MpzNavTab.SAVED && savedCount > 0) ||
            (tab == MpzNavTab.PLAN && hasActivePlan)

        val itemShape = RoundedCornerShape(24.dp)
        Column(
          modifier = Modifier
            .weight(1f)
            .clip(itemShape)
            .background(pillColor, itemShape)
            .then(
              if (selected) {
                Modifier.border(
                  width = 1.dp,
                  color = GlassHighlightBorder.copy(alpha = 0.18f),
                  shape = itemShape,
                )
              } else {
                Modifier
              },
            )
            .clickable { onSelectTab(tab) }
            .padding(vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Box(contentAlignment = Alignment.TopEnd) {
            Icon(
              imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
              contentDescription = tab.label,
              tint = if (selected) CyanLiquid else contentColor,
              modifier = Modifier
                .size(21.dp)
                .scale(iconScale),
            )
            if (showBadgeDot && !selected) {
              Box(
                modifier = Modifier
                  .size(6.dp)
                  .clip(CircleShape)
                  .background(GlacierBlue),
              )
            }
          }
          Spacer(Modifier.height(3.dp))
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
          )
        }
      }
    }
  }
}
