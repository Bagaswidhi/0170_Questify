package com.gas.questify.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = QuestifyPrimaryLight,
    onPrimary = QuestifyBgTop,
    primaryContainer = QuestifyPrimaryContainerDark,
    onPrimaryContainer = QuestifyOnPrimaryContainerDark,
    secondary = QuestifySecondaryLight,
    onSecondary = QuestifyOnSecondaryDark,
    secondaryContainer = QuestifySecondaryContainerDark,
    onSecondaryContainer = QuestifyOnSecondaryContainerDark,
    tertiary = QuestifyTertiaryLight,
    onTertiary = QuestifyOnTertiaryDark,
    tertiaryContainer = QuestifyTertiaryContainerDark,
    onTertiaryContainer = QuestifyOnTertiaryContainerDark,
    background = QuestifyBgTop,
    onBackground = QuestifyTextPrimary,
    surface = QuestifyDialogSurface,
    onSurface = QuestifyTextPrimary,
    surfaceVariant = QuestifySurfaceVariant,
    onSurfaceVariant = QuestifyTextSecondary,
    surfaceTint = QuestifyPrimaryLight,
    outline = QuestifyOutlineDark,
    outlineVariant = QuestifyOutlineVariantDark,
    error = QuestifyError,
    onError = QuestifyOnErrorDark,
    errorContainer = QuestifyErrorContainerDark,
    onErrorContainer = QuestifyErrorText
)

private val LightColorScheme = lightColorScheme(
    primary = QuestifyPrimaryDeep,
    onPrimary = QuestifyLightSurface,
    primaryContainer = QuestifyPrimaryContainerLight,
    onPrimaryContainer = QuestifyOnPrimaryContainerLight,
    secondary = QuestifyBadgeDosen,
    onSecondary = QuestifyLightSurface,
    secondaryContainer = QuestifySecondaryContainerLight,
    onSecondaryContainer = QuestifyOnSecondaryContainerLight,
    tertiary = QuestifyTertiary,
    onTertiary = QuestifyOnTertiaryDark,
    tertiaryContainer = QuestifyTertiaryContainerLight,
    onTertiaryContainer = QuestifyOnTertiaryContainerLight,
    background = QuestifyTextPrimary,
    onBackground = QuestifyLightOnSurface,
    surface = QuestifyLightSurface,
    onSurface = QuestifyLightOnSurface,
    surfaceVariant = QuestifyLightSurfaceVariant,
    onSurfaceVariant = QuestifyLightOnSurfaceVariant,
    surfaceTint = QuestifyPrimaryDeep,
    outline = QuestifyLightOutline,
    outlineVariant = QuestifyLightOutlineVariant,
    error = QuestifyErrorLight,
    onError = QuestifyLightSurface,
    errorContainer = QuestifyErrorContainerLight,
    onErrorContainer = QuestifyOnErrorContainerLight
)

// Menyelaraskan corner_sm (8dp), corner_md (14dp), dan corner_lg (22dp) dari dimens.xml
private val QuestifyShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QuestifyTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = QuestifyShapes,
        content = content
    )
}