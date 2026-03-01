<div align="center">
  <h1>🌌 Daylore</h1>
  <p><strong>Bugün Tarihte Ne Oldu? · Yapay Zeka Destekli Tarih Kürasyonu</strong></p>
  <p>
    <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android" alt="Platform" />
    <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin" alt="Language" />
    <img src="https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?style=flat-square&logo=jetpackcompose" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/AI-Google_Gemini-8E75B2?style=flat-square&logo=googlebard" alt="Gemini AI" />
    <img src="https://img.shields.io/badge/Architecture-MVVM-FFCA28?style=flat-square" alt="Architecture" />
  </p>
</div>

<br>

**Daylore**, her gün dünya ve Türkiye tarihinde o gün yaşanan en önemli olayları, doğan ünlü kişileri ve gelişmeleri yapay zeka süzgecinden geçirerek size sunan modern, neon ve cyberpunk temalı bir Android uygulamasıdır. Klasik, düz ansiklopedi verilerini Google Gemini AI ile harmanlar; onları en çok ilgi çekenlere göre önceliklendirir, etiketler ve harika bir UI (Kullanıcı Arayüzü) eşliğinde sergiler.

> 🇹🇷 **Türkiye Odaklı:** Wikipedia'daki sonsuz verilerin içinde kaybolmanızı önler; kendi ülkeniz ve kültürünüzle ilgili tarihi olayları sizin için önceliklendirir.

---

## 🚀 Özellikler (Features)

*   **🧠 Yapay Zeka Kürasyonu (Gemini 1.5 Flash):** Wikipedia API'sinden çekilen yüzlerce olayı okur, Türkiye ve global önem sırasına göre filtreler ve onları spesifik (Savaş, Bilim, Sanat vb.) kategorilere atar.
*   **🎨 Cyberpunk & Glassmorphism Tasarım:** Uygulama "Dark Navy" arka plan üzerine konumlandırılmış neon parıltılar (`Neon Cyan`, `Neon Pink`, `Neon Yellow`), özel lottie animasyonlu karşılama ekranları ve modern buzlu cam (Glassmorphism) görünümlü kartlar kullanır.
*   **💾 Çevrimdışı (Offline) Destek - Room:** Günlük veriyi AI işleminden sadece bir kez başarıyla geçirdiğinde anında yerel veritabanına (`Room`) kaydeder. İnternetiniz yokken bile o günün tarihi bilgileri ekrana milisaniyeler içerisinde dolar.
*   **🔥 Okuma Serisi (Streak):** Kullanıcıların tarihe duyduğu bağlantıyı koparmamak için her gün giriş yaptıklarında artan bir "Seri" sistemi (`SharedPreferences`) barındırır ve kilometreşlarına gelindiğinde ödüllendirir.
*   **📸 Görsel Ekran Görüntüsü ile Paylaşma (Snapshot Share):** Olayları sadece sıkıcı bir metin olarak değil, Composable UI üzerinden yakalanan anlık ekran çıktısı (`ImageBitmap`) ile estetik bir kart tasarımı halinde dışarıya (WhatsApp, Instagram, Twitter) paylaşma imkanı sunar!
*   **❤️ Favoriler:** İlginizi çeken tarihi olayları favorilerinize ekleyerek kendi kişiselleştirilmiş "Geçmişin Derinlikleri" arşivinizi oluşturabilirsiniz.
*   **🎂 Kategori ve "Bugün Doğanlar" Filtrelemesi:** Üstten dinamik kategori seçimi yapabilir veya "Bugün Doğanlar" yatay liste dizilimindeki profilleri kendi neon kartlarıyla Wikipedia entegrasyonlu şekilde inceleyebilirsiniz.

<br>

## 🛠️ Teknoloji Yığını (Tech Stack)

*   [**Kotlin**](https://kotlinlang.org/): Ana dil.
*   [**Jetpack Compose**](https://developer.android.com/jetpack/compose): Bildirime dayalı (declarative) Native UI geliştirme.
*   [**Google Gemini API**](https://ai.google.dev/): Metinleri filtrelemek ve JSON tabanlı kategorilere atamak için AI altyapısı.
*   [**Retrofit & OkHttp**](https://square.github.io/retrofit/): Wikipedia API istekleri için ağ istemcisi.
*   [**Room Database**](https://developer.android.com/training/data-storage/room): Çevrimdışı okuma, favoriler ve streaklerin kalıcı yerel veritabanı.
*   [**Coil**](https://coil-kt.github.io/coil/): Resim / Avatar yükleme aracı.
*   [**Lottie Compose**](https://airbnb.io/lottie/#/android-compose): Modern Splash Screen (Açılış Ekranı) animasyonları.
*   **Mimari:** Standart MVVM (Model-View-ViewModel), Repository Pattern, Coroutines ve Flow altyapısı.

<br>

## ⚙️ Nasıl Çalıştırılır? / Kurulum (Installation)

Daylore, verileri anlamlandırmak için **Google Gemini API** kullanır. Bu nedenle projenin cihazınızda derlenmesi için aşağıdaki adımları izleyerek kendi API anahtarınızı projeye eklemeniz gerekir.

1. Projeyi bilgisayarınıza klonlayın:
   ```bash
   git clone https://github.com/KULLANICI_ADINIZ/daylore.git
   ```
2. Android Studio'da projeyi açın.
3. Kök (root) dizinde bulunan `local.properties` dosyasına gidin (Eğer yoksa projeyi build ederek otomatik oluşturun).
4. Google AI Studio'dan kendi **Gemini API Anahtarınızı** edinin ve `local.properties` dosyasının en altına şu satırı ekleyin:
   ```properties
   GEMINI_API_KEY="AIzaSy...SizinKeyinizBuraya..."
   ```
   🚨 *Not:* `local.properties` dosyası `.gitignore` listesindedir. API anahtarınız GitHub'a gönderilmez ve güvende kalır.
5. Emülatör ya da fiziksel cihaz üzerinden **Run** (`Shift + F10`) diyerek projeyi çalıştırın.

<br>

## 💡 Proje Mimarisi

*   **`network/`**: Retrofit ile Wikipedia RESTful API istekleri (`WikipediaApiService`) ve Gemini'a gönderilen özel JSON Prompt yapısı (`GeminiCategoryService`).
*   **`database/`**: Room veritabanı ayarları. `CachedDay` (her günün Offline kopyası), `FavoriteEvent` (favoriler) ve `StreakInfo`. 
*   **`ui/screen/`**: Tüm Jetpack Compose ekranları (HomeScreen, EventDetailBottomSheet vb.)
*   **`ui/theme/`**: Cyberpunk Daylore Neon renk paletleri ve tipografisi.
*   **`viewmodel/`**: Gelen olay akışlarını `StateFlow`'lar üzerinden arayüze bağlayan, Loading durumlarını yöneten Logic birim.
*   **`util/ImageSharingHelper.kt`**: Görünmez bir `FileProvider` eşliğinde Jetpack Compose tasarımlarını resme çevirip paylaşan Android Utility sınıfı.

---
<div align="center">
  <p>💡 <i>Bu uygulama Açık Kaynaklı bir portföy projesidir. Gelen "Pull Request"lere ve iyileştirmelere açıktır.</i></p>
</div>
