package com.example.myandroid.ui.category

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myandroid.R
import com.example.myandroid.data.db.entity.Category
import com.example.myandroid.ui.component.InlineStatus
import com.example.myandroid.ui.component.StatusTone
import com.example.myandroid.ui.theme.GuardPassTheme
import com.example.myandroid.util.CategoryIconHelper
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.extra.SuperDialog
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.icons.useful.Delete
import top.yukonga.miuix.kmp.icon.icons.useful.Edit
import top.yukonga.miuix.kmp.icon.icons.useful.New
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun CategoryScreenV2(
    contentPadding: PaddingValues,
    viewModel: CategoryViewModel = viewModel()
) {
    val categories by viewModel.allCategories.observeAsState(emptyList())
    val counts by viewModel.categoryCounts.observeAsState(emptyMap())
    val addResult by viewModel.addResult.observeAsState()
    val editResult by viewModel.editResult.observeAsState()
    val deleteResult by viewModel.deleteResult.observeAsState()
    var notice by remember { mutableStateOf<String?>(null) }
    var noticeIsError by remember { mutableStateOf(false) }

    LaunchedEffect(addResult) {
        addResult?.let {
            noticeIsError = !it
            notice = if (it) "分类已添加" else "分类名称已存在或无效"
        }
    }
    LaunchedEffect(editResult) {
        editResult?.let {
            noticeIsError = !it
            notice = if (it) "分类已更新" else "分类名称已存在或无效"
        }
    }
    LaunchedEffect(deleteResult) {
        deleteResult?.let {
            noticeIsError = !it
            notice = if (it) "分类已删除，记录已变为未分类" else "删除失败"
        }
    }

    CategoryContent(
        categories = categories,
        counts = counts,
        notice = notice,
        noticeIsError = noticeIsError,
        contentPadding = contentPadding,
        onAddCategory = { viewModel.addCategory(it) },
        onUpdateCategory = { category, name -> viewModel.updateCategory(category, name) },
        onDeleteCategory = { viewModel.deleteCategory(it) },
        onDismissNotice = { notice = null }
    )
}

@Composable
fun CategoryContent(
    categories: List<Category>,
    counts: Map<Long, Int>,
    notice: String?,
    noticeIsError: Boolean,
    contentPadding: PaddingValues,
    onAddCategory: (String) -> Unit,
    onUpdateCategory: (Category, String) -> Unit,
    onDeleteCategory: (Category) -> Unit,
    onDismissNotice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showAddDialog = remember { mutableStateOf(false) }
    val showEditDialog = remember { mutableStateOf(false) }
    val showDeleteDialog = remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        TopAppBar(
            title = "分类",
            largeTitle = "分类",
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
                bottom = contentPadding.calculateBottomPadding() + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "category_new_button") {
                Button(
                    onClick = { showAddDialog.value = true },
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    minHeight = 48.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = MiuixIcons.Useful.New,
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "新建分类",
                        color = MiuixTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            if (notice != null) {
                item(key = "category_notice") {
                    InlineStatus(
                        message = notice,
                        tone = if (noticeIsError) StatusTone.Error else StatusTone.Success,
                        actionLabel = "关闭",
                        onAction = onDismissNotice
                    )
                }
            }

            if (categories.isEmpty()) {
                item(key = "category_empty") {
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
                                painter = painterResource(R.drawable.ic_category),
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "还没有分类",
                                style = MiuixTheme.textStyles.title4,
                                color = MiuixTheme.colorScheme.onSurfaceContainer,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                            Text(
                                text = "按工作、社交或银行用途给密码分组",
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onBackgroundVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else {
                items(categories, key = { it.id }) { category ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        insideMargin = PaddingValues(0.dp)
                    ) {
                        BasicComponent(
                            title = category.name.orEmpty(),
                            summary = "${counts[category.id] ?: 0} 条记录",
                            onClick = {
                                editingCategory = category
                                showEditDialog.value = true
                            },
                            leftAction = {
                                Icon(
                                    painter = painterResource(CategoryIconHelper.getIconResource(category.icon)),
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .size(24.dp)
                                )
                            },
                            rightActions = {
                                IconButton(
                                    onClick = {
                                        editingCategory = category
                                        showEditDialog.value = true
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = MiuixIcons.Useful.Edit,
                                        contentDescription = "编辑分类",
                                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        deletingCategory = category
                                        showDeleteDialog.value = true
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = MiuixIcons.Useful.Delete,
                                        contentDescription = "删除分类",
                                        tint = MiuixTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    CategoryNameDialog(
        show = showAddDialog,
        title = "新建分类",
        initialValue = "",
        onConfirm = onAddCategory
    )

    CategoryNameDialog(
        show = showEditDialog,
        title = "编辑分类",
        initialValue = editingCategory?.name.orEmpty(),
        onConfirm = { newName ->
            editingCategory?.let { onUpdateCategory(it, newName) }
        }
    )

    SuperDialog(
        show = showDeleteDialog,
        backgroundColor = MiuixTheme.colorScheme.surfaceContainer,
        title = "删除分类？",
        summary = "分类「${deletingCategory?.name.orEmpty()}」将被删除。分类下的密码记录不会被删除，会变为未分类。",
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
                    deletingCategory?.let(onDeleteCategory)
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

@Composable
private fun CategoryNameDialog(
    show: MutableState<Boolean>,
    title: String,
    initialValue: String,
    onConfirm: (String) -> Unit
) {
    var value by remember { mutableStateOf(initialValue) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(show.value, title, initialValue) {
        if (show.value) {
            value = initialValue
            error = null
        }
    }

    val submit = {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) {
            error = "请输入分类名称"
        } else {
            show.value = false
            onConfirm(trimmed)
        }
    }

    SuperDialog(
        show = show,
        backgroundColor = MiuixTheme.colorScheme.surfaceContainer,
        title = title,
        onDismissRequest = { show.value = false }
    ) {
        TextField(
            value = value,
            onValueChange = {
                value = it
                error = null
            },
            label = "分类名称",
            singleLine = true,
            borderColor = if (error != null) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        if (error != null) {
            Text(
                text = error.orEmpty(),
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.error,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                text = "取消",
                onClick = { show.value = false },
                modifier = Modifier.weight(1f),
                minHeight = 48.dp
            )
            TextButton(
                text = "保存",
                onClick = submit,
                modifier = Modifier.weight(1f),
                minHeight = 48.dp,
                colors = ButtonDefaults.textButtonColorsPrimary()
            )
        }
    }
}

@Preview(name = "Category Light", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun CategoryLightPreview() {
    GuardPassTheme(darkTheme = false) {
        top.yukonga.miuix.kmp.basic.Scaffold { padding ->
            CategoryContent(
                categories = listOf(
                    Category().apply { id = 1L; name = "工作" },
                    Category().apply { id = 2L; name = "社交" }
                ),
                counts = mapOf(1L to 5, 2L to 8),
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

@Preview(name = "Category Dark", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun CategoryDarkPreview() {
    GuardPassTheme(darkTheme = true) {
        top.yukonga.miuix.kmp.basic.Scaffold { padding ->
            CategoryContent(
                categories = listOf(Category().apply { id = 1L; name = "工作" }),
                counts = mapOf(1L to 5),
                notice = "分类已添加",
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
