package com.example.myandroid.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myandroid.data.db.entity.PasswordEntry
import com.example.myandroid.ui.component.LocalGuardPassSnackbar
import com.example.myandroid.ui.component.PasswordListItem
import com.example.myandroid.ui.component.SecureClipboard
import com.example.myandroid.ui.theme.GuardPassTheme
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.icons.useful.Back
import top.yukonga.miuix.kmp.icon.icons.useful.Cancel
import top.yukonga.miuix.kmp.icon.icons.useful.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SearchScreenV2(
    onBack: () -> Unit,
    onOpenEditor: (Long) -> Unit,
    viewModel: SearchViewModelV2 = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MiuixTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            SmallTopAppBar(
                title = "搜索",
                color = MiuixTheme.colorScheme.surface,
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = MiuixIcons.Useful.Back,
                            contentDescription = "返回",
                            tint = MiuixTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        CompositionLocalProvider(LocalGuardPassSnackbar provides snackbarHostState) {
            val copySecret: (String, String) -> Unit = { label, value ->
                if (value.isNotBlank()) {
                    SecureClipboard.copy(context, label, value, scope)
                    scope.launch { snackbarHostState.showSnackbar("$label 已复制，15 秒后自动清除") }
                }
            }
            SearchContent(
                state = state,
                onQueryChange = { viewModel.setQuery(it) },
                onRetry = {
                    val current = state.query
                    viewModel.setQuery("")
                    viewModel.setQuery(current)
                },
                onOpenEditor = onOpenEditor,
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onCopyUsername = { copySecret("账号", it.username.orEmpty()) },
                onCopySecret = { copySecret("密码", it.password.orEmpty()) },
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
            )
        }
    }
}

@Composable
fun SearchContent(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onOpenEditor: (Long) -> Unit,
    onToggleFavorite: (PasswordEntry) -> Unit,
    onCopyUsername: (PasswordEntry) -> Unit,
    onCopySecret: (PasswordEntry) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .imePadding()
    ) {
        TextField(
            value = state.query,
            onValueChange = onQueryChange,
            label = "搜索标题、账号或网址",
            useLabelAsPlaceholder = true,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onRetry() }),
            leadingIcon = {
                Icon(
                    imageVector = MiuixIcons.Useful.Search,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(20.dp)
                )
            },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = MiuixIcons.Useful.Cancel,
                            contentDescription = "清除搜索",
                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        when {
            state.query.isBlank() -> {
                SearchMessageCard(
                    title = "输入关键词开始搜索",
                    summary = "即时匹配密码条目的标题、账号和网址"
                )
            }
            state.isLoading -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    insideMargin = PaddingValues(20.dp)
                ) {
                    Text(
                        text = "正在搜索…",
                        style = MiuixTheme.textStyles.body1,
                        color = MiuixTheme.colorScheme.onSurfaceContainer
                    )
                    LinearProgressIndicator(
                        progress = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    )
                }
            }
            state.error != null -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors(
                        color = MiuixTheme.colorScheme.errorContainer
                    ),
                    insideMargin = PaddingValues(20.dp)
                ) {
                    Text(
                        text = "搜索出现异常",
                        style = MiuixTheme.textStyles.headline1,
                        color = MiuixTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = state.error,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                    )
                    RowSearchActions(
                        onPrimary = onRetry,
                        primaryLabel = "重试",
                        onSecondary = { onQueryChange("") }
                    )
                }
            }
            state.results.isEmpty() -> {
                SearchMessageCard(
                    title = "没有找到匹配记录",
                    summary = "换个关键词试试，或清除搜索查看全部密码",
                    actionLabel = "清除搜索",
                    onAction = { onQueryChange("") }
                )
            }
            else -> {
                Text(
                    text = "找到 ${state.results.size} 条匹配记录",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.results, key = { it.id }) { entry ->
                        PasswordListItem(
                            entry = entry,
                            onOpen = { onOpenEditor(entry.id) },
                            onToggleFavorite = { onToggleFavorite(entry) },
                            onCopyUsername = { onCopyUsername(entry) },
                            onCopySecret = { onCopySecret(entry) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchMessageCard(
    title: String,
    summary: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        insideMargin = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MiuixTheme.textStyles.title4, color = MiuixTheme.colorScheme.onSurfaceContainer)
            Text(
                text = summary,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
            if (actionLabel != null && onAction != null) {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    minHeight = 48.dp,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .heightIn(min = 48.dp)
                ) {
                    Text(actionLabel, color = MiuixTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Composable
private fun RowSearchActions(
    onPrimary: () -> Unit,
    primaryLabel: String,
    onSecondary: () -> Unit
) {
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        TextButton(
            text = "清除搜索",
            onClick = onSecondary,
            modifier = Modifier.weight(1f),
            minHeight = 48.dp
        )
        Button(
            onClick = onPrimary,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColorsPrimary(),
            minHeight = 48.dp
        ) {
            Text(primaryLabel, color = MiuixTheme.colorScheme.onPrimary)
        }
    }
}

@Preview(name = "Search Light", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SearchLightPreview() {
    GuardPassTheme(darkTheme = false) {
        Scaffold { padding ->
            SearchContent(
                state = SearchUiState(query = "邮箱", results = emptyList()),
                onQueryChange = {},
                onRetry = {},
                onOpenEditor = {},
                onToggleFavorite = {},
                onCopyUsername = {},
                onCopySecret = {},
                contentPadding = padding
            )
        }
    }
}

@Preview(name = "Search Dark", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SearchDarkPreview() {
    GuardPassTheme(darkTheme = true) {
        Scaffold { padding ->
            SearchContent(
                state = SearchUiState(query = "不存在", results = emptyList()),
                onQueryChange = {},
                onRetry = {},
                onOpenEditor = {},
                onToggleFavorite = {},
                onCopyUsername = {},
                onCopySecret = {},
                contentPadding = padding
            )
        }
    }
}
