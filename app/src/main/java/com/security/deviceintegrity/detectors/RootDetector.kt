package com.security.deviceintegrity.detectors

import com.security.deviceintegrity.model.RiskResult
import java.io.File

class RootDetector {

    fun checkRoot(): RiskResult {
        val rootPaths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su",
            "/sbin/.magisk",
            "/data/adb/magisk",
            "/data/adb/modules"
        )

        var isRooted = false
        for (path in rootPaths) {
            if (File(path).exists()) {
                isRooted = true
                break
            }
        }

        return RiskResult(
            name = "Root Access",
            description = if (isRooted) "Device is rooted (su binary or Magisk files found)." else "No root access detected.",
            recommendation = "Remove root access (unroot device) to ensure operating system integrity and prevent unauthorized system-level modifications.",
            scoreImpact = if (isRooted) 30 else 0,
            isDetected = isRooted
        )
    }
}
