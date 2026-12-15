# Mağaza görselleri

İlk yayın için aşağıdaki dosyalar gerçek uygulama üzerinden sentetik `Deniz Yılmaz`
profiliyle üretildi:

1. `phone/01-welcome.png`: Migo değer önerisi.
2. `phone/02-home.png`: hedef, günlük odak, ilerleme ve seri.
3. `phone/03-plan.png`: kişisel yol haritası.
4. `phone/04-tools.png`: AI CV analizi ve kariyer araçları.
5. `phone/05-coach.png`: yapılandırılmış AI koç konuşması.
6. `phone/06-profile.png`: kariyer profili ve gizlilik alanı.
7. `feature-graphic-1024x500.png`: Google Play özellik grafiği.
8. `icon-512.png`: Google Play yüksek çözünürlüklü uygulama simgesi.

| Dosya | Boyut | Biçim |
| :--- | :--- | :--- |
| `phone/01-welcome.png` … `phone/06-profile.png` | 1080×2160 (oran tam 2:1) | PNG, 24 bit, alfa kanalsız |
| `feature-graphic-1024x500.png` | 1024×500 | PNG |
| `icon-512.png` | 512×512 | PNG, 24 bit, alfa kanalsız |

Gerçek ad, CV, sohbet, e-posta veya API anahtarı içermezler.

### Telefon görüntülerinin hazırlanması

Cihazdan alınan ham görüntüler 1080×2340'tır (oran 2,17). Google Play uzun kenarın kısa kenarın
en fazla 2 katı olmasını istediği için 1080×2160'a indirildi:

- Android durum çubuğu (saat, pil vb.) ve alttaki hareket çubuğu her görüntüden kırpıldı.
- `01-welcome` ve `02-home` yalnızca kırpıldı (`02-home`'da ayrıca alt navigasyonun üstündeki
  boş alandan 72 satır çıkarıldı).
- `03-plan`, `04-tools`, `05-coach`, `06-profile` kırpmadan sonra hâlâ uzun olduğu için içerik
  kesilmesin diye 2160 yüksekliğe ölçeklendi ve yanları her satırın kendi kenar rengiyle
  12–14 px dolduruldu.

Yeni görüntü üretirsen aynı kuralı uygula: oran ≤ 2:1, alfa kanalı yok.

### Uygulama simgesi

`icon-512.png`, adaptif launcher simgesinin karşılığıdır: gök mavisi `#3B8EF0` zemin
(`drawable/ic_launcher_background.xml`) üzerinde Blender'da render edilen kil Migo maskotu
(`drawable-nodpi/migo_icon_foreground.webp`, kaynak `tools/clay/clay_assets.py` içindeki `app_icon`).
Kare ve tam dolu; köşe yuvarlama ve gölgeyi Google Play kendisi uygular.

### Özellik grafiği

`feature-graphic-1024x500.png`, uygulamadaki kil görsellerden (maskot, patika durakları) ve
paketlenmiş Baloo 2 / Nunito fontlarından üretilir; ayrı bir tasarım dosyası yoktur.

Görselleri tekrar üretmek için debug APK'yı yükle, uygulama verisini temizle
(`adb shell pm clear com.migo.kariyer`; aksi hâlde bulut senkronu eski demo oturumunu geri çekebilir)
ve sentetik profili şu komutla uygulama sürecinde oluştur:

```powershell
adb shell run-as com.migo.kariyer am broadcast `
  --user 0 `
  -n com.migo.kariyer/com.example.migo.StoreAssetSeedReceiver `
  -a com.migo.kariyer.SEED_STORE_ASSETS
```

`StoreAssetSeedReceiver` yalnızca debug kaynak setindedir ve release paketine girmez.
