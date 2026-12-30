package com.example.myandroid.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.edit
import androidx.core.view.WindowCompat
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

object GuardPassThemeSettings {
    const val MODE_SYSTEM = "system"
    const val MODE_LIGHT = "light"
    const val MODE_DARK = "dark"

    private const val PREFS_NAME = "guardpass_ui_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    private val themeModeState = MutableStateHolder()

    private class MutableStateHolder {
        val state: MutableState<String> = androidx.compose.runtime.mutableStateOf(MODE_SYSTEM)
        @Volatile var loaded: Boolean = false
    }

    fun ensureLoaded(context: Context) {
        if (!themeModeState.loaded) {
            synchronized(themeModeState) {
                if (!themeModeState.loaded) {
                    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    themeModeState.state.value = sanitize(prefs.getString(KEY_THEME_MODE, MODE_SYSTEM))
                    themeModeState.loaded = true
                }
            }
        }
    }

    fun getModeState(context: Context): MutableState<String> {
        ensureLoaded(context)
        return themeModeState.state
    }

    fun setMode(context: Context, mode: String) {
        val valid = sanitize(mode)
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit {
                putString(KEY_THEME_MODE, valid)
            }
        themeModeState.state.value = valid
    }

    private fun sanitize(value: String?): String = when (value) {
        MODE_LIGHT, MODE_DARK, MODE_SYSTEM -> value
        else -> MODE_SYSTEM
    }
}

val LocalGuardPassColors = staticCompositionLocalOf {
    GuardPassExtendedColors(success = SlateSuccessLight, warning = SlateWarningLight)
}

@Composable
fun rememberGuardPassThemeModeState(): MutableState<String> {
    val context = LocalContext.current
    return GuardPassThemeSettings.getModeState(context)
}

private val GuardPassLightColors = lightColorScheme(
    primary = SlatePrimaryLight,
    onPrimary = SlateOnPrimaryLight,
    primaryVariant = SlatePrimaryLight,
    onPrimaryVariant = SlateOnPrimaryLight,
    primaryContainer = SlatePrimaryContainerLight,
    onPrimaryContainer = SlateOnPrimaryContainerLight,
    secondary = SlateSecondaryLight,
    onSecondary = SlateOnInsetLight,
    secondaryVariant = SlateSecondaryVariantLight,
    onSecondaryVariant = SlateOnInsetLight,
    secondaryContainer = SlateInsetLight,
    onSecondaryContainer = SlateOnInsetLight,
    secondaryContainerVariant = SlateInsetLight,
    onSecondaryContainerVariant = SlateTextSecondaryLight,
    tertiaryContainer = SlatePrimaryContainerLight,
    onTertiaryContainer = SlateOnPrimaryContainerLight,
    tertiaryContainerVariant = SlatePrimaryContainerLight,
    background = SlateCanvasLight,
    onBackground = SlateTextPrimaryLight,
    onBackgroundVariant = SlateTextSecondaryLight,
    surface = SlateCanvasLight,
    onSurface = SlateTextPrimaryLight,
    onSurfaceSecondary = SlateTextSecondaryLight,
    surfaceVariant = SlateCardLight,
    onSurfaceVariantSummary = SlateTextSecondaryLight,
    onSurfaceVariantActions = SlateTextSecondaryLight,
    surfaceContainer = SlateCardLight,
    onSurfaceContainer = SlateTextPrimaryLight,
    onSurfaceContainerVariant = SlateTextSecondaryLight,
    surfaceContainerHigh = SlateInsetLight,
    onSurfaceContainerHigh = SlateTextSecondaryLight,
    surfaceContainerHighest = SlateCardLight,
    onSurfaceContainerHighest = SlateTextPrimaryLight,
    outline = SlateOutlineLight,
    dividerLine = SlateDividerLight,
    error = SlateErrorLight,
    onError = SlateOnPrimaryLight,
    errorContainer = SlateErrorContainerLight,
    onErrorContainer = SlateOnErrorContainerLight,
    disabledPrimary = SlateDisabledPrimaryLight,
    disabledOnPrimary = SlateTextSecondaryLight,
    disabledPrimaryButton = SlateDisabledPrimaryButtonLight,
    disabledOnPrimaryButton = SlateTextSecondaryLight,
    disabledPrimarySlider = SlateDisabledPrimaryLight,
    disabledSecondary = SlateSecondaryLight,
    disabledOnSecondary = SlateTextSecondaryLight,
    disabledSecondaryVariant = SlateSecondaryLight,
    disabledOnSecondaryVariant = SlateDisabledSecondaryTextLight,
    disabledOnSurface = SlateDisabledSurfaceLight
)

