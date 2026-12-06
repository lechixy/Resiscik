<h1 align="center">Resiscik</h1>

<p align="center">
  Android için ücretsiz ve açık kaynaklı direnç renk kodu hesaplayıcı 🎨<br>
  Yerel Material 3 tasarımı. Değerden renge, renkten değere. Telefon ve tabletler için.
</p>

<p align="center">
  <a href="README.MD">English</a> • <strong>Türkçe</strong>
</p>

<p align="center">
  <a href="app/build.gradle.kts"><img src="https://img.shields.io/badge/Android-11%2B-3DDC84?style=flat-square&amp;logo=android&amp;logoColor=white" alt="Android 11 veya üstü"></a>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&amp;logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose ve Material 3">
  <img src="https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=flat-square&amp;logo=kotlin&amp;logoColor=white" alt="Kotlin ile yazıldı">
  <a href="LICENSE"><img src="https://img.shields.io/badge/Lisans-MIT-C77B3F?style=flat-square" alt="Lisans: MIT"></a>
  <a href="https://github.com/lechixy/Resiscik/releases"><img src="https://img.shields.io/github/downloads/lechixy/Resiscik/total?style=flat-square" alt="GitHub indirmeleri"></a>
</p>

<p align="center">
  <a href="#özellikler">Özellikler</a> •
  <a href="#ekran-görüntüleri">Ekran görüntüleri</a> •
  <a href="#nasıl-yüklenir">İndir</a> •
  <a href="#kaynaktan-derleme">Derleme</a> •
  <a href="#sss">SSS</a>
</p>

## Neden Resiscik?

Bir direnci okumak genelde siteden siteye gezmek demek; her birinin düzeni ve tuhaflıkları farklı. Resiscik hepsini tek ekranda topluyor: değeri yaz, bantların değiştiğini gör ya da bantlara dokun, değeri öğren. Reklam yoktur; güncelleme denetimi dışında her şey internetsiz çalışır.

## Özellikler

- **Değerden renge:** değeri yaz, Ω, kΩ, MΩ ya da GΩ seç; direnç anında yeniden çizilir.
- **Renkten değere:** dirençteki herhangi bir banda dokun ve yeni bir renk seç. Her renk o konumdaki anlamını gösterir (×100, ±%1, 50 ppm/K).
- **Hızlı giriş:** `4k7`, `2,2M`, `4R7` ya da `10kΩ` gibi kısaltmalar çalışır; ondalık ayırıcı olarak virgül de nokta da olur.
- **4, 5 ve 6 bant:** tolerans, alt–üst sınır ve 6 bantlı dirençlerde sıcaklık katsayısı.
- **Net geri bildirim:** bantlara sığmayan bir değer yuvarlanır ve bunu söyleyen bir not görürsün. Çok küçük ya da çok büyük değerler işaretlenir.
- **Sık kullanılan değerler:** 220 Ω, 4,7 kΩ ya da 10 kΩ gibi standart değerler tek dokunuşla.
- **Geçmiş:** son bakılan değerler ve en çok kullandıkların ayrı bir listede. Birine dokununca yeniden açılır.
- **Uyarlanabilir düzen:** telefonda tek sütun, tablette ve yatay telefonda iki bölme.
- **Kendine göre ayarla:** sistem, açık, koyu ve AMOLED temalar; Android 12+ için dinamik renkler; bej ya da mavi direnç gövdesi; renk adları ve dokunsal geri bildirim.
- **Dilini seç:** İngilizce ve Türkçe. Uygulamanın içinden ya da Android'in uygulama dili ayarından seçebilir, sistem dilini de takip edebilirsin.
- **Değişiklik günlüğü ve güncellemeler:** uygulama içinde sürüm notları, güncellemeden sonra "Yenilikler" penceresi ve GitHub'da yeni sürüm çıkınca bildirim.

## Ekran görüntüleri

<table>
  <tr>
    <td align="center" width="25%"><img src=".github/assets/phone_1.png" alt="değer, tolerans ve sık kullanılan değerlerle direnç" width="200"><br><strong>Bir bakışta oku</strong></td>
    <td align="center" width="25%"><img src=".github/assets/phone_2.png" alt="en çok kullanılan ve son bakılan değerlerle geçmiş" width="200"><br><strong>Kaldığın yerden devam et</strong></td>
    <td align="center" width="25%"><img src=".github/assets/phone_3.png" alt="ayarlar ekranı" width="200"><br><strong>Kendine göre ayarla</strong></td>
    <td align="center" width="25%"><img src=".github/assets/phone_4.png" alt="değişiklik günlüğüyle hakkında bölümü" width="200"><br><strong>Sürüm notları ve güncellemeler</strong></td>
  </tr>
</table>

## Nasıl yüklenir

**Android 11 (API 30) veya üstü gerekir.** Paket kimliği: `com.lechixy.resiscik`.

<p align="center">
  <a href="https://github.com/lechixy/Resiscik/releases"><img src="https://img.shields.io/badge/Download-GitHub-181717?style=for-the-badge&amp;logo=github" alt="GitHub Releases'tan indir"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.lechixy.resiscik%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Flechixy%2FResiscik%22%2C%22author%22%3A%22lechixy%22%2C%22name%22%3A%22Resiscik%22%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22apkFilterRegEx%5C%22%3A%5C%22_release%5C%5C%5C%5C.apk%24%5C%22%7D%22%7D"><img src="https://img.shields.io/badge/Add%20to-Obtainium-079AA6?style=for-the-badge" alt="Resiscik'i Obtainium'a ekle"></a>
