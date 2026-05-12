package com.security.deviceintegrity.detectors

import android.os.Build
import com.security.deviceintegrity.model.RiskResult

class EmulatorDetector {

    fun checkEmulator(): RiskResult {
        val isEmulator = Build.FINGERPRINT.contains("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.MANUFACTURER.contains("Genymotion") ||
                (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
                "google_sdk" == Build.PRODUCT ||
                Build.HARDWARE.contains("ranchu") ||
                Build.HARDWARE.contains("goldfish") ||
                Build.BOARD.contains("goldfish")

        return RiskResult(
            name = "Emulator Environment",
            description = if (isEmulator) "Device appears to be an emulator (e.g., Android Studio Emulator)." else "Device appears to be physical hardware.",
            recommendation = "Emulators are often used for security analysis and malicious activities. Use physical devices for secure applications.",
            scoreImpact = if (isEmulator) 15 else 0,
            isDetected = isEmulator
        )
    }
}
