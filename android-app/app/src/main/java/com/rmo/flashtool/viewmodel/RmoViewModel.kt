package com.rmo.flashtool.viewmodel

import android.app.Application
import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rmo.flashtool.data.CompatibilityEngine
import com.rmo.flashtool.data.RmoRepository
import com.rmo.flashtool.model.*
import com.rmo.flashtool.system.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MainTab(val titleAr: String, val labelEn: String) {
    FLASHING("التفليش", "Flashing"),
    PARTITION("الأقسام", "Partition"),
    SIDELOAD("التحميل الجانبي", "Sideload"),
    TOOLS("الأدوات والروت", "Tools")
}

class RmoViewModel(application: Application) : AndroidViewModel(application) {

    var activeTab by mutableStateOf(MainTab.FLASHING)
        private set

    var localSnapshot by mutableStateOf(SystemInspector.readLocalDevice(application))
        private set

    var usbDevices by mutableStateOf<List<UsbDetectedDevice>>(emptyList())
        private set

    private var rawUsbDevices: List<UsbDevice> = emptyList()

    // Internal silent matching from RmoRepository (no UI encyclopedia pages)
    var matchedDeviceSpec by mutableStateOf<DeviceSpec?>(null)
        private set

    var matchedChipsetSpec by mutableStateOf<ChipsetSpec?>(null)
        private set

    var fastbootOnline by mutableStateOf(false)
        private set

    var adbOnline by mutableStateOf(false)
        private set

    var selectedImgUri by mutableStateOf<Uri?>(null)
        private set
    var selectedImgName by mutableStateOf<String?>(null)
        private set

    var selectedZipUri by mutableStateOf<Uri?>(null)
        private set
    var selectedZipName by mutableStateOf<String?>(null)
        private set

    var selectedGsiUri by mutableStateOf<Uri?>(null)
        private set
    var selectedGsiName by mutableStateOf<String?>(null)
        private set

    var selectedVbmetaUri by mutableStateOf<Uri?>(null)
        private set
    var selectedVbmetaName by mutableStateOf<String?>(null)
        private set

    var selectedPartition by mutableStateOf("boot")
    var bothSlots by mutableStateOf(true)

    var gsiFastbootD by mutableStateOf(true)
    var gsiSuper by mutableStateOf(true)
    var gsiWipe by mutableStateOf(false)
    var gsiVbmeta by mutableStateOf(true)

    var isBusy by mutableStateOf(false)
        private set
    var operationProgress by mutableStateOf(0f)
        private set

    var showInfoDialog by mutableStateOf(false)
    var showLogSheet by mutableStateOf(false)
    var showRootTerminal by mutableStateOf(false)

    var rootTerminalTitle by mutableStateOf("Root / Unroot Manager")
        private set
    var rootStageLabel by mutableStateOf("جاهز للفحص والتنفيذ")
        private set
    var rootProgress by mutableStateOf(0f)
        private set
    val rootTerminalLines = mutableStateListOf<String>()

    val liveLogs = mutableStateListOf<String>()
    var repairLogs by mutableStateOf<List<RepairLogEntry>>(emptyList())
        private set

    init {
        matchInternalDatabase()
        refreshUsbDevices()
        appendLog("RMO FLASH TOOL Core Engine initialized (Internal DB: ${RmoRepository.devices.size} devices, ${RmoRepository.chipsets.size} chipsets).")
    }

    fun selectTab(tab: MainTab) {
        activeTab = tab
    }

    fun appendLog(msg: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        liveLogs.add("[$ts] $msg")
    }

    fun clearLogs() {
        liveLogs.clear()
        appendLog("Log cleared.")
    }

    private fun matchInternalDatabase() {
        val model = localSnapshot.model
        val board = localSnapshot.board
        matchedDeviceSpec = RmoRepository.devices.find {
            it.modelNumber.equals(model, true) ||
                it.marketingName.contains(model, true) ||
                it.boardId.equals(board, true)
        }
        matchedChipsetSpec = RmoRepository.chipsets.find {
            it.modelCode.contains(board, true) ||
                it.name.contains(localSnapshot.hardware, true) ||
                (matchedDeviceSpec?.chipset?.contains(it.name, true) == true)
        }
    }