private val GuardPassDarkColors = darkColorScheme(
    primary = SlatePrimaryDark,
    onPrimary = SlateOnPrimaryDark,
    primaryVariant = SlatePrimaryDark,
    onPrimaryVariant = SlateOnPrimaryDark,
    primaryContainer = SlatePrimaryContainerDark,
    onPrimaryContainer = SlateOnPrimaryContainerDark,
    secondary = SlateSecondaryDark,
    onSecondary = SlateOnInsetDark,
    secondaryVariant = SlateSecondaryDark,
    onSecondaryVariant = SlateOnInsetDark,
    secondaryContainer = SlateInsetDark,
    onSecondaryContainer = SlateOnInsetDark,
    secondaryContainerVariant = SlateInsetDark,
    onSecondaryContainerVariant = SlateTextSecondaryDark,
    tertiaryContainer = SlatePrimaryContainerDark,
    onTertiaryContainer = SlateOnPrimaryContainerDark,
    tertiaryContainerVariant = SlatePrimaryContainerDark,
    background = SlateCanvasDark,
    onBackground = SlateTextPrimaryDark,
    onBackgroundVariant = SlateTextSecondaryDark,
    surface = SlateCanvasDark,
    onSurface = SlateTextPrimaryDark,
    onSurfaceSecondary = SlateTextSecondaryDark,
    surfaceVariant = SlateCardDark,
    onSurfaceVariantSummary = SlateTextSecondaryDark,
    onSurfaceVariantActions = SlateTextSecondaryDark,
    surfaceContainer = SlateCardDark,
    onSurfaceContainer = SlateTextPrimaryDark,
    onSurfaceContainerVariant = SlateTextSecondaryDark,
    surfaceContainerHigh = SlateInsetDark,
    onSurfaceContainerHigh = SlateTextSecondaryDark,
    surfaceContainerHighest = SlateContainerHighestDark,
    onSurfaceContainerHighest = SlateTextPrimaryDark,
    outline = SlateOutlineDark,
    dividerLine = SlateDividerDark,
    error = SlateErrorDark,
    onError = SlateOnErrorDark,
    errorContainer = SlateErrorContainerDark,
    onErrorContainer = SlateOnErrorContainerDark,
    disabledPrimary = SlateDisabledPrimaryDark,
    disabledOnPrimary = SlateDisabledSecondaryTextDark,
    disabledPrimaryButton = SlateDisabledPrimaryDark,
    disabledOnPrimaryButton = SlateDisabledSecondaryTextDark,
    disabledPrimarySlider = SlateDisabledPrimaryDark,
    disabledSecondary = SlateCardDark,
    disabledOnSecondary = SlateDisabledSecondaryTextDark,
    disabledSecondaryVariant = SlateCardDark,
    disabledOnSecondaryVariant = SlateDisabledSecondaryTextDark,
    disabledOnSurface = SlateDisabledSurfaceDark
)

@Composable
fun GuardPassTheme(
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val modeState = rememberGuardPassThemeModeState()
    val dark = darkTheme ?: when (modeState.value) {
        GuardPassThemeSettings.MODE_DARK -> true
        GuardPassThemeSettings.MODE_LIGHT -> false
        else -> isSystemInDarkTheme()
    }
    if (!view.isInEditMode) {
        SideEffect {
            val activity = context.findActivity()
            activity?.window?.let { window ->
                runCatching {
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
            }
        }
    }
    val extended = if (dark) {
        GuardPassExtendedColors(success = SlateSuccessDark, warning = SlateWarningDark)
    } else {
        GuardPassExtendedColors(success = SlateSuccessLight, warning = SlateWarningLight)
    }

    CompositionLocalProvider(LocalGuardPassColors provides extended) {
        MiuixTheme(
            colors = if (dark) GuardPassDarkColors else GuardPassLightColors,
            textStyles = GuardPassTextStyles,
            content = content
        )
    }
}

@Composable
fun VisionOSPasswordManagerTheme(
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    GuardPassTheme(darkTheme = darkTheme, content = content)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
