# Migo Android yayın kontrol listesi

## Kod ve backend

- [x] `migo-api` Worker'ını Cloudflare'a yayınla.
- [x] Android `MIGO_BACKEND_URL` değerini canlı Worker adresiyle doğrula.
- [x] Canlı `/health`, `/privacy`, `/terms`, `/support` ve `/v1/legal` uçlarını aç.
- [ ] DeepSeek ile kariyer analizi, koç ve CV analizi isteklerini canlı serviste dene.
      (Önceki onay geçersiz: canlı Worker eski modellerde 502/410 döndürüyor. Yeni varsayılan modelle
      yeniden deploy edip üç uç noktayı tekrar doğrula.)
- [x] Üniversite ve program aramasını farklı yazım örnekleriyle dene.
- [x] D1 anonim kasa oluşturma, okuma ve silme akışını canlı serviste doğrula.
- [ ] Aynı AI ve profil silme akışlarını fiziksel Android cihazda dene.
- [ ] Crash/ANR ve ağ hatası ekranlarını zayıf bağlantıda kontrol et (koçta başarısız soru artık
      geçmişe yazılmaz; "Tekrar dene" kartı çıkmalı).
- [ ] Günlük hatırlatmayı fiziksel cihazda dene: Ayarlar'dan aç, Android 13+ izin isteğini onayla,
      19:00 bildirimini ve dokununca uygulamanın açıldığını doğrula; "Tüm verilerimi sil" sonrası
      bildirimin durduğunu kontrol et.

## İmzalama ve paket

- [ ] `setup-release-signing.cmd` ile upload anahtarını oluştur.
- [ ] `keystore` ve `keystore.properties` dosyalarını şifreli, ayrı bir konuma yedekle.
- [x] `versionCode=1` ve `versionName=1.0.0` değerlerini kontrol et.
- [ ] `build-play-release.cmd` çalıştır.
- [ ] AAB'nin upload anahtarıyla imzalandığını doğrula.
- [ ] AAB'yi Play Console iç test kanalına yükle.

## Play Console

- [ ] Uygulama erişimi, reklam, içerik derecelendirmesi ve hedef kitle formlarını doldur.
- [ ] Data Safety formunu `data-safety-tr.md` envanteriyle eşleştir.
- [ ] Gizlilik politikası URL'sini canlı `/privacy` sayfasına ayarla.
- [ ] Veri silme açıklamasında uygulama içindeki yolu belirt.
- [ ] Mağaza açıklamasını, uygulama ikonunu, telefon ekran görüntülerini ve 1024×500
      özellik grafiğini hazırla. (Henüz tamamlanmadı: açıklama yeniden düzenlendi, görsellerin
      güncel Rota arayüzüyle ve aşağıdaki ölçü şartlarıyla yeniden kontrol edilmesi gerekiyor.)
- [ ] 512×512 px, 32-bit PNG uygulama ikonu (Play yüksek çözünürlüklü ikon) hazır.
- [ ] Telefon ekran görüntüleri en boy oranı 2:1'i aşmıyor (uzun kenar ≤ 2 × kısa kenar,
      her kenar 320–3840 px) ve güncel arayüzü gösteriyor.
- [ ] Hazır mağaza görsellerini Play Console'a yükle.
- [ ] Geliştirici adı, destek e-postası ve destek URL'sini tamamla.
- [ ] Gizlilik sayfasındaki İletişim bölümünün (Mehmet Emin Akkaya, `mehmeteminakkaya12@gmail.com`)
      canlı `/privacy` sayfasında göründüğünü ve Play Console geliştirici e-postasıyla aynı
      olduğunu doğrula (kod hazır; Worker deploy edilince canlıya çıkar).
- [ ] Koç, kariyer önerisi ve günlük öneri kartlarındaki "Yanıtı bildir" eylemini fiziksel cihazda
      dene: e-posta uygulaması doğru alıcı ve yanıt metniyle açılmalı (Play AI üretimli içerik
      politikası için uygulama içi bildirim yolu).
- [ ] Hesabın kapalı test şartına tabi olup olmadığını Console'da kontrol et; tabi ise
      gereken test kullanıcısı ve süre koşulunu tamamla.

## Son kalite turu

- [ ] En az bir düşük/orta ve bir büyük ekranlı Android cihazda kontrol et.
- [ ] Açık/koyu tema, klavye, geri tuşu, ekran döndürme ve süreç yeniden oluşturmayı dene.
      Onboarding sırasında döndürmede profil/analiz artık korunmalı (`MigoViewModel`); süreç
      ölümünde onboarding yarıda kalırsa başa dönmesi beklenen davranıştır.
- [ ] Yeni kurulumda bilgilendirme ekranını; güncellemede mevcut profilin korunmasını dene.
- [ ] Çevrimdışıyken veri silip uygulamayı yeniden aç; bekleyen silmenin tekrarlandığını doğrula.
- [ ] Uygulamayı iç testten indirip üretim AAB davranışını doğrula.

## Şu anki yayın engelleri

- Canlı Worker'ın AI uç noktaları çalışmıyor (502/410); güncel modelle yeniden deploy gerekli.
- Upload keystore oluşturulması ve imzalı release AAB.
- Play Console geliştirici iletişim bilgileri ve Data Safety beyanının kesinleştirilmesi.
- Gerçek cihaz/iç test geri bildirimi.

## Otomatik doğrulamalar

- [x] Android birim testleri, lint ve debug APK derlemesi.
- [ ] Yeni eklenen enstrümantasyon testi `LocalDataCipherInstrumentedTest` cihazda çalıştırıldı
      (şu an yalnızca derleniyor).
- [x] Pixel 8 emülatörde enstrümantasyon testleri.
- [x] Worker testleri, dry-run deploy ve startup kontrolü.
- [x] GitHub Actions CI ve Dependabot yapılandırması.