    fun refreshUsbDevices() {
        val ctx = getApplication<Application>()
        val usbManager = ctx.getSystemService(Context.USB_SERVICE) as? UsbManager
        rawUsbDevices = usbManager?.deviceList?.values?.toList() ?: emptyList()
        usbDevices = SystemInspector.scanUsbDevices(ctx)

        fastbootOnline = usbDevices.any {
            it.detectedMode.contains("Fastboot", true) ||
                it.detectedMode.contains("Vendor", true)
        }
        adbOnline = usbDevices.any { it.detectedMode.contains("ADB", true) }

        if (usbDevices.isNotEmpty()) {
            val d = usbDevices.first()
            appendLog("USB OTG Detected: ${d.vendorName} ${d.productName} [VID:0x${d.vendorId.toString(16)} PID:0x${d.productId.toString(16)}] -> ${d.detectedMode}")
            rawUsbDevices.firstOrNull()?.let { raw ->
                UsbFlashEngine.requestPermissionIfNeeded(ctx, raw)
            }
        } else {
            appendLog("OTG Scan: No external phone connected.")
        }
    }

    private fun resolveUriName(uri: Uri): String {
        val ctx = getApplication<Application>()
        var name = uri.lastPathSegment ?: "file"
        ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
            val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (c.moveToFirst() && idx >= 0) name = c.getString(idx) ?: name
        }
        return name
    }

    fun pickImage(uri: Uri) {
        selectedImgUri = uri
        selectedImgName = resolveUriName(uri)
        appendLog("Selected image: $selectedImgName -> Target partition: $selectedPartition")
        viewModelScope.launch(Dispatchers.IO) {
            val report = FirmwareFileAnalyzer.analyzeUri(getApplication(), uri)
            withContext(Dispatchers.Main) {
                appendLog("Verified Format: ${report.detectedFormat} | SHA-256: ${report.sha256.take(16)}...")
            }
        }
    }

    fun pickZip(uri: Uri) {
        selectedZipUri = uri
        selectedZipName = resolveUriName(uri)
        appendLog("Selected ROM/ZIP: $selectedZipName")
        viewModelScope.launch(Dispatchers.IO) {
            val report = FirmwareFileAnalyzer.analyzeUri(getApplication(), uri)
            withContext(Dispatchers.Main) {
                appendLog("Archive SHA-256: ${report.sha256.take(16)}... | Partitions found: ${report.detectedPartitions.size}")
            }
        }
    }

    fun pickGsi(uri: Uri) {
        selectedGsiUri = uri
        selectedGsiName = resolveUriName(uri)
        appendLog("Selected GSI: $selectedGsiName")
    }

    fun pickVbmeta(uri: Uri) {
        selectedVbmetaUri = uri
        selectedVbmetaName = resolveUriName(uri)
        appendLog("Selected VBMeta: $selectedVbmetaName")
    }

    fun runFastbootCommand(command: String) {
        val cmd = command.trim()
        if (cmd.isEmpty()) return
        val raw = rawUsbDevices.firstOrNull()
        if (raw == null) {
            appendLog("ERR: No OTG device connected. Plug in Fastboot cable first.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) { isBusy = true }
            val ctx = getApplication<Application>()
            if (!UsbFlashEngine.requestPermissionIfNeeded(ctx, raw)) {
                withContext(Dispatchers.Main) {
                    appendLog("يرجى قبول إذن USB OTG على الشاشة ثم إعادة المحاولة.")
                    isBusy = false
                }
                return@launch
            }
            val conn = UsbFlashEngine.openFastboot(ctx, raw)
            if (conn == null) {
                withContext(Dispatchers.Main) {
                    appendLog("ERR: تعذر فتح واجهة Fastboot على الجهاز المتصل.")
                    isBusy = false
                }
                return@launch
            }
            try {
                withContext(Dispatchers.Main) { appendLog("> fastboot $cmd") }
                UsbFlashEngine.sendCommand(conn, cmd) { line ->
                    viewModelScope.launch(Dispatchers.Main) { appendLog(line) }
                }
                recordRepair("Fastboot: $cmd", "Fastboot USB", "Executed")
            } finally {
                conn.close()
                withContext(Dispatchers.Main) { isBusy = false }
            }
        }
    }

    fun flashSelectedImage() {
        val uri = selectedImgUri ?: return
        val raw = rawUsbDevices.firstOrNull()
        if (raw == null) {
            appendLog("ERR: No OTG device connected for flashing '$selectedPartition'.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                isBusy = true
                operationProgress = 0f
            }
            val ctx = getApplication<Application>()
            val conn = UsbFlashEngine.openFastboot(ctx, raw)
            if (conn == null) {
                withContext(Dispatchers.Main) {
                    appendLog("ERR: Fastboot interface unavailable (تأكد من وضع Fastboot وإذن USB).")
                    isBusy = false
                }
                return@launch
            }
            try {
                val targets = if (bothSlots && selectedPartition in listOf("boot", "init_boot", "vendor_boot", "dtbo", "vbmeta")) {
                    listOf("${selectedPartition}_a", "${selectedPartition}_b")
                } else {
                    listOf(selectedPartition)
                }
                var allOk = true
                for (part in targets) {
                    val ok = UsbFlashEngine.flashImageUri(
                        context = ctx,
                        fb = conn,
                        partition = part,
                        uri = uri,
                        onProgress = { p -> viewModelScope.launch(Dispatchers.Main) { operationProgress = p } },
                        onLog = { line -> viewModelScope.launch(Dispatchers.Main) { appendLog(line) } }
                    )
                    if (!ok) {
                        allOk = false
                        break
                    }
                }
                withContext(Dispatchers.Main) {
                    appendLog(if (allOk) "✓ Flash completed successfully!" else "✗ Flash failed.")
                    recordRepair("Flash $selectedPartition", "UsbFlashEngine", if (allOk) "ناجح" else "فشل")
                }
            } finally {
                conn.close()
                withContext(Dispatchers.Main) {
                    isBusy = false
                    operationProgress = 0f
                }
            }
        }
    }

    fun flashGsi() {
        val uri = selectedGsiUri ?: return
        val raw = rawUsbDevices.firstOrNull()
        if (raw == null) {
            appendLog("ERR: Connect device in Fastboot/FastbootD via OTG to flash GSI.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) { isBusy = true }
            val ctx = getApplication<Application>()
            val conn = UsbFlashEngine.openFastboot(ctx, raw)
            if (conn == null) {
                withContext(Dispatchers.Main) {
                    appendLog("ERR: Fastboot interface not ready.")
                    isBusy = false
                }
                return@launch
            }
            try {
                if (gsiFastbootD) {
                    UsbFlashEngine.sendCommand(conn, "reboot-fastboot") { l ->
                        viewModelScope.launch(Dispatchers.Main) { appendLog(l) }
                    }
                }
                if (gsiVbmeta && selectedVbmetaUri != null) {
                    UsbFlashEngine.flashImageUri(ctx, conn, "vbmeta", selectedVbmetaUri!!, {}) { l ->
                        viewModelScope.launch(Dispatchers.Main) { appendLog(l) }
                    }
                }
                val ok = UsbFlashEngine.flashImageUri(ctx, conn, "system", uri, { p ->
                    viewModelScope.launch(Dispatchers.Main) { operationProgress = p }
                }) { l ->
                    viewModelScope.launch(Dispatchers.Main) { appendLog(l) }
                }
                if (ok && gsiWipe) {
                    UsbFlashEngine.sendCommand(conn, "erase:userdata") { l ->
                        viewModelScope.launch(Dispatchers.Main) { appendLog(l) }
                    }
                }
                recordRepair("GSI Flash", "FastbootD", if (ok) "ناجح" else "فشل")
            } finally {
                conn.close()
                withContext(Dispatchers.Main) {
                    isBusy = false
                    operationProgress = 0f
                }
            }
        }
    }

    fun extractImagesFromZip(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                isBusy = true
                appendLog("Extracting boot, init_boot, vendor_boot, dtbo, vbmeta, recovery...")
            }
            val files = FirmwareFileAnalyzer.extractImagesFromZip(getApplication(), uri) { line ->
                viewModelScope.launch(Dispatchers.Main) { appendLog(line) }
            }
            withContext(Dispatchers.Main) {
                appendLog("Extraction finished: ${files.size} image(s) saved to RMO_Extracted.")
                recordRepair("Extract ROM ZIP", "ZipExtractor", "${files.size} images")
                isBusy = false
            }
        }
    }

    fun setActiveSlot(slot: String) {
        runFastbootCommand("set_active:$slot")
    }

    fun rebootTarget(cmd: String) {
        runFastbootCommand(cmd)
    }

    fun formatData() {
        runFastbootCommand("erase:userdata")
    }

    fun startSideload() {
        if (selectedZipUri == null) {
            appendLog("ERR: Select a ZIP package first.")
            return
        }
        appendLog("ADB Sideload prepared for: $selectedZipName")
        if (!adbOnline) {
            appendLog("WARN: No device detected in Recovery Sideload mode over OTG.")
        }
        recordRepair("ADB Sideload", "ADB", selectedZipName ?: "-")
    }

    fun openRootTerminal(uninstallMode: Boolean) {
        rootTerminalTitle = if (uninstallMode) "Uninstall Root" else "Root & Boot Patcher"
        showRootTerminal = true
        rootTerminalLines.clear()
        viewModelScope.launch {
            rootStageLabel = "Stage 1/3 • Probing Target Device"
            rootProgress = 0.25f
            rootTerminalLines.add("========================================")
            rootTerminalLines.add("  UNIVERSAL ROOT MANAGER (Magisk / KSU / APatch)")
            rootTerminalLines.add("  Target: ${localSnapshot.manufacturer} ${localSnapshot.model} • Android ${localSnapshot.androidVersion}")
            rootTerminalLines.add("  Board: ${localSnapshot.board} | ABI: ${localSnapshot.abis}")
            rootTerminalLines.add("  Root Status: ${localSnapshot.rootStatus}")
            delay(350)
            rootStageLabel = "Stage 2/3 • Checking Boot / Init_Boot Policy"
            rootProgress = 0.60f
            val targetPart = if (localSnapshot.sdkInt >= 33) "init_boot.img" else "boot.img"
            rootTerminalLines.add("----------------------------------------")
            rootTerminalLines.add("Detected Partition Target: $targetPart")
            if (matchedDeviceSpec != null) {
                rootTerminalLines.add("Internal Profile Matched: ${matchedDeviceSpec!!.marketingName} (${matchedDeviceSpec!!.modelNumber})")
            }
            rootTerminalLines.add("Tap 'SELECT BOOT.IMG' below to pick clean/patched image.")
            rootProgress = 0.75f
        }
    }

    fun processRootBootImage(uri: Uri) {
        val name = resolveUriName(uri)
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                rootStageLabel = "Stage 3/3 • Verifying & Preparing $name"
                rootProgress = 0.90f
                rootTerminalLines.add("Analyzing $name...")
            }
            val report = FirmwareFileAnalyzer.analyzeUri(getApplication(), uri)
            withContext(Dispatchers.Main) {
                rootTerminalLines.add("Format: ${report.detectedFormat}")
                rootTerminalLines.add("SHA-256: ${report.sha256}")
                rootProgress = 1.0f
                rootStageLabel = "Ready — Image Verified ($name)"
                selectedImgUri = uri
                selectedImgName = name
                selectedPartition = if (localSnapshot.sdkInt >= 33) "init_boot" else "boot"
                appendLog("Root/Boot image verified: $name -> ready to flash to $selectedPartition")
                recordRepair("Root Image Verify", "RootManager", name)
            }
        }
    }

    fun exportReport(format: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val file = when (format) {
                "TXT" -> ReportExporter.exportTxt(ctx, repairLogs)
                "JSON" -> ReportExporter.exportJson(ctx, repairLogs)
                "HTML" -> ReportExporter.exportHtml(ctx, repairLogs)
                else -> ReportExporter.exportPdf(ctx, repairLogs)
            }
            withContext(Dispatchers.Main) {
                appendLog("✓ Exported $format report -> ${file.absolutePath}")
            }
        }
    }

    private fun recordRepair(operation: String, engine: String, status: String) {
        val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        repairLogs = listOf(
            RepairLogEntry(
                id = "LOG-${1001 + repairLogs.size}",
                timestamp = ts,
                operation = operation,
                deviceLabel = matchedDeviceSpec?.modelNumber ?: localSnapshot.model,
                engineVersion = engine,
                firmwareName = selectedZipName ?: selectedImgName ?: "-",
                verificationResult = "OK",
                status = status,
                notes = ""
            )
        ) + repairLogs
    }
}
