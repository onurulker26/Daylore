package com.onurulker.daylore.network.model

import com.google.gson.annotations.SerializedName

// ---- Request ----
data class GeminiRequest(
    @SerializedName("contents") val contents: List<GeminiContent>,
    @SerializedName("generationConfig") val generationConfig: GeminiGenerationConfig = GeminiGenerationConfig()
)

data class GeminiContent(
    @SerializedName("parts") val parts: List<GeminiPart>
)

data class GeminiPart(
    @SerializedName("text") val text: String
)

data class GeminiGenerationConfig(
    @SerializedName("temperature") val temperature: Float = 0f,
    @SerializedName("maxOutputTokens") val maxOutputTokens: Int = 300,
    @SerializedName("responseMimeType") val responseMimeType: String = "application/json"
)

// ---- Response ----
data class GeminiResponse(
    @SerializedName("candidates") val candidates: List<GeminiCandidate> = emptyList()
)

data class GeminiCandidate(
    @SerializedName("content") val content: GeminiContent? = null
)
