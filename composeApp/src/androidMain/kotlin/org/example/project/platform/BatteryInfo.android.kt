package org.example.project.platform

// ================================================================
// BatteryInfo.android.kt — actual class (GANTI YANG LAMA)
// Lokasi: src/androidMain/kotlin/org/example/project/platform/BatteryInfo.android.kt
// ================================================================

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build

actual class BatteryInfo(private val context: Context) {

    private fun batteryIntent(): Intent? =
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

    actual fun getBatteryLevel(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            (context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager)
                .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } else {
            val intent = batteryIntent() ?: return -1
            val level  = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale  = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level < 0 || scale < 0) -1
            else (level * 100 / scale.toFloat()).toInt()
        }

    actual fun isCharging(): Boolean {
        val status = batteryIntent()
            ?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: return false
        return status == BatteryManager.BATTERY_STATUS_CHARGING ||
               status == BatteryManager.BATTERY_STATUS_FULL
    }

    actual fun getBatteryStatus(): String =
        when (batteryIntent()?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
            BatteryManager.BATTERY_STATUS_CHARGING     -> "Mengisi Daya"
            BatteryManager.BATTERY_STATUS_FULL         -> "Penuh"
            BatteryManager.BATTERY_STATUS_DISCHARGING,
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Tidak Mengisi Daya"
            else                                       -> "Tidak Diketahui"
        }
}
