package com.security.deviceintegrity.detectors

import android.os.Build
import com.security.deviceintegrity.model.RiskResult

class BuildTagDetector {

    fun checkBuildTags(): RiskResult {
        val buildTags = Build.TAGS
        val isTestKey = buildTags != null && buildTags.contains("test-keys")

        return RiskResult(
            name = "Test Keys Build",
            description = if (isTestKey) "Device is running an unofficial or custom ROM (test-keys found)." else "Device is running official firmware.",
            recommendation = "Flash official, signed firmware from the manufacturer to ensure system security.",
            scoreImpact = if (isTestKey) 20 else 0,
            isDetected = isTestKey
        )
    }
}
