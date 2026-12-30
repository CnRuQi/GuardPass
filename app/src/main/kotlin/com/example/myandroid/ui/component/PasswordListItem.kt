package com.example.myandroid.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myandroid.R
import com.example.myandroid.data.db.entity.PasswordEntry
import com.example.myandroid.ui.theme.BadgeShape
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

@Composable
fun PasswordListItem(
    entry: PasswordEntry,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopyUsername: () -> Unit,
    onCopySecret: () -> Unit,
    modifier: Modifier = Modifier
) {
    var secretVisible by rememberSaveable(entry.id) { mutableStateOf(false) }
    val secret = entry.password.orEmpty()
    val hasUsername = !entry.isApiKey && !entry.username.isNullOrBlank()
    val subtitle = when {
        hasUsername -> entry.username.orEmpty()
        !entry.url.isNullOrBlank() -> entry.url.orEmpty()
        entry.isApiKey -> "API 密钥凭据"
        else -> "本地加密凭据"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 4.dp),
        onClick = onOpen,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = BadgeShape,
                color = MiuixTheme.colorScheme.primaryContainer,
                contentColor = MiuixTheme.colorScheme.onPrimaryContainer
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(if (entry.isApiKey) R.drawable.ic_cat_api else R.drawable.ic_lock),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title.orEmpty().ifBlank { "未命名记录" },
                    style = MiuixTheme.textStyles.title4,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(if (entry.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline),
                    contentDescription = if (entry.isFavorite) "取消收藏" else "收藏",
                    tint = if (entry.isFavorite) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantActions,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (secretVisible) secret.ifBlank { "未设置密钥" } else "••••••••••••",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 2.dp),
                style = MiuixTheme.textStyles.footnote1,
                color = if (secretVisible) MiuixTheme.colorScheme.onSurfaceContainer else MiuixTheme.colorScheme.onSurfaceContainerVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (hasUsername) {
                IconButton(
                    onClick = onCopyUsername,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_person),
                        contentDescription = "复制账号",
                        tint = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            IconButton(
                onClick = { secretVisible = !secretVisible },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(if (secretVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                    contentDescription = if (secretVisible) "隐藏密钥" else "显示密钥",
                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onCopySecret,
                enabled = secret.isNotBlank(),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_copy),
                    contentDescription = "复制密码",
                    tint = MiuixTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
