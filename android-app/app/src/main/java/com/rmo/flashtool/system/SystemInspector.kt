package com.rmo.flashtool.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.rmo.flashtool.model.UsbDetectedDevice
import java.io.File

data class LocalDeviceSnapshot(
    val manufacturer: String,
    val model: String,
    val deviceCodename: String,
    val product: String,
    val board: String,
    val hardware: String,
    val abis: String,
    val androidVersion: String,
    val sdkInt: Int,
    val buildId: String,
    val fingerprint: String,
    val securityPatch: String,
    val kernelVersion: String,
    val ramTotalGb: String,
    val storageSummary: String,
    val batteryLevel: Int,
    val batteryTempC: Float,
    val rootStatus: String,
    val sensorsCount: Int,
    val hasTouch: Boolean,
    val hasFingerprint: Boolean,
    val hasAccelerometer: Boolean,
    val hasGyroscope: Boolean,
    val hasProximity: Boolean,
    val hasLight: Boolean
)

object SystemInspector {

    fun readLocalDevice(context: Context): LocalDeviceSnapshot {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val ramGb = String.format("%.1f GB", memInfo.totalMem / (1024.0 * 1024.0 * 1024.0))

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = stat.blockCountLong * stat.blockSizeLong
        val availBytes = stat.availableBlocksLong * stat.blockSizeLong
        val totalGb = String.format("%.1f GB", totalBytes / (1024.0 * 1024.0 * 1024.0))
        val availGb = String.format("%.1f GB", availBytes / (1024.0 * 1024.0 * 1024.0))

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else -1
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensors = sensorManager.getSensorList(Sensor.TYPE_ALL)

        val rootPaths = listOf(
            "/system/bin/su", "/system/xbin/su", "/sbin/su",
            "/data/adb/magisk", "/data/adb/ksu", "/data/adb/ap"
        )
        val rootFound = rootPaths.any { File(it).exists() }
        val rootLabel = if (rootFound) "متاح / مكتشف (Root Binary Detected)" else "لم يتم اكتشافه (Non-Root / محمي)"

        val pm = context.packageManager

        return LocalDeviceSnapshot(
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            deviceCodename = Build.DEVICE,
            product = Build.PRODUCT,
            board = Build.BOARD,
            hardware = Build.HARDWARE,
            abis = Build.SUPPORTED_ABIS.joinToString(", "),
            androidVersion = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            buildId = Build.DISPLAY,
            fingerprint = Build.FINGERPRINT,
            securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Build.VERSION.SECURITY_PATCH else "غير متاح",
            kernelVersion = System.getProperty("os.version") ?: "Linux Kernel",
            ramTotalGb = ramGb,
            storageSummary = "متاح $availGb من أصل $totalGb",
            batteryLevel = pct,
            batteryTempC = tempTenths / 10f,
            rootStatus = rootLabel,
            sensorsCount = sensors.size,
            hasTouch = pm.hasSystemFeature("android.hardware.touchscreen"),
            hasFingerprint = pm.hasSystemFeature("android.hardware.fingerprint"),
            hasAccelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null,
            hasGyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null,
            hasProximity = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) != null,
            hasLight = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) != null
        )
    }

    fun scanUsbDevices(context: Context): List<UsbDetectedDevice> {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager ?: return emptyList()
        return usbManager.deviceList.values.map { dev ->
            val vid = dev.vendorId
            val pid = dev.productId
            val mode = classifyUsbMode(vid, pid, dev.deviceClass)
            val classDesc = when (dev.deviceClass) {
                UsbConstants.USB_CLASS_COMM -> "CDC / Serial (COM)"
                UsbConstants.USB_CLASS_MASS_STORAGE -> "Mass Storage"
                UsbConstants.USB_CLASS_VENDOR_SPEC -> "Vendor Specific (ADB/Fastboot/EDL)"
                UsbConstants.USB_CLASS_PER_INTERFACE -> "Per-Interface (MTP/ADB/Composite)"
                else -> "Class ${dev.deviceClass}"
            }
            UsbDetectedDevice(
                deviceId = dev.deviceId,
                vendorId = vid,
                productId = pid,
                vendorName = dev.manufacturerName ?: guessVendorName(vid),
                productName = dev.productName ?: "Android / USB Device",
                deviceClass = classDesc,
                interfaceCount = dev.interfaceCount,
                detectedMode = mode,
                usbPath = dev.deviceName
            )
        }
    }

    private fun guessVendorName(vid: Int): String = when (vid) {
        0x05C6 -> "Qualcomm"
        0x0E8D -> "MediaTek"
        0x04E8 -> "Samsung"
        0x18D1 -> "Google"
        0x2717 -> "Xiaomi"
        0x22D9 -> "OPPO / Realme"
        0x2A70 -> "OnePlus"
        0x12D1 -> "Huawei"
        0x22B8 -> "Motorola"
        else -> "VID 0x${vid.toString(16).uppercase()}"
    }

    private fun classifyUsbMode(vid: Int, pid: Int, deviceClass: Int): String = when {
        vid == 0x05C6 && pid == 0x9008 -> "Qualcomm EDL 9008 (Emergency Download)"
        vid == 0x05C6 && pid == 0x900E -> "Qualcomm Diagnostic / Sahara"
        vid == 0x0E8D && pid == 0x2000 -> "MediaTek Preloader VCOM"
        vid == 0x0E8D && pid == 0x0003 -> "MediaTek BootROM (BROM)"
        vid == 0x04E8 && (pid == 0x685D || pid == 0x68C3) -> "Samsung Download Mode (Odin)"
        vid == 0x18D1 && (pid == 0x4EE0 || pid == 0xD00D) -> "Fastboot / Bootloader Mode"
        vid == 0x18D1 && (pid == 0x4EE7 || pid == 0x4EE2) -> "ADB / MTP Composite"
        deviceClass == UsbConstants.USB_CLASS_VENDOR_SPEC -> "Vendor Protocol (ADB/Fastboot/Flash)"
        else -> "USB Connected (MTP / PTP / OTG)"
    }
}
