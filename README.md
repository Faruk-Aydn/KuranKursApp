# Kuran Kursu Takip Uygulaması

Bu proje, Kuran kursu öğretmenlerinin ve eğitimcilerinin, öğrencilerinin eğitim ve devamlılık süreçlerini kolayca yönetebilmeleri için geliştirilmiş modern bir Android uygulamasıdır. Jetpack Compose ile %100 modern bir arayüze sahip olan uygulama, verileri hem yerel bir veritabanında saklar hem de bulut ile senkronize eder.

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-7F52FF?style=for-the-badge&logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.6.0-4285F4?style=for-the-badge&logo=jetpackcompose)
![Firebase](https://img.shields.io/badge/Firebase-Firestore%20&%20FCM-FFCA28?style=for-the-badge&logo=firebase)
![Room](https://img.shields.io/badge/Room-DB-EF6C00?style=for-the-badge&logo=android)

## 📱 Ekran Görüntüleri

*(Buraya uygulamanızın modernize edilmiş ekran görüntüsülerini ekleyebilirsiniz. Örnek:)*

| Ana Ekran (Dashboard) | Öğrenci Listesi | Öğrenci Detayı |
| :---: |:---:|:---:|
| `link/to/dashboard_screenshot.png` | `link/to/student_list_screenshot.png` | `link/to/student_detail_screenshot.png` |
| **Yoklama Ekranı** | **İstatistikler** | **Geçmiş Yoklamalar** |
| `link/to/attendance_screenshot.png` | `link/to/statistics_screenshot.png` | `link/to/history_screenshot.png` |


## ✨ Temel Özellikler

- **Öğrenci Yönetimi:** Yeni öğrenci ekleme, tüm öğrencileri listeleme, arama yapma ve öğrenci bilgilerini güncelleme.
- **Gelişim Takibi (3 Ayrı Modül):**
    - **Dua Ezberi:** Belirlenmiş duaların öğrenilip öğrenilmediğini takip etme.
    - **Cüz Tamamlama:** 30 cüzlük ilerlemeyi kaydetme.
    - **Kuran Okuma:** Öğrencinin Kuran'da ulaştığı son sayfayı kaydetme ve geçmişi görüntüleme.
- **Günlük Yoklama Alma:** Sınıftaki öğrencilerin derse katılımlarını tek bir ekrandan kolayca işleme. Toplu seçim ve seçimi kaldırma özellikleri.
- **Veli Bildirimleri:** Devamsızlık durumunda, seçilen öğrencilerin velilerine tek veya toplu olarak WhatsApp üzerinden otomatik bilgilendirme mesajı gönderme.
- **Detaylı İstatistikler:** Her öğrenci için tüm modüllerdeki ilerlemeyi görsel grafikler ve yüzdelerle görüntüleme.
- **PDF Rapor İndirme:** Her öğrencinin gelişim raporunu PDF formatında oluşturma ve paylaşma.
- **Çevrimdışı Desteği:** Tüm veriler öncelikle cihazdaki yerel veritabanına kaydedilir, internet bağlantısı olduğunda bulut ile senkronize edilir.

## 🛠️ Teknik Yapı ve Mimari

Bu proje, modern Android geliştirme prensipleri ve kütüphaneleri kullanılarak oluşturulmuştur.

- **UI Katmanı:**
    - **%100 Jetpack Compose:** Tüm kullanıcı arayüzü, modern ve deklaratif bir yaklaşımla Jetpack Compose kullanılarak oluşturulmuştur.
    - **Material 3:** Google'ın en son tasarım dili olan Material 3, özel bir renk şeması ile uygulanmıştır.
    - **Navigation Compose:** Ekranlar arası geçişler için kullanılmıştır.

- **Mimari:**
    - **MVVM (Model-View-ViewModel):** UI (`View`), iş mantığı (`ViewModel`) ve veri (`Model`) katmanları arasında net bir ayrım sağlar.
    - **Repository Pattern:** Veri kaynaklarını (yerel ve uzak) soyutlayarak ViewModel'in veri erişim detaylarından haberdar olmasını engeller.

- **Veri Katmanı:**
    - **Room:** Yerel veritabanı olarak kullanılmıştır. Cihazda verilerin kalıcı olarak saklanmasını sağlar. (DAOs: `StudentDao`, `AttendanceDao` vb.)
    - **Jetpack DataStore:** Basit anahtar-değer verilerini (örneğin giriş durumu) saklamak için kullanılmıştır.
    - **Firebase Firestore:** Verilerin bulutta saklanması ve cihazlar arası senkronizasyon için kullanılmıştır. (`FirestoreSyncService`)

- **Asenkron İşlemler:**
    - **Kotlin Coroutines & Flow:** Arka plan işlemleri, asenkron veri akışları ve veritabanı sorguları için kullanılmıştır.

- **Diğer:**
    - **Firebase Cloud Messaging (FCM):** Sunucu taraflı push bildirimleri için altyapı mevcuttur.
    - **Manuel Dependency Injection:** Basit bir `ServiceLocator` ile bağımlılık yönetimi sağlanmıştır.

## 📂 Proje Yapısı

Proje, katmanlı mimariye uygun olarak aşağıdaki paket yapısında organize edilmiştir:

- **`data`**: Veri kaynaklarını içerir.
    - **`dao`**: Room veritabanı erişim objeleri.
    - **`datastore`**: Jetpack DataStore tercihleri.
    - **`entity`**: Room veritabanı tablolarını temsil eden data class'lar.
    - **`remote`**: Firebase gibi uzak veri kaynakları ile ilgili servisler.
    - **`repository`**: Veri kaynaklarını yöneten Repository sınıfları.
- **`ui`**: Kullanıcı arayüzü ile ilgili tüm kodları içerir.
    - **`screens`**: Her bir ekranın Composable fonksiyonları.
    - **`viewmodel`**: Her ekranın durumunu ve iş mantığını yöneten ViewModel'ler.
    - **`theme`**: Uygulamanın renk, tipografi ve şekil tanımlamaları.
    - **`navigation`**: Navigasyon grafiği ve rotaları.
    - **`common`**: Birden fazla ekranda kullanılan ortak Composable'lar.
- **`di`**: Bağımlılık yönetimi (Dependency Injection) için kullanılan sınıflar.
- **`util`**: Yardımcı fonksiyonlar ve sınıflar.

## 🚀 Kurulum

1.  Bu repoyu klonlayın:
    ```bash
    git clone [https://github.com/kullanici-adiniz/proje-adiniz.git](https://github.com/kullanici-adiniz/proje-adiniz.git)
    ```
2.  Projeyi Android Studio'da açın.
3.  Firebase projenizi oluşturun ve `google-services.json` dosyasını `app` dizinine ekleyin.
4.  Gerekli Gradle bağımlılıklarının indirilmesini bekleyin ve projeyi çalıştırın.

## 📄 Lisans

Bu proje MIT Lisansı altında lisanslanmıştır. Detaylar için `LICENSE` dosyasına göz atın.
