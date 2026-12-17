package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.VmTab
import com.example.ui.theme.AmberBoost
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.MatrixEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.RootBoxUiState

@Composable
fun InstallGuideTab(
    state: RootBoxUiState,
    onToggleChecklist: (String, Boolean) -> Unit,
    onNavigateTab: (VmTab) -> Unit,
    onPickApkClick: () -> Unit
) {
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MatrixEmerald.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "วิธีติดตั้งและลงเกมแบบง่ายที่สุด",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MatrixEmerald
                        )
                        Text(
                            text = "ทำตาม 3 วิธีด้านล่างนี้ ไม่ต้องใช้คอมพิวเตอร์ ไม่ต้องแฟลชรอม เครื่องจริงไม่หมดประกัน",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Method 1: One-tap VM games
            item {
                GuideStepCard(
                    stepNumber = "วิธีที่ 1",
                    title = "ลงเกมเล่นในหน้าจอจำลองทันที (1 คลิก)",
                    accent = MatrixEmerald,
                    icon = Icons.Default.SportsEsports,
                    steps = listOf(
                        "1. แตะที่แท็บ 'คลังเกม' ด้านล่าง",
                        "2. เลือกเกมที่ต้องการแล้วกด 'ติดตั้งลงหน้าจอจำลอง'",
                        "3. กลับมาที่ 'หน้าจอจำลอง' แล้วแตะไอคอนเกมเพื่อเล่นได้เลย (รองรับโมดูล 120 FPS)"
                    ),
                    actionLabel = "ไปหน้าคลังเกมเลย",
                    onAction = { onNavigateTab(VmTab.GAME_STORE) },
                    testTag = "guide_go_store_btn"
                )
            }

            // Method 2: Import APK
            item {
                GuideStepCard(
                    stepNumber = "วิธีที่ 2",
                    title = "นำเข้าไฟล์เกม .APK จากเครื่องมือถือ",
                    accent = ElectricCyan,
                    icon = Icons.Default.FolderOpen,
                    steps = listOf(
                        "1. ดาวน์โหลดไฟล์เกม .apk เก็บไว้ในโฟลเดอร์ Download",
                        "2. กดปุ่ม 'เลือกไฟล์ .APK' ด้านล่างเพื่อเพิ่มเข้าหน้าจอจำลอง",
                        "3. หากต้องการติดตั้งลงเครื่องจริงด้วย ให้เปิดการตั้งค่า 'ติดตั้งแอปที่ไม่รู้จัก' ใน Android Settings"
                    ),
                    actionLabel = "เลือกไฟล์ .APK เข้าเครื่องจำลอง",
                    onAction = onPickApkClick,
                    secondaryLabel = "เปิดตั้งค่าความปลอดภัย Android",
                    onSecondaryAction = {
                        val intent = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }.onFailure {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                    },
                    testTag = "guide_pick_apk_btn"
                )
            }

            // Method 3: Install RootBox APK on real phone
            item {
                GuideStepCard(
                    stepNumber = "วิธีที่ 3",
                    title = "ติดตั้งแอป RootBox ลงมือถือจริง",
                    accent = AmberBoost,
                    icon = Icons.Default.PhoneAndroid,
                    steps = listOf(
                        "1. กดปุ่มดาวน์โหลด/ส่งออก APK จากเมนูด้านบนขวาของ AI Studio",
                        "2. ส่งไฟล์ RootBox.apk เข้ามือถือ Android แล้วเปิดด้วยแอป 'ไฟล์ (Files)'",
                        "3. แตะไฟล์ .apk -> กด 'อนุญาตจากแหล่งที่มานี้' -> กด 'ติดตั้ง' ก็ใช้งานได้ทันที"
                    ),
                    actionLabel = "ดูหน้าจอจำลองที่ Root แล้ว",
                    onAction = { onNavigateTab(VmTab.VIRTUAL_SCREEN) },
                    testTag = "guide_go_vm_btn"
                )
            }

            // Interactive Checklist
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "เช็กลิสต์เริ่มต้น (${state.checklistSteps.count { it.isDone }}/${state.checklistSteps.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            items(state.checklistSteps, key = { it.id }) { step ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (step.isDone) MatrixEmerald.copy(alpha = 0.5f) else CardBorder
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onToggleChecklist(step.id, !step.isDone) }
                        .testTag("checklist_${step.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (step.isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (step.isDone) MatrixEmerald else TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (step.isDone) MatrixEmerald else TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = step.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Quick FAQ
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.HelpOutline, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("คำถามที่พบบ่อย", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                        }
                        Text(
                            text = "• เครื่องจริงต้อง Root ไหม? ไม่ต้อง! หน้าจอจำลอง RootBox จำลองสิทธิ์ Root (Magisk v27) แยกเป็น Sandbox อิสระ ปลอดภัย 100%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "• เพิ่มความเร็วเกมอย่างไร? เปิดโมดูล 120Hz FPS Unlocker และ Adreno GPU Overclock ในแท็บ 'เครื่องมือ Root'",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideStepCard(
    stepNumber: String,
    title: String,
    accent: Color,
    icon: ImageVector,
    steps: List<String>,
    actionLabel: String,
    onAction: () -> Unit,
    secondaryLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    testTag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp)
                    )
                }
                Column {
                    Text(stepNumber, style = MaterialTheme.typography.labelSmall, color = accent)
                    Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                steps.forEach { line ->
                    Text(line, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }

            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(actionLabel, color = ObsidianBg, fontWeight = FontWeight.Bold)
            }

            if (secondaryLabel != null && onSecondaryAction != null) {
                OutlinedButton(
                    onClick = onSecondaryAction,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(secondaryLabel, color = TextPrimary)
                }
            }
        }
    }
}
