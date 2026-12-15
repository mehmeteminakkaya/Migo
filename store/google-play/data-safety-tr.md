# Google Play Data Safety çalışma taslağı

Bu belge mevcut Migo kodunun teknik envanteridir. Play Console yanıtları gönderilmeden
önce Cloudflare ve DeepSeek ile geçerli sözleşmeler/veri saklama koşulları doğrulanmalıdır.

## Genel yanıtlar

- Veri topluyor veya paylaşıyor mu: Evet; kişiselleştirme ve AI işlevleri için veri
  cihaz dışına aktarılır.
- Veriler aktarım sırasında şifreleniyor mu: Evet, HTTPS.
- Kullanıcı veri silme isteği gönderebilir mi: Evet; Profil → Gizlilik ve veriler →
  Tüm verilerimi sil.
- Hesap oluşturma: Hayır. Rastgele kurulum kimliği ve gizli kasa anahtarı kullanılır.
- Reklam veya davranışsal takip: Hayır.
- Konum, kişiler, kamera veya mikrofon izni: Yok.
- Bildirim izni (`POST_NOTIFICATIONS`): Var, isteğe bağlı. Yalnızca kullanıcı Ayarlar → Günlük
  hatırlatma anahtarını açarsa istenir; bildirim cihazda yerel olarak üretilir ve hiçbir veri
  sunucuya gönderilmez. Data Safety'de yeni bir veri türü doğurmaz.
- AI yanıtlarının altındaki "Yanıtı bildir" (koç, kariyer önerisi, günlük öneri): kullanıcının kendi e-posta uygulamasını hazır metinle açar;
  gönderimi kullanıcı yapar, Migo sunucusu bu veriyi almaz. Data Safety'de yeni veri türü
  doğurmaz, ancak gelen e-postalar geliştirici posta kutusunda kişisel veri içerebileceği için
  gizlilik sayfasında belirtilmiştir.

## Veri türü envanteri

