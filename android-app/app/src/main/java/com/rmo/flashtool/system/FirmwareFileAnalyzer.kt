package com.rmo.flashtool.system

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.rmo.flashtool.model.FirmwareAnalysisReport
import java.security.MessageDigest
import java.util.zip.ZipInputStream

object FirmwareFileAnalyzer {

    fun analyzeUri(context: Context, uri: Uri): FirmwareAnalysisReport {
        val resolver = context.contentResolver
        var fileName = "firmware_file"
        var fileSize = 0L

        resolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
            }
        }

        val digest = MessageDigest.getInstance("SHA-256")
        val header = ByteArray(512)
        var headerRead = 0

        resolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArray(64 * 1024)
            var totalRead = 0L
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                if (totalRead == 0L) {
                    headerRead = minOf(read, header.size)
                    System.arraycopy(buffer, 0, header, 0, headerRead)
                }
                digest.update(buffer, 0, read)
                totalRead += read
            }
            if (fileSize == 0L) fileSize = totalRead
        }

        val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
        val detectedFormat = detectFormat(fileName, header, headerRead)
        val detectedPartitions = mutableListOf<String>()
        val metadataLines = mutableListOf<String>()

        if (detectedFormat.contains("ZIP") || fileName.endsWith(".zip", ignoreCase = true)) {
            runCatching {
                resolver.openInputStream(uri)?.use { raw ->
                    ZipInputStream(raw).use { zis ->
                        var count = 0
                        while (count < 80) {
                            val entry = zis.nextEntry ?: break
                            val name = entry.name
                            if (name.endsWith(".img") || name.endsWith("payload.bin") ||
                                name.endsWith(".dat") || name.endsWith(".dat.br") ||
                                name.endsWith(".xml") || name.contains("scatter", ignoreCase = true)
                            ) {
                                detectedPartitions.add(name)
                            }
                            if (name.endsWith("metadata") || name.endsWith("android-info.txt")) {
                                metadataLines.add("ملف تعريف داخلي: $name")
                            }
                            count++
                        }
                    }
                }
            }
        }

        val hasBootOrPayload = detectedPartitions.any {
            it.contains("boot", true) || it.contains("payload.bin", true) || it.contains("super", true)
        } || detectedFormat.contains("payload.bin") || detectedFormat.contains("Boot/Recovery")

        return FirmwareAnalysisReport(
            fileName = fileName,
            fileSizeBytes = fileSize,
            detectedFormat = detectedFormat,
            sha256 = sha256,
            detectedPartitions = detectedPartitions.take(25),
            metadataLines = metadataLines,
            hasBootOrPayload = hasBootOrPayload
        )
    }

    private fun detectFormat(name: String, header: ByteArray, len: Int): String {
        val lower = name.lowercase()
        val magicAscii = if (len >= 8) String(header, 0, 8, Charsets.ISO_8859_1) else ""
        return when {
            magicAscii.startsWith("CrAU") || lower == "payload.bin" -> "Android OTA payload.bin (CrAU)"
            magicAscii.startsWith("ANDROID!") -> "Android Boot/Recovery Image (ANDROID!)"
            len >= 4 && header[0] == 0x3A.toByte() && header[1] == 0xFF.toByte() &&
                header[2] == 0x26.toByte() && header[3] == 0xED.toByte() -> "Android Sparse Image"
            magicAscii.startsWith("PK") || lower.endsWith(".zip") -> "ZIP Firmware / OTA / Recovery Archive"
            lower.endsWith(".tar.md5") -> "Samsung TAR.MD5 Package"
            lower.endsWith(".tar") -> "TAR Firmware Package"
            lower.endsWith(".ofp") -> "OPPO / Realme OFP Encrypted/Packed Firmware"
            lower.endsWith(".ozip") -> "OPPO OZIP Package"
            lower.endsWith(".pac") -> "UNISOC / Spreadtrum PAC Firmware"
            lower.endsWith(".kdz") -> "LG KDZ Firmware"
            lower.endsWith(".tot") -> "LG TOT Firmware"
            lower.endsWith(".xml") -> "XML Flashing Configuration"
            lower.endsWith(".dat.br") -> "Brotli Compressed System Image (.dat.br)"
            lower.endsWith(".dat") -> "Android Partition Data (.dat)"
            lower.endsWith(".img") -> "Raw Partition Image (.img)"
            lower.endsWith(".bin") -> "Binary Firmware (.bin)"
            else -> "ملف ثنائي / حزمة غير قياسية"
        }
    }

    fun extractImagesFromZip(
        context: Context,
        uri: Uri,
        targetNames: Set<String> = setOf("boot.img", "init_boot.img", "vendor_boot.img", "dtbo.img", "vbmeta.img", "recovery.img"),
        onLog: (String) -> Unit
    ): List<java.io.File> {
        val outDir = java.io.File(
            context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir,
            "RMO_Extracted"
        ).apply { mkdirs() }

        val extracted = mutableListOf<java.io.File>()
        context.contentResolver.openInputStream(uri)?.use { raw ->
            ZipInputStream(raw).use { zis ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val entry = zis.nextEntry ?: break
                    val baseName = entry.name.substringAfterLast('/')
                    if (!entry.isDirectory && (targetNames.any { baseName.equals(it, ignoreCase = true) } || baseName.endsWith(".img", true))) {
                        if (extracted.size >= 12) break
                        val outFile = java.io.File(outDir, baseName)
                        outFile.outputStream().use { fos ->
                            while (true) {
                                val r = zis.read(buffer)
                                if (r <= 0) break
                                fos.write(buffer, 0, r)
                            }
                        }
                        extracted.add(outFile)
                        onLog("✓ Extracted: $baseName -> ${outFile.absolutePath}")
                    }
                }
            }
        }
        return extracted
    }
}
