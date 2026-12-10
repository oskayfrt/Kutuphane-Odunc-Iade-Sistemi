# Kullanım ve kurulum durumu

## Geliştirme ortamı

JDK 17, Maven 3.9+ ve internet erişimi gerekir. `pom.xml` olan proje kökünü kullanın; aynı adlı iç kopyayı güncel depo sanmayın. `mvn clean verify` ve `mvn javafx:run` komutlarıyla derleyin/açın. Bu oturumda Mac native çalışma doğrulanmadı.

Kaynak incelemesine göre ilk açılış yerel yönetici oluşturma formunu, sonraki açılış giriş/kayıt formlarını açar. Öğrenci/ziyaretçi katalog, personel kitap yönetimi, yönetici personel yetkilendirmesi görür. Bu rollerin gerçek masaüstü testi bekliyor. Üye ve ödünç menüleri JavaFX tarafında henüz işlem formu değildir. Kuyruk/kayıt sayfaları tamamlanmamıştır.

## macOS

KutuphaneSistemi-1.0.0-arm64.dmg henüz üretilmedi. Kurulum, Applications’a taşıma, IDE/Java olmadan açma ve çevrimdışı çalışma doğrulanmadı. Kod imzalama ve noter onayı yapılmadı; sistem güvenliği devre dışı bırakılmadı. Yeniden açılışta kitap/üye/ödünç verisinin korunacağı mevcut GUI için vaat edilemez.

## Windows

KutuphaneSistemi-1.0.0-x64.exe henüz üretilmedi. Windows 10/11 x64 kurulum, Start menüsü, kaldırma ve Java gerektirmeden çalışma testi yoktur. macOS’ta Windows native paket üretildiği iddia edilmez.

## Veri

Hesap yolu şu an çalışma dizinine göre data/accounts.properties’tir. İş verilerinin FileStorage biçimi UTF-8 TXT’dir, ancak uygulama yaşam döngüsüne bağlanmamıştır. Üretim paketi için kullanıcıya yazılabilir ortak dizin seçimi önce öğrenci tarafından tamamlanmalıdır.