Play Console kategori adları parantez içinde İngilizce verilmiştir. "Zorunlu" = kullanıcı bu
veriyi vermeden ilgili temel özelliği kullanamaz; "İsteğe bağlı" = kullanıcı özelliği
kullanmamayı seçebilir (Play'de "Users can choose whether this data is collected").

| Play kategorisi / veri türü | Migo örneği | Zorunlu mu | Toplanıyor / paylaşılıyor | Geçici işleme | Amaç | Saklama |
|---|---|---|---|---|---|---|
| Kişisel bilgiler / Ad (Personal info / Name) | Ad ve soyad | Zorunlu (profil kurulumu) | Toplanıyor; AI analiz isteğinde DeepSeek'e (Çin) aktarılabilir | Hayır | Uygulama işlevi, kişiselleştirme | D1 kasası; kullanıcı silene veya 180 gün etkinlik olmayana kadar |
| Kişisel bilgiler / Diğer bilgiler (Personal info / Other info) | Üniversite, bölüm/program, sınıf | Zorunlu (kariyer analizi) | Toplanıyor; AI isteğinde DeepSeek'e (Çin) aktarılır | Hayır | Uygulama işlevi, kişiselleştirme | D1 kasası; aynı süre |
| Cihaz veya diğer kimlikler (Device or other IDs) | Uygulamanın ürettiği rastgele kurulum kimliği (`x-migo-installation`) | Zorunlu (her AI/eşitleme isteği) | Toplanıyor; yalnızca Cloudflare | Hayır | Uygulama işlevi, güvenlik/kötüye kullanımı önleme (kota) | Kurulum ve D1 kasa kaydı boyunca |
| Uygulama etkinliği / Diğer uygulama içi işlemler (App activity / Other actions) | Hedef kariyer, görevler, tamamlanan adımlar, seri | Zorunlu (yol haritası) | Toplanıyor; gerektiğinde AI isteğinde DeepSeek | Hayır | Uygulama işlevi, kişiselleştirme | D1 kasası; aynı süre |
| Uygulama etkinliği / Diğer kullanıcı tarafından oluşturulan içerik (App activity / Other user-generated content) | AI koç mesajları | İsteğe bağlı (koç kullanılmazsa toplanmaz) | Toplanıyor; yanıt üretiminde DeepSeek | Hayır | Uygulama işlevi | Son 50 mesaj D1 kasasında |
| Uygulama etkinliği / Diğer kullanıcı tarafından oluşturulan içerik | CV PDF'inden cihazda çıkarılan metin | İsteğe bağlı (CV analizi kullanılmazsa toplanmaz) | Toplanıyor; Worker üzerinden DeepSeek'e iletilir | **Evet — geçici işlenir (processed ephemerally)**; Migo D1'e yazılmaz, PDF hiç yüklenmez | Uygulama işlevi | Saklanmaz |
| Uygulama etkinliği / Diğer kullanıcı tarafından oluşturulan içerik | CV analizinden plana eklenen görev metinleri | İsteğe bağlı (kullanıcı "plana ekle" derse) | Toplanıyor; oturumla birlikte D1'e eşitlenir | Hayır | Uygulama işlevi | D1 kasası; aynı süre |

**CV'den türeyen görevler (önemli):** CV analizindeki öneriler kullanıcı tarafından plana görev
olarak eklendiğinde (`CareerTaskPlanner.fromCvImprovements`, `ui/main/MainShell.kt`), bu görevlerin
başlık/açıklama metni `CareerSession.tasks` içinde yer alır ve `CloudSyncService` ile
`/v1/sync/session` üzerinden D1 kasasına yazılır. Ham CV metni ve PDF eşitlenmez; ancak CV'den
türetilmiş kısa öneri metni D1'e ulaşabilir. Bu yüzden CV metni "geçici işlenir" olarak
işaretlense de, CV'den türeyen görevler kalıcı "Diğer kullanıcı tarafından oluşturulan içerik"
olarak beyan edilmelidir.

Sınırlı ağ bilgisi (IP, yalnızca Cloudflare rate-limit anahtarı olarak) Worker'da saklanmaz ve
Migo tarafından kaydedilmez; Cloudflare platform loglarının ayarına göre "Tanılama" beyanı
gerekip gerekmediği gönderimden önce kontrol edilmelidir.

## Güvenlik uygulamaları bölümü

- Veriler aktarım sırasında şifreleniyor mu (Data is encrypted in transit): **Evet** — tüm
  istekler HTTPS; release derlemesi HTTPS olmayan `MIGO_BACKEND_URL` ile derlenmez.
- Kullanıcı veri silme isteğinde bulunabilir mi (You can request that data be deleted): **Evet** —
  uygulama içinde Profil → Gizlilik ve veriler → Tüm verilerimi sil; ayrıca
  `mehmeteminakkaya12@gmail.com` adresine e-posta ile.

## Console'da amaç seçimi

Toplanan ilgili veri türlerinde birincil amaç olarak “Uygulama işlevselliği” seçilmelidir.
AI tarafından kişiye özel kariyer önerisi üreten alanlarda “Kişiselleştirme” de seçilmelidir.
Kurulum kimliği ve sınırlı ağ verisinde “Güvenlik, dolandırıcılığı önleme ve uyumluluk”
uygundur. Reklam, pazarlama ve analiz amacı mevcut kodda kullanılmıyor.

## Gönderimden önce açık kararlar

1. DeepSeek API'nin istek/içerik saklama ve model eğitimi koşullarını (DeepSeek Open Platform
   şartları ve gizlilik politikası) kontrol et. Veriler Çin'deki sunuculara aktarılır; KVKK
   kapsamında yurt dışına aktarım için gerekli dayanağı (açık rıza / standart sözleşme) netleştir.
2. Cloudflare gözlemlenebilirlik loglarında istek gövdesi tutulmadığını doğrula. Worker'ın kendi
   olayları (`ai_request`, `ai_model_call`) yalnızca yol, durum kodu, süre ve model adı içerir;
   kullanıcı içeriği veya kimlik yazmaz.
3. Cloudflare ve DeepSeek'in Play tanımında yalnızca “hizmet sağlayıcı” olup olmadığını
   geçerli sözleşmeler üzerinden teyit et; buna göre “paylaşılan veri” kutularını kesinleştir.
4. Mağaza geliştirici e-postasını (`mehmeteminakkaya12@gmail.com`) gizlilik sayfasındaki İletişim
   bölümüyle eşleştir (sayfa bu adresi artık içeriyor; canlıya deploy sonrası doğrula).
5. Canlı veri silme akışını gerçek Worker üzerinde test et ve kanıt ekran görüntüsü al.
