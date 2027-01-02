package com.techflyers.compose.file.explorer.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.common.ui.LocalBlurEnabled
import com.techflyers.compose.file.explorer.common.ui.PrismHaptics
import com.techflyers.compose.file.explorer.common.ui.rememberProgressiveBlurEnabled
import com.techflyers.compose.file.explorer.screen.preferences.constant.ThemePreference

/**
 * Maps the "Disable spring / bounce effect" preference to the Material 3 motion
 * scheme used across controls and transitions (see ADR-0001).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun prismMotionScheme(disableSpringEffect: Boolean): MotionScheme =
    if (disableSpringEffect) MotionScheme.standard() else MotionScheme.expressive()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FileExplorerTheme(
    darkThemeOverride: Boolean? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val manager = globalClass.preferencesManager
    val darkTheme: Boolean = darkThemeOverride ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        if (manager.theme == ThemePreference.SYSTEM.ordinal) {
            isSystemInDarkTheme()
        } else manager.theme == ThemePreference.DARK.ordinal
    } else {
        manager.theme == ThemePreference.DARK.ordinal
    }

    val colorScheme = remember(context, manager.theme, manager.dynamicColor, darkTheme) {
        appColorScheme(context, darkTheme)
    }

    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            (view.context as? Activity)?.window?.let {
                WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = !darkTheme
            }

        }
    }

    val baseHapticFeedback = LocalHapticFeedback.current
    val gatedHapticFeedback = remember(baseHapticFeedback, manager.hapticFeedbackEnabled) {
        PrismHaptics.gate(baseHapticFeedback, manager.hapticFeedbackEnabled)
    }
    val blurEnabled = rememberProgressiveBlurEnabled(manager.translucentBlurEnabled)

    CompositionLocalProvider(
        LocalHapticFeedback provides gatedHapticFeedback,
        LocalBlurEnabled provides blurEnabled,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = prismMotionScheme(manager.disableSpringEffect),
            shapes = PrismShapes,
            typography = PrismTypography,
            content = content
        )
    }
}