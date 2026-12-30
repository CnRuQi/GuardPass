package com.example.myandroid.ui.vault

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myandroid.R
import com.example.myandroid.data.db.entity.Category
import com.example.myandroid.data.db.entity.PasswordEntry
import com.example.myandroid.ui.component.InlineStatus
import com.example.myandroid.ui.component.PasswordListItem
import com.example.myandroid.ui.component.SecureClipboard
import com.example.myandroid.ui.component.StatusTone
import com.example.myandroid.ui.theme.ChipShape
import com.example.myandroid.ui.theme.GuardPassTheme
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.icons.basic.Check
import top.yukonga.miuix.kmp.icon.icons.useful.AddSecret
import top.yukonga.miuix.kmp.icon.icons.useful.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlinx.coroutines.launch

@Composable
fun VaultScreen(
    contentPadding: PaddingValues,
    onOpenSearch: () -> Unit,
    onOpenEditor: (Long?) -> Unit,
    initialCategoryId: Long? = null,
    screenTitle: String = "密码库",
    viewModel: VaultViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = com.example.myandroid.ui.component.LocalGuardPassSnackbar.current

    LaunchedEffect(initialCategoryId) {
        viewModel.selectCategory(initialCategoryId)
    }

    LaunchedEffect(actionError) {
        if (actionError != null) {
            kotlinx.coroutines.delay(4_000)
            viewModel.clearActionError()
        }
    }

    val copyToClipboard: (String, String) -> Unit = { label, value ->
        if (value.isNotBlank()) {
            SecureClipboard.copy(context, label, value, scope)
            scope.launch {
                snackbar?.showSnackbar("$label 已复制，15 秒后自动清除")
            }
        }
    }

    VaultContent(
        state = state,
        actionError = actionError,
        contentPadding = contentPadding,
        screenTitle = screenTitle,
        onOpenSearch = onOpenSearch,
        onOpenEditor = onOpenEditor,
        onSelectCategory = { viewModel.selectCategory(it) },
        onToggleFavorite = { viewModel.toggleFavorite(it) },
        onCopyUsername = { copyToClipboard("账号", it.username.orEmpty()) },
        onCopySecret = { copyToClipboard("密码", it.password.orEmpty()) },
        onClearActionError = { viewModel.clearActionError() }
    )
}

