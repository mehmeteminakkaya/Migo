# Migo "Kil" arayüzü — tasarım

## Neden
Kullanıcı (2026-12-14): mevcut "Rota" arayüzü "çok sade ve sıkıcı"; Duolingo gibi canlı olsun ama
emojiler klişe, daha niş bir şey istiyor. Dört yön gösterildi, **A · Patika** seçildi; dünyası olarak
**kil diorama** (hamur dokulu, Blender'da üretilmiş 3B görseller) bizim kararımız.

## Hedefler
- Açınca "oyun gibi" canlı hissettirsin: doygun renkler, kalın basılabilir butonlar, hareket, maskot.
- Plan bir **patika**: görevler kıvrımlı bir yolda duraklar; tamamlanan sararır, sıradaki süzülür,
  kilitliler gri, bölüm sonu sandık.
- Simgeler emoji değil, **kendi kil görsellerimiz** (`res/drawable-nodpi/clay_*.webp`, `ClayArt`).

## Yapılmayacaklar (anti-hedefler)
- Duolingo'nun kendisini kopyalamak (baykuş, yeşil marka, aynı düzen) — tür benzer, görünüm bizim.
- Mor-camgöbeği degrade, yumuşak gölgeli kartlar, hap butonlar (kullanıcının "AI yapımı" dediği görünüm).
- Uygulama mantığını, veri akışını, backend sözleşmesini değiştirmek. Bu yalnızca arayüz işi.
- Sahte oyunlaştırma verisi: XP/seviye yalnızca mevcut veriden türetilir (tamamlanan görev sayısı,
  seri). Olmayan lig/arkadaş/sıralama yok.

## Sistem (kodda: `ui/theme/*`, `ui/components/Clay.kt`)
- Renkler `Clay*` (Color.kt). Krem zemin `ClayCream`, kart `ClayPaper`, metin `ClayInk`/`ClayMuted`.
  Vurgular: Orange (ana), Sun (başarı/ödül/ilerleme), Mint (tamam/olumlu), Sky (bilgi), Violet (AI koç),
  Red (hata). Her vurgunun `Shade` (dudak) ve `Soft` (açık zemin) eşi var.
- Yazı: Fredoka başlık (`MigoOutfit`), Nunito metin (`MigoInter`) — MaterialTheme.typography üzerinden.
- Bileşenler: `ClayButton` (3B, basınca iner, metin BÜYÜK HARF tr), `ClayCard` (2 dp kenarlık + alt dudak),
  `ClayBanner`, `ClayStat`, `ClayProgressBar`, `ClayChip`, `ClayPathNode`, `MascotSays`,
  `BobbingClayImage`, `ClayEmptyState`, `ClayDivider`, `ClayArt` (tüm görseller).
- Maskot "Migo": turuncu hamur yolcu, şapka + çanta + pusula. Pozlar: `mascot`, `mascotWave`
  (karşılama/kutlama), `mascotThink` (AI çalışırken / yükleniyor).
- Hareket: yalnızca anlamlı yerde — sıradaki durak nabzı, maskot süzülmesi, buton basma, ilerleme dolması.

## Ekranlar
| Ekran | Dosya | Yön |
|---|---|---|
| Karşılama | `MainActivity.kt` (WelcomeScreen) | Büyük el sallayan maskot, 3 vaat kil simgeli satırlar, ClayButton |
| Gizlilik onayı | `ui/legal/PrivacyConsentScreen.kt` | MascotSays açıklama, ClayCard maddeler, onay kutusu belirgin |
| Profil kurulumu | `ui/profile/ProfileSetupScreen.kt` | Adım adım, ilerleme çubuğu üstte, ClayChip seçimler |
| AI keşfi | `ui/analysis/AiDiscoveryScreen.kt` | mascotThink + aşamalar + ilerleme |
| Kariyer haritası | `ui/analysis/CareerAnalysisScreen.kt` | Yönler renkli ClayCard'lar; detayda bölümler kartlar |
| Alt menü | `ui/main/MainShell.kt` | Kil simgeli sekmeler, seçili sekme kenarlıklı kutu |
| Ana sayfa | `ui/main/HomeScreen.kt` | Üstte ClayStat (seri, XP, ilerleme), ClayBanner bölüm, **patika** |
| Planım | `ui/main/RoadmapScreen.kt` | Haftalar = bölümler (ClayBanner), görevler kartlar, tamamla butonu |
| Araçlar | `ui/main/CareerToolsScreen.kt` | Araç kartları kil görselli; CV analizi puanı büyük |
| AI Koç | `ui/main/CoachScreen.kt` | Violet tonlu; AI balonları maskot avatarlı |
| Profil | `ui/main/ProfileScreens.kt`, `ReminderSettings.kt` | Kil avatar, ayarlar ClayCard listesi |

## Korunması gerekenler (her ekran)
- Tüm davranış, callback'ler, state, metinlerin anlamı. `testTag`'ler ve `androidTest`'in aradığı
  metinler (ör. "KARİYER BRANŞI", "Bu işte bir gün", "privacy_consent_checkbox") aynen kalır.
- Maaşın "yapay zekâ tahmini" etiketi, "Yanıtı bildir" eylemi, yasal uyarılar.
- Erişilebilirlik: görsellere anlamlıysa contentDescription; dokunma hedefi ≥ 44 dp; metin kontrastı.
- Koyu tema çalışmaya devam eder (MaterialTheme renklerini kullanın, sabit renk yalnızca vurgu).

## Kurucuya kalanlar
Ekran içi yerleşim ayrıntıları, hangi kartın hangi vurgu tonunu aldığı, metinlerin kısaltılması
(anlam korunarak).
