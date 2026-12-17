package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.VmTab
import com.example.ui.screens.GameStoreTab
import com.example.ui.screens.InstallGuideTab
import com.example.ui.screens.RootToolsTab
import com.example.ui.screens.VirtualScreenTab
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.MatrixEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RootBoxTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.RootBoxViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RootBoxTheme {
                RootBoxApp()
            }
        }
    }
}

@Composable
fun RootBoxApp(viewModel: RootBoxViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val apkPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importApkFromUri(uri)
        }
    }

    val openApkPicker: () -> Unit = {
        apkPickerLauncher.launch(arrayOf("application/vnd.android.package-archive", "*/*"))
    }

    LaunchedEffect(state.statusBannerMessage) {
        val msg = state.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    val isCompactWidth = LocalConfiguration.current.screenWidthDp < 600

    if (state.isBooting) {
        VmBootOverlay(
            progress = state.bootProgress,
            statusText = state.bootStatusText,
            onSkip = viewModel::skipBoot
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (isCompactWidth && !state.isFullscreenVm) {
                RootBoxBottomBar(
                    selectedTab = state.selectedTab,
                    onSelectTab = viewModel::selectTab
                )
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isCompactWidth && !state.isFullscreenVm) {
                RootBoxNavigationRail(
                    selectedTab = state.selectedTab,
                    onSelectTab = viewModel::selectTab
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                when (state.selectedTab) {
                    VmTab.VIRTUAL_SCREEN -> VirtualScreenTab(
                        state = state,
                        onOpenApp = viewModel::openAppInVm,
                        onVmBack = viewModel::pressVmBack,
                        onVmHome = viewModel::pressVmHome,
                        onToggleFullscreen = viewModel::toggleFullscreenVm,
                        onNavigateTab = viewModel::selectTab,
                        onPickApkClick = openApkPicker,
                        onToggleRoot = viewModel::setRootEnabled,
                        onToggleModule = viewModel::toggleModule,
                        onRunCommand = viewModel::runTerminalCommand,
                        onScoreUpdated = viewModel::recordHighScore,
                        onUninstallApp = viewModel::uninstallGame
                    )
                    VmTab.GAME_STORE -> GameStoreTab(
                        state = state,
                        onSelectCategory = viewModel::selectStoreCategory,
                        onInstallGame = viewModel::installGame,
                        onOpenGameInVm = viewModel::openAppInVm,
                        onUninstallGame = viewModel::uninstallGame,
                        onPickApkClick = openApkPicker
                    )
                    VmTab.ROOT_TOOLS -> RootToolsTab(
                        state = state,
                        onToggleRoot = viewModel::setRootEnabled,
                        onToggleModule = viewModel::toggleModule,
                        onUpdateDisplay = viewModel::updateDisplaySettings,
                        onRunCommand = viewModel::runTerminalCommand
                    )
                    VmTab.INSTALL_GUIDE -> InstallGuideTab(
                        state = state,
                        onToggleChecklist = viewModel::toggleChecklistStep,
                        onNavigateTab = viewModel::selectTab,
                        onPickApkClick = openApkPicker
                    )
                }
            }
        }
    }
}

@Composable
private fun VmBootOverlay(
    progress: Float,
    statusText: String,
    onSkip: () -> Unit
) {
    AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = MatrixEmerald,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "RootBox VM",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Text(
                text = "Android 14 • Magisk v27.0 Pre-Rooted",
                style = MaterialTheme.typography.labelMedium,
                color = MatrixEmerald
            )
            Spacer(modifier = Modifier.height(24.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = MatrixEmerald,
                trackColor = ElevatedCard
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(18.dp))
            TextButton(onClick = onSkip, modifier = Modifier.testTag("skip_boot_btn")) {
                Text("ข้ามเข้าหน้าจอจำลอง", color = TextMuted)
            }
        }
    }
}

@Composable
private fun RootBoxBottomBar(
    selectedTab: VmTab,
    onSelectTab: (VmTab) -> Unit
) {
    NavigationBar(
        containerColor = CarbonSurface,
        windowInsets = WindowInsets.navigationBars
    ) {
        val items = listOf(
            Triple(VmTab.VIRTUAL_SCREEN, stringResource(R.string.nav_virtual_screen), Icons.Filled.PhoneAndroid to Icons.Outlined.PhoneAndroid),
            Triple(VmTab.GAME_STORE, stringResource(R.string.nav_game_store), Icons.Filled.SportsEsports to Icons.Outlined.SportsEsports),
            Triple(VmTab.ROOT_TOOLS, stringResource(R.string.nav_root_tools), Icons.Filled.Build to Icons.Outlined.Build),
            Triple(VmTab.INSTALL_GUIDE, stringResource(R.string.nav_install_guide), Icons.Filled.MenuBook to Icons.Outlined.MenuBook)
        )

        items.forEach { (tab, label, icons) ->
            val selected = selectedTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_${tab.name}"),
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = { Text(label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MatrixEmerald,
                    selectedTextColor = MatrixEmerald,
                    indicatorColor = MatrixEmerald.copy(alpha = 0.16f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

@Composable
private fun RootBoxNavigationRail(
    selectedTab: VmTab,
    onSelectTab: (VmTab) -> Unit
) {
    NavigationRail(containerColor = CarbonSurface) {
        Spacer(modifier = Modifier.height(16.dp))
        val items = listOf(
            Triple(VmTab.VIRTUAL_SCREEN, stringResource(R.string.nav_virtual_screen), Icons.Filled.PhoneAndroid to Icons.Outlined.PhoneAndroid),
            Triple(VmTab.GAME_STORE, stringResource(R.string.nav_game_store), Icons.Filled.SportsEsports to Icons.Outlined.SportsEsports),
            Triple(VmTab.ROOT_TOOLS, stringResource(R.string.nav_root_tools), Icons.Filled.Build to Icons.Outlined.Build),
            Triple(VmTab.INSTALL_GUIDE, stringResource(R.string.nav_install_guide), Icons.Filled.MenuBook to Icons.Outlined.MenuBook)
        )
        items.forEach { (tab, label, icons) ->
            val selected = selectedTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = { Text(label) }
            )
        }
    }
}
