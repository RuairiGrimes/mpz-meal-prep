package com.mpz.mealprep.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GlassObsidianColors = darkColorScheme(
  primary = GlacierBlue,
  onPrimary = InkOnPlatinum,
  primaryContainer = GlacierContainer,
  onPrimaryContainer = OnGlacierContainer,
  secondary = PeriwinkleSecondary,
  onSecondary = InkOnPlatinum,
  secondaryContainer = IndigoContainer,
  onSecondaryContainer = OnIndigoContainer,
  tertiary = CyanLiquid,
  onTertiary = InkOnPlatinum,
  tertiaryContainer = CyanContainer,
  onTertiaryContainer = OnCyanContainer,
  background = ObsidianBase,
  onBackground = PlatinumWhite,
  surface = ObsidianDeep,
  onSurface = PlatinumWhite,
  surfaceVariant = ObsidianElevated,
  onSurfaceVariant = SlateSilver,
  outline = GlassSubtleBorder.copy(alpha = 0.28f),
  outlineVariant = GlassSubtleBorder.copy(alpha = 0.14f),
  error = RoseDanger,
  onError = InkOnPlatinum,
)

@Composable
fun MPZTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = GlassObsidianColors,
    typography = MpzTypography,
    content = content,
  )
}
