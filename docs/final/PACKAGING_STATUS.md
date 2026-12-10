# Paketleme

Mac ARM64 runtime dahil app ZIP üretildi; codesign --verify --deep --strict geçti. JDK25 runtime ve JavaFX native jar’ları dahil. Apple Developer ID/notarizasyon yok. Uygulama gerçek masaüstünde açılıp temel akışlarla denendi.

DMG bu ortamda hdiutil "Aygıt ayarlanmamış" hatasıyla üretilemedi. Kendi Mac Terminal’inizde `bash packaging/Mac_Paketle.command` çalıştırın. Başarıda dist/KutuphaneSistemi-1.0.0-arm64.dmg oluşur.

Windows için .github/workflows/native-packages.yml hazır; main’e alındıktan sonra Actions > Native Windows package > Run workflow. EXE ve portable ZIP artifact olarak alınır. Otomatik release yayını yok. Windows kurulum/kaldırma ayrıca elle doğrulanmalıdır.

JDK25 ve Python3 ile `python3 packaging/build_native.py --type dmg` (Mac) veya `--type exe` (Windows). İlk Maven bağımlılıkları internet ister. Kullanıcı verileri pakete/depoya dahil edilmez.
