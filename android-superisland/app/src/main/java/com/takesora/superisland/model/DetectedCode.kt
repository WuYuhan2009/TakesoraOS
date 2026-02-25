package com.takesora.superisland.model

data class DetectedCode(
    val type: CodeType,
    val code: String,
    val sourceApp: String? = null,
    val rawText: String
)
