package com.rmo.flashtool.system

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.usb.*
import android.net.Uri
import android.os.Build
import java.io.InputStream

object UsbFlashEngine {

    const val ACTION_USB_PERMISSION = "com.rmo.flashtool.USB_PERMISSION"

    data class FastbootConnection(
        val device: UsbDevice,
        val connection: UsbDeviceConnection,
        val usbInterface: UsbInterface,
        val inEndpoint: UsbEndpoint,
        val outEndpoint: UsbEndpoint
    ) {
        fun close() {
            runCatching { connection.releaseInterface(usbInterface) }
            runCatching { connection.close() }
        }
    }

    fun requestPermissionIfNeeded(context: Context, device: UsbDevice): Boolean {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
        if (usbManager.hasPermission(device)) return true
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val pi = PendingIntent.getBroadcast(context, 0, Intent(ACTION_USB_PERMISSION), flags)
        usbManager.requestPermission(device, pi)
        return false
    }

    fun openFastboot(context: Context, device: UsbDevice): FastbootConnection? {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
        if (!usbManager.hasPermission(device)) return null

        for (i in 0 until device.interfaceCount) {
            val intf = device.getInterface(i)
            // Fastboot interface: class 0xFF, subclass 0x42, protocol 0x03 (or any vendor bulk pair)
            val isFastboot = (intf.interfaceClass == UsbConstants.USB_CLASS_VENDOR_SPEC &&
                intf.interfaceSubclass == 0x42 && intf.interfaceProtocol == 0x03) ||
                intf.interfaceClass == UsbConstants.USB_CLASS_VENDOR_SPEC

            if (!isFastboot) continue

            var inEp: UsbEndpoint? = null
            var outEp: UsbEndpoint? = null
            for (e in 0 until intf.endpointCount) {
                val ep = intf.getEndpoint(e)
                if (ep.type == UsbConstants.USB_ENDPOINT_XFER_BULK) {
                    if (ep.direction == UsbConstants.USB_DIR_IN) inEp = ep
                    else if (ep.direction == UsbConstants.USB_DIR_OUT) outEp = ep
                }
            }
            if (inEp != null && outEp != null) {
                val conn = usbManager.openDevice(device) ?: return null
                if (conn.claimInterface(intf, true)) {
                    return FastbootConnection(device, conn, intf, inEp, outEp)
                } else {
                    conn.close()
                }
            }
        }
        return null
    }

    fun sendCommand(
        fb: FastbootConnection,
        command: String,
        onLog: (String) -> Unit
    ): Pair<Boolean, String> {
        val cmdBytes = command.toByteArray(Charsets.US_ASCII)
        val sent = fb.connection.bulkTransfer(fb.outEndpoint, cmdBytes, cmdBytes.size, 5000)
        if (sent < 0) {
            onLog("FAIL: فشل إرسال الأمر عبر USB ($command)")
            return false to "USB bulkTransfer write failed"
        }
        return readResponse(fb, onLog)
    }

    fun flashImageUri(
        context: Context,
        fb: FastbootConnection,
        partition: String,
        uri: Uri,
        onProgress: (Float) -> Unit,
        onLog: (String) -> Unit
    ): Boolean {
        val resolver = context.contentResolver
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: run {
            onLog("FAIL: تعذر قراءة ملف الصورة المحدد")
            return false
        }
        val sizeHex = "%08x".format(bytes.size)
        onLog("Sending '$partition' (${bytes.size / 1024} KB) -> download:$sizeHex")

        val dlCmd = "download:$sizeHex".toByteArray(Charsets.US_ASCII)
        if (fb.connection.bulkTransfer(fb.outEndpoint, dlCmd, dlCmd.size, 5000) < 0) {
            onLog("FAIL: فشل بدء النقل download:$sizeHex")
            return false
        }
        val (dlOk, dlResp) = readResponse(fb, onLog)
        if (!dlOk || !dlResp.startsWith("DATA")) {
            onLog("FAIL: استجابة غير متوقعة من الجهاز: $dlResp")
            return false
        }

        val chunkSize = 16 * 1024
        var offset = 0
        while (offset < bytes.size) {
            val len = minOf(chunkSize, bytes.size - offset)
            val chunk = bytes.copyOfRange(offset, offset + len)
            val written = fb.connection.bulkTransfer(fb.outEndpoint, chunk, len, 10000)
            if (written <= 0) {
                onLog("FAIL: انقطع نقل البيانات عند $offset bytes")
                return false
            }
            offset += written
            onProgress(offset.toFloat() / bytes.size.toFloat())
        }

        val (finishOk, _) = readResponse(fb, onLog)
        if (!finishOk) return false

        onLog("Writing '$partition'...")
        val (flashOk, _) = sendCommand(fb, "flash:$partition", onLog)
        return flashOk
    }

    private fun readResponse(fb: FastbootConnection, onLog: (String) -> Unit): Pair<Boolean, String> {
        val buf = ByteArray(256)
        while (true) {
            val read = fb.connection.bulkTransfer(fb.inEndpoint, buf, buf.size, 15000)
            if (read <= 0) {
                return false to "Timeout / No response"
            }
            val msg = String(buf, 0, read, Charsets.US_ASCII).trim()
            when {
                msg.startsWith("INFO") -> {
                    onLog("(bootloader) ${msg.removePrefix("INFO")}")
                }
                msg.startsWith("TEXT") -> {
                    onLog(msg.removePrefix("TEXT"))
                }
                msg.startsWith("OKAY") -> {
                    val payload = msg.removePrefix("OKAY")
                    if (payload.isNotEmpty()) onLog("OKAY: $payload")
                    return true to payload
                }
                msg.startsWith("DATA") -> {
                    return true to msg
                }
                msg.startsWith("FAIL") -> {
                    val err = msg.removePrefix("FAIL")
                    onLog("FAILED ($err)")
                    return false to err
                }
                else -> return true to msg
            }
        }
    }
}
