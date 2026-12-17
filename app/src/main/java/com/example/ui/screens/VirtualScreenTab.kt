package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VirtualApp
import com.example.data.VirtualAppType
import com.example.data.VmTab
import com.example.ui.games.CyberSnakeGame
import com.example.ui.games.NeonBrickGame
import com.example.ui.games.SpaceDodgeGame
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.BezelFrame
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.MatrixEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TerminalBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.RootBoxUiState

@Composable
fun VirtualScreenTab(
    state: RootBoxUiState,
    onOpenApp: (VirtualApp) -> Unit,
    onVmBack: () -> Unit,
    onVmHome: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onNavigateTab: (VmTab) -> Unit,
    onPickApkClick: () -> Unit,
    onToggleRoot: (Boolean) -> Unit,
    onToggleModule: (String, Boolean) -> Unit,
    onRunCommand: (String) -> Unit,
    onScoreUpdated: (String, Int) -> Unit,
    onUninstallApp: (String) -> Unit
) {
    if (state.activeVmApp != null || state.isFullscreenVm) {
        BackHandler { onVmBack() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (state.isFullscreenVm) 6.dp else 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!state.isFullscreenVm) {
            // Top Status Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (state.isRootEnabled) MatrixEmerald.copy(alpha = 0.16f) else CoralAlert.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (state.isRootEnabled) MatrixEmerald.copy(alpha = 0.5f) else CoralAlert.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Root status",
                                tint = if (state.isRootEnabled) MatrixEmerald else CoralAlert,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (state.isRootEnabled) "ROOTED • UID=0" else "UNROOTED",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state.isRootEnabled) MatrixEmerald else CoralAlert
                            )
                        }
                    }

                    Surface(
                        color = ElevatedCard,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${state.telemetry.fps} FPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.testTag("toggle_fullscreen_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "ขยายหน้าจอจำลองเต็มจอ",
                        tint = TextPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Virtual Rooted Phone Frame
        Box(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(if (state.isFullscreenVm) 18.dp else 28.dp))
                .background(BezelFrame)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            if (state.isRootEnabled) MatrixEmerald.copy(alpha = 0.7f) else CardBorder,
                            ElectricCyan.copy(alpha = 0.5f)
                        )
                    ),
                    shape = RoundedCornerShape(if (state.isFullscreenVm) 18.dp else 28.dp)
                )
                .padding(if (state.isFullscreenVm) 4.dp else 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(if (state.isFullscreenVm) 14.dp else 22.dp))
                    .background(ObsidianBg)
            ) {
                // Virtual Phone Status Bar
                VirtualPhoneStatusBar(
                    state = state,
                    onExitFullscreen = if (state.isFullscreenVm) onToggleFullscreen else null
                )

                // Virtual Phone Viewport (Desktop or Active App/Game)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = state.activeVmApp,
                        label = "vm_screen_content"
                    ) { activeApp ->
                        if (activeApp == null) {
                            VirtualDesktopScreen(
                                state = state,
                                onOpenApp = onOpenApp,
                                onGoToStore = { onNavigateTab(VmTab.GAME_STORE) },
                                onPickApk = onPickApkClick
                            )
                        } else {
                            VirtualRunningAppScreen(
                                app = activeApp,
                                state = state,
                                onCloseApp = onVmHome,
                                onToggleRoot = onToggleRoot,
                                onToggleModule = onToggleModule,
                                onRunCommand = onRunCommand,
                                onScoreUpdated = onScoreUpdated,
                                onUninstallApp = onUninstallApp
                            )
                        }
                    }
                }

                // Virtual Phone Navigation Bar (Back | Home | Modules)
                VirtualPhoneNavBar(
                    onBack = onVmBack,
                    onHome = onVmHome,
                    onModules = { onNavigateTab(VmTab.ROOT_TOOLS) }
                )
            }
        }

        if (!state.isFullscreenVm) {
            Spacer(modifier = Modifier.height(10.dp))
            // Quick Action Row under Virtual Screen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { onNavigateTab(VmTab.GAME_STORE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_install_games_btn"),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MatrixEmerald.copy(alpha = 0.16f),
                        contentColor = MatrixEmerald
                    )
                ) {
                    Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ลงเกมเพิ่ม", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                FilledTonalButton(
                    onClick = onPickApkClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_import_apk_btn"),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = ElectricCyan.copy(alpha = 0.15f),
                        contentColor = ElectricCyan
                    )
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("นำเข้า .APK", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun VirtualPhoneStatusBar(
    state: RootBoxUiState,
    onExitFullscreen: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF060A12))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "VM-OS 14",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (state.isRootEnabled) MatrixEmerald else AmberBoost)
            )
            Text(
                text = if (state.isRootEnabled) "#su" else "std",
                style = MaterialTheme.typography.labelSmall,
                color = if (state.isRootEnabled) MatrixEmerald else TextMuted
            )
        }

        // Punch hole camera dot
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(Color(0xFF182235))
        )

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "5G",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan
            )
            Icon(
                imageVector = Icons.Default.BatteryFull,
                contentDescription = null,
                tint = MatrixEmerald,
                modifier = Modifier.size(15.dp)
            )
            if (onExitFullscreen != null) {
                IconButton(
                    onClick = onExitFullscreen,
                    modifier = Modifier.testTag("exit_fullscreen_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.FullscreenExit,
                        contentDescription = "ออกจากโหมดเต็มจอ",
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VirtualDesktopScreen(
    state: RootBoxUiState,
    onOpenApp: (VirtualApp) -> Unit,
    onGoToStore: () -> Unit,
    onPickApk: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_vm_wallpaper),
            contentDescription = "วอลเปเปอร์หน้าจอจำลอง",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.72f
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.55f),
                            ObsidianBg.copy(alpha = 0.35f),
                            ObsidianBg.copy(alpha = 0.80f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Virtual OS Root Widget
            Surface(
                color = CarbonSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (state.isRootEnabled) "Root Ready • Magisk v27.0" else "Root Paused • Safe Mode",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (state.isRootEnabled) MatrixEmerald else AmberBoost
                        )
                        Text(
                            text = "CPU ${state.telemetry.cpuPercent}% • RAM ${state.telemetry.ramUsedGb}/${state.telemetry.ramTotalGb} GB • ${state.telemetry.dpi} DPI",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "แอปและเกมบนหน้าจอจำลอง (${state.installedDesktopApps.size})",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Installed Apps & Games Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 84.dp),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.installedDesktopApps, key = { it.id }) { app ->
                    VirtualDesktopIcon(app = app, onClick = { onOpenApp(app) })
                }

                item(key = "add_game_tile") {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onGoToStore)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("desktop_add_game_tile"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ElevatedCard.copy(alpha = 0.85f))
                                .border(1.dp, MatrixEmerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircleOutline,
                                contentDescription = "ลงเกมเพิ่ม",
                                tint = MatrixEmerald,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ลงเกมเพิ่ม",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MatrixEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                item(key = "import_apk_tile") {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onPickApk)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("desktop_import_apk_tile"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ElevatedCard.copy(alpha = 0.85f))
                                .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = "นำเข้า APK",
                                tint = ElectricCyan,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "นำเข้า APK",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualDesktopIcon(
    app: VirtualApp,
    onClick: () -> Unit
) {
    val accent = Color(app.accentHex)
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("vm_icon_${app.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.28f),
                            ElevatedCard.copy(alpha = 0.95f)
                        )
                    )
                )
                .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            when (app.type) {
                VirtualAppType.ROOT_MANAGER -> Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = app.name,
                    tint = accent,
                    modifier = Modifier.size(28.dp)
                )
                VirtualAppType.TERMINAL_APP -> Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = app.name,
                    tint = accent,
                    modifier = Modifier.size(28.dp)
                )
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = app.name,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = app.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        fontSize = 9.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.name,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun VirtualRunningAppScreen(
    app: VirtualApp,
    state: RootBoxUiState,
    onCloseApp: () -> Unit,
    onToggleRoot: (Boolean) -> Unit,
    onToggleModule: (String, Boolean) -> Unit,
    onRunCommand: (String) -> Unit,
    onScoreUpdated: (String, Int) -> Unit,
    onUninstallApp: (String) -> Unit
) {
    val context = LocalContext.current
    val rootBoost = state.isRootEnabled && state.rootModules.any { it.id == "mod_score_2x" && it.enabled }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // In-VM App Top Overlay Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ElevatedCard)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(app.accentHex))
                )
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = MatrixEmerald.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "${state.telemetry.fps} FPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MatrixEmerald,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            IconButton(
                onClick = onCloseApp,
                modifier = Modifier.testTag("close_vm_app_btn")
            ) {
                Icon(Icons.Default.Close, contentDescription = "ปิดแอปจำลอง", tint = TextSecondary)
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (app.type) {
                VirtualAppType.BUILTIN_SNAKE -> CyberSnakeGame(
                    bestScore = app.highScore,
                    rootBoostEnabled = rootBoost,
                    onScoreUpdated = { onScoreUpdated(app.id, it) }
                )
                VirtualAppType.BUILTIN_BRICK -> NeonBrickGame(
                    bestScore = app.highScore,
                    rootBoostEnabled = rootBoost,
                    onScoreUpdated = { onScoreUpdated(app.id, it) }
                )
                VirtualAppType.BUILTIN_SPACEDODGE -> SpaceDodgeGame(
                    bestScore = app.highScore,
                    rootShieldEnabled = rootBoost || state.isRootEnabled,
                    onScoreUpdated = { onScoreUpdated(app.id, it) }
                )
                VirtualAppType.ROOT_MANAGER -> InVmMagiskScreen(
                    state = state,
                    onToggleRoot = onToggleRoot,
                    onToggleModule = onToggleModule
                )
                VirtualAppType.TERMINAL_APP -> InVmTerminalView(
                    state = state,
                    onRunCommand = onRunCommand
                )
                VirtualAppType.PLAYSTORE_GAME -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = Color(app.accentHex),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "แพ็กเกจ: ${app.packageName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "เปิดเกมนี้บนเครื่องจริงหรือติดตั้งจาก Google Play Store แล้วใช้งานควบคู่กับการตั้งค่า RootBox ได้ทันที",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = {
                                val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                                if (launchIntent != null) {
                                    context.startActivity(launchIntent)
                                } else {
                                    val marketIntent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://play.google.com/store/apps/details?id=${app.packageName}")
                                    )
                                    runCatching { context.startActivity(marketIntent) }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MatrixEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = ObsidianBg)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("เปิดเกม / ดาวน์โหลดจาก Play Store", color = ObsidianBg, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onUninstallApp(app.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = CoralAlert)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("นำทางลัดออก", color = CoralAlert)
                        }
                    }
                }
                VirtualAppType.IMPORTED_APK -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${app.sizeMb} • ${app.packageName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "นำเข้าไฟล์ .APK เข้าสู่คลังหน้าจอจำลองเรียบร้อยแล้ว แตะด้านล่างเพื่อเปิดดูไฟล์หรือติดตั้งผ่านตัวติดตั้งระบบ Android",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        if (app.apkUriString != null) {
                            Button(
                                onClick = {
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(Uri.parse(app.apkUriString), "application/vnd.android.package-archive")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    runCatching { context.startActivity(viewIntent) }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, tint = ObsidianBg)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("เปิดไฟล์ .APK ด้วยระบบ Android", color = ObsidianBg, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        OutlinedButton(
                            onClick = { onUninstallApp(app.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = CoralAlert)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ลบออกจากหน้าจอจำลอง", color = CoralAlert)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InVmMagiskScreen(
    state: RootBoxUiState,
    onToggleRoot: (Boolean) -> Unit,
    onToggleModule: (String, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Magisk v27.0 (Zygisk)", style = MaterialTheme.typography.titleMedium, color = MatrixEmerald)
                        Text(
                            text = if (state.isRootEnabled) "สิทธิ์ Superuser (uid=0) ทำงานอยู่" else "ปิด Root ชั่วคราว",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = state.isRootEnabled,
                        onCheckedChange = onToggleRoot,
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = MatrixEmerald)
                    )
                }
            }
        }

        items(state.rootModules, key = { it.id }) { mod ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mod.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(mod.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Switch(
                        checked = mod.enabled,
                        onCheckedChange = { onToggleModule(mod.id, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InVmTerminalView(
    state: RootBoxUiState,
    onRunCommand: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TerminalBg)
            .padding(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("su", "id", "magisk -v", "fps-boost").forEach { cmd ->
                FilledTonalButton(
                    onClick = { onRunCommand(cmd) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(cmd, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(state.terminalLines, key = { it.id }) { line ->
                val color = when {
                    line.isError -> CoralAlert
                    line.isSuccess -> MatrixEmerald
                    line.isCommand -> ElectricCyan
                    else -> TextPrimary
                }
                Text(
                    text = line.text,
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
            }
        }
    }
}

@Composable
private fun VirtualPhoneNavBar(
    onBack: () -> Unit,
    onHome: () -> Unit,
    onModules: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF060A12))
            .padding(horizontal = 24.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("vm_nav_back")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "ย้อนกลับในหน้าจอจำลอง",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(
            onClick = onHome,
            modifier = Modifier.testTag("vm_nav_home")
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "หน้าหลักหน้าจอจำลอง",
                tint = MatrixEmerald,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = onModules,
            modifier = Modifier.testTag("vm_nav_modules")
        ) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = "ตั้งค่า Root & FPS",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
