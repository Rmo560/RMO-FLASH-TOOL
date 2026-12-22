package com.rmo.flashtool.model

enum class AppSection(val titleAr: String, val subtitle: String) {
    DASHBOARD("لوحة التحكم", "RMO FLASH TOOL"),
    DEVICE_MANAGER("مدير الجهاز", "Device & Auto-Detect"),
    DEVICE_DB("قاعدة بيانات الأجهزة", "Device Encyclopedia"),
    CHIPSET_DB("قاعدة بيانات الشرائح", "Chipset Database"),
    USB_TOOLS("اتصال USB & OTG", "USB & Mode Detector"),
    ADB_TOOLS("أدوات ADB", "ADB Engine"),
    FASTBOOT_TOOLS("أدوات Fastboot", "Fastboot / Fastbootd"),
    FIRMWARE_CENTER("مركز البرامج الثابتة", "Official Firmware Center"),
    FIRMWARE_ANALYZER("محلل البرامج الثابتة", "ROM & Payload Analyzer"),
    FLASHING_CENTER("مركز التفليش", "Flashing Center"),
    ROOT_CENTER("مركز الجذر (Root)", "Magisk / KernelSU / APatch"),
    BOOTLOADER_MANAGER("مدير محمل الإقلاع", "Bootloader Manager"),
    RECOVERY_MANAGER("مدير الاسترداد", "Stock / TWRP / OrangeFox"),
    PARTITION_MANAGER("مدير التقسيم", "Partition & A/B Layout"),
    FACTORY_RESET_BACKUP("إعادة ضبط المصنع والنسخ", "Reset & Backup"),
    SAMSUNG_CENTER("مركز سامسونج الاحترافي", "TAR / Odin / CSC / Knox"),
    MEDIATEK_CENTER("مركز ميدياتك الاحترافي", "Preloader / Scatter / MTK"),
    QUALCOMM_CENTER("مركز كوالكوم الاحترافي", "EDL / Firehose / QDL"),
    XIAOMI_CENTER("مركز Xiaomi / Redmi / POCO", "Fastboot / Recovery ROM"),
    OPPO_REALME_CENTER("مركز OPPO / Realme", "OFP / OZIP Analyzer"),
    PIXEL_CENTER("مركز Google Pixel", "Factory / OTA / Flash Tool"),
    DIAGNOSTICS("مركز التشخيص", "Hardware & System Tests"),
    DRIVER_ENGINE_MANAGER("مركز السائقين والمحركات", "Drivers & Engine Gate"),
    LOGS_REPORTS("السجلات والتقارير", "Security & Repair Reports"),
    CLOUD_SETTINGS("منصة RMO السحابية والإعدادات", "Cloud Sync & Settings")
}

data class DeviceSpec(
    val id: String,
    val brand: String,
    val marketingName: String,
    val modelNumber: String,
    val internalName: String,
    val codename: String,
    val chipset: String,
    val architecture: String,
    val ramStorage: String,
    val androidVersion: String,
    val osUi: String,
    val buildNumber: String,
    val securityPatch: String,
    val bootloaderInfo: String,
    val partitionLayout: String,
    val aBSlots: Boolean,
    val usbMode: String,
    val firmwareFormats: List<String>,
    val boardId: String,
    val similarModels: List<String>
)

data class ChipsetSpec(
    val id: String,
    val family: String,
    val name: String,
    val modelCode: String,
    val architecture: String,
    val cpuCores: String,
    val gpu: String,
    val processNode: String,
    val usedInModels: List<String>,
    val supportedAndroid: String,
    val bootloaderUnlockable: String,
    val edlFastbootSupport: String,
    val preloaderOrBootRom: String,
    val mtkClientCompatible: String,
    val partitionScheme: String,
    val firmwareFormat: String,
    val notes: String
)

data class FirmwarePackage(
    val id: String,
    val deviceName: String,
    val modelNumber: String,
    val regionCsc: String,
    val androidVersion: String,
    val buildNumber: String,
    val releaseDate: String,
    val fileSize: String,
    val sourceName: String,
    val isOfficialSource: Boolean,
    val sha256: String,
    val verificationStatus: String,
    val format: String,
    val installInstructions: String,
    val codename: String,
    val bootloaderVersion: String
)

enum class CompatibilityStatus {
    COMPATIBLE,
    PARTIAL,
    INCOMPATIBLE,
    UNKNOWN
}

data class CompatibilityResult(
    val status: CompatibilityStatus,
    val summary: String,
    val checks: List<Pair<String, Boolean>>,
    val allowFlash: Boolean
)

enum class EngineState {
    NOT_INSTALLED,
    DOWNLOADING,
    INSTALLING,
    VERIFICATION_FAILED,
    INCOMPATIBLE,
    READY
}

data class EngineInfo(
    val id: String,
    val name: String,
    val category: String,
    val version: String,
    val sizeMb: String,
    val state: EngineState,
    val progress: Float = 0f,
    val sha256Short: String,
    val description: String
)

data class UsbDetectedDevice(
    val deviceId: Int,
    val vendorId: Int,
    val productId: Int,
    val vendorName: String,
    val productName: String,
    val deviceClass: String,
    val interfaceCount: Int,
    val detectedMode: String,
    val usbPath: String
)

data class PartitionEntry(
    val name: String,
    val type: String,
    val sizeHint: String,
    val isDynamic: Boolean,
    val slotSupport: String,
    val riskLevel: String,
    val description: String
)

data class RepairLogEntry(
    val id: String,
    val timestamp: String,
    val operation: String,
    val deviceLabel: String,
    val engineVersion: String,
    val firmwareName: String,
    val verificationResult: String,
    val status: String,
    val notes: String
)

data class FirmwareAnalysisReport(
    val fileName: String,
    val fileSizeBytes: Long,
    val detectedFormat: String,
    val sha256: String,
    val detectedPartitions: List<String>,
    val metadataLines: List<String>,
    val hasBootOrPayload: Boolean
)
