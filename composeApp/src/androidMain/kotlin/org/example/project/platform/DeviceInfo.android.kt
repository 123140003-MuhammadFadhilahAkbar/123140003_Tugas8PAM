package org.example.project.platform

// ================================================================
// DeviceInfo.android.kt — actual class (GANTI YANG LAMA)
// Lokasi: src/androidMain/kotlin/org/example/project/platform/DeviceInfo.android.kt
// ================================================================

import android.content.Context
import android.os.Build
import kotlin.math.pow
import kotlin.math.sqrt

actual class DeviceInfo(private val context: Context) {

    actual fun getDeviceName(): String =
        "${Build.MANUFACTURER} ${Build.MODEL}"

    actual fun getOsVersion(): String =
        "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

    actual fun getAppVersion(): String = try {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName ?: "1.0.0"
    } catch (e: Exception) { "1.0.0" }

    actual fun isTablet(): Boolean {
        val metrics    = context.resources.displayMetrics
        val widthInch  = metrics.widthPixels  / metrics.xdpi
        val heightInch = metrics.heightPixels / metrics.ydpi
        return sqrt(widthInch.pow(2) + heightInch.pow(2)) >= 7.0
    }
}
