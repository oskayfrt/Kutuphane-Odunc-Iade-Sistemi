# Öğrencinin düzelteceği kaynak sorunları

Konumlar `audit/integration-candidate/src/main/java/tr/edu/kutuphane` köküne göredir. Satırlar yeni sürümlerde değişebilir.

| Öncelik | Dosya ve satır | Bulgu | Öğrencinin çözüm yaklaşımı |
|---|---|---|---|
| Kritik | ui/FxLibrary.java:159-162 | Üye/ödünç ekranları yalnızca sayaç; kuyruk ve kayıt sayfaları yer tutucu | Mevcut öğrenci panelleriyle JavaFX arasındaki yaklaşımı kararlaştırıp gerçek işlemleri bağlamak |
| Kritik | ui/FxLibrary.java:25-27,57-59; storage/FileStorage.java:163-180 | FileStorage tamamlanmış olsa da uygulama yaşam döngüsü onu çağırmıyor | Açılışta boş ortak servislere geri yükleme, değişiklik/kapanışta kayıt ve görünür I/O hata yönetimi |
| Düzeltildi (yerel) | service/LoanService.java:366-371 | Eski GitHub sürümünde üye tablosu boşken doğrulama atlanıyor; çalışma kopyasında düzeltildi | Doğrudan findById kontrolü eklendi; boş/dolu depo için 2 regresyon testi geçti. GitHub’a gönderilmedi |
| Yüksek | datastructures/QueueCustom.java:7; StackCustom.java:6 | Sınıflar var, üretim kodunda çağıran yok | Bekleme talebini FIFO, son işlem görünümünü LIFO üzerinden gerçek servis/ekran akışına bağlamak |
| Yüksek | algorithms/SearchAlgorithms.java:14; SortAlgorithms.java:23 | Algoritmalar testli; üretim kodunda çağıran yok | Arama/sıralama seçeneklerini gerçek katalog verisiyle ilişkilendirmek; ikili aramada artan ISBN sırasını sağlamak |
| Yüksek | ui/FxLibrary.java:50; storage/FileStorage.java:40,55-56 | Veri yolu çalışma klasörüne göreli | Yazılabilir kullanıcı dizinini tek yerde seçip hesap ve iş verilerinde ortak kullanmak |
| Sınır | model/Book.java:24-30 | ISBN biçimi denetleniyor, sağlama hanesi doğrulanmıyor | Onaylanan gereksinim sağlama hanesi istiyorsa öğrenci eklemeli; kapsam netleştirilmeli |
| Doğrulanamadı | service/AccountService.java ve JavaFX akışı | Giriş, roller, çıkış ve ilk kurulum için bu oturumda gerçek masaüstü testi yok | Temiz test verisiyle MacBook üzerinde rol ve yeniden açılış senaryolarını yürütmek |

En küçük doğrulama: boş üye deposu + stokta bir kitap + var olmayan üye kimliği ile ödünç girişimi reddedilmeli, stok ve ödünç sayısı değişmemelidir. İlk 100 test bu açığı yakalamıyordu; eklenen 2 regresyon testiyle kapsam genişletildi.

Kullanıcının sonraki açık talebiyle yalnız üye doğrulama hatası ve ilgili testler yerel adayda düzeltildi. Diğer kaynak eksikleri değiştirilmedi. Her öğrenci sorumlu olduğu çözümü anlayarak kendisi yazmalı ve yeniden test etmelidir.
