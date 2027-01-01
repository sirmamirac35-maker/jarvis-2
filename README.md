# JARVIS Android 14 (başlangıç sürümü)

Bu depo, Android 14 ve daha yeni cihazlar için Kotlin tabanlı yerel Android uygulamasıdır.

## İlk sürümde bulunanlar
- Türkçe ses tanıma ekranını açma (cihazdaki tanıma hizmetini kullanır).
- Türkçe sesli yanıt (Android TextToSpeech).
- Launcher listesinde görünen uygulamaları adlarına göre bulup açma.
- Instagram/insta, WhatsApp/vatsap, YouTube/yutub gibi temel takma adlar.
- Feneri açma/kapatma.
- Rehber izni verilirse eşleşen kişi için telefonun arama ekranını açma.
- GitHub Actions ile debug APK üretme.

## Henüz bulunmayanlar
Canlı haber/hava durumu, serbest sohbet için çevrimiçi yapay zekâ, WhatsApp içinde otomatik mesaj gönderme, sürekli arka planda uyandırma sözcüğü ve oyun ekranı analizi bu başlangıç sürümünde yoktur. Mesajlar için uygulama yalnızca mesajlaşma ekranını açar; gönderim kullanıcı kontrolündedir.

## GitHub'dan APK üretme
1. GitHub'da yeni, boş bir depo oluştur.
2. Bu klasördeki dosyaları deponun ana dizinine yükle (Upload files).
3. `Actions` sekmesini aç. İlk push sonrası `JARVIS Android APK` iş akışı çalışır.
4. İşlem bitince ilgili çalışmaya gir, `Artifacts` bölümünden `JARVIS-debug-APK` dosyasını indir.
5. ZIP'i aç. `app-debug.apk` dosyasını Android telefona aktar ve kur.
6. Android, bilinmeyen kaynaktan uygulama yükleme izni isterse yalnızca kendi oluşturduğun APK için gerekli izni ver. Debug APK test içindir, Play Store dağıtımı için imzalı release APK değildir.

## Komut örnekleri
- "Instagram aç"
- "instayı aç"
- "WhatsApp aç"
- "vatsapı aç"
- "Roblox aç"
- "Feneri aç" / "Feneri kapat"
- "Annemi ara" (rehberdeki kişi adıyla eşleşirse arama ekranı açılır)

## Gerekenler
Android Studio gerekmeden GitHub Actions ile derlenebilir. Derleme JDK 17 ve Gradle 8.9 kullanır.
