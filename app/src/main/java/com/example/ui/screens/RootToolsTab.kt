package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberBoost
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
fun RootToolsTab(
    state: RootBoxUiState,
    onToggleRoot: (Boolean) -> Unit,
    onToggleModule: (String, Boolean) -> Unit,
    onUpdateDisplay: (Int, Int) -> Unit,
    onRunCommand: (String) -> Unit
) {
    var commandInput by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Master Root Switch Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        1.dp,
                        if (state.isRootEnabled) MatrixEmerald.copy(alpha = 0.6f) else CoralAlert.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (state.isRootEnabled) MatrixEmerald else CoralAlert,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (state.isRootEnabled) "Root พร้อมใช้งาน (Magisk v27)" else "ปิดสิทธิ์ Root ชั่วคราว",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (state.isRootEnabled) MatrixEmerald else CoralAlert
                                )
                                Text(
                                    text = "${state.telemetry.androidVersion} • su uid=0",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = state.isRootEnabled,
                            onCheckedChange = onToggleRoot,
                            modifier = Modifier.testTag("master_root_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = MatrixEmerald
                            )
                        )
                    }
                }
            }

            // Telemetry Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryMiniCard(
                        title = "FPS สด",
                        value = "${state.telemetry.fps} Hz",
                        accent = MatrixEmerald,
                        icon = Icons.Default.Speed,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMiniCard(
                        title = "CPU / อุณหภูมิ",
                        value = "${state.telemetry.cpuPercent}% • ${state.telemetry.tempCelsius}°C",
                        accent = ElectricCyan,
                        icon = Icons.Default.Memory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Virtual Display & FPS Config
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ตั้งค่าหน้าจอจำลอง (DPI & Refresh Rate)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(360, 420, 480).forEach { dpi ->
                                FilterChip(
                                    selected = state.telemetry.dpi == dpi,
                                    onClick = { onUpdateDisplay(dpi, state.telemetry.targetFps) },
                                    label = { Text("$dpi DPI") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = ElectricCyan
                                    )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60, 90, 120).forEach { fps ->
                                FilterChip(
                                    selected = state.telemetry.targetFps == fps,
                                    onClick = { onUpdateDisplay(state.telemetry.dpi, fps) },
                                    label = { Text("$fps FPS") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MatrixEmerald.copy(alpha = 0.2f),
                                        selectedLabelColor = MatrixEmerald
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Magisk Modules Section
            item {
                Text(
                    text = "โมดูล Magisk สำหรับเกม (${state.rootModules.count { it.enabled }} เปิดอยู่)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            items(state.rootModules, key = { it.id }) { mod ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(mod.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Surface(
                                    color = ElevatedCard,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = mod.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberBoost,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(mod.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        Switch(
                            checked = mod.enabled,
                            onCheckedChange = { onToggleModule(mod.id, it) },
                            modifier = Modifier.testTag("module_switch_${mod.id}"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = MatrixEmerald
                            )
                        )
                    }
                }
            }

            // Interactive Root Terminal
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = TerminalBg),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MatrixEmerald.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = MatrixEmerald, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Root Shell Terminal (uid=0)", style = MaterialTheme.typography.titleMedium, color = MatrixEmerald)
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("su", "id", "magisk -v", "pm list packages", "fps-boost", "clear")) { quickCmd ->
                                FilledTonalButton(
                                    onClick = { onRunCommand(quickCmd) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("quick_cmd_$quickCmd")
                                ) {
                                    Text(quickCmd, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianBg)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            state.terminalLines.takeLast(12).forEach { line ->
                                val color = when {
                                    line.isError -> CoralAlert
                                    line.isSuccess -> MatrixEmerald
                                    line.isCommand -> ElectricCyan
                                    else -> TextPrimary
                                }
                                Text(line.text, style = MaterialTheme.typography.labelSmall, color = color)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = commandInput,
                                onValueChange = { commandInput = it },
                                placeholder = { Text("พิมพ์คำสั่ง เช่น su, id, help...", color = TextMuted) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("terminal_input"),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        onRunCommand(commandInput)
                                        commandInput = ""
                                    }
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MatrixEmerald,
                                    unfocusedBorderColor = CardBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )
                            IconButton(
                                onClick = {
                                    onRunCommand(commandInput)
                                    commandInput = ""
                                },
                                modifier = Modifier.testTag("terminal_send_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "รันคำสั่ง", tint = MatrixEmerald)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryMiniCard(
    title: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(value, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
        }
    }
}
