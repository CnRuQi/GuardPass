package com.example.myandroid.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myandroid.ui.theme.LocalGuardPassColors
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

enum class StatusTone { Neutral, Success, Warning, Error }

@Composable
fun statusToneColor(tone: StatusTone): Color = when (tone) {
    StatusTone.Success -> LocalGuardPassColors.current.success
    StatusTone.Warning -> LocalGuardPassColors.current.warning
    StatusTone.Error -> MiuixTheme.colorScheme.error
    StatusTone.Neutral -> MiuixTheme.colorScheme.onSurfaceVariantSummary
}

@Composable
fun InlineStatus(
    message: String,
    tone: StatusTone = StatusTone.Neutral,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val color = statusToneColor(tone)
    val containerColor = if (tone == StatusTone.Error) {
        MiuixTheme.colorScheme.errorContainer
    } else {
        MiuixTheme.colorScheme.surfaceContainer
    }
    val contentColor = if (tone == StatusTone.Error) {
        MiuixTheme.colorScheme.onErrorContainer
    } else {
        MiuixTheme.colorScheme.onSurfaceContainer
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.defaultColors(color = containerColor, contentColor = contentColor),
        cornerRadius = 14.dp,
        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message,
                    style = MiuixTheme.textStyles.body2,
                    color = if (tone == StatusTone.Error) MiuixTheme.colorScheme.onErrorContainer else color
                )
                if (isLoading) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(progress = null, modifier = Modifier.fillMaxWidth())
                }
            }
            if (actionLabel != null && onAction != null) {
                TextButton(
                    text = actionLabel,
                    onClick = onAction,
                    minHeight = 48.dp
                )
            }
        }
    }
}
