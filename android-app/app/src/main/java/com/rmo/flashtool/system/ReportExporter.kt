package com.rmo.flashtool.system

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.rmo.flashtool.model.RepairLogEntry
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object ReportExporter {

    fun exportTxt(context: Context, logs: List<RepairLogEntry>): File {
        val file = File(context.getExternalFilesDir(null) ?: context.filesDir, "RMO_Repair_Report.txt")
        val sb = StringBuilder()
        sb.appendLine("=== RMO FLASH TOOL — سجل الصيانة والأمان ===")
        logs.forEach { log ->
            sb.appendLine("----------------------------------------")
            sb.appendLine("ID: ${log.id} | الوقت: ${log.timestamp}")
            sb.appendLine("العملية: ${log.operation}")
            sb.appendLine("الجهاز: ${log.deviceLabel}")
            sb.appendLine("المحرك: ${log.engineVersion}")
            sb.appendLine("البرامج الثابتة: ${log.firmwareName}")
            sb.appendLine("نتيجة التحقق: ${log.verificationResult}")
            sb.appendLine("الحالة: ${log.status}")
            sb.appendLine("ملاحظات: ${log.notes}")
        }
        file.writeText(sb.toString())
        return file
    }

    fun exportJson(context: Context, logs: List<RepairLogEntry>): File {
        val file = File(context.getExternalFilesDir(null) ?: context.filesDir, "RMO_Repair_Report.json")
        val arr = JSONArray()
        logs.forEach { log ->
            arr.put(JSONObject().apply {
                put("id", log.id)
                put("timestamp", log.timestamp)
                put("operation", log.operation)
                put("device", log.deviceLabel)
                put("engineVersion", log.engineVersion)
                put("firmwareName", log.firmwareName)
                put("verificationResult", log.verificationResult)
                put("status", log.status)
                put("notes", log.notes)
            })
        }
        file.writeText(arr.toString(2))
        return file
    }

    fun exportHtml(context: Context, logs: List<RepairLogEntry>): File {
        val file = File(context.getExternalFilesDir(null) ?: context.filesDir, "RMO_Repair_Report.html")
        val rows = logs.joinToString("\n") { log ->
            "<tr><td>${log.timestamp}</td><td>${log.operation}</td><td>${log.deviceLabel}</td><td>${log.firmwareName}</td><td>${log.status}</td></tr>"
        }
        val html = """
            <!DOCTYPE html>
            <html lang="ar" dir="rtl">
            <head><meta charset="utf-8"><title>RMO FLASH TOOL Report</title>
            <style>body{font-family:sans-serif;background:#071316;color:#e6fff9;padding:24px;}
            table{width:100%;border-collapse:collapse;}th,td{border:1px solid #14b8a6;padding:8px;text-align:right;}
            th{background:#0d2024;color:#00e5b4;}</style></head>
            <body><h2>تقرير صيانة RMO FLASH TOOL</h2>
            <table><tr><th>الوقت</th><th>العملية</th><th>الجهاز</th><th>الروم</th><th>الحالة</th></tr>
            $rows
            </table></body></html>
        """.trimIndent()
        file.writeText(html)
        return file
    }

    fun exportPdf(context: Context, logs: List<RepairLogEntry>): File {
        val file = File(context.getExternalFilesDir(null) ?: context.filesDir, "RMO_Repair_Report.pdf")
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply { textSize = 12f }
        var y = 40f
        canvas.drawText("RMO FLASH TOOL - Security & Repair Report", 40f, y, paint)
        y += 28f
        logs.take(15).forEach { log ->
            canvas.drawText("${log.timestamp} | ${log.operation} | ${log.deviceLabel} | ${log.status}", 40f, y, paint)
            y += 20f
        }
        doc.finishPage(page)
        file.outputStream().use { doc.writeTo(it) }
        doc.close()
        return file
    }
}
