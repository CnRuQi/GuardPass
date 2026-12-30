package com.example.myandroid.ui.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.example.myandroid.R
import com.example.myandroid.ui.AppRoute
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.icons.useful.Like
import top.yukonga.miuix.kmp.icon.icons.useful.NavigatorSwitch
import top.yukonga.miuix.kmp.icon.icons.useful.Settings
import top.yukonga.miuix.kmp.theme.MiuixTheme

val LocalGuardPassSnackbar = staticCompositionLocalOf<SnackbarHostState?> { null }

private data class GuardPassNavTab(
    val route: String,
    val label: String
)

private val guardPassTabs = listOf(
    GuardPassNavTab(AppRoute.Vault.path, "密码库"),
    GuardPassNavTab(AppRoute.Favorites.path, "收藏"),
    GuardPassNavTab(AppRoute.Categories.path, "分类"),
    GuardPassNavTab(AppRoute.Settings.path, "设置")
)

@Composable
fun AppScaffold(
    selectedRoute: String,
    onRouteSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable (PaddingValues) -> Unit
) {
    val selectedIndex = guardPassTabs.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
    val categoryIcon = ImageVector.vectorResource(id = R.drawable.ic_category)
    val items = listOf(
        NavigationItem(guardPassTabs[0].label, MiuixIcons.Useful.NavigatorSwitch),
        NavigationItem(guardPassTabs[1].label, MiuixIcons.Useful.Like),
        NavigationItem(guardPassTabs[2].label, categoryIcon),
        NavigationItem(guardPassTabs[3].label, MiuixIcons.Useful.Settings)
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MiuixTheme.colorScheme.surface,
        bottomBar = {
            NavigationBar(
                items = items,
                selected = selectedIndex,
                onClick = { index -> onRouteSelected(guardPassTabs[index].route) },
                color = MiuixTheme.colorScheme.surfaceContainer,
                showDivider = true
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { padding ->
        CompositionLocalProvider(LocalGuardPassSnackbar provides snackbarHostState) {
            content(padding)
        }
    }
}
