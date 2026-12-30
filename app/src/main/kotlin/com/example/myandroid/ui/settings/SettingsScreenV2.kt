package com.example.myandroid.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myandroid.ui.backup.BackupUiState
import com.example.myandroid.ui.backup.BackupViewModel
import com.example.myandroid.ui.component.InlineStatus
import com.example.myandroid.ui.component.StatusTone
import com.example.myandroid.ui.theme.GuardPassTheme
import com.example.myandroid.ui.theme.GuardPassThemeSettings
import com.example.myandroid.ui.theme.rememberGuardPassThemeModeState
import com.example.myandroid.util.BiometricHelper
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.extra.SuperDialog
import top.yukonga.miuix.kmp.extra.SuperDropdown
import top.yukonga.miuix.kmp.extra.SuperSwitch
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.ui.res.painterResource
import com.example.myandroid.R

private val ThemeModeOptions = listOf("跟随系统", "浅色模式", "深色模式")

@Composable
fun SettingsScreenV2(
    contentPadding: PaddingValues,
    settingsViewModel: SettingsViewModel = viewModel(),
    backupViewModel: BackupViewModel = viewModel()
) {
    val context = LocalContext.current
    val config by settingsViewModel.config.observeAsState(SettingsViewModel.WebDavConfig())
    val connectionStatus by settingsViewModel.connectionStatus.observeAsState()
    val syncStatus by settingsViewModel.syncStatus.observeAsState()
    val backupState by backupViewModel.state.collectAsStateWithLifecycle()
    val biometricAvailable = remember { BiometricHelper.isBiometricAvailable(context) }
    val biometricEnabled = remember { mutableStateOf(BiometricHelper.isEnabled(context)) }
    val themeModeState = rememberGuardPassThemeModeState()
    var pendingImportContent by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val content = backupState.exportContent
        if (uri == null) {
            backupViewModel.onExportCancelled()
        } else if (content != null) {
            runCatching {
                val stream = context.contentResolver.openOutputStream(uri)
                    ?: error("无法打开目标文件")
                stream.use { it.write(content.toByteArray(Charsets.UTF_8)) }
            }.onSuccess {
                backupViewModel.onExportSaved()
            }.onFailure {
                backupViewModel.onExportFailed(it.message ?: "无法写入文件")
            }
        } else {
            backupViewModel.clearMessage()
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (content.isNullOrBlank()) {
                backupViewModel.reportError("无法读取所选备份文件")
            } else {
                pendingImportContent = content
            }
        }
    }

    LaunchedEffect(backupState.exportContent) {
        if (backupState.exportContent != null) {
            exportLauncher.launch("guardpass_backup.enc")
        }
    }

    SettingsContent(
        config = config,
        connectionStatus = connectionStatus,
        syncStatus = syncStatus,
        backupState = backupState,
        biometricAvailable = biometricAvailable,
        initialBiometricEnabled = biometricEnabled.value,
        themeMode = themeModeState.value,
        onThemeModeChange = { GuardPassThemeSettings.setMode(context, it) },
        onBiometricChange = {
            biometricEnabled.value = it
            BiometricHelper.setEnabled(context, it)
        },
        onSaveConfig = { settingsViewModel.updateConfig(it) },
        onTestConnection = {
            settingsViewModel.updateConfig(it)
            settingsViewModel.testConnection()
        },
        onUploadBackup = { settingsViewModel.uploadBackup(it) },
        onDownloadRestore = { settingsViewModel.downloadAndRestore(it) },
        onExportBackup = { backupViewModel.export(it) },
        onRestoreFile = { content, key -> backupViewModel.restore(content, key) },
        pendingImportContent = pendingImportContent,
        onClearPendingImport = { pendingImportContent = null },
        onImportFileClick = { importLauncher.launch("*/*") },
        contentPadding = contentPadding
    )
}

