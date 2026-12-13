<div align="center">

# 📱 Mİ-GO — AI Destekli Kişisel Kariyer & Eğitim Pusulası

[![Android Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Kotlin%20%7C%20Coroutines-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![UI Framework](https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![AI Engine](https://img.shields.io/badge/AI%20Engine-NVIDIA%20NIM%20%7C%20YÖK%20Atlas-76B900?style=for-the-badge&logo=nvidia&logoColor=white)](https://build.nvidia.com)
[![License](https://img.shields.io/badge/License-MIT-success?style=for-the-badge)](LICENSE)

<p align="center">
  <strong>"Hangi kariyer? Hangi üniversite? Hangi beceriler?"</strong><br>
  Öğrencilerin ve profesyonellerin yetkinliklerini analiz edip kişiselleştirilmiş kariyer rotası ve günlük gelişim planı sunan yeni nesil mobil rehber.
</p>

[Özellikler](#-temel-özellikler) • [Mimari Şeması](#%EF%B8%8F-sistem-mimarisi) • [Derleme & Kurulum](#-derleme--kurulum) • [Geliştirici](#-geli%C5%9Ftirici)

---

</div>

## 🎯 Problem & Vizyon

Üniversite ve kariyer seçimi aşamasındaki milyonlarca genç, binlerce farklı bölüm ve meslek arasında kaybolmaktadır. Geleneksel rehberlik testleri statik ve yetersiz kalırken; iş dünyasının ihtiyaç duyduğu gerçek beceriler hızla değişmektedir.

**Mİ-GO**, YÖK Atlas program verilerini ve modern yapay zekâ muhakeme modellerini birleştirerek kullanıcıya **yaşayan, dinamik bir kariyer pusulası** çizer.

---

## 🏗️ Sistem Mimarisi

```mermaid
graph TD
    User([Kullanıcı / Öğrenci]) <--> UI[Jetpack Compose + Material 3 UI Layer]
    
    subgraph "Android MVVM Architecture"
        UI --> ViewModel[Screen ViewModels & StateFlow]
        ViewModel --> Local[MigoPreferences & Room Local DB]
        ViewModel --> CVParser[PdfCvExtractor Engine]
        ViewModel --> Remote[CloudSyncService & EducationCatalog]
    end

    subgraph "Cloud & AI Security Layer"
        Remote <-->|HTTPS + Token| Worker[Cloudflare Worker Gateway]
        Worker <--> NvidiaAI[NVIDIA NIM AI: Career Assessment]
        Worker <--> YokAtlas[YÖK Atlas Program & Taban Puan Kataloğu]
    end
```

---

## ✨ Temel Özellikler

| Modül | Yetenek | Açıklama |
| :--- | :--- | :--- |
| 🎯 **AI Keşif & Analiz** | Kişiselleştirilmiş Yol Haritası | İlgi alanları, hobiler ve hedeflere göre uyumlu meslek ve kariyer patikaları |
| 📄 **PDF CV Okuyucu** | Anlık Profilleme | Kullanıcının özgeçmişini okuyarak eksik yetkinlikleri ve tamamlayıcı eğitimleri listeler |
| 🎓 **YÖK Atlas Entegrasyonu** | Canlı Üniversite Verisi | Türkiye'deki tüm lisans/önlisans programları, kontenjanlar ve başarı sıralamaları |
| 🎨 **Material 3 Tasarım** | Dinamik Arayüz | Ergonomik tipografi, akıcı animasyonlar ve modern karanlık/aydınlık tema desteği |
| 🔒 **Sıfır İstemci Güvensizliği** | Cloud Gateway | API anahtarları asla Android istemcisinde saklanmaz; Cloudflare Worker üzerinde korunur |

---

## 🚀 Derleme & Kurulum

### Ön Koşullar
* **Android Studio:** Ladybug / Hedgehog veya daha yenisi
* **JDK:** Java 17 / 21 (JBR)
* **Minimum SDK:** Android 7.0 (API 24)
* **Target SDK:** Android 15 (API 35+)

### 1. Android Studio ile Açma
Depoyu klonlayıp Android Studio'da açın:
```bash
git clone https://github.com/mehmeteminakkaya/Migo.git
```

### 2. Terminalden Debug APK Üretme (Windows PowerShell)
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat :app:assembleDebug
```
*Derlenen APK `%LOCALAPPDATA%\MigoAndroidBuild\app\outputs` veya `app/build/outputs/apk/debug/` altında üretilir.*

Windows/OneDrive dosya kilitlerini önlemek için çıktılar `%LOCALAPPDATA%\MigoAndroidBuild\app\outputs` altında oluşturulur.

- Uygulama kimliği: `com.migo.kariyer`
- Minimum Android: 7.0 (API 24)
- Hedef Android: API 37

## Play Store paketi

İlk yayından önce upload anahtarını bir kez oluştur:

```powershell
.\setup-release-signing.cmd
```

Parolayı güvenli bir parola yöneticisine kaydet; `keystore` klasörü ile `keystore.properties` dosyasını şifreli olarak yedekle. Ardından imzalı AAB'yi üret ve imzasını doğrula:

```powershell
.\build-play-release.cmd
```

Hazır paket ve SHA-256 özeti git tarafından dışlanan `release-output` klasörüne yazılır.

Her Play Store güncellemesinde `app/build.gradle.kts` içindeki `versionCode` değerini artır.

## Cloudflare Worker

NVIDIA anahtarı yalnızca Cloudflare secret olarak tutulur; Android uygulamasına yazılmaz. PowerShell'de:

```powershell
cd backend
.\deploy-auth.cmd
```

Git Bash'te:

```bash
cd backend
bash ./deploy.sh
```

Deploy scripti D1 migration'larını uygular; canlı `/health`, bulut eşitleme, YÖK katalog
ve yasal belge uçlarını doğrular. Ardından `local.properties` içindeki Android backend
adresini otomatik günceller. Gizlilik bildirimi `/privacy`, kullanım koşulları `/terms`
ve destek sayfası `/support` adresinde yayınlanır. Ayrıntılar için
[backend/README.md](backend/README.md) dosyasına bak.

## Mağaza hazırlığı

Google Play listeleme metni, Data Safety çalışma taslağı ve yayın kontrol listesi
`store/google-play` klasöründedir. Bunlar Console'a girilmeden önce canlı Worker adresi,
geliştirici iletişim bilgileri ve NVIDIA veri saklama koşulları son kez doğrulanmalıdır.
Telefon ekran görüntüleri ve 1024×500 özellik grafiği `store/store-assets` klasöründedir.

### 3. Test ve Kalite Kontrolleri
```powershell
# Birim testleri ve Lint kontrollerini çalıştırın:
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
```

GitHub Actions aynı Android ve Worker kontrollerini her pull request ve `main` push'unda
otomatik çalıştırır.
---

## 🛠️ Teknoloji Yığını

* **Dil:** Kotlin 2.4, Coroutines & StateFlow (`MigoViewModel`)
* **Arayüz:** Jetpack Compose, Material 3 (navigasyon kütüphanesi yok; tek Activity durum makinesi)
* **Veri:** SharedPreferences + Android Keystore AES-GCM şifreleme, `HttpURLConnection`, org.json, pdfbox-android (CV metni cihazda çıkarılır), WorkManager (günlük hatırlatma)
* **AI & Veri Kaynağı:** NVIDIA NIM Inference API, YÖK Atlas API Catalog
* **Backend:** Cloudflare Workers, Cloudflare D1 Serverless SQL

---

## 👨‍💻 Geliştirici & İletişim

**Mehmet Emin Akkaya**  
*İstinye Üniversitesi Bilgisayar Mühendisliği | Bilişim Kulübü Başkan Yardımcısı*

* 🌐 **Portfolyo:** [mehmeteminakkaya.com](https://mehmeteminakkaya.com)
* 💼 **LinkedIn:** [linkedin.com/in/mehmeteminakkaya](https://www.linkedin.com/in/mehmeteminakkaya/)
* 🐙 **GitHub:** [@mehmeteminakkaya](https://github.com/mehmeteminakkaya)
* 📬 **E-Posta:** [mehmeteminakkaya12@gmail.com](mailto:mehmeteminakkaya12@gmail.com)

---

<div align="center">
  <sub>Telif Hakkı © 2026 Mİ-GO Team & Mehmet Emin Akkaya. Tüm hakları saklıdır.</sub>
</div>
