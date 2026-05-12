package com.security.deviceintegrity.engine

import android.content.Context
import com.security.deviceintegrity.detectors.AppDetector
import com.security.deviceintegrity.detectors.BuildTagDetector
import com.security.deviceintegrity.detectors.EmulatorDetector
import com.security.deviceintegrity.detectors.RootDetector
import com.security.deviceintegrity.detectors.SecurityDetector
import com.security.deviceintegrity.model.RiskResult

class RiskEngine(context: Context) {

    private val rootDetector = RootDetector()
    private val emulatorDetector = EmulatorDetector()
    private val securityDetector = SecurityDetector(context)
    private val buildTagDetector = BuildTagDetector()
    private val appDetector = AppDetector(context)

    fun evaluateDevice(): Pair<Int, List<RiskResult>> {
        val results = mutableListOf<RiskResult>()

        // Run all detections
        results.add(rootDetector.checkRoot())
        results.add(emulatorDetector.checkEmulator())
        results.addAll(securityDetector.checkSecurity())
        results.add(buildTagDetector.checkBuildTags())
        results.add(appDetector.checkDangerousApps())

        // Calculate total score
        var totalScore = 0
        for (result in results) {
            if (result.isDetected) {
                totalScore += result.scoreImpact
            }
        }

        // Cap score at 100 max
        if (totalScore > 100) {
            totalScore = 100
        }

        return Pair(totalScore, results)
    }
}
