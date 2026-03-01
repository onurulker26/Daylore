package com.onurulker.daylore.network

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.onurulker.daylore.BuildConfig
import com.onurulker.daylore.model.EventCategory
import com.onurulker.daylore.network.model.GeminiContent
import com.onurulker.daylore.network.model.GeminiPart
import com.onurulker.daylore.network.model.GeminiRequest
import com.onurulker.daylore.network.model.WikiEvent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.Calendar
import java.util.concurrent.TimeUnit

object GeminiModule {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    val api: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }
}

object GeminiCategoryService {

    private val gson = Gson()
    private val CATEGORIES = EventCategory.entries.joinToString(", ") { it.label }

    // -------------------------------------------------------------------------
    // ANA AKIŞ: filtrele + kategorile + eksik kategorileri tamamla
    // -------------------------------------------------------------------------
    suspend fun filterClassifyAndFill(events: List<WikiEvent>): Pair<List<WikiEvent>, Map<String, EventCategory>> {
        if (events.isEmpty()) return Pair(emptyList(), emptyMap())

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            val cats = regexFallback(events)
            return Pair(events, cats)
        }

        // 1. AŞAMA: Filtrele + kategorile
        val (filtered, catMap) = try {
            filterAndClassify(events, apiKey)
        } catch (e: Exception) {
            Log.e("GeminiService", "Filtre/sınıf hatası: ${e.message}")
            Pair(events, regexFallback(events))
        }

        val safeFiltered = if (filtered.size >= 3) filtered else events
        val safeCatMap = catMap.ifEmpty { regexFallback(safeFiltered) }

        // 2. AŞAMA: Eksik kategorileri bul
        val coveredCategories = safeFiltered.map { event ->
            safeCatMap[event.uniqueId] ?: EventCategory.detect(event.text, event.title, event.pageDescription)
        }.toSet()

        val missingCategories = EventCategory.entries.filter { it !in coveredCategories }

        Log.d("GeminiService", "Kapsanan: ${coveredCategories.map { it.label }} | Eksik: ${missingCategories.map { it.label }}")

        // 3. AŞAMA: Eksik kategoriler için tarihi bilgi üret
        val fillEvents = if (missingCategories.isNotEmpty()) {
            try {
                generateFillEvents(missingCategories, apiKey)
            } catch (e: Exception) {
                Log.e("GeminiService", "Doldurma hatası: ${e.message}")
                emptyList()
            }
        } else emptyList()

        // Birleştir — Wikipedia olayları önce, üretilen olaylar sona
        val combined = safeFiltered + fillEvents
        val combinedCatMap = safeCatMap + fillEvents.associate { event ->
            event.uniqueId to (EventCategory.fromLabel(event.pageDescription) ?: EventCategory.OTHER)
        }

        return Pair(combined, combinedCatMap)
    }

    // -------------------------------------------------------------------------
    // AŞAMA 1: Mevcut olayları filtrele ve kategorile
    // -------------------------------------------------------------------------
    private suspend fun filterAndClassify(
        events: List<WikiEvent>,
        apiKey: String
    ): Pair<List<WikiEvent>, Map<String, EventCategory>> {

        val eventLines = events.mapIndexed { i, e ->
            "$i. [${e.year}] ${e.title} — ${e.text.take(180)}"
        }.joinToString("\n")

        val prompt = """
Sen, Türkiye odaklı bir tarih uygulaması için içerik küratörüsün.

Aşağıdaki olaylardan en iyi 8-10 tanesini seç:
1. Türkiye veya Osmanlı ile ilgili olaylar (EN YÜKSEK öncelik)
2. Türk insanının hayatını etkileyen olaylar
3. Küresel öneme sahip büyük olaylar (büyük savaşlar, uzay, bilim devrimi)

Her seçilen olay için şu kategorilerden birini ata: $CATEGORIES

Olaylar:
$eventLines

YALNIZCA şu JSON formatında yanıt ver:
{"keep":[index_listesi],"categories":["kategori1","kategori2",...]}

"keep" ve "categories" aynı uzunlukta olmalı.
""".trimIndent()

        val raw = callGemini(apiKey, prompt) ?: return Pair(events, regexFallback(events))
        Log.d("GeminiService", "Filtre yanıtı: $raw")

        val obj = gson.fromJson(cleanJson(raw), Map::class.java)

        @Suppress("UNCHECKED_CAST")
        val keepRaw = obj["keep"] as? List<Double> ?: emptyList()
        val keepIndices = keepRaw.map { it.toInt() }.filter { it in events.indices }

        @Suppress("UNCHECKED_CAST")
        val catLabels = obj["categories"] as? List<String> ?: emptyList()

        val filteredEvents = keepIndices.map { events[it] }
        val categoryMap = filteredEvents.mapIndexed { i, event ->
            val label = catLabels.getOrNull(i) ?: ""
            event.uniqueId to (EventCategory.fromLabel(label) ?: EventCategory.detect(
                event.text, event.title, event.pageDescription
            ))
        }.toMap()

        return Pair(filteredEvents, categoryMap)
    }

    // -------------------------------------------------------------------------
    // AŞAMA 2: Eksik kategoriler için tarihi bilgi üret
    // -------------------------------------------------------------------------
    private suspend fun generateFillEvents(
        missingCategories: List<EventCategory>,
        apiKey: String
    ): List<WikiEvent> {

        val cal = Calendar.getInstance()
        val monthName = listOf(
            "Ocak","Şubat","Mart","Nisan","Mayıs","Haziran",
            "Temmuz","Ağustos","Eylül","Ekim","Kasım","Aralık"
        )[cal.get(Calendar.MONTH)]
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val catList = missingCategories.joinToString(", ") { it.label }

        val prompt = """
Bugün $dayNum $monthName. Bu kategorilerin her biri için tam olarak 1 adet kısa tarihi bilgi yaz: $catList

Kurallar:
- GERÇEK tarihi olaylar olmalı (uydurma yok)
- Mümkünse $dayNum $monthName tarihinde olmuş; yoksa bu kategoriden ilginç bir olay
- Türkiye veya dünya tarihine ait, ilgi çekici
- text alanı 2-3 cümle özlü açıklama

YALNIZCA şu JSON array formatında yanıt ver:
[{"category":"KategoriAdı","year":1985,"title":"Başlık","text":"Açıklama metni."},...]
""".trimIndent()

        val raw = callGemini(apiKey, prompt) ?: return emptyList()
        Log.d("GeminiService", "Doldurma yanıtı: $raw")

        return try {
            val listType = object : com.google.gson.reflect.TypeToken<List<Map<String, Any>>>() {}.type
            val items: List<Map<String, Any>> = gson.fromJson(cleanJson(raw), listType)

            items.mapNotNull { item ->
                val catLabel = item["category"] as? String ?: return@mapNotNull null
                val category = EventCategory.fromLabel(catLabel) ?: return@mapNotNull null
                val year = (item["year"] as? Double)?.toInt() ?: 0
                val title = item["title"] as? String ?: return@mapNotNull null
                val text  = item["text"]  as? String ?: return@mapNotNull null

                // pageDescription alanına kategoriyi saklıyoruz (birleştirme sırasında kategori eşleme için)
                WikiEvent(
                    year = year,
                    text = text,
                    pages = listOf(
                        com.onurulker.daylore.network.model.WikiPage(
                            title = title,
                            description = category.label // kategori bilgisini buraya saklıyoruz
                        )
                    ),
                    isAiGenerated = true
                )
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Doldurma parse hatası: ${e.message}")
            emptyList()
        }
    }

    // -------------------------------------------------------------------------
    // YARDIMCI
    // -------------------------------------------------------------------------
    private suspend fun callGemini(apiKey: String, prompt: String): String? {
        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt))))
        )
        val response = GeminiModule.api.generateContent(apiKey, request)
        return response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
    }

    private fun cleanJson(raw: String): String {
        val s = raw.trim()
        return if (s.startsWith("```")) s.substringAfter("\n").substringBeforeLast("```").trim() else s
    }

    private fun regexFallback(events: List<WikiEvent>): Map<String, EventCategory> =
        events.associate { e ->
            e.uniqueId to EventCategory.detect(e.text, e.title, e.pageDescription)
        }
}
