package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChecklistStep
import com.example.data.PersistedVmState
import com.example.data.RootModule
import com.example.data.StoreCategory
import com.example.data.TerminalLine
import com.example.data.VirtualApp
import com.example.data.VirtualAppType
import com.example.data.VmRepository
import com.example.data.VmTab
import com.example.data.VmTelemetry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class RootBoxUiState(
    val selectedTab: VmTab = VmTab.VIRTUAL_SCREEN,
    val selectedStoreCategory: StoreCategory = StoreCategory.ALL,
    val isBooting: Boolean = true,
    val bootProgress: Float = 0f,
    val bootStatusText: String = "กำลังเปิด Kernel Linux 6.1-android14...",
    val isRootEnabled: Boolean = true,
    val isFullscreenVm: Boolean = false,
    val activeVmApp: VirtualApp? = null,
    val allApps: List<VirtualApp> = emptyList(),
    val installedDesktopApps: List<VirtualApp> = emptyList(),
    val rootModules: List<RootModule> = emptyList(),
    val terminalLines: List<TerminalLine> = emptyList(),
    val checklistSteps: List<ChecklistStep> = emptyList(),
    val telemetry: VmTelemetry = VmTelemetry(),
    val statusBannerMessage: String? = null
)

class RootBoxViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VmRepository(application.applicationContext)

    private val _selectedTab = MutableStateFlow(VmTab.VIRTUAL_SCREEN)
    private val _selectedCategory = MutableStateFlow(StoreCategory.ALL)
    private val _isBooting = MutableStateFlow(true)
    private val _bootProgress = MutableStateFlow(0f)
    private val _bootStatus = MutableStateFlow("กำลังเริ่มระบบ Virtual Android 14...")
    private val _isFullscreenVm = MutableStateFlow(false)
    private val _activeVmAppId = MutableStateFlow<String?>(null)
    private val _installingProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    private val _telemetry = MutableStateFlow(VmTelemetry())
    private val _bannerMessage = MutableStateFlow<String?>(null)
    private val _terminalLines = MutableStateFlow(
        listOf(
            TerminalLine(1L, "RootBox Virtual Shell [Android 14 / ARM64]", isSuccess = true),
            TerminalLine(2L, "uid=0(root) gid=0(root) context=u:r:magisk:s0", isSuccess = true),
            TerminalLine(3L, "พิมพ์ 'help' เพื่อดูคำสั่ง Root ที่ใช้งานได้", isCommand = false)
        )
    )

    private val catalogApps = listOf(
        VirtualApp(
            id = "sys_magisk",
            name = "MagiskSU",
            subtitle = "จัดการสิทธิ์ Root & โมดูล",
            packageName = "com.topjohnwu.magisk",
            version = "v27.0",
            sizeMb = "12 MB",
            type = VirtualAppType.ROOT_MANAGER,
            isSystemApp = true,
            accentHex = 0xFF00E676,
            badgeText = "#"
        ),
        VirtualApp(
            id = "sys_terminal",
            name = "Root Terminal",
            subtitle = "รันคำสั่ง Shell (uid=0)",
            packageName = "com.rootbox.terminal",
            version = "2.4",
            sizeMb = "6 MB",
            type = VirtualAppType.TERMINAL_APP,
            isSystemApp = true,
            accentHex = 0xFF00E5FF,
            badgeText = ">_"
        ),
        VirtualApp(
            id = "game_snake",
            name = "Cyber Snake X",
            subtitle = "เกมงูนีออน • รองรับ Root Boost 2x",
            packageName = "com.rootbox.games.cybersnake",
            version = "1.8.0",
            sizeMb = "18 MB",
            type = VirtualAppType.BUILTIN_SNAKE,
            accentHex = 0xFF00E676,
            badgeText = "SNK"
        ),
        VirtualApp(
            id = "game_brick",
            name = "Neon Brick 120",
            subtitle = "ทำลายบล็อกความเร็วสูง 120Hz",
            packageName = "com.rootbox.games.neonbrick",
            version = "2.1.0",
            sizeMb = "24 MB",
            type = VirtualAppType.BUILTIN_BRICK,
            accentHex = 0xFF00E5FF,
            badgeText = "BRK"
        ),
        VirtualApp(
            id = "game_space",
            name = "Space Dodge VM",
            subtitle = "ขับยานหลบอุกกาบาต + โล่ Root",
            packageName = "com.rootbox.games.spacedodge",
            version = "3.0.2",
            sizeMb = "31 MB",
            type = VirtualAppType.BUILTIN_SPACEDODGE,
            accentHex = 0xFFFFB300,
            badgeText = "SPC"
        ),
        VirtualApp(
            id = "store_pubg",
            name = "PUBG MOBILE",
            subtitle = "เพิ่มทางลัดลงหน้าจอจำลอง (Play Store)",
            packageName = "com.tencent.ig",
            version = "Store",
            sizeMb = "Play Store",
            type = VirtualAppType.PLAYSTORE_GAME,
            accentHex = 0xFFFF9100,
            badgeText = "PUBG"
        ),
        VirtualApp(
            id = "store_freefire",
            name = "Free Fire",
            subtitle = "เพิ่มทางลัดลงหน้าจอจำลอง (Play Store)",
            packageName = "com.dts.freefireth",
            version = "Store",
            sizeMb = "Play Store",
            type = VirtualAppType.PLAYSTORE_GAME,
            accentHex = 0xFFFF5252,
            badgeText = "FF"
        ),
        VirtualApp(
            id = "store_minecraft",
            name = "Minecraft",
            subtitle = "เพิ่มทางลัดลงหน้าจอจำลอง (Play Store)",
            packageName = "com.mojang.minecraftpe",
            version = "Store",
            sizeMb = "Play Store",
            type = VirtualAppType.PLAYSTORE_GAME,
            accentHex = 0xFF69F0AE,
            badgeText = "MC"
        ),
        VirtualApp(
            id = "store_roblox",
            name = "Roblox",
            subtitle = "เพิ่มทางลัดลงหน้าจอจำลอง (Play Store)",
            packageName = "com.roblox.client",
            version = "Store",
            sizeMb = "Play Store",
            type = VirtualAppType.PLAYSTORE_GAME,
            accentHex = 0xFFA78BFA,
            badgeText = "RBX"
        )
    )

    private val defaultModules = listOf(
        RootModule(
            id = "mod_fps_120",
            name = "120Hz FPS Unlocker",
            version = "v3.2",
            description = "ปลดล็อกเฟรมเรตเกมในหน้าจอจำลองเป็น 120 FPS",
            category = "FPS",
            enabled = true
        ),
        RootModule(
            id = "mod_gpu_turbo",
            name = "Adreno GPU Overclock",
            version = "v2.0",
            description = "เร่งความเร็วประมวลผลกราฟิกใน VM (+25%)",
            category = "GPU",
            enabled = true
        ),
        RootModule(
            id = "mod_score_2x",
            name = "Root Game Boost 2x",
            version = "v1.4",
            description = "เปิดโหมดพิเศษ: คะแนนคูณ 2 และโล่พลังงานในเกม VM",
            category = "MOD",
            enabled = false
        ),
        RootModule(
            id = "mod_touch_boost",
            name = "Touch Latency -50%",
            version = "v1.9",
            description = "ลดดีเลย์การสัมผัสหน้าจอสำหรับเกมแอ็กชัน",
            category = "INPUT",
            enabled = true
        ),
        RootModule(
            id = "mod_zygisk_hide",
            name = "Zygisk DenyList",
            version = "v27.0",
            description = "ซ่อนสถานะ Root จากเกมที่ตรวจจับ Root",
            category = "ROOT",
            enabled = true
        )
    )

    private val defaultChecklist = listOf(
        ChecklistStep(
            id = "step_1",
            title = "1. เปิดใช้งานหน้าจอจำลองที่ Root แล้ว",
            description = "ระบบ RootBox ตั้งค่าสิทธิ์ Superuser (Magisk v27) มาให้พร้อมตั้งแต่เปิดแอป"
        ),
        ChecklistStep(
            id = "step_2",
            title = "2. กดลงเกมในหน้า 'คลังเกม' หรือ 'นำเข้า .APK'",
            description = "เลือกเกมในคลังกดปุ่ม 'ติดตั้ง' เพื่อเล่นในจอจำลองทันที หรือเลือกไฟล์ .APK จากมือถือ"
        ),
        ChecklistStep(
            id = "step_3",
            title = "3. เปิดโมดูล 120Hz FPS / Game Boost",
            description = "เข้าไปที่แท็บ 'เครื่องมือ Root' เพื่อเปิดโมดูลเร่งความเร็วและปรับความละเอียด DPI"
        ),
        ChecklistStep(
            id = "step_4",
            title = "4. แตะไอคอนเกมบนหน้าจอจำลองเพื่อเล่น",
            description = "ใช้ปุ่ม Back / Home จำลองด้านล่างเครื่องเพื่อสลับแอปและเล่นเกมได้ตลอดเวลา"
        )
    )

    private data class UiMeta(
        val selectedTab: VmTab,
        val selectedCategory: StoreCategory,
        val isBooting: Boolean,
        val bootProgress: Float,
        val bootStatus: String,
        val isFullscreenVm: Boolean,
        val activeVmAppId: String?,
        val installingProgress: Map<String, Float>,
        val telemetry: VmTelemetry,
        val bannerMessage: String?
    )

    private val uiMetaFlow = combine(
        _selectedTab,
        _selectedCategory,
        _isBooting,
        _bootProgress,
        _bootStatus,
        _isFullscreenVm,
        _activeVmAppId,
        _installingProgress,
        _telemetry,
        _bannerMessage
    ) { values ->
        UiMeta(
            selectedTab = values[0] as VmTab,
            selectedCategory = values[1] as StoreCategory,
            isBooting = values[2] as Boolean,
            bootProgress = values[3] as Float,
            bootStatus = values[4] as String,
            isFullscreenVm = values[5] as Boolean,
            activeVmAppId = values[6] as String?,
            installingProgress = @Suppress("UNCHECKED_CAST") (values[7] as Map<String, Float>),
            telemetry = values[8] as VmTelemetry,
            bannerMessage = values[9] as String?
        )
    }

    val uiState: StateFlow<RootBoxUiState> = combine(
        repository.persistedState,
        uiMetaFlow,
        _terminalLines
    ) { persisted: PersistedVmState, meta: UiMeta, lines: List<TerminalLine> ->
        val mergedCatalog = (catalogApps + persisted.importedApps).map { app ->
            val progress = meta.installingProgress[app.id]
            app.copy(
                isInstalled = app.isSystemApp ||
                    app.type == VirtualAppType.IMPORTED_APK ||
                    persisted.installedIds.contains(app.id),
                isInstalling = progress != null,
                installProgress = progress ?: 0f,
                highScore = persisted.highScores[app.id] ?: 0
            )
        }
        val desktopApps = mergedCatalog.filter { it.isInstalled }
        val activeApp = desktopApps.find { it.id == meta.activeVmAppId }
        val modules = defaultModules.map { mod ->
            mod.copy(enabled = persisted.enabledModuleIds.contains(mod.id))
        }
        val checklist = defaultChecklist.map { step ->
            step.copy(isDone = persisted.checklistDoneIds.contains(step.id))
        }

        val updatedTelemetry = meta.telemetry.copy(
            dpi = persisted.vmDpi,
            targetFps = if (persisted.enabledModuleIds.contains("mod_fps_120")) persisted.targetFps else 60
        )

        RootBoxUiState(
            selectedTab = meta.selectedTab,
            selectedStoreCategory = meta.selectedCategory,
            isBooting = meta.isBooting,
            bootProgress = meta.bootProgress,
            bootStatusText = meta.bootStatus,
            isRootEnabled = persisted.isRootEnabled,
            isFullscreenVm = meta.isFullscreenVm,
            activeVmApp = activeApp,
            allApps = mergedCatalog,
            installedDesktopApps = desktopApps,
            rootModules = modules,
            terminalLines = lines,
            checklistSteps = checklist,
            telemetry = updatedTelemetry,
            statusBannerMessage = meta.bannerMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RootBoxUiState()
    )

    init {
        runBootSequence()
        runTelemetryLoop()
    }

    private fun runBootSequence() {
        viewModelScope.launch {
            val steps = listOf(
                0.22f to "กำลังปลดล็อก Bootloader & Kernel Virtual...",
                0.48f to "กำลังเมานต์พาร์ติชัน /system และ /data...",
                0.76f to "กำลังโหลด Magisk v27.0 (su binary • uid=0)...",
                1.0f to "หน้าจอจำลอง Root พร้อมใช้งานแล้ว!"
            )
            for ((progress, msg) in steps) {
                if (!_isBooting.value) break
                _bootProgress.value = progress
                _bootStatus.value = msg
                delay(280)
            }
            delay(180)
            _isBooting.value = false
        }
    }

    fun skipBoot() {
        _isBooting.value = false
    }

    private fun runTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                delay(1500)
                val state = uiState.value
                val fpsCap = if (state.rootModules.any { it.id == "mod_fps_120" && it.enabled }) {
                    state.telemetry.targetFps
                } else {
                    60
                }
                val isPlaying = state.activeVmApp != null
                val jitter = Random.nextInt(-3, 2)
                val liveFps = (fpsCap + jitter).coerceIn(30, fpsCap)
                val cpu = if (isPlaying) Random.nextInt(32, 58) else Random.nextInt(12, 26)
                val ram = if (isPlaying) 4.1f else 3.1f
                val temp = if (isPlaying) Random.nextInt(35, 39) else Random.nextInt(31, 35)
                _telemetry.update {
                    it.copy(
                        fps = liveFps,
                        cpuPercent = cpu,
                        ramUsedGb = ram,
                        tempCelsius = temp
                    )
                }
            }
        }
    }

    fun selectTab(tab: VmTab) {
        _selectedTab.value = tab
    }

    fun selectStoreCategory(category: StoreCategory) {
        _selectedCategory.value = category
    }

    fun toggleFullscreenVm() {
        _isFullscreenVm.update { !it }
    }

    fun exitFullscreenVm() {
        _isFullscreenVm.value = false
    }

    fun openAppInVm(app: VirtualApp) {
        if (!app.isInstalled) {
            installGame(app.id)
            return
        }
        _activeVmAppId.value = app.id
        _selectedTab.value = VmTab.VIRTUAL_SCREEN
    }

    fun pressVmHome() {
        _activeVmAppId.value = null
    }

    fun pressVmBack() {
        if (_activeVmAppId.value != null) {
            _activeVmAppId.value = null
        } else if (_isFullscreenVm.value) {
            _isFullscreenVm.value = false
        }
    }

    fun installGame(appId: String) {
        if (_installingProgress.value.containsKey(appId)) return
        viewModelScope.launch {
            for (step in 1..10) {
                _installingProgress.update { it + (appId to step / 10f) }
                delay(110)
            }
            repository.markAppInstalled(appId)
            _installingProgress.update { it - appId }
            val name = uiState.value.allApps.find { it.id == appId }?.name ?: "เกม"
            showBanner("ติดตั้ง $name ลงบนหน้าจอจำลองเรียบร้อยแล้ว!")
        }
    }

    fun uninstallGame(appId: String) {
        viewModelScope.launch {
            if (_activeVmAppId.value == appId) {
                _activeVmAppId.value = null
            }
            val currentImported = uiState.value.allApps.filter { it.type == VirtualAppType.IMPORTED_APK }
            if (currentImported.any { it.id == appId }) {
                repository.saveImportedApps(currentImported.filterNot { it.id == appId })
            } else {
                repository.markAppUninstalled(appId)
            }
            showBanner("ถอนการติดตั้งออกจากหน้าจอจำลองแล้ว")
        }
    }

    fun importApkFromUri(uri: Uri) {
        val context = getApplication<Application>().applicationContext
        viewModelScope.launch {
            var displayName = "Game_Imported.apk"
            var sizeBytes = 0L
            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                        if (sizeIdx >= 0) sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }

            val cleanName = displayName.removeSuffix(".apk").removeSuffix(".APK")
                .replace("_", " ")
                .take(26)
                .ifBlank { "Imported Game" }
            val sizeText = if (sizeBytes > 0L) {
                val mb = sizeBytes / (1024f * 1024f)
                String.format("%.1f MB", mb)
            } else {
                "APK File"
            }

            val newApp = VirtualApp(
                id = "apk_${System.currentTimeMillis()}",
                name = cleanName,
                subtitle = "นำเข้าจากไฟล์ .APK ($displayName)",
                packageName = "com.apk.${cleanName.lowercase().filter { it.isLetterOrDigit() }.take(12).ifBlank { "game" }}",
                version = "APK",
                sizeMb = sizeText,
                type = VirtualAppType.IMPORTED_APK,
                isInstalled = true,
                accentHex = 0xFF00E5FF,
                badgeText = "APK",
                apkUriString = uri.toString()
            )

            val existing = uiState.value.allApps.filter { it.type == VirtualAppType.IMPORTED_APK }
            repository.saveImportedApps(existing + newApp)
            _selectedTab.value = VmTab.VIRTUAL_SCREEN
            showBanner("เพิ่ม $cleanName ลงหน้าจอจำลองแล้ว!")
        }
    }

    fun setRootEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setRootEnabled(enabled)
            val msg = if (enabled) "เปิดสิทธิ์ Root (MagiskSU uid=0) แล้ว" else "ปิดสิทธิ์ Root ชั่วคราวแล้ว"
            showBanner(msg)
        }
    }

    fun toggleModule(moduleId: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleModule(moduleId, enabled)
        }
    }

    fun updateDisplaySettings(dpi: Int, targetFps: Int) {
        viewModelScope.launch {
            repository.updateDisplaySettings(dpi, targetFps)
        }
    }

    fun toggleChecklistStep(stepId: String, done: Boolean) {
        viewModelScope.launch {
            repository.toggleChecklist(stepId, done)
        }
    }

    fun recordHighScore(gameId: String, score: Int) {
        viewModelScope.launch {
            repository.saveHighScore(gameId, score)
        }
    }

    fun runTerminalCommand(rawCmd: String) {
        val cmd = rawCmd.trim()
        if (cmd.isEmpty()) return

        if (cmd.equals("clear", ignoreCase = true)) {
            _terminalLines.value = listOf(
                TerminalLine(System.currentTimeMillis(), "ล้างหน้าจอ Terminal แล้ว (uid=0)", isSuccess = true)
            )
            return
        }

        val state = uiState.value
        val promptPrefix = if (state.isRootEnabled) "root@rootbox:/ # $cmd" else "shell@rootbox:/ $ $cmd"
        val now = System.currentTimeMillis()
        val outputLines = when (cmd.lowercase()) {
            "help" -> listOf(
                TerminalLine(now + 1, "คำสั่งที่ใช้ได้: su, id, whoami, magisk -v, uname -a, free -h, pm list packages, fps-boost, clear")
            )
            "su" -> if (state.isRootEnabled) {
                listOf(TerminalLine(now + 1, "Granted Superuser shell (UID=0, MagiskSU v27.0)", isSuccess = true))
            } else {
                listOf(TerminalLine(now + 1, "su: Permission denied (กรุณาเปิด Root Access ด้านบน)", isError = true))
            }
            "id" -> if (state.isRootEnabled) {
                listOf(TerminalLine(now + 1, "uid=0(root) gid=0(root) groups=0(root),1004(input),1007(log) context=u:r:magisk:s0", isSuccess = true))
            } else {
                listOf(TerminalLine(now + 1, "uid=2000(shell) gid=2000(shell)"))
            }
            "whoami" -> listOf(
                TerminalLine(now + 1, if (state.isRootEnabled) "root" else "shell", isSuccess = state.isRootEnabled)
            )
            "magisk -v" -> listOf(
                TerminalLine(now + 1, "27.0:MAGISK (27000) • Zygisk Active", isSuccess = true)
            )
            "uname -a" -> listOf(
                TerminalLine(now + 1, "Linux localhost 6.1.57-android14-rootbox #1 SMP PREEMPT aarch64")
            )
            "free -h" -> listOf(
                TerminalLine(
                    now + 1,
                    "Mem: ${state.telemetry.ramTotalGb}G total, ${state.telemetry.ramUsedGb}G used, ${(state.telemetry.ramTotalGb - state.telemetry.ramUsedGb)}G free"
                )
            )
            "pm list packages" -> state.installedDesktopApps.mapIndexed { idx, app ->
                TerminalLine(now + 1 + idx, "package:${app.packageName}")
            }
            "fps-boost" -> {
                viewModelScope.launch {
                    repository.toggleModule("mod_fps_120", true)
                    repository.toggleModule("mod_gpu_turbo", true)
                }
                listOf(TerminalLine(now + 1, "เปิดโหมด 120Hz FPS Unlocker + GPU Overclock สำเร็จ!", isSuccess = true))
            }
            else -> listOf(
                TerminalLine(now + 1, "sh: $cmd: ไม่พบคำสั่ง (ลองพิมพ์ 'help')", isError = true)
            )
        }

        _terminalLines.update { existing ->
            (existing + TerminalLine(now, promptPrefix, isCommand = true) + outputLines).takeLast(40)
        }
    }

    fun showBanner(message: String) {
        _bannerMessage.value = message
    }

    fun dismissBanner() {
        _bannerMessage.value = null
    }
}
