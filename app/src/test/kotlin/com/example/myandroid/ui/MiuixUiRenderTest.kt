package com.example.myandroid.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.myandroid.data.db.entity.Category
import com.example.myandroid.data.db.entity.PasswordEntry
import com.example.myandroid.ui.backup.BackupUiState
import com.example.myandroid.ui.category.CategoryContent
import com.example.myandroid.ui.component.AppScaffold
import com.example.myandroid.ui.entry.EntryEditorContent
import com.example.myandroid.ui.entry.EntryFormState
import com.example.myandroid.ui.search.SearchContent
import com.example.myandroid.ui.search.SearchUiState
import com.example.myandroid.ui.settings.SettingsContent
import com.example.myandroid.ui.settings.SettingsViewModel
import com.example.myandroid.ui.theme.GuardPassTheme
import com.example.myandroid.ui.theme.GuardPassThemeSettings
import com.example.myandroid.ui.vault.VaultContent
import com.example.myandroid.ui.vault.VaultUiState
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.icons.useful.Back

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-320dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MiuixUiRenderTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private fun sampleCategories(): List<Category> = listOf(
        Category().apply { id = 11L; name = "工作" },
        Category().apply { id = 12L; name = "社交" },
        Category().apply { id = 13L; name = "银行" }
    )

    private fun sampleEntries(): List<PasswordEntry> = listOf(
        PasswordEntry().apply {
            id = 101L
            title = "企业邮箱"
            username = "ops@guardpass.cn"
            password = "Str0ng!Passw0rd#2026"
            url = "https://mail.example.com"
            categoryId = 11L
            isFavorite = true
        },
        PasswordEntry().apply {
            id = 102L
            title = "GitHub 开发者账号"
            username = "guardpass-dev"
            password = "Git#Vault!7788"
            url = "https://github.com"
            categoryId = 11L
            isFavorite = false
        },
        PasswordEntry().apply {
            id = 103L
            title = "OpenAI API Key"
            username = ""
            password = "sk-proj-9f8e7d6c5b4a"
            entryType = PasswordEntry.TYPE_API_KEY
            categoryId = 11L
            isFavorite = false
        }
    )

    private fun sampleVaultState(): VaultUiState = VaultUiState(
        categories = sampleCategories(),
        entries = sampleEntries(),
        totalCount = 3,
        selectedCategoryId = null,
        query = "",
        isLoading = false,
        error = null
    )

    private fun settle() {
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        shadowOf(Looper.getMainLooper()).idle()
        composeRule.waitForIdle()
    }

    private fun settleAnimations() {
        composeRule.mainClock.autoAdvance = false
        repeat(4) {
            composeRule.mainClock.advanceTimeBy(450)
            composeRule.waitForIdle()
            shadowOf(Looper.getMainLooper()).idle()
        }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        shadowOf(Looper.getMainLooper()).idle()
        composeRule.waitForIdle()
    }

    private fun auditRootDir(): File {
        val configured = System.getProperty("miuix.audit.dir")?.trim().orEmpty()
        val root = if (configured.isNotEmpty()) {
            File(configured)
        } else {
            File(System.getProperty("java.io.tmpdir"), "guardpass-miuix-audit")
        }
        if (!root.exists()) root.mkdirs()
        return root
    }

    private fun capturePng(name: String): Bitmap {
        settleAnimations()
        val dir = File(auditRootDir(), "screenshots")
        if (!dir.exists()) dir.mkdirs()
        val activity = composeRule.activity
        val composeView = findComposeView(activity.window.decorView)
            ?: throw IllegalStateException("AndroidComposeView not found")
        val w = composeView.width.coerceAtLeast(1)
        val h = composeView.height.coerceAtLeast(1)
        var mode = "picture"
        val bitmap: Bitmap = run {
            val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val picture = android.graphics.Picture()
            val recCanvas = picture.beginRecording(w, h)
            composeView.draw(recCanvas)
            picture.endRecording()
            val canvas = android.graphics.Canvas(b)
            picture.draw(canvas)
            b
        }
        val file = File(dir, "guardpass-$name.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        println("SCREENSHOT_SAVED ${file.absolutePath} mode=$mode bytes=${file.length()} ${bitmap.width}x${bitmap.height}")
        return bitmap
    }

    private fun lum(p: Int): Double {
        val r = (p shr 16) and 0xFF
        val g = (p shr 8) and 0xFF
        val b = p and 0xFF
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun findComposeView(view: android.view.View): android.view.View? {
        if (view.javaClass.name.contains("AndroidComposeView")) return view
        if (view is android.view.ViewGroup) {
            for (i in 0 until view.childCount) {
                findComposeView(view.getChildAt(i))?.let { return it }
            }
        }
        return null
    }

    @Test
    fun vaultShellShowsFourTabsAndCapturesLightAndDark() {
        var dark by mutableStateOf(false)
        composeRule.setContent {
            GuardPassTheme(darkTheme = dark) {
                Box(modifier = Modifier.fillMaxSize().testTag("shot_root")) {
                    AppScaffold(selectedRoute = AppRoute.Vault.path, onRouteSelected = {}) { padding ->
                        VaultContent(
                            state = sampleVaultState(),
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
        }
        settle()
        for (label in listOf("密码库", "收藏", "分类", "设置")) {
            val nodes = composeRule.onAllNodesWithText(label, useUnmergedTree = true).fetchSemanticsNodes()
            println("TAB_NODE_COUNT label=$label unmergedCount=${nodes.size}")
            assertEquals("标签 $label 应恰好出现一次以兼容 AppNavigationTest", 1, nodes.size)
            composeRule.onNodeWithText(label, useUnmergedTree = true).assertIsDisplayed()
        }
        composeRule.onNodeWithText("密码保险库", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("企业邮箱", useUnmergedTree = true).assertIsDisplayed()
        capturePng("vault-light")

        dark = true
        settle()
        composeRule.onNodeWithText("GitHub 开发者账号", useUnmergedTree = true).assertIsDisplayed()
        capturePng("vault-dark")
    }

    @Test
    fun vaultNonIdealStatesHaveRecoveryActions() {
        var phase by mutableStateOf(0)
        var recoveryClicked = false
        composeRule.setContent {
            GuardPassTheme(darkTheme = false) {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    val state = when (phase) {
                        0 -> VaultUiState(isLoading = true)
                        else -> VaultUiState(
                            categories = emptyList(),
                            entries = emptyList(),
                            totalCount = 0,
                            selectedCategoryId = 99L,
                            isLoading = false
                        )
                    }
                    VaultContent(
                        state = state,
                        actionError = null,
                        contentPadding = padding,
                        screenTitle = "密码库",
                        onOpenSearch = {},
                        onOpenEditor = {},
                        onSelectCategory = { recoveryClicked = true },
                        onToggleFavorite = {},
                        onCopyUsername = {},
                        onCopySecret = {},
                        onClearActionError = {}
                    )
                }
            }
        }
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(250)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("正在加载密码库…", useUnmergedTree = true).assertIsDisplayed()

        phase = 1
        settle()
        composeRule.onNodeWithText("当前筛选下没有记录", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("清空筛选", useUnmergedTree = false).performClick()
        settle()
        assertTrue("清空筛选应触发筛选恢复回调", recoveryClicked)
    }

    @Test
    fun editorRendersFieldsAndTogglesSecretVisibility() {
        var form by mutableStateOf(
            EntryFormState(
                title = "企业邮箱",
                username = "ops@guardpass.cn",
                secret = "Str0ng!Passw0rd#2026",
                isLoading = false
            )
        )
        composeRule.setContent {
            GuardPassTheme(darkTheme = true) {
                Box(modifier = Modifier.fillMaxSize().testTag("shot_root")) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            SmallTopAppBar(
                                title = "编辑记录",
                                navigationIcon = {
                                    IconButton(onClick = {}, modifier = Modifier.size(48.dp)) {
                                        Icon(
                                            imageVector = MiuixIcons.Useful.Back,
                                            contentDescription = "返回",
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            )
                        }
                    ) { padding ->
                        EntryEditorContent(
                            state = form,
                            categories = sampleCategories(),
                            onSetType = { form = form.copy(entryType = it) },
                            onTitleChange = { form = form.copy(title = it, fieldErrors = emptyMap()) },
                            onUsernameChange = { form = form.copy(username = it) },
                            onSecretChange = { form = form.copy(secret = it) },
                            onUrlChange = { form = form.copy(url = it) },
                            onNotesChange = { form = form.copy(notes = it) },
                            onCategoryChange = { form = form.copy(categoryId = it) },
                            onSave = {
                                if (form.title.isBlank()) {
                                    form = form.copy(fieldErrors = mapOf("title" to "请输入标题"))
                                }
                            },
                            onCopySecret = {},
                            contentPadding = padding
                        )
                    }
                }
            }
        }
        settle()
        composeRule.onNodeWithText("标题", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("账号", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("密码强度：强 · 100%", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithContentDescription("显示密码").assertIsDisplayed().performClick()
        settle()
        composeRule.onNodeWithContentDescription("隐藏密码").assertIsDisplayed()
        capturePng("editor-dark")

        composeRule.onNodeWithContentDescription("隐藏密码").performClick()
        settle()
        composeRule.onNodeWithContentDescription("显示密码").assertIsDisplayed()
    }

    @Test
    fun editorValidationShowsErrorAndKeepsSaveEnabled() {
        var saveCalled = false
        var form by mutableStateOf(EntryFormState(isLoading = false))
        composeRule.setContent {
            GuardPassTheme(darkTheme = false) {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    EntryEditorContent(
                        state = form,
                        categories = sampleCategories(),
                        onSetType = {},
                        onTitleChange = { form = form.copy(title = it, fieldErrors = emptyMap()) },
                        onUsernameChange = {},
                        onSecretChange = {},
                        onUrlChange = {},
                        onNotesChange = {},
                        onCategoryChange = {},
                        onSave = {
                            saveCalled = true
                            form = form.copy(fieldErrors = mapOf("title" to "请输入标题", "secret" to "请输入密码"))
                        },
                        onCopySecret = {},
                        contentPadding = padding
                    )
                }
            }
        }
        settle()
        val saveNode = composeRule.onNodeWithText("保存记录", useUnmergedTree = false).assertIsEnabled()
        saveNode.performClick()
        settle()
        if (!saveCalled) {
            saveNode.performTouchInput { click(center) }
            settle()
        }
        assertTrue("点击保存按钮必须触发 onSave 回调", saveCalled)
        val errNodes = composeRule.onAllNodesWithText("请输入标题", useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("校验失败应显示标题错误文案", errNodes.isNotEmpty())
        composeRule.onNodeWithText("请输入标题", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("保存记录", useUnmergedTree = false).assertIsEnabled()
    }

    @Test
    fun settingsRendersAndSuperDialogOpensInsideScaffold() {
        composeRule.setContent {
            GuardPassTheme(darkTheme = true) {
                Box(modifier = Modifier.fillMaxSize().testTag("shot_root")) {
                    AppScaffold(selectedRoute = AppRoute.Settings.path, onRouteSelected = {}) { padding ->
                        SettingsContent(
                            config = SettingsViewModel.WebDavConfig(
                                serverUrl = "https://dav.guardpass.example",
                                username = "sync_user",
                                password = "dav-secret"
                            ),
                            connectionStatus = SettingsViewModel.StatusMessage("connection_success", true),
                            syncStatus = SettingsViewModel.StatusMessage("upload_success", true, "18"),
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
        }
        settle()
        composeRule.onNodeWithText("连接成功", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("主题模式", useUnmergedTree = true).assertIsDisplayed()
        val beforeDialog = capturePng("settings-dark")

        composeRule.onAllNodes(hasScrollAction(), useUnmergedTree = false).fetchSemanticsNodes().size
            .let { scrollCount -> println("SCROLL_CONTAINERS count=$scrollCount") }
        composeRule.onAllNodes(hasScrollAction(), useUnmergedTree = false)[0]
            .performScrollToNode(hasText("导出备份"))
        settle()
        composeRule.onNodeWithText("导出备份", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("导出备份", useUnmergedTree = true).performTouchInput { click(center) }
        settle()
        composeRule.onNodeWithText("导出加密备份", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("确认密码", useUnmergedTree = true).assertIsDisplayed()
        val withDialog = capturePng("settings-dialog-dark")
        val beforeLum = lum(beforeDialog.getPixel(8, 8))
        val afterLum = lum(withDialog.getPixel(8, 8))
        println("DIALOG_DIM_PROBE cornerBefore=$beforeLum cornerAfter=$afterLum")
        assertTrue("弹窗打开后全屏遮罩压暗应生效: before=$beforeLum after=$afterLum", afterLum < beforeLum - 2.0)
    }

    @Test
    fun categoryScreenOpensSuperDialog() {
        composeRule.setContent {
            GuardPassTheme(darkTheme = false) {
                AppScaffold(selectedRoute = AppRoute.Categories.path, onRouteSelected = {}) { padding ->
                    CategoryContent(
                        categories = sampleCategories(),
                        counts = mapOf(11L to 2, 12L to 1, 13L to 0),
                        notice = null,
                        noticeIsError = false,
                        contentPadding = padding,
                        onAddCategory = {},
                        onUpdateCategory = { _, _ -> },
                        onDeleteCategory = {},
                        onDismissNotice = {}
                    )
                }
            }
        }
        settle()
        composeRule.onNodeWithText("新建分类", useUnmergedTree = false).performClick()
        settle()
        val matches = composeRule.onAllNodesWithText("新建分类", useUnmergedTree = true).fetchSemanticsNodes()
        assertEquals("弹窗打开后应同时存在入口按钮与弹窗标题两个「新建分类」节点", 2, matches.size)
        composeRule.onNodeWithText("分类名称", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun searchEmptyStateRecoversAndThemeModePersists() {
        var cleared = false
        composeRule.setContent {
            GuardPassTheme(darkTheme = false) {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    SearchContent(
                        state = SearchUiState(query = "不存在的账号", results = emptyList(), isLoading = false),
                        onQueryChange = { if (it.isEmpty()) cleared = true },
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
        settle()
        composeRule.onNodeWithText("没有找到匹配记录", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("清除搜索", useUnmergedTree = false).performClick()
        assertTrue("清除搜索按钮应回调空查询", cleared)

        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        GuardPassThemeSettings.setMode(app, GuardPassThemeSettings.MODE_DARK)
        val prefs = app.getSharedPreferences("guardpass_ui_prefs", android.content.Context.MODE_PRIVATE)
        assertEquals(GuardPassThemeSettings.MODE_DARK, prefs.getString("theme_mode", null))
        GuardPassThemeSettings.setMode(app, GuardPassThemeSettings.MODE_SYSTEM)
    }

    @Test
    fun narrow320dpWidthSmokeDoesNotCrash() {
        composeRule.setContent {
            GuardPassTheme(darkTheme = false) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Box(modifier = Modifier.requiredSize(320.dp, 780.dp)) {
                        AppScaffold(selectedRoute = AppRoute.Vault.path, onRouteSelected = {}) { padding ->
                            VaultContent(
                                state = sampleVaultState(),
                                actionError = "测试错误提示",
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
            }
        }
        settle()
        composeRule.onNodeWithText("设置", useUnmergedTree = true).assertIsDisplayed()
        assertTrue(
            "列表中复制按钮应正常挂载",
            composeRule.onAllNodesWithContentDescription("复制密码", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test
    fun layoutClickableBoundsAndSemanticsAudit() {
        var page by mutableStateOf(0)
        composeRule.setContent {
            GuardPassTheme(darkTheme = false) {
                Box(modifier = Modifier.fillMaxSize().testTag("audit_root")) {
                    when (page) {
                        0 -> AppScaffold(selectedRoute = AppRoute.Vault.path, onRouteSelected = {}) { padding ->
                            VaultContent(
                                state = sampleVaultState(), actionError = null, contentPadding = padding,
                                screenTitle = "密码库", onOpenSearch = {}, onOpenEditor = {}, onSelectCategory = {},
                                onToggleFavorite = {}, onCopyUsername = {}, onCopySecret = {}, onClearActionError = {}
                            )
                        }
                        1 -> Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            topBar = { SmallTopAppBar(title = "编辑记录") }
                        ) { padding ->
                            EntryEditorContent(
                                state = EntryFormState(isLoading = false),
                                categories = sampleCategories(),
                                onSetType = {}, onTitleChange = {}, onUsernameChange = {}, onSecretChange = {},
                                onUrlChange = {}, onNotesChange = {}, onCategoryChange = {}, onSave = {},
                                onCopySecret = {}, contentPadding = padding
                            )
                        }
                        else -> AppScaffold(selectedRoute = AppRoute.Settings.path, onRouteSelected = {}) { padding ->
                            SettingsContent(
                                config = SettingsViewModel.WebDavConfig(),
                                connectionStatus = null, syncStatus = null, backupState = BackupUiState(),
                                biometricAvailable = true, initialBiometricEnabled = false,
                                themeMode = GuardPassThemeSettings.MODE_SYSTEM, onThemeModeChange = {},
                                onBiometricChange = {}, onSaveConfig = {}, onTestConnection = {},
                                onUploadBackup = {}, onDownloadRestore = {}, onExportBackup = {},
                                onRestoreFile = { _, _ -> }, pendingImportContent = null,
                                onClearPendingImport = {}, onImportFileClick = {}, contentPadding = padding
                            )
                        }
                    }
                }
            }
        }
        val names = listOf("vault", "editor", "settings")
        val report = StringBuilder("GuardPass clickable layout audit (393x852dp)\n")
        for (p in 0..2) {
            composeRule.runOnIdle { page = p }
            settleAnimations()
            val root = composeRule.onNodeWithTag("audit_root").fetchSemanticsNode()
            val rw = root.boundsInRoot.width
            val density = composeRule.activity.resources.displayMetrics.density
            val nodes = composeRule.onAllNodes(hasClickAction(), useUnmergedTree = false).fetchSemanticsNodes()
            val overflow = mutableListOf<String>()
            val small = mutableListOf<String>()
            report.append("== ${names[p]}: rootW=${rw / density}dp, clickable=${nodes.size} ==\n")
            for (n in nodes) {
                val coords = n.layoutInfo.coordinates
                val tl = coords.localToRoot(androidx.compose.ui.geometry.Offset.Zero)
                val w0 = n.size.width.toFloat()
                val h0 = n.size.height.toFloat()
                val b = androidx.compose.ui.geometry.Rect(tl, androidx.compose.ui.geometry.Size(w0, h0))
                if (b.width <= 0f || b.height <= 0f) continue
                val wdp = b.width / density
                val hdp = b.height / density
                val descList: List<String>? = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) { null }
                val textList: List<androidx.compose.ui.text.AnnotatedString>? = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.Text) { null }
                val desc = descList?.joinToString("") ?: textList?.joinToString(" ") { it.text } ?: "(no-label)"
                if (n.boundsInRoot.left < -2f || n.boundsInRoot.right > rw + 2f) overflow.add("$desc left=${b.left} right=${b.right}")
                if (wdp < 44f || hdp < 44f) small.add("$desc [${"%.1f".format(wdp)}x${"%.1f".format(hdp)}dp]")
                report.append("  $desc: ${"%.1f".format(wdp)}x${"%.1f".format(hdp)}dp at (${"%.1f".format(b.left / density)},${"%.1f".format(b.top / density)})\n")
            }
            report.append("  horizontalOverflow=${overflow.size}: $overflow\n")
            report.append("  under44dp=${small.size}: $small\n")
            assertTrue("${names[p]} 可点击节点横向越界: $overflow", overflow.isEmpty())
        }
        File(auditRootDir(), "guardpass-layout-audit.txt").writeText(report.toString(), Charsets.UTF_8)
    }
}
