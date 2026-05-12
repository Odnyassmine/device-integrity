package com.security.deviceintegrity.detectors

import android.content.Context
import android.content.pm.PackageManager
import com.security.deviceintegrity.model.RiskResult

class AppDetector(private val context: Context) {

    fun checkDangerousApps(): RiskResult {
        val dangerousPackages = listOf(
            "com.topjohnwu.magisk", // Magisk Manager
            "io.va.exposed", // VirtualXposed
            "de.robv.android.xposed.installer", // Xposed Installer
            "com.android.vending.billing.InAppBillingService.LUCK", // Lucky Patcher
            "com.chelpus.lackypatch", // Lucky Patcher
            "re.frida.server", // Frida
            "com.cg.android.pt", // GameGuardian
            "com.cih.gamecih" // GameCIH
        )

        val packageManager = context.packageManager
        var detectedApp = ""

        for (pkg in dangerousPackages) {
            try {
                packageManager.getPackageInfo(pkg, 0)
                detectedApp = pkg
                break
            } catch (e: PackageManager.NameNotFoundException) {
                // App not found, continue
            }
        }

        val isDetected = detectedApp.isNotEmpty()

        return RiskResult(
            name = "Dangerous Apps",
            description = if (isDetected) "Found potentially dangerous app: $detectedApp" else "No known dangerous apps found.",
            recommendation = "Uninstall hacking or rooting tools (like Magisk, Xposed, Lucky Patcher) as they can compromise system security.",
            scoreImpact = if (isDetected) 20 else 0,
            isDetected = isDetected
        )
    }
}
