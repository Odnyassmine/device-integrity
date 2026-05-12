package com.security.deviceintegrity.detectors

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.provider.Settings
import com.security.deviceintegrity.model.RiskResult

class SecurityDetector(private val context: Context) {

    fun checkSecurity(): List<RiskResult> {
        val results = mutableListOf<RiskResult>()

        // 1. Developer Options / USB Debugging
        val isDebugEnabled = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.ADB_ENABLED, 0
        ) != 0

        results.add(
            RiskResult(
                name = "USB Debugging",
                description = if (isDebugEnabled) "Developer mode and USB debugging are enabled." else "USB debugging is disabled.",
                recommendation = "Disable Developer Options and USB Debugging to prevent unauthorized access via USB.",
                scoreImpact = if (isDebugEnabled) 10 else 0,
                isDetected = isDebugEnabled
            )
        )

        // 2. Unknown Sources
        val isUnknownSourcesEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            @Suppress("DEPRECATION")
            Settings.Secure.getInt(
                context.contentResolver,
                Settings.Secure.INSTALL_NON_MARKET_APPS, 0
            ) != 0
        }

        results.add(
            RiskResult(
                name = "Unknown Sources",
                description = if (isUnknownSourcesEnabled) "Installations from unknown sources may be permitted." else "Unknown sources are restricted.",
                recommendation = "Restrict app installations to official app stores (like Google Play) to prevent malware.",
                scoreImpact = if (isUnknownSourcesEnabled) 10 else 0,
                isDetected = isUnknownSourcesEnabled
            )
        )

        // 3. Screen Lock
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isScreenLockSecure = keyguardManager?.isDeviceSecure == true

        results.add(
            RiskResult(
                name = "Insecure Lock Screen",
                description = if (!isScreenLockSecure) "No PIN, Password, or Pattern lock is set." else "Screen lock is secured.",
                recommendation = "Set up a strong PIN, Password, or Pattern lock to protect physical access to the device.",
                scoreImpact = if (!isScreenLockSecure) 20 else 0,
                isDetected = !isScreenLockSecure
            )
        )

        return results
    }
}
