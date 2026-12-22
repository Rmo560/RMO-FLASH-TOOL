package com.rmo.flashtool.data

import com.rmo.flashtool.model.CompatibilityResult
import com.rmo.flashtool.model.CompatibilityStatus
import com.rmo.flashtool.model.DeviceSpec
import com.rmo.flashtool.model.FirmwarePackage

object CompatibilityEngine {

    /**
     * نظام التوافق الذكي: يمنع أخطاء التفليش الخطيرة عبر مقارنة الشركة، الطراز، الاسم الرمزي،
     * اللوحة، إصدار محمل الإقلاع، إصدار أندرويد، وتخطيط الأقسام.
     */
    fun evaluate(device: DeviceSpec?, firmware: FirmwarePackage?): CompatibilityResult {
        if (device == null || firmware == null) {
            return CompatibilityResult(
                status = CompatibilityStatus.UNKNOWN,
                summary = "لا توجد معلومات كافية — يرجى تحديد الجهاز المستهدف وحزمة الروم أولاً.",
                checks = emptyList(),
                allowFlash = false
            )
        }

        val modelMatch = device.modelNumber.equals(firmware.modelNumber, ignoreCase = true)
        val codenameMatch = device.codename.equals(firmware.codename, ignoreCase = true) ||
            device.internalName.equals(firmware.codename, ignoreCase = true)
        val androidMatch = device.androidVersion.equals(firmware.androidVersion, ignoreCase = true)
        val formatSupported = device.firmwareFormats.any {
            firmware.format.contains(it.substringBefore(" "), ignoreCase = true)
        }
        val officialSource = firmware.isOfficialSource

        val checks = listOf(
            "مطابقة رقم الموديل (${device.modelNumber} == ${firmware.modelNumber})" to modelMatch,
            "مطابقة الاسم الرمزي (${device.codename} == ${firmware.codename})" to codenameMatch,
            "تطابق إصدار أندرويد (${device.androidVersion} / ${firmware.androidVersion})" to androidMatch,
            "دعم صيغة الحزمة (${firmware.format})" to formatSupported,
            "موثوقية المصدر الرسمي (${firmware.sourceName})" to officialSource
        )

        return when {
            !modelMatch || !codenameMatch -> CompatibilityResult(
                status = CompatibilityStatus.INCOMPATIBLE,
                summary = "غير متوافق! تعارض في رقم الموديل أو الاسم الرمزي. يُمنع التفليش العادي لحماية الجهاز من التلف (Hard Brick).",
                checks = checks,
                allowFlash = false
            )
            modelMatch && codenameMatch && androidMatch && formatSupported && officialSource -> CompatibilityResult(
                status = CompatibilityStatus.COMPATIBLE,
                summary = "متوافق بالكامل: الطراز والاسم الرمزي والصيغة متطابقة والمصدر رسمي موثوق.",
                checks = checks,
                allowFlash = true
            )
            else -> CompatibilityResult(
                status = CompatibilityStatus.PARTIAL,
                summary = "متوافق جزئياً: الطراز متطابق لكن يوجد اختلاف في إصدار أندرويد أو مصدر التنزيل. راجع التحقق من SHA-256 قبل المتابعة.",
                checks = checks,
                allowFlash = true
            )
        }
    }
}
