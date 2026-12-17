package com.example.data

enum class VmTab {
    VIRTUAL_SCREEN,
    GAME_STORE,
    ROOT_TOOLS,
    INSTALL_GUIDE
}

enum class VirtualAppType {
    BUILTIN_SNAKE,
    BUILTIN_BRICK,
    BUILTIN_SPACEDODGE,
    ROOT_MANAGER,
    TERMINAL_APP,
    IMPORTED_APK,
    PLAYSTORE_GAME
}

enum class StoreCategory(val label: String) {
    ALL("ทั้งหมด"),
    PLAYABLE_VM("เล่นในจอจำลอง"),
    IMPORTED("ไฟล์ .APK ของฉัน"),
    POPULAR_STORE("เกมฮิตบน Store")
}

data class VirtualApp(
    val id: String,
    val name: String,
    val subtitle: String,
    val packageName: String,
    val version: String,
    val sizeMb: String,
    val type: VirtualAppType,
    val isInstalled: Boolean = false,
    val isSystemApp: Boolean = false,
    val isInstalling: Boolean = false,
    val installProgress: Float = 0f,
    val accentHex: Long = 0xFF00E676,
    val badgeText: String = "VM",
    val apkUriString: String? = null,
    val highScore: Int = 0
)

data class RootModule(
    val id: String,
    val name: String,
    val version: String,
    val description: String,
    val category: String,
    val enabled: Boolean
)

data class TerminalLine(
    val id: Long,
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false,
    val isSuccess: Boolean = false
)

data class ChecklistStep(
    val id: String,
    val title: String,
    val description: String,
    val isDone: Boolean = false
)

data class VmTelemetry(
    val fps: Int = 120,
    val cpuPercent: Int = 24,
    val ramUsedGb: Float = 3.2f,
    val ramTotalGb: Float = 12.0f,
    val tempCelsius: Int = 34,
    val androidVersion: String = "Android 14 (API 34)",
    val magiskVersion: String = "Magisk v27.0 (27000)",
    val dpi: Int = 420,
    val targetFps: Int = 120
)
