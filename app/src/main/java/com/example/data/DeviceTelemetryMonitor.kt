package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.view.Display
import android.view.WindowManager
import java.io.File
import kotlin.math.roundToInt

data class DeviceTelemetry(
    val usedRamMb: Long = 0L,
    val availableRamMb: Long = 0L,
    val totalRamMb: Long = 1L,
    val ramUsagePercent: Int = 0,
    val batteryTempC: Float = 0f,
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val displayRefreshHz: Int = 60,
    val maxSupportedHz: Int = 60,
    val isFreeFireInstalled: Boolean = false,
    val isFreeFireMaxInstalled: Boolean = false
)

class DeviceTelemetryMonitor(private val context: Context) {

    fun snapshot(): DeviceTelemetry {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPercent = ((usedMb.toFloat() / totalMb.toFloat()) * 100f).roundToInt().coerceIn(0, 100)

        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = rawTemp / 10f
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val (currentHz, maxHz) = queryRefreshRates()

        return DeviceTelemetry(
            usedRamMb = usedMb,
            availableRamMb = availMb,
            totalRamMb = totalMb,
            ramUsagePercent = ramPercent,
            batteryTempC = tempC,
            batteryPercent = batteryPct,
            isCharging = isCharging,
            displayRefreshHz = currentHz,
            maxSupportedHz = maxHz,
            isFreeFireInstalled = isPackageInstalled(GameEdition.FREE_FIRE.packageName),
            isFreeFireMaxInstalled = isPackageInstalled(GameEdition.FREE_FIRE_MAX.packageName)
        )
    }

    @Suppress("DEPRECATION")
    private fun queryRefreshRates(): Pair<Int, Int> {
        return try {
            val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.display
            } else {
                val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                wm?.defaultDisplay
            }
            val current = display?.refreshRate?.roundToInt()?.coerceAtLeast(30) ?: 60
            val max = display?.supportedModes
                ?.maxOfOrNull { it.refreshRate.roundToInt() }
                ?.coerceAtLeast(current) ?: current
            current to max
        } catch (_: Exception) {
            60 to 60
        }
    }

    fun isPackageInstalled(packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun clearAppCacheBytes(): Long {
        val cleared = deleteCacheContents(context.cacheDir)
        System.gc()
        return cleared
    }

    private fun deleteCacheContents(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var bytes = 0L
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                bytes += deleteCacheContents(child)
                child.delete()
            } else {
                val len = child.length()
                if (child.delete()) {
                    bytes += len
                }
            }
        }
        return bytes
    }

    fun buildLaunchIntent(edition: GameEdition): Intent? {
        return context.packageManager.getLaunchIntentForPackage(edition.packageName)
            ?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
    }
}