</p>

| Kaynak | Yükleme |
| --- | --- |
| [GitHub Releases](https://github.com/lechixy/Resiscik/releases) | Yayınlanan bir sürümden APK'yı indirip elle yükle. |
| [Obtainium](#obtainium-ile-yükle-ve-güncelle) | GitHub'daki release APK'larını yükle ve güncellemeleri Obtainium ile takip et. |

### Obtainium ile yükle ve güncelle

1. Android cihazına [Obtainium](https://obtainium.imranr.dev/) yükle.
2. Yukarıdaki **Add to Obtainium** rozetine dokun ve içe aktarmayı onayla. Bu ayar kararlı GitHub sürümlerini takip eder ve release APK'sını seçer.
3. Resiscik'i Obtainium üzerinden yükle; sonraki güncellemeleri de oradan denetle.

Elle eklemek için Obtainium'un **Add App** ekranına `https://github.com/lechixy/Resiscik` yapıştır. APK dosya adı filtresini (düzenli ifade) `_release\.apk$` yap ve ön sürümleri kapalı bırak. Ön sürümleri yalnızca test sürümlerini istiyorsan aç.

Obtainium, GitHub Releases'taki APK'nın aynısını indirir. Ayrı bir mağaza sayfası gerekmez; ayrıntılar için [Obtainium deep-link belgelerine](https://wiki.obtainium.imranr.dev/deep_links/) bak.

### APK'yı GitHub'dan yükle

1. [Releases](https://github.com/lechixy/Resiscik/releases) sayfasını aç ve sürüm notlarını oku.
2. `resiscik_<sürüm>_release.apk` dosyasını indir. Resiscik'te yerel (native) kod olmadığı için aynı APK her cihazda çalışır.
3. Dosyayı aç; Android sorarsa o kaynaktan yüklemeye izin ver.

Resiscik, GitHub'da yeni bir sürüm çıktığında bunu uygulama içinde de bildirir.

## Kaynaktan derleme

Projeyi Android Studio'da aç, Gradle eşitlemesini bekle ve `app` yapılandırmasını çalıştır. Ya da bir debug APK derle:

```sh
git clone https://github.com/lechixy/Resiscik.git
cd Resiscik
./gradlew assembleDebug
```

Windows'ta `gradlew.bat assembleDebug` kullan. APK'lar `app/build/outputs/apk/debug/` klasörüne yazılır.

Renk kodu mantığının birim testlerini `./gradlew testDebugUnitTest` ile çalıştırabilirsin.

## Dil desteği

| Dil | Uygulama arayüzü | README |
| --- | --- | --- |
| English | Destekleniyor; varsayılan kaynaklar [values](app/src/main/res/values) içinde | [English](README.MD) |
| Türkçe | Destekleniyor; çeviriler [values-tr](app/src/main/res/values-tr) içinde | [Türkçe](README.tr.MD) |

Yeni bir dil eklemek için [strings.xml](app/src/main/res/values/strings.xml) dosyasını `app/src/main/res/values-<dil>/` içine çevir; kaynak adlarını ve biçim argümanlarını koru.

## SSS

### Hangi değerleri girebilirim?

Bantların gösterebildiği her şeyi: 0,01 Ω'dan (gümüş çarpan) 4 bantta 99 GΩ'a, 5 ve 6 bantta 999 GΩ'a kadar.

### Değerim neden yuvarlandı?

4 bantlı dirençte yalnızca iki anlamlı basamak, 5 ve 6 bantlıda üç basamak var. 4750 Ω gibi bir değer 4 bantta 4,8 kΩ olur. Tam kalması için 5 banda geç.

### Küçük `m` mili mi, mega mı?

Mega. Miliohm değerleri renk bantlarının gösterebildiği en küçük değerin altında kalır; bu yüzden `2,2m` ve `2,2M` ikisi de 2,2 MΩ demektir.

### İnternet gerekiyor mu?

Yalnızca değişiklik günlüğü ve güncelleme denetimi için; bunlar GitHub'daki herkese açık sürüm listesini okur. Geri kalan her şey internetsiz çalışır ve senin hakkında hiçbir şey gönderilmez.

## Katkıda bulunma

Hata bildirimleri, özellik önerileri, çeviriler, erişilebilirlik iyileştirmeleri, belge ve kod katkıları memnuniyetle karşılanır.

- Pull request açmadan önce [katkı rehberini](.github/CONTRIBUTING.md) okuyun.
- Hata bildirmek veya özellik önermek için [issue şablonlarını](https://github.com/lechixy/Resiscik/issues/new/choose) kullanın.
- Projeye katılırken [davranış kurallarına](.github/CODE_OF_CONDUCT.md) uyun.

## Lisans

Resiscik, [MIT Lisansı](LICENSE) ile yayınlanan özgür ve açık kaynaklı bir yazılımdır. Yazılım hiçbir garanti olmadan sunulur; tüm koşullar için lisansa bakın. Bağımlılıklar kendi lisanslarına tabidir.
