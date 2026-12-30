package com.example.myandroid.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// GuardPass "Vault Slate" (冷钢卡匣) semantic tokens — see DESIGN.md section 5.
val SlateCanvasLight = Color(0xFFF2F5FA)
val SlateCardLight = Color(0xFFFFFFFF)
val SlateInsetLight = Color(0xFFE8EEF9)
val SlateOnInsetLight = Color(0xFF233044)

val SlatePrimaryLight = Color(0xFF1B63D9)
val SlateOnPrimaryLight = Color(0xFFFFFFFF)
val SlatePrimaryContainerLight = Color(0xFFDCE8FF)
val SlateOnPrimaryContainerLight = Color(0xFF123B7A)

val SlateTextPrimaryLight = Color(0xFF141B26)
val SlateTextSecondaryLight = Color(0xFF4A5568)
val SlateOutlineLight = Color(0xFF738198)
val SlateDividerLight = Color(0xFFDDE3EE)

val SlateErrorLight = Color(0xFFD92D20)
val SlateErrorContainerLight = Color(0xFFFDF0EF)
val SlateOnErrorContainerLight = Color(0xFF8F1D14)
val SlateSuccessLight = Color(0xFF16794C)
val SlateWarningLight = Color(0xFF8A5A00)

val SlateSecondaryLight = Color(0xFFDCE5F2)
val SlateSecondaryVariantLight = Color(0xFFDCE5F2)
val SlateDisabledPrimaryLight = Color(0xFFB8CEF2)
val SlateDisabledPrimaryButtonLight = Color(0xFFC7D8F5)
val SlateDisabledSurfaceLight = Color(0xFF7D889B)
val SlateDisabledSecondaryTextLight = Color(0xFF6E7B90)

val SlateCanvasDark = Color(0xFF12161F)
val SlateCardDark = Color(0xFF1B2230)
val SlateInsetDark = Color(0xFF253046)
val SlateOnInsetDark = Color(0xFFD6E0F0)

val SlatePrimaryDark = Color(0xFF6EA8FF)
val SlateOnPrimaryDark = Color(0xFF0B1526)
val SlatePrimaryContainerDark = Color(0xFF1E355E)
val SlateOnPrimaryContainerDark = Color(0xFFA9CBFF)

val SlateTextPrimaryDark = Color(0xFFECF1F8)
val SlateTextSecondaryDark = Color(0xFFA3AEC2)
val SlateOutlineDark = Color(0xFF6E7E99)
val SlateDividerDark = Color(0xFF2A3548)

val SlateErrorDark = Color(0xFFFF8A80)
val SlateOnErrorDark = Color(0xFF2B0B0D)
val SlateErrorContainerDark = Color(0xFF3B1518)
val SlateOnErrorContainerDark = Color(0xFFFFD2CC)
val SlateSuccessDark = Color(0xFF5CD694)
val SlateWarningDark = Color(0xFFE8B45A)

val SlateSecondaryDark = Color(0xFF2A364E)
val SlateDisabledPrimaryDark = Color(0xFF2C3F63)
val SlateDisabledSurfaceDark = Color(0xFF5F6B80)
val SlateDisabledSecondaryTextDark = Color(0xFF6E7D99)
val SlateContainerHighestDark = Color(0xFF232D3F)

@Immutable
data class GuardPassExtendedColors(
    val success: Color,
    val warning: Color
)
