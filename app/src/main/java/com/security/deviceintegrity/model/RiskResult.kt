package com.security.deviceintegrity.model

data class RiskResult(
    val name: String,
    val description: String,
    val recommendation: String,
    val scoreImpact: Int,
    val isDetected: Boolean
)