@Composable
fun SettingsContent(
    config: SettingsViewModel.WebDavConfig,
    connectionStatus: SettingsViewModel.StatusMessage?,
    syncStatus: SettingsViewModel.StatusMessage?,
    backupState: BackupUiState,
    biometricAvailable: Boolean,
    initialBiometricEnabled: Boolean,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onSaveConfig: (SettingsViewModel.WebDavConfig) -> Unit,
    onTestConnection: (SettingsViewModel.WebDavConfig) -> Unit,
    onUploadBackup: (String) -> Unit,
    onDownloadRestore: (String) -> Unit,
    onExportBackup: (String) -> Unit,
    onRestoreFile: (String, String) -> Unit,
    pendingImportContent: String?,
    onClearPendingImport: () -> Unit,
    onImportFileClick: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    var biometricEnabled by remember(initialBiometricEnabled) { mutableStateOf(initialBiometricEnabled) }
    var serverUrl by remember(config.serverUrl) { mutableStateOf(config.serverUrl) }
    var username by remember(config.username) { mutableStateOf(config.username) }
    var password by remember(config.password) { mutableStateOf(config.password) }
    var webDavPasswordVisible by remember { mutableStateOf(false) }
    var configNotice by remember { mutableStateOf<String?>(null) }

    val showPasswordPrompt = remember { mutableStateOf(false) }
    var passwordPromptAction by remember { mutableStateOf("export") }
    val showWebDavOverwriteConfirm = remember { mutableStateOf(false) }
    val showImportOverwriteConfirm = remember { mutableStateOf(false) }

    val syncBusy = syncStatus?.key == "uploading" || syncStatus?.key == "downloading"
    val connectionBusy = connectionStatus?.key == "connecting"

    LaunchedEffect(pendingImportContent) {
        if (!pendingImportContent.isNullOrBlank()) {
            showImportOverwriteConfirm.value = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        TopAppBar(
            title = "设置",
            largeTitle = "设置",
            color = MiuixTheme.colorScheme.surface,
            defaultWindowInsetsPadding = false,
            horizontalPadding = 20.dp
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 2.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "settings_appearance_header") {
                SettingsSectionTitle("外观")
            }
            item(key = "settings_appearance_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(0.dp)
                ) {
                    SuperDropdown(
                        title = "主题模式",
                        summary = "切换后立即生效，重启应用后保持",
                        items = ThemeModeOptions,
                        selectedIndex = when (themeMode) {
                            GuardPassThemeSettings.MODE_LIGHT -> 1
                            GuardPassThemeSettings.MODE_DARK -> 2
                            else -> 0
                        },
                        onSelectedIndexChange = { index ->
                            onThemeModeChange(
                                when (index) {
                                    1 -> GuardPassThemeSettings.MODE_LIGHT
                                    2 -> GuardPassThemeSettings.MODE_DARK
                                    else -> GuardPassThemeSettings.MODE_SYSTEM
                                }
                            )
                        }
                    )
                }
            }

            item(key = "settings_security_header") {
                SettingsSectionTitle("安全")
            }
            item(key = "settings_security_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(0.dp)
                ) {
                    SuperSwitch(
                        title = "应用锁",
                        summary = if (biometricAvailable) "使用指纹、面部或设备锁验证身份" else "设备未提供可用的生物识别验证",
                        checked = biometricEnabled,
                        onCheckedChange = {
                            biometricEnabled = it
                            onBiometricChange(it)
                        },
                        enabled = biometricAvailable
                    )
                }
            }

            item(key = "settings_webdav_header") {
                SettingsSectionTitle("WebDAV 云同步", "配置加密备份的远端存储位置与连接")
            }
            item(key = "settings_webdav_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(16.dp)
                ) {
                    TextField(
                        value = serverUrl,
                        onValueChange = {
                            serverUrl = it
                            configNotice = null
                        },
                        label = "服务器地址",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextField(
                        value = username,
                        onValueChange = {
                            username = it
                            configNotice = null
                        },
                        label = "用户名",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    )
                    TextField(
                        value = password,
                        onValueChange = {
                            password = it
                            configNotice = null
                        },
                        label = "密码",
                        singleLine = true,
                        visualTransformation = if (webDavPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        trailingIcon = {
                            IconButton(
                                onClick = { webDavPasswordVisible = !webDavPasswordVisible },
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(48.dp)
                            ) {
                                Icon(
                                    painter = painterResource(if (webDavPasswordVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                                    contentDescription = if (webDavPasswordVisible) "隐藏 WebDAV 密码" else "显示 WebDAV 密码",
                                    tint = if (webDavPasswordVisible) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val next = SettingsViewModel.WebDavConfig(serverUrl, username, password)
                                onSaveConfig(next)
                                configNotice = "WebDAV 配置已加密保存"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            minHeight = 48.dp,
                            colors = ButtonDefaults.buttonColorsPrimary()
                        ) {
                            Text("保存配置", color = MiuixTheme.colorScheme.onPrimary, style = MiuixTheme.textStyles.body2)
                        }
                        Button(
                            onClick = { onTestConnection(SettingsViewModel.WebDavConfig(serverUrl, username, password)) },
                            enabled = !connectionBusy,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            minHeight = 48.dp
                        ) {
                            Text("测试连接", color = MiuixTheme.colorScheme.onSecondaryContainer, style = MiuixTheme.textStyles.body2)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            text = "上传备份",
                            onClick = {
                                passwordPromptAction = "upload"
                                showPasswordPrompt.value = true
                            },
                            enabled = !backupState.isBusy && !syncBusy,
                            modifier = Modifier.weight(1f),
                            minHeight = 48.dp,
                            colors = ButtonDefaults.textButtonColors()
                        )
                        TextButton(
                            text = "云端恢复",
                            onClick = { showWebDavOverwriteConfirm.value = true },
                            enabled = !backupState.isBusy && !syncBusy,
                            modifier = Modifier.weight(1f),
                            minHeight = 48.dp
                        )
                    }

                    if (configNotice != null) {
                        InlineStatus(
                            message = configNotice.orEmpty(),
                            tone = StatusTone.Success,
                            modifier = Modifier.padding(top = 8.dp),
                            actionLabel = "关闭",
                            onAction = { configNotice = null }
                        )
                    }
                    if (connectionStatus != null) {
                        val view = connectionStatusView(connectionStatus)
                        InlineStatus(
                            message = view.text,
                            tone = view.tone,
                            isLoading = view.isLoading,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    if (syncStatus != null) {
                        val view = syncStatusView(syncStatus)
                        InlineStatus(
                            message = view.text,
                            tone = view.tone,
                            isLoading = view.isLoading,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }

            item(key = "settings_backup_header") {
                SettingsSectionTitle("加密备份", "导出或恢复加密备份文件，恢复前需二次确认")
            }
            item(key = "settings_backup_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                passwordPromptAction = "export"
                                showPasswordPrompt.value = true
                            },
                            enabled = !backupState.isBusy && !syncBusy,
                            colors = ButtonDefaults.buttonColorsPrimary(),
                            minHeight = 48.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("导出备份", color = MiuixTheme.colorScheme.onPrimary, style = MiuixTheme.textStyles.body2)
                        }
                        Button(
                            onClick = onImportFileClick,
                            enabled = !backupState.isBusy && !syncBusy,
                            minHeight = 48.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("从文件恢复", color = MiuixTheme.colorScheme.onSecondaryContainer, style = MiuixTheme.textStyles.body2)
                        }
                    }
                    if (backupState.isBusy) {
                        LinearProgressIndicator(
                            progress = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        )
                    }
                    if (backupState.message != null) {
                        InlineStatus(
                            message = backupState.message,
                            tone = if (backupState.success) StatusTone.Success else StatusTone.Error,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }
        }
    }

    SuperDialog(
        show = showWebDavOverwriteConfirm,
        backgroundColor = MiuixTheme.colorScheme.surfaceContainer,
        title = "从 WebDAV 覆盖本地数据？",
        summary = "云端恢复会替换当前本地的密码和分类。若本地有未上传的新记录，请先上传或导出备份。",
        onDismissRequest = { showWebDavOverwriteConfirm.value = false }
    ) {
        DialogButtonRow(
            confirmText = "继续",
            onCancel = { showWebDavOverwriteConfirm.value = false },
            onConfirm = {
                showWebDavOverwriteConfirm.value = false
                passwordPromptAction = "download"
                showPasswordPrompt.value = true
            }
        )
    }

    SuperDialog(
        show = showImportOverwriteConfirm,
        backgroundColor = MiuixTheme.colorScheme.surfaceContainer,
        title = "覆盖本地数据？",
        summary = "恢复会替换当前密码和分类，文件格式与 WebDAV 备份一致。确定继续吗？",
        onDismissRequest = {
            showImportOverwriteConfirm.value = false
            onClearPendingImport()
        }
    ) {
        DialogButtonRow(
            confirmText = "继续",
            onCancel = {
                showImportOverwriteConfirm.value = false
                onClearPendingImport()
            },
            onConfirm = {
                showImportOverwriteConfirm.value = false
                passwordPromptAction = "import"
                showPasswordPrompt.value = true
            }
        )
    }

    SuperDialog(
        show = showPasswordPrompt,
        backgroundColor = MiuixTheme.colorScheme.surfaceContainer,
        title = when (passwordPromptAction) {
            "export" -> "导出加密备份"
            "upload" -> "上传加密备份"
            "download" -> "从 WebDAV 恢复备份"
            else -> "恢复本地备份"
        },
        summary = when (passwordPromptAction) {
            "export", "upload" -> "请设置备份密码，恢复时需使用同一密码"
            else -> "请输入备份加密密码以解密恢复"
        },
        onDismissRequest = { showPasswordPrompt.value = false }
    ) {
        androidx.compose.runtime.key(passwordPromptAction, showPasswordPrompt.value) {
            val requiresConfirmation = passwordPromptAction == "export" || passwordPromptAction == "upload"
            var keyText by remember { mutableStateOf("") }
            var confirmKey by remember { mutableStateOf("") }
            var keyError by remember { mutableStateOf<String?>(null) }

            TextField(
                value = keyText,
                onValueChange = {
                    keyText = it
                    keyError = null
                },
                label = "加密密码",
                singleLine = true,
                borderColor = if (keyError != null) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
            if (requiresConfirmation) {
                TextField(
                    value = confirmKey,
                    onValueChange = {
                        confirmKey = it
                        keyError = null
                    },
                    label = "确认密码",
                    singleLine = true,
                    borderColor = if (keyError != null) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                )
            }
            if (keyError != null) {
                Text(
                    text = keyError.orEmpty(),
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                )
            }
            DialogButtonRow(
                confirmText = when (passwordPromptAction) {
                    "export" -> "导出"
                    "upload" -> "上传"
                    else -> "恢复"
                },
                onCancel = { showPasswordPrompt.value = false },
                onConfirm = {
                    when {
                        keyText.isBlank() -> keyError = "请输入加密密码"
                        requiresConfirmation && keyText != confirmKey -> keyError = "两次密码不一致"
                        else -> {
                            showPasswordPrompt.value = false
                            when (passwordPromptAction) {
                                "export" -> onExportBackup(keyText)
                                "upload" -> onUploadBackup(keyText)
                                "download" -> onDownloadRestore(keyText)
                                else -> pendingImportContent?.let { content ->
                                    onRestoreFile(content, keyText)
                                    onClearPendingImport()
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

private data class StatusView(val text: String, val tone: StatusTone, val isLoading: Boolean)

private fun connectionStatusView(status: SettingsViewModel.StatusMessage): StatusView = when (status.key) {
    "connecting" -> StatusView("正在测试连接…", StatusTone.Neutral, true)
    "connection_success" -> StatusView("连接成功", StatusTone.Success, false)
    "connection_failed_server" -> StatusView("服务器返回错误，请检查地址与权限", StatusTone.Error, false)
    "config_failed" -> StatusView("配置保存失败：${status.param.orEmpty()}", StatusTone.Error, false)
    else -> StatusView("连接失败：${status.param.orEmpty().ifBlank { "请检查网络与配置" }}", StatusTone.Error, false)
}

private fun syncStatusView(status: SettingsViewModel.StatusMessage): StatusView = when (status.key) {
    "uploading" -> StatusView("正在上传加密备份…", StatusTone.Neutral, true)
    "upload_success" -> StatusView("上传成功（${status.param.orEmpty()} 条记录）", StatusTone.Success, false)
    "downloading" -> StatusView("正在从 WebDAV 恢复…", StatusTone.Neutral, true)
    "download_success" -> StatusView("恢复成功（${status.param.orEmpty()} 条记录）", StatusTone.Success, false)
    "upload_failed" -> StatusView("上传失败：${status.param.orEmpty()}", StatusTone.Error, false)
    "download_failed" -> StatusView("恢复失败：${status.param.orEmpty()}", StatusTone.Error, false)
    else -> StatusView("同步操作失败：${status.param.orEmpty()}", StatusTone.Error, false)
}

@Composable
private fun SettingsSectionTitle(title: String, summary: String? = null) {
    Column(modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 4.dp)) {
        Text(text = title, style = MiuixTheme.textStyles.title4, color = MiuixTheme.colorScheme.onBackground)
        if (summary != null) {
            Text(
                text = summary,
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun DialogButtonRow(
    confirmText: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
        .padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            text = "取消",
            onClick = onCancel,
            modifier = Modifier.weight(1f),
            minHeight = 48.dp
        )
        TextButton(
            text = confirmText,
            onClick = onConfirm,
            modifier = Modifier.weight(1f),
            minHeight = 48.dp,
            colors = ButtonDefaults.textButtonColorsPrimary()
        )
    }
}

@Preview(name = "Settings Light", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SettingsLightPreview() {
    GuardPassTheme(darkTheme = false) {
        Scaffold { padding ->
            SettingsContent(
                config = SettingsViewModel.WebDavConfig(serverUrl = "https://dav.example.com"),
                connectionStatus = SettingsViewModel.StatusMessage("connection_success", true),
                syncStatus = null,
                backupState = BackupUiState(),
                biometricAvailable = true,
                initialBiometricEnabled = true,
                themeMode = GuardPassThemeSettings.MODE_LIGHT,
                onThemeModeChange = {},
                onBiometricChange = {},
                onSaveConfig = {},
                onTestConnection = {},
                onUploadBackup = {},
                onDownloadRestore = {},
                onExportBackup = {},
                onRestoreFile = { _, _ -> },
                pendingImportContent = null,
                onClearPendingImport = {},
                onImportFileClick = {},
                contentPadding = padding
            )
        }
    }
}

@Preview(name = "Settings Dark", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SettingsDarkPreview() {
    GuardPassTheme(darkTheme = true) {
        Scaffold { padding ->
            SettingsContent(
                config = SettingsViewModel.WebDavConfig(serverUrl = "https://dav.example.com"),
                connectionStatus = SettingsViewModel.StatusMessage("connecting", false),
                syncStatus = null,
                backupState = BackupUiState(),
                biometricAvailable = true,
                initialBiometricEnabled = true,
                themeMode = GuardPassThemeSettings.MODE_DARK,
                onThemeModeChange = {},
                onBiometricChange = {},
                onSaveConfig = {},
                onTestConnection = {},
                onUploadBackup = {},
                onDownloadRestore = {},
                onExportBackup = {},
                onRestoreFile = { _, _ -> },
                pendingImportContent = null,
                onClearPendingImport = {},
                onImportFileClick = {},
                contentPadding = padding
            )
        }
    }
}
