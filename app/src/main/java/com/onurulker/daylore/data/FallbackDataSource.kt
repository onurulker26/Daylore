package com.onurulker.daylore.data

import com.onurulker.daylore.model.EventCategory
import com.onurulker.daylore.network.model.WikiEvent
import com.onurulker.daylore.network.model.WikiPage

/**
 * Her kategori için 1 hazır tarihi bilgi.
 * Gemini API'si veya network erişimi olmasa bile her kategori kapsanır.
 * Tüm olaylar gerçek tarihi kayıtlara dayanmaktadır.
 */
object FallbackDataSource {

    private fun makeEvent(year: Int, title: String, text: String, category: EventCategory): WikiEvent =
        WikiEvent(
            year = year,
            text = text,
            pages = listOf(WikiPage(title = title, description = category.label)),
            isAiGenerated = true
        )

    val eventsByCategory: Map<EventCategory, WikiEvent> = mapOf(

        EventCategory.SPORT to makeEvent(
            year = 1948,
            title = "Türkiye'nin İlk Olimpiyat Altın Madalyası",
            text = "1948 Londra Olimpiyatları'nda güreşçi Yaşar Doğu, Türkiye'ye ilk olimpiyat altın madalyasını kazandırdı. " +
                   "Bu zafer, Türk güreş geleneğinin uluslararası arenada tanınmasının başlangıcı oldu.",
            category = EventCategory.SPORT
        ),

        EventCategory.POLITICS to makeEvent(
            year = 1923,
            title = "Türkiye Cumhuriyeti'nin İlanı",
            text = "29 Ekim 1923'te Mustafa Kemal Atatürk önderliğinde Türkiye Cumhuriyeti ilan edildi. " +
                   "Osmanlı İmparatorluğu'nun ardından kurulan yeni cumhuriyet, modern ve laik bir devlet anlayışını benimsedi.",
            category = EventCategory.POLITICS
        ),

        EventCategory.WAR to makeEvent(
            year = 1915,
            title = "Çanakkale Zaferi",
            text = "18 Mart 1915'te Osmanlı kuvvetleri, deniz saldırısında İtilaf Devletleri donanmasını Çanakkale Boğazı'nda durdurdu. " +
                   "Bu zafer, İngiltere ve Fransa'nın Boğazları geçme planlarını çökertti ve Türk direnişinin sembolü oldu.",
            category = EventCategory.WAR
        ),

        EventCategory.SCIENCE to makeEvent(
            year = 1953,
            title = "DNA'nın Çift Sarmal Yapısının Keşfi",
            text = "Watson ve Crick, 1953'te Science dergisinde DNA'nın çift sarmal yapısını dünyaya duyurdu. " +
                   "Bu keşif, modern genetiğin temel taşı oldu ve tıpta gen teknolojisi çağını başlattı.",
            category = EventCategory.SCIENCE
        ),

        EventCategory.TECH to makeEvent(
            year = 1991,
            title = "World Wide Web'in Kamuya Açılması",
            text = "Tim Berners-Lee 1991'de World Wide Web'i kamuya açık hale getirdi. " +
                   "Bu icat, insanlığın bilgiye erişim biçimini kökten değiştirdi ve dijital çağın kapılarını araladı.",
            category = EventCategory.TECH
        ),

        EventCategory.HISTORY to makeEvent(
            year = 1453,
            title = "İstanbul'un Fethi",
            text = "29 Mayıs 1453'te Fatih Sultan Mehmed komutasındaki Osmanlı ordusu İstanbul'u fethetti. " +
                   "Bizans İmparatorluğu'nun sona ermesiyle Ortaçağ kapandı ve modern tarih başladı; İstanbul üç kıtaya hükmeden bir imparatorluk başkentine dönüştü.",
            category = EventCategory.HISTORY
        ),

        EventCategory.ART to makeEvent(
            year = 1928,
            title = "Türk Harf Devrimi",
            text = "1928'de Türkiye, Arap alfabesinden Latin kökenli yeni Türk alfabesine geçti. " +
                   "Atatürk'ün başlattığı bu kültür devrimi, okur-yazarlığı büyük ölçüde artırdı ve Türkçeyi görsel sanatlarda da dönüştürdü.",
            category = EventCategory.ART
        ),

        EventCategory.SPACE to makeEvent(
            year = 1969,
            title = "Ay'a İlk İnsanlı İniş",
            text = "20 Temmuz 1969'da Apollo 11 görevi kapsamında Neil Armstrong ve Buzz Aldrin, insanlık tarihinin ilk Ay yürüyüşünü gerçekleştirdi. " +
                   "Armstrong'ın 'Bu benim için küçük bir adım, insanlık için dev bir sıçrayış' sözleri tarihe geçti.",
            category = EventCategory.SPACE
        ),

        EventCategory.DISASTER to makeEvent(
            year = 1999,
            title = "1999 Marmara Depremi",
            text = "17 Ağustos 1999'da Kocaeli merkezli 7,6 büyüklüğündeki deprem 17.000'den fazla kişinin hayatını kaybetmesine yol açtı. " +
                   "Türkiye'nin en büyük doğal afetlerinden biri olan bu deprem, kentsel dönüşüm ve depreme hazırlık politikalarını köklü biçimde değiştirdi.",
            category = EventCategory.DISASTER
        ),

        EventCategory.ECONOMY to makeEvent(
            year = 1929,
            title = "Büyük Buhran'ın Başlangıcı",
            text = "24 Ekim 1929'da 'Kara Perşembe' olarak tarihe geçen gün Wall Street borsası çöktü. " +
                   "Başlayan Büyük Buhran, tüm dünyayı etkileyen ekonomik kriz yıllarına, milyonlarca kişinin işsizliğine ve siyasi dengelerin alt üst olmasına yol açtı.",
            category = EventCategory.ECONOMY
        ),

        EventCategory.OTHER to makeEvent(
            year = 1945,
            title = "Türkiye'nin BM'ye Katılımı",
            text = "1945'te Türkiye, Birleşmiş Milletler'in kurucu üyeleri arasında yer aldı. " +
                   "Uluslararası barış ve iş birliğini hedefleyen bu örgüte katılım, Türkiye'nin küresel diplomaside aktif rol almaya başlamasının simgesi oldu.",
            category = EventCategory.OTHER
        )
    )
}
