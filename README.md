# Kuran Kursu Takip Uygulaması (Kotlin + Jetpack Compose + MVVM)

![Kotlin](https://img.shields.io/badge/Kotlin-1.9%2B-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-24%2B-3DDC84?logo=android&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-M3-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-BOM-orange?logo=firebase&logoColor=white)
![License](https://img.shields.io/badge/License-TBD-lightgrey)

Bu uygulama; yaz Kuran kurslarında öğrencilerin yoklama, ezber ve okuma ilerlemelerinin öğretmen tarafından etkin şekilde yönetilmesi için geliştirilmiş, öğretmen odaklı bir takip sistemidir. Veriler Firebase üzerinde tutulur; Firestore’un yerleşik çevrimdışı önbelleği (offline cache) sayesinde bağlantı sorunlarında dahi kesintisiz çalışma deneyimi sunar. Veliler uygulamaya giriş yapmaz; öğretmenler öğrencilerin bireysel gelişim özetlerini PDF raporu olarak dışa aktarabilir ve velilerle paylaşabilir.

---

## İçindekiler
- [Özellikler](#özellikler)
- [Proje Yapısı](#proje-yapısı-önemli-klasörler)
- [Kurulum](#kurulum)
- [Kullanım](#kullanım)
- [Ekran Görüntüleri](#ekran-görüntüleri)
- [Notlar](#notlar)
- [Yol Haritası](#yol-haritası-geliştirme-adımları)
- [Teknoloji Yığını ve Sürümler](#teknoloji-yığını-ve-sürümler)
- [Mimari ve Veri Akışı](#mimari-ve-veri-akışı-özet)
- [Ekranlar ve Kullanıcı Akışları](#ekranlar-ve-kullanıcı-akışları)
- [Firebase Güvenlik Kuralları](#firebase-güvenlik-kuralları-örnek)
- [İzinler ve Dış Entegrasyonlar](#izinler-ve-dış-entegrasyonlar)
- [Çevrimdışı Çalışma ve Senkronizasyon](#çevrimdışı-çalışma-ve-senkronizasyon)
- [Sorun Giderme](#sorun-giderme)
- [Katkıda Bulunma](#katkıda-bulunma)
- [Lisans](#lisans)

## Özellikler
- Authentication: Firebase Authentication (E-posta + Şifre)
- Öğrenci yönetimi: ekleme, silme, düzenleme (Firestore + Storage fotoğraf yükleme)
- Takip modülleri (Firestore):
  - Dua takibi
  - Cüz takibi (1-30)
  - Yoklama (tarih bazlı)
- Jetpack Compose UI, MVVM mimarisi, Repository katmanı
- Öğrenci gelişim raporunu PDF olarak dışa aktarma (öğretmen tarafından paylaşım)

## Proje Yapısı (Önemli Klasörler)
- `app/src/main/java/com/example/kurankursapp/`
  - `data/`
    - `entity/`: Model sınıfları (`Student`, `DuaProgress`, `ReadingProgress`, ...)
    - `repository/`: Firebase Repository katmanı (Auth, Firestore, Storage, FCM)
  - `di/ServiceLocator.kt`: Basit servis sağlayıcı
  - `ui/`
    - `navigation/`: `NavRoutes`, `NavigationGraph`
    - `screens/`: `LoginScreen`, `DashboardScreen`, `StudentListScreen`, `StudentDetailScreen`
    - `theme/`: Tema dosyaları
  - `MainActivity.kt`: Uygulama girişi (Compose Navigation ile)

## Kurulum
1. Android Studio ile projeyi açın.
2. Firebase Console’da bir proje oluşturun: https://console.firebase.google.com
3. Android uygulaması ekleyin. Paket adı: `com.example.kurankursapp` (gerekirse SHA-1/SHA-256 ekleyin, FCM ve Auth için önerilir).
4. Oluşan `google-services.json` dosyasını `app/` klasörüne koyun.
5. Firebase Console’dan şu hizmetleri etkinleştirin:
   - Authentication: Email/Password
   - Firestore Database: test modunda başlayın (geliştirme için)
   - Storage: varsayılan bucket
   - Cloud Messaging (FCM)
6. Projeyi Gradle ile senkronize edin (Firebase BOM ve kütüphaneler eklendi).
7. Uygulamayı çalıştırın.

Komut satırından derlemek isterseniz:
```bash
./gradlew assembleDebug
```
Windows için:
```bat
gradlew.bat assembleDebug
```

## Kullanım
- Açılışta Giriş ekranı gelir. Firebase Authentication ile e-posta + şifre giriş/ kayıt yapılır.
- Giriş sonrası Öğretmen Panelinden Öğrenciler listesine geçebilir, yeni öğrenci ekleyebilir ve öğrenci detayında dua/cüz/yoklama takibini yapabilirsiniz.
-- Öğretmen, öğrencinin ilerleme özetini PDF olarak dışa aktarabilir.

## Ekran Görüntüleri
<table>
  <tr>
    <td align="center">
      <img src="assets/login.png" alt="Login" width="260"/>
      <div>Login</div>
    </td>
    <td align="center">
      <img src="assets/register.png" alt="Register" width="260"/>
      <div>Register</div>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="assets/dashbord.png" alt="Dashboard" width="260"/>
      <div>Dashboard</div>
    </td>
    <td align="center">
      <img src="assets/studentList.png" alt="Student List" width="260"/>
      <div>Öğrenci Listesi</div>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="assets/addStudent.png" alt="Add Student" width="260"/>
      <div>Öğrenci Ekle</div>
    </td>
    <td align="center">
      <img src="assets/attendance.png" alt="Attendance" width="260"/>
      <div>Yoklama</div>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="assets/attendanceHistory.png" alt="Attendance History" width="260"/>
      <div>Yoklama Geçmişi</div>
    </td>
    <td align="center">
      <img src="assets/statistics.png" alt="Statistics" width="260"/>
      <div>İstatistikler</div>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="assets/studentDetailDua.png" alt="Student Detail Dua" width="260"/>
      <div>Öğrenci Detay - Dua</div>
    </td>
    <td align="center">
      <img src="assets/studentDetailCuz.png" alt="Student Detail Cuz" width="260"/>
      <div>Öğrenci Detay - Cüz</div>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="assets/studentDetailOkuma.png" alt="Student Detail Okuma" width="260"/>
      <div>Öğrenci Detay - Okuma</div>
    </td>
    <td></td>
  </tr>
</table>

## Notlar
- Firestore offline cache açıktır; internet yokken yapılan değişiklikler bağlantı gelince senkronize edilir.
- Minimum SDK 24, Target/Compile SDK 35

## Yol Haritası (Geliştirme Adımları)
1. Authentication (Login/Register)
2. Öğrenci ekleme ve listeleme (Firestore + fotoğraf yükleme)
3. Öğrenci detay ekranı (dua & cüz takibi)
4. Yoklama sistemi + geçmiş
5. Fotoğraf yükleme (Firebase Storage)
6. İstatistik ekranı (tamamlama oranları, yoklama katılımı)

---

## Teknoloji Yığını ve Sürümler
- Jetpack Compose (Material 3, Icons Extended, Navigation)
- MVVM + Repository deseni
- Kotlin Coroutines + Flow
- Room (Yerel önbellek/çevrimdışı senkronizasyon desteği)
- DataStore (Preferences)
- Firebase (BOM üzerinden sürüm yönetimi)
  - Authentication (Email/Password)
  - Cloud Firestore
  - Cloud Storage

Derleme hedefleri:
- Compile SDK: 35 (`app/build.gradle.kts` -> `compileSdk = 35`)
- Target SDK: 35
- Min SDK: 24
- JVM Target: 11

Başlıca bağımlılıklar (`app/build.gradle.kts`):
- `androidx.compose:material3`
- `androidx.navigation:navigation-compose`
- `androidx.lifecycle:lifecycle-viewmodel-compose`
- `androidx.room:room-runtime`, `room-ktx` (KSP ile `room-compiler`)
- `androidx.datastore:datastore-preferences`
- `org.jetbrains.kotlinx:kotlinx-coroutines-core`, `-android`
- Firebase BOM + `auth-ktx`, `firestore-ktx`, `storage-ktx`, `messaging-ktx`

## Mimari ve Veri Akışı (Özet)
- `ui/` katmanı tamamen Jetpack Compose ile yazılmıştır.
- `ui.viewmodel/` ViewModel katmanı Coroutines/Flow kullanır ve Repository'lerle konuşur.
- `data/` katmanı; `entity/` (model), `repository/` (Firebase + Room), ağ ve yerel veri kaynaklarını barındırır.
- `di/ServiceLocator.kt`: Repository ve veritabanı gibi bağımlılıkları sağlayan basit bir sağlayıcı.

### Mimari Diyagramı (Yüksek Seviye)

```mermaid
graph TD
    UI[UI]
    VM[ViewModel]
    Repo[Repository]
    Firebase[Firebase]
    Room[Room]
    Sync[SyncService]

    UI --> VM
    VM --> Repo
    Repo --> Firebase
    Repo --> Room
    Firebase --> Sync
    Sync --> Room
    Room --> VM
```

Veri akışı (örnek):
1. UI (Compose) -> ViewModel (ör. `StudentViewModel`) -> Repository (`StudentRepository`).
2. Repository çevrimiçi ise Firestore'dan veri çeker/günceller; yerelde Room ile önbellekler.
3. `FirestoreSyncService` arka planda Firestore dinleyicilerini başlatır ve değişiklikleri Room'a senkronlar.
4. UI, Flow/State ile Room üzerinden anlık güncellemeleri alır.

Güvenlik/temizlik:
- `NavigationGraph.kt` içinde giriş yapıldığında (ve cihaz çevrimiçiyse) `clearAllTables()` çağrısı ile yerel veri temizlenir; böylece her öğretmen yalnızca kendi verisini görür.

## Ekranlar ve Kullanıcı Akışları
- `LoginScreen` / `RegisterScreen`: Firebase Auth ile giriş/kayıt.
- Görseller: ![Login](assets/login.png) · ![Register](assets/register.png)
- `DashboardScreen`: Ana menü; Öğrenci Ekle, Öğrenciler, Yoklama, İstatistikler.
- Görsel: ![Dashboard](assets/dashbord.png)
- `AddStudentScreen` (`ui/screens/AddStudentScreen.kt`):
  - Öğrenci bilgileri + profil fotoğrafı (kamera/galeri) base64 olarak kaydedilir.
  - Kayıt sürecinde hata mesajları ve yükleniyor durumu bulunur.
- Görsel: ![Add Student](assets/addStudent.png)
- `StudentListScreen` (`ui/screens/StudentListScreen.kt`):
  - Arama alanı (ad/sınıf filtreleme), avatar, veli bilgisi ile listeleme.
- Görsel: ![Student List](assets/studentList.png)
- `StudentDetailScreen`: Öğrenciye özel dua/cüz/okuma ilerleme yönetimi ve fotoğraf güncelleme.
- Görseller: ![Dua](assets/studentDetailDua.png) · ![Cüz](assets/studentDetailCuz.png) · ![Okuma](assets/studentDetailOkuma.png)
- `AttendanceScreen` (`ui/screens/AttendanceScreen.kt`):
  - Günlük yoklama alma, toplu seç/kaldır, devamsızlar için WhatsApp mesajı başlatma akışı.
  - Geçmiş yoklamalar ekranına geçiş (`AttendanceHistoryScreen`).
- Görseller: ![Attendance](assets/attendance.png) · ![Attendance History](assets/attendanceHistory.png)
- `StatisticsScreen` (`ui/screens/StatisticsScreen.kt`):
  - Dua ezberi, cüz tamamlama, okuma ilerlemesi, derse katılım gibi metrikleri dairesel göstergelerle sunar.
  - Tek öğrenci için PDF raporu üretip paylaşma (FileProvider üzerinden açma).
- Görsel: ![Statistics](assets/statistics.png)

## Kurulum ve Yapılandırma (Detaylı)
1. Android Studio (Hedgehog/Koala veya üstü) ile projeyi açın.
2. Firebase Console'da proje oluşturun ve Android uygulaması ekleyin.
   - Paket adı: `com.example.kurankursapp`
   - Gerekirse SHA-1/SHA-256 ekleyin (özellikle FCM ve bazı Auth akışları için önerilir).
3. Oluşturulan `google-services.json` dosyasını `app/` klasörüne koyun.
4. Firebase'de etkinleştirin:
   - Authentication: Email/Password
   - Firestore: (geliştirmede test modunda başlatabilirsiniz)
   - Storage: Varsayılan bucket
   - Cloud Messaging (FCM)
5. Gradle senkronizasyonu yapın.
6. Çalıştırma:
   - Android Studio üzerinden Run
   - veya komut satırı:
     ```bash
     ./gradlew assembleDebug
     # Windows
     gradlew.bat assembleDebug
     ```
   - Cihaza yüklemek için:
     ```bash
     ./gradlew installDebug
     # Windows
     gradlew.bat installDebug
     ```

## Firebase Güvenlik Kuralları (Örnek)
Geliştirme aşamasında test modunu kullanabilirsiniz; üretimde mutlaka kuralları sıkılaştırın.

Firestore (örnek - kullanıcıya göre ad alanı/öğretmen yetkisi kurgunuza göre düzenleyin):
```rules
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /schools/{schoolId}/teachers/{teacherId}/students/{studentId} {
      allow read, write: if request.auth != null && request.auth.uid == teacherId;
    }
  }
}
```

Storage (öğrenci fotoğrafları için örnek):
```rules
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /teachers/{teacherId}/students/{allPaths=**} {
      allow read, write: if request.auth != null && request.auth.uid == teacherId;
    }
  }
}
```



## İzinler ve Dış Entegrasyonlar
- Kamera/Galeri erişimi: Profil fotoğrafı için.
- İnternet: Firebase erişimi için.
- WhatsApp açma: `AttendanceScreen` devamsızlar için veliye WhatsApp mesajı ekranı başlatır (kullanıcı cihazında WhatsApp yoksa tarayıcı açılabilir).
- PDF paylaşımı: `StatisticsScreen` tek öğrenci raporunu PDF üretip `FileProvider` ile açar. Manifest'te `FileProvider` tanımı ve uygun `paths.xml` gereklidir.

## Çevrimdışı Çalışma ve Senkronizasyon
- Firestore SDK'nın offline cache özelliği etkindir.
- Uygulama çevrimdışıyken Room üzerinde çalışmaya devam eder; bağlantı gelince değişiklikler senkronize edilir.
- Kullanıcı değişiminde veri izolasyonu için çevrimiçiyken yerel tablolar temizlenir.

## Sorun Giderme
- `google-services.json` hatası: Dosyanın `app/` altında olduğundan ve `applicationId` ile Firebase'deki paket adının eşleştiğinden emin olun.
- "Duplicate class" veya KSP hataları: Android Gradle Plugin/Room sürümlerinin uyumlu olduğundan ve Gradle senkronunun temiz yapıldığından emin olun. Gerekirse `Build > Clean Project` ve ardından `Rebuild` deneyin.
- WhatsApp açılmıyor: Cihazda WhatsApp kurulu olmayabilir; uygulama tarayıcı ile `wa.me` açmayı dener.
- PDF görüntülenmiyor: Cihazda PDF görüntüleyici olmayabilir veya `FileProvider` yapılandırmanız eksik olabilir.

## Katkıda Bulunma
1. Fork oluşturun ve yeni bir dal açın (`feature/xyz`).
2. Anlamlı commit mesajları yazın.
3. PR açmadan önce yerel testleri çalıştırın.
4. PR açıklamasında değişikliklerin kapsamını ve ekran görüntülerini paylaşın.

## Lisans
Bu proje için lisans belirtilmemiştir. Açık kaynak olarak paylaşmayı planlıyorsanız uygun bir lisans (MIT/Apache-2.0 vb.) ekleyin.

