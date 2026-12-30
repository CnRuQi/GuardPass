package com.example.myandroid.ui.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myandroid.R
import com.example.myandroid.data.db.entity.Category
import com.example.myandroid.data.db.entity.PasswordEntry
import com.example.myandroid.ui.component.InlineStatus
import com.example.myandroid.ui.component.LocalGuardPassSnackbar
import com.example.myandroid.ui.component.SecureClipboard
import com.example.myandroid.ui.component.StatusTone
import com.example.myandroid.ui.theme.GuardPassTheme
import com.example.myandroid.ui.theme.LocalGuardPassColors
import com.example.myandroid.util.PasswordStrengthUtil
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.extra.SuperDialog
import top.yukonga.miuix.kmp.extra.SuperDropdown
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.icons.useful.Back
import top.yukonga.miuix.kmp.icon.icons.useful.Copy
import top.yukonga.miuix.kmp.icon.icons.useful.Delete
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun EntryEditorScreen(
    entryId: Long?,
    onBack: () -> Unit,
    viewModel: EntryEditorViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val categories by viewModel.categories.observeAsState(emptyList())
    val showDeleteDialog = remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(entryId) { viewModel.load(entryId) }
    LaunchedEffect(state.saved, state.deleted) {
        if (state.saved || state.deleted) onBack()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MiuixTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            SmallTopAppBar(
                title = if (entryId == null) "添加记录" else "编辑记录",
                color = MiuixTheme.colorScheme.surface,
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = MiuixIcons.Useful.Back,
                            contentDescription = "返回",
                            tint = MiuixTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    if (entryId != null) {
                        IconButton(
                            onClick = { showDeleteDialog.value = true },
                            enabled = !state.isDeleting && !state.isLoading,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = MiuixIcons.Useful.Delete,
                                contentDescription = "删除记录",
                                tint = MiuixTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        CompositionLocalProvider(LocalGuardPassSnackbar provides snackbarHostState) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (state.isLoading) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        insideMargin = PaddingValues(20.dp)
                    ) {
                        Text(
                            text = "正在读取记录…",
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
                } else {
                    EntryEditorContent(
                        state = state,
                        categories = categories,
                        onSetType = viewModel::setType,
                        onTitleChange = viewModel::setTitle,
                        onUsernameChange = viewModel::setUsername,
                        onSecretChange = viewModel::setSecret,
                        onUrlChange = viewModel::setUrl,
                        onNotesChange = viewModel::setNotes,
                        onCategoryChange = viewModel::setCategory,
                        onSave = viewModel::save,
                        onCopySecret = { secret ->
                            if (secret.isNotBlank()) {
                                SecureClipboard.copy(context, "密码", secret, scope)
                                scope.launch {
                                    snackbarHostState.showSnackbar("密码已复制，15 秒后自动清除")
                                }
                            }
                        },
                        contentPadding = PaddingValues(0.dp)
                    )
                }
            }

            SuperDialog(
                show = showDeleteDialog,
                backgroundColor = MiuixTheme.colorScheme.surfaceContainer,
                title = "删除这条记录？",
                summary = "「${state.title.ifBlank { "未命名记录" }}」删除后无法恢复。",
                onDismissRequest = { showDeleteDialog.value = false }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        text = "取消",
                        onClick = { showDeleteDialog.value = false },
                        modifier = Modifier.weight(1f),
                        minHeight = 48.dp
                    )
                    Button(
                        onClick = {
                            showDeleteDialog.value = false
                            viewModel.delete()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        minHeight = 48.dp,
                        colors = ButtonDefaults.buttonColors(
                            color = MiuixTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = "确认删除",
                            color = MiuixTheme.colorScheme.onErrorContainer,
                            style = MiuixTheme.textStyles.body2
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EntryEditorContent(
    state: EntryFormState,
    categories: List<Category>,
    onSetType: (Int) -> Unit,
    onTitleChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onSecretChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onCategoryChange: (Long?) -> Unit,
    onSave: () -> Unit,
    onCopySecret: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    var secretVisible by rememberSaveable { mutableStateOf(false) }
    val titleFocus = remember { FocusRequester() }
    val usernameFocus = remember { FocusRequester() }
    val secretFocus = remember { FocusRequester() }

    LaunchedEffect(state.fieldErrors) {
        when {
            state.fieldErrors.containsKey("title") -> runCatching { titleFocus.requestFocus() }
            state.fieldErrors.containsKey("username") && state.entryType == PasswordEntry.TYPE_PASSWORD ->
                runCatching { usernameFocus.requestFocus() }
            state.fieldErrors.containsKey("secret") -> runCatching { secretFocus.requestFocus() }
        }
    }

    val isApiKey = state.entryType == PasswordEntry.TYPE_API_KEY
    val strength = PasswordStrengthUtil.calculate(state.secret)
    val strengthColor = when (strength) {
        PasswordStrengthUtil.Strength.WEAK -> MiuixTheme.colorScheme.error
        PasswordStrengthUtil.Strength.MEDIUM -> LocalGuardPassColors.current.warning
        PasswordStrengthUtil.Strength.STRONG -> LocalGuardPassColors.current.success
    }
    val strengthRatio = if (state.secret.isEmpty()) 0f else PasswordStrengthUtil.getProgress(strength) / 100f

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding())
            .imePadding()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "editor_type") {
                Text(
                    text = "记录类型",
                    style = MiuixTheme.textStyles.subtitle,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                )
                TabRowWithContour(
                    tabs = listOf("密码", "API Key"),
                    selectedTabIndex = if (isApiKey) 1 else 0,
                    onTabSelected = { index ->
                        onSetType(if (index == 1) PasswordEntry.TYPE_API_KEY else PasswordEntry.TYPE_PASSWORD)
                    },
                    height = 56.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item(key = "editor_basic_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "基础信息",
                        style = MiuixTheme.textStyles.subtitle,
                        color = MiuixTheme.colorScheme.primary
                    )
                    val titleError = state.fieldErrors["title"]
                    TextField(
                        value = state.title,
                        onValueChange = onTitleChange,
                        label = "标题",
                        singleLine = true,
                        borderColor = if (titleError != null) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .focusRequester(titleFocus)
                    )
                    if (titleError != null) {
                        FieldErrorText(titleError)
                    }

                    if (!isApiKey) {
                        val usernameError = state.fieldErrors["username"]
                        TextField(
                            value = state.username,
                            onValueChange = onUsernameChange,
                            label = "账号",
                            singleLine = true,
                            borderColor = if (usernameError != null) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .focusRequester(usernameFocus)
                        )
                        if (usernameError != null) {
                            FieldErrorText(usernameError)
                        }
                    }
                }
            }

            item(key = "editor_credential_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(16.dp)
                ) {
                    Text(
                        text = if (isApiKey) "API 凭据" else "密码凭据",
                        style = MiuixTheme.textStyles.subtitle,
                        color = MiuixTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isApiKey) "API Key 将加密保存在本地" else "密码将加密保存在本地，不会明文上传",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    val secretError = state.fieldErrors["secret"]
                    TextField(
                        value = state.secret,
                        onValueChange = onSecretChange,
                        label = if (isApiKey) "API Key" else "密码",
                        singleLine = true,
                        borderColor = if (secretError != null) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
                        visualTransformation = if (secretVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_lock),
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier
                                    .padding(start = 12.dp)
                                    .size(20.dp)
                            )
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onCopySecret(state.secret) },
                                    enabled = state.secret.isNotBlank(),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = MiuixIcons.Useful.Copy,
                                        contentDescription = "复制密钥",
                                        tint = MiuixTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { secretVisible = !secretVisible },
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .size(48.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(if (secretVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                                        contentDescription = if (secretVisible) "隐藏密码" else "显示密码",
                                        tint = if (secretVisible) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .focusRequester(secretFocus)
                    )
                    if (secretError != null) {
                        FieldErrorText(secretError)
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(strengthColor, CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.secret.isEmpty()) "密码强度：未设置（弱）" else "密码强度：${strength.label} · ${PasswordStrengthUtil.getProgress(strength)}%",
                            style = MiuixTheme.textStyles.footnote1,
                            color = strengthColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = strengthRatio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }

            item(key = "editor_category_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "归属与备注",
                        style = MiuixTheme.textStyles.subtitle,
                        color = MiuixTheme.colorScheme.primary
                    )
                    val options = remember(categories) {
                        listOf("无分类") + categories.map { it.name.orEmpty() }
                    }
                    val selectedIdx = categories.indexOfFirst { it.id == state.categoryId }
                        .let { if (it < 0) 0 else it + 1 }
                    SuperDropdown(
                        title = "所属分类",
                        summary = "可选分组，方便检索与归类",
                        items = options,
                        selectedIndex = selectedIdx,
                        onSelectedIndexChange = { index ->
                            onCategoryChange(if (index <= 0) null else categories.getOrNull(index - 1)?.id)
                        },
                        insideMargin = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    TextField(
                        value = state.url,
                        onValueChange = onUrlChange,
                        label = "网址（可选）",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    )
                    TextField(
                        value = state.notes,
                        onValueChange = onNotesChange,
                        label = "备注（可选）",
                        singleLine = false,
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    )
                }
            }

            if (state.error != null) {
                item(key = "editor_error") {
                    InlineStatus(
                        message = state.error,
                        tone = StatusTone.Error
                    )
                }
            }
        }

        Surface(color = MiuixTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = contentPadding.calculateBottomPadding())
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Button(
                        onClick = onSave,
                        enabled = !state.isSaving && !state.isDeleting,
                        minHeight = 48.dp,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = if (state.isSaving) "保存中…" else "保存记录",
                            color = if (state.isSaving) MiuixTheme.colorScheme.disabledOnPrimary else MiuixTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldErrorText(message: String) {
    Text(
        text = message,
        style = MiuixTheme.textStyles.footnote1,
        color = MiuixTheme.colorScheme.error,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
    )
}

@Preview(name = "Editor Light", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun EditorLightPreview() {
    GuardPassTheme(darkTheme = false) {
        Scaffold { padding ->
            EntryEditorContent(
                state = EntryFormState(title = "企业邮箱", username = "me@example.com", secret = "Str0ng!Passw0rd", isLoading = false),
                categories = emptyList(),
                onSetType = {},
                onTitleChange = {},
                onUsernameChange = {},
                onSecretChange = {},
                onUrlChange = {},
                onNotesChange = {},
                onCategoryChange = {},
                onSave = {},
                onCopySecret = {},
                contentPadding = padding
            )
        }
    }
}

@Preview(name = "Editor Dark", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun EditorDarkPreview() {
    GuardPassTheme(darkTheme = true) {
        Scaffold { padding ->
            EntryEditorContent(
                state = EntryFormState(title = "Git 仓库", username = "dev", secret = "short", fieldErrors = mapOf("title" to "请输入标题"), isLoading = false),
                categories = emptyList(),
                onSetType = {},
                onTitleChange = {},
                onUsernameChange = {},
                onSecretChange = {},
                onUrlChange = {},
                onNotesChange = {},
                onCategoryChange = {},
                onSave = {},
                onCopySecret = {},
                contentPadding = padding
            )
        }
    }
}
