package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StoreCategory
import com.example.data.VirtualApp
import com.example.data.VirtualAppType
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.MatrixEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.RootBoxUiState

@Composable
fun GameStoreTab(
    state: RootBoxUiState,
    onSelectCategory: (StoreCategory) -> Unit,
    onInstallGame: (String) -> Unit,
    onOpenGameInVm: (VirtualApp) -> Unit,
    onUninstallGame: (String) -> Unit,
    onPickApkClick: () -> Unit
) {
    val storeApps = state.allApps.filter { !it.isSystemApp }
    val filteredApps = when (state.selectedStoreCategory) {
        StoreCategory.ALL -> storeApps
        StoreCategory.PLAYABLE_VM -> storeApps.filter {
            it.type == VirtualAppType.BUILTIN_SNAKE ||
                it.type == VirtualAppType.BUILTIN_BRICK ||
                it.type == VirtualAppType.BUILTIN_SPACEDODGE
        }
        StoreCategory.IMPORTED -> storeApps.filter { it.type == VirtualAppType.IMPORTED_APK }
        StoreCategory.POPULAR_STORE -> storeApps.filter { it.type == VirtualAppType.PLAYSTORE_GAME }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_store_banner),
                        contentDescription = "คลังเกมหน้าจอจำลอง",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianBg.copy(alpha = 0.92f),
                                        ObsidianBg.copy(alpha = 0.45f)
                                    )
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = MatrixEmerald.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "VM GAME HUB • 120 FPS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MatrixEmerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "ลงเกมในหน้าจอจำลอง",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "ติดตั้งเกมเล่นใน VM ได้ทันที หรือนำเข้าไฟล์ .APK จากมือถือ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Import Local .APK Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "มีไฟล์เกม .APK ในเครื่องอยู่แล้ว?",
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricCyan
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "เลือกไฟล์ .apk จากโฟลเดอร์ Download เพื่อนำเข้าหน้าจอจำลอง",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onPickApkClick,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                            modifier = Modifier.testTag("store_import_apk_btn")
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("เลือก .APK", color = ObsidianBg, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StoreCategory.entries) { cat ->
                        val selected = state.selectedStoreCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MatrixEmerald.copy(alpha = 0.2f),
                                selectedLabelColor = MatrixEmerald
                            ),
                            modifier = Modifier.testTag("category_chip_${cat.name}")
                        )
                    }
                }
            }

            if (filteredApps.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "ยังไม่มีไฟล์ .APK ที่นำเข้า",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "กดปุ่ม 'เลือก .APK' ด้านบนเพื่อเพิ่มไฟล์เกมเข้าหน้าจอจำลอง",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredApps, key = { it.id }) { app ->
                    GameStoreItemCard(
                        app = app,
                        onInstall = { onInstallGame(app.id) },
                        onOpen = { onOpenGameInVm(app) },
                        onUninstall = { onUninstallGame(app.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GameStoreItemCard(
    app: VirtualApp,
    onInstall: () -> Unit,
    onOpen: () -> Unit,
    onUninstall: () -> Unit
) {
    val accent = Color(app.accentHex)
    Card(
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (app.isInstalled) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "ติดตั้งแล้ว",
                                tint = MatrixEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = app.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${app.version} • ${app.sizeMb}" +
                            if (app.highScore > 0) " • สถิติสูงสุด ${app.highScore}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberBoost
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (app.isInstalling) {
                Column {
                    LinearProgressIndicator(
                        progress = { app.installProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MatrixEmerald,
                        trackColor = ElevatedCard
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "กำลังติดตั้งลง /data/app... ${(app.installProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MatrixEmerald
                    )
                }
            } else if (app.isInstalled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpen,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_game_${app.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = MatrixEmerald)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = ObsidianBg)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("เปิดเล่นในหน้าจอจำลอง", color = ObsidianBg, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onUninstall,
                        modifier = Modifier.testTag("uninstall_game_${app.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "ถอนการติดตั้ง",
                            tint = CoralAlert
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onInstall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("install_game_${app.id}"),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = accent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ติดตั้งลงหน้าจอจำลอง", color = accent, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