@Composable
fun VaultContent(
    state: VaultUiState,
    actionError: String?,
    contentPadding: PaddingValues,
    screenTitle: String,
    onOpenSearch: () -> Unit,
    onOpenEditor: (Long?) -> Unit,
    onSelectCategory: (Long?) -> Unit,
    onToggleFavorite: (PasswordEntry) -> Unit,
    onCopyUsername: (PasswordEntry) -> Unit,
    onCopySecret: (PasswordEntry) -> Unit,
    onClearActionError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCategoryName = when (state.selectedCategoryId) {
        null -> "全部记录"
        VaultViewModel.FAVORITES_FILTER -> "我的收藏"
        else -> state.categories.firstOrNull { it.id == state.selectedCategoryId }?.name.orEmpty().ifBlank { "指定分类" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        val heroTitle = when (screenTitle) {
            "密码库" -> "密码保险库"
            "收藏" -> "我的收藏"
            else -> screenTitle
        }
        TopAppBar(
            title = "GuardPass",
            largeTitle = heroTitle,
            color = MiuixTheme.colorScheme.surface,
            defaultWindowInsetsPadding = false,
            horizontalPadding = 20.dp,
            actions = {
                IconButton(onClick = onOpenSearch, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = MiuixIcons.Useful.Search,
                        contentDescription = "搜索",
                        tint = MiuixTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = { onOpenEditor(null) }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = MiuixIcons.Useful.AddSecret,
                        contentDescription = "添加记录",
                        tint = MiuixTheme.colorScheme.primary
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 2.dp,
                bottom = contentPadding.calculateBottomPadding() + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "vault_overview") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = state.totalCount.toString(),
                            style = MiuixTheme.textStyles.title1.copy(fontFeatureSettings = "tnum"),
                            color = MiuixTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "条加密记录",
                                style = MiuixTheme.textStyles.subtitle,
                                color = MiuixTheme.colorScheme.onSurfaceContainer
                            )
                            Text(
                                text = "当前视图：$selectedCategoryName",
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceContainerVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "本地加密存储 · 复制后剪贴板 15 秒自动清除",
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.onBackgroundVariant
                    )
                }
            }

            item(key = "vault_filter_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item(key = "filter_all") {
                        VaultFilterChip(
                            label = "全部",
                            selected = state.selectedCategoryId == null,
                            onClick = { onSelectCategory(null) }
                        )
                    }
                    item(key = "filter_fav") {
                        VaultFilterChip(
                            label = "收藏夹",
                            selected = state.selectedCategoryId == VaultViewModel.FAVORITES_FILTER,
                            onClick = { onSelectCategory(VaultViewModel.FAVORITES_FILTER) }
                        )
                    }
                    items(state.categories, key = { it.id }) { category ->
                        VaultFilterChip(
                            label = category.name.orEmpty(),
                            selected = state.selectedCategoryId == category.id,
                            onClick = { onSelectCategory(category.id) }
                        )
                    }
                }
            }

            if (actionError != null) {
                item(key = "vault_action_error") {
                    InlineStatus(
                        message = actionError,
                        tone = StatusTone.Error,
                        actionLabel = "关闭",
                        onAction = onClearActionError
                    )
                }
            }

            when {
                state.isLoading -> {
                    item(key = "vault_loading") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            insideMargin = PaddingValues(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "正在加载密码库…",
                                    style = MiuixTheme.textStyles.body1,
                                    color = MiuixTheme.colorScheme.onSurfaceContainer
                                )
                                Spacer(Modifier.height(14.dp))
                                LinearProgressIndicator(
                                    progress = null,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                state.error != null -> {
                    item(key = "vault_load_error") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors(
                                color = MiuixTheme.colorScheme.errorContainer
                            ),
                            cornerRadius = 16.dp,
                            insideMargin = PaddingValues(20.dp)
                        ) {
                            Text(
                                text = "密码库加载异常",
                                style = MiuixTheme.textStyles.headline1,
                                color = MiuixTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = state.error,
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onSelectCategory(null) },
                                minHeight = 48.dp,
                                modifier = Modifier.heightIn(min = 48.dp),
                                colors = ButtonDefaults.buttonColorsPrimary()
                            ) {
                                Text("清除筛选并重试", color = MiuixTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }

                state.entries.isEmpty() -> {
                    item(key = "vault_empty") {
                        VaultEmptyState(
                            selectedCategoryId = state.selectedCategoryId,
                            onOpenEditor = onOpenEditor,
                            onSelectCategory = onSelectCategory
                        )
                    }
                }

                else -> {
                    items(state.entries, key = { it.id }) { entry ->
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
private fun VaultFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = ChipShape,
        color = if (selected) MiuixTheme.colorScheme.primaryContainer else MiuixTheme.colorScheme.secondaryContainer,
        contentColor = if (selected) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.onSecondaryContainer
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = MiuixIcons.Basic.Check,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MiuixTheme.textStyles.body2,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VaultEmptyState(
    selectedCategoryId: Long?,
    onOpenEditor: (Long?) -> Unit,
    onSelectCategory: (Long?) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_empty_box),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(12.dp))
            when (selectedCategoryId) {
                null -> {
                    Text("还没有密码记录", style = MiuixTheme.textStyles.title3, color = MiuixTheme.colorScheme.onSurfaceContainer)
                    Text(
                        "把常用账号和密钥集中到这里，本地加密保存",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                        modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
                    )
                    Button(
                        onClick = { onOpenEditor(null) },
                        colors = ButtonDefaults.buttonColorsPrimary(),
                        minHeight = 48.dp
                    ) {
                        Text("添加第一条记录", color = MiuixTheme.colorScheme.onPrimary)
                    }
                }
                VaultViewModel.FAVORITES_FILTER -> {
                    Text("还没有收藏记录", style = MiuixTheme.textStyles.title3, color = MiuixTheme.colorScheme.onSurfaceContainer)
                    Text(
                        "在密码库点亮星标即可把常用条目加入收藏",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                        modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(text = "查看全部", onClick = { onSelectCategory(null) }, minHeight = 48.dp)
                        Button(
                            onClick = { onOpenEditor(null) },
                            colors = ButtonDefaults.buttonColorsPrimary(),
                            minHeight = 48.dp
                        ) {
                            Text("新建记录", color = MiuixTheme.colorScheme.onPrimary)
                        }
                    }
                }
                else -> {
                    Text("当前筛选下没有记录", style = MiuixTheme.textStyles.title3, color = MiuixTheme.colorScheme.onSurfaceContainer)
                    Text(
                        "该分类下暂无密码，可切换分类或清空筛选",
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                        modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
                    )
                    Button(
                        onClick = { onSelectCategory(null) },
                        colors = ButtonDefaults.buttonColorsPrimary(),
                        minHeight = 48.dp
                    ) {
                        Text("清空筛选", color = MiuixTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
    }
}

private val previewSampleEntries = listOf(
    PasswordEntry().apply {
        id = 1L
        title = "企业邮箱"
        username = "security@guardpass.local"
        password = "Vault#2026!"
        isFavorite = true
    },
    PasswordEntry().apply {
        id = 2L
        title = "云服务控制台"
        username = "ops_admin"
        password = "Cl0ud!Vault#88"
        isFavorite = false
    }
)

@Preview(name = "Vault Light", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VaultLightPreview() {
    GuardPassTheme(darkTheme = false) {
        top.yukonga.miuix.kmp.basic.Scaffold { padding ->
            VaultContent(
                state = VaultUiState(
                    categories = listOf(Category().apply { id = 10L; name = "工作" }),
                    entries = previewSampleEntries,
                    totalCount = 2,
                    selectedCategoryId = null,
                    isLoading = false
                ),
                actionError = null,
                contentPadding = padding,
                screenTitle = "密码库",
                onOpenSearch = {},
                onOpenEditor = {},
                onSelectCategory = {},
                onToggleFavorite = {},
                onCopyUsername = {},
                onCopySecret = {},
                onClearActionError = {}
            )
        }
    }
}

@Preview(name = "Vault Dark", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun VaultDarkPreview() {
    GuardPassTheme(darkTheme = true) {
        top.yukonga.miuix.kmp.basic.Scaffold { padding ->
            VaultContent(
                state = VaultUiState(entries = previewSampleEntries, totalCount = 2, isLoading = false),
                actionError = null,
                contentPadding = padding,
                screenTitle = "密码库",
                onOpenSearch = {},
                onOpenEditor = {},
                onSelectCategory = {},
                onToggleFavorite = {},
                onCopyUsername = {},
                onCopySecret = {},
                onClearActionError = {}
            )
        }
    }
}
