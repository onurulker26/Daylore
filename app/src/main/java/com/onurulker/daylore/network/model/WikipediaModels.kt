package com.onurulker.daylore.network.model

import com.google.gson.annotations.SerializedName

data class OnThisDayResponse(
    @SerializedName("events") val events: List<WikiEvent> = emptyList(),
    @SerializedName("births") val births: List<WikiBirth> = emptyList()
)

data class WikiEvent(
    @SerializedName("year") val year: Int = 0,
    @SerializedName("text") val text: String = "",
    @SerializedName("pages") val pages: List<WikiPage> = emptyList(),
    val isAiGenerated: Boolean = false  // Gemini tarafından üretildi, Wikipedia'dan gelmedi
) {
    val title: String get() = pages.firstOrNull()?.title?.replace("_", " ") ?: text.take(60)
    val imageUrl: String? get() = pages.firstOrNull { it.thumbnail != null }?.thumbnail?.source?.ensureHttps() 
        ?: pages.firstOrNull { it.originalImage != null }?.originalImage?.source?.ensureHttps()
    val pageUrl: String get() = pages.firstOrNull()?.content_urls?.mobile?.page ?: ""
    val excerpt: String get() = pages.firstOrNull()?.extract ?: text
    val pageDescription: String get() = pages.firstOrNull()?.description ?: ""
    val uniqueId: String get() = "${year}_${title.take(30)}"
}

data class WikiBirth(
    @SerializedName("year") val year: Int = 0,
    @SerializedName("text") val text: String = "",
    @SerializedName("pages") val pages: List<WikiPage> = emptyList()
) {
    val name: String get() = pages.firstOrNull()?.title?.replace("_", " ") ?: text.take(40)
    val imageUrl: String? get() = pages.firstOrNull { it.thumbnail != null }?.thumbnail?.source?.ensureHttps()
        ?: pages.firstOrNull { it.originalImage != null }?.originalImage?.source?.ensureHttps()
    val description: String get() = pages.firstOrNull()?.description ?: ""
    val excerpt: String get() = pages.firstOrNull()?.extract ?: text
    val pageUrl: String get() = pages.firstOrNull()?.content_urls?.mobile?.page ?: ""
}

data class WikiPage(
    @SerializedName("title") val title: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("extract") val extract: String = "",
    @SerializedName("thumbnail") val thumbnail: WikiThumbnail? = null,
    @SerializedName("originalimage") val originalImage: WikiThumbnail? = null,
    @SerializedName("content_urls") val content_urls: WikiContentUrls? = null
)

data class WikiThumbnail(
    @SerializedName("source") val source: String = ""
)

data class WikiContentUrls(
    @SerializedName("mobile") val mobile: WikiUrl? = null,
    @SerializedName("desktop") val desktop: WikiUrl? = null
)

data class WikiUrl(
    @SerializedName("page") val page: String = ""
)

// Protocol-relative URL'leri (//upload.wikimedia.org/...) HTTPS'e çevir
private fun String.ensureHttps(): String = when {
    startsWith("//") -> "https:$this"
    startsWith("http://") -> replace("http://", "https://")
    else -> this
}
