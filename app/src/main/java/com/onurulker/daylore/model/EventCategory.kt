package com.onurulker.daylore.model

import androidx.compose.ui.graphics.Color
import com.onurulker.daylore.ui.theme.*

/**
 * Genişletilmiş kategori seti — Gemini AI tarafından sınıflandırılır.
 * Gemini API anahtarı yoksa detectByRegex() devreye girer.
 */
enum class EventCategory(
    val label: String,
    val emoji: String,
    val color: Color
) {
    SPORT(       "Spor",          "⚽",  CategorySport),
    POLITICS(    "Siyaset",       "🏛️",  CategoryPolitics),
    WAR(         "Savaş",         "⚔️",  CategoryWar),
    SCIENCE(     "Bilim",         "🔬",  CategoryScience),
    TECH(        "Teknoloji",     "💻",  CategoryTech),
    HISTORY(     "Tarih",         "📜",  CategoryHistory),
    ART(         "Sanat",         "🎨",  CategoryArt),
    SPACE(       "Uzay",          "🚀",  CategorySpace),
    DISASTER(    "Felaket",       "🌋",  CategoryDisaster),
    ECONOMY(     "Ekonomi",       "💰",  CategoryEconomy),
    OTHER(       "Diğer",         "📖",  CategoryOther);

    val display: String get() = "$emoji $label"

    companion object {

        /** Gemini'nin döndürdüğü Türkçe label'dan enum bul */
        fun fromLabel(label: String): EventCategory? =
            entries.firstOrNull { it.label.equals(label.trim(), ignoreCase = true) }

        /**
         * Regex tabanlı fallback — Gemini kullanılamadığında devreye girer.
         * text = olay metni, title = sayfa başlığı, description = Wikipedia kısa açıklaması
         */
        fun detect(text: String, title: String = "", description: String = ""): EventCategory {
            val combined = "${description} ${title} ${text}".lowercase()
            return when {
                Regex("""\b(savaş|muharebe|kuşatma|bombardıman|katliam|soykırım|darbe|war|battle|siege|massacre|genocide|coup|invasion|blitzkrieg|troops)\b""").containsMatchIn(combined) -> WAR
                Regex("""\b(uzay|astronot|roket|uydu|gezewen|galaksi|nasa|apollo|space|astronaut|rocket|satellite|planet|galaxy|lunar|orbit)\b""").containsMatchIn(combined) -> SPACE
                Regex("""\b(internet|bilgisayar|yazılım|yapay zeka|çip|akıllı telefon|sosyal medya|google|apple\b|microsoft|facebook|twitter|computer|software|ai\b|chip|smartphone|algorithm|cyber)\b""").containsMatchIn(combined) -> TECH
                Regex("""\b(bilim|keşif|icat|fizik|kimya|biyoloji|tıp|aşı|genetik|evrim|nükleer|science|discovery|invention|medicine|vaccine|genetics|evolution|nuclear|quantum|dna)\b""").containsMatchIn(combined) -> SCIENCE
                Regex("""\b(seçim|cumhurbaşkan|başbakan|meclis|hükümet|antlaşma|anayasa|bağımsızlık|devrim|election|president|parliament|government|treaty|constitution|independence|revolution|chancellor|republic)\b""").containsMatchIn(combined) -> POLITICS
                Regex("""\b(deprem|tsunami|volkan|sel|kasırga|yangın|earthquake|volcano|flood|hurricane|wildfire|disaster|famine|kıtlık)\b""").containsMatchIn(combined) -> DISASTER
                Regex("""\b(borsa|ekonomi|banka|kriz|enflasyon|döviz|stock|economy|bank|crisis|inflation|currency|recession|gdp|imf)\b""").containsMatchIn(combined) -> ECONOMY
                Regex("""\b(müzik|konser|film|tiyatro|roman|edebiyat|sanat|ödül|oscar|grammy|music|film|theatre|literature|painting|museum|award|nobel edebiyat)\b""").containsMatchIn(combined) -> ART
                Regex("""\b(futbol|basketbol|tenis|olimpiyat|şampiyona|maç|lig|kupa|atletizm|football|basketball|tennis|olympic|championship|league|cup\b|marathon|formula 1|f1\b|nba|fifa|uefa)\b""").containsMatchIn(combined) -> SPORT
                Regex("""\b(imparatorluk|krallık|uygarlık|antik|ortaçağ|osmanlı|bizans|roma|han|feodal|empire|kingdom|civilization|ancient|medieval|ottoman|roman\b|dynasty|viking|crusade)\b""").containsMatchIn(combined) -> HISTORY
                else -> OTHER
            }
        }
    }
}
