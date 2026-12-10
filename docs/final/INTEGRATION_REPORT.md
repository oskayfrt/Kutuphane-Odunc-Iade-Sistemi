# Entegrasyon raporu

Tarih: 10 Aralık 2026. Hedef v1.0.0; durum: final kapanışı engelli.

## Yerel durum

Asıl klasör `/Users/yunusemrekul/Desktop/Projelerim/KutuphaneSistemi` değişmeden korundu. Dal `firat-oskay/feature-kitap`, yerel HEAD `a648d93`. Commit edilmemiş JavaFX değişiklikleri, zip ve iç içe `KutuphaneSistemi-JavaFX` kopyası mevcut. Bu kopyaların hiçbiri güncel birleşmiş main olarak kabul edilmedi.

Çalışma kopyasında `release/v1.0.0` dalı açıldı; yerel dal eski HEAD'den türediği için uzak release dalının eşit kopyası değildir. Kaynak değişiklikleri commit edilmedi, kişi adına commit üretilmedi.

## Güncel uzak durum

Git fetch DNS hatasıyla başarısız oldu. Güncel durum GitHub bağlantısı üzerinden yeniden okundu. Main SHA: `41ca47c57dee2246020c27f69314fdc125991c70`.

| Dal | Main’den ileride | Main’den geride |
|---|---:|---:|
| firat-oskay/feature-kitap | 17 | 4 |
| feature/odunc-iade | 6 | 22 |
| yunusemrekul/feature | 1 | 10 |
| mehmet-okan-yazici/feature-uye-yonetimi | 0 | 1 |

İlk PR aramasında açık PR dönmedi. Bu oturumda review için #12 FileStorage, #13 ödünç ve #14 kitap PR’ları oluşturuldu; hedefleri `release/v1.0.0` dalıdır. #14 taslaktır. Uzak release dalı main’den oluşturuldu. Hiçbiri birleştirilmedi. #12 birleştirme denemesi otomatik onay denetimince reddedildi; gerekçe incelemesiz ortak dal değişikliği ve açık JavaFX sorunlarıdır. Main, etiketler ve yayınlar değiştirilmedi.

Kullanıcının son tercihi üzerine yeni GitHub connector yazma işlemleri durduruldu. Sonraki gönderimler yerel Git ile yapılmalıdır; bu ortamda ağ erişimi henüz sağlanmamıştır.

## Test adayının nasıl kurulduğu

`audit/remote-main`: main SHA’sından okunan 35 Java/POM dosyası. Ana kaynak listesi iç kopyadaki dosya adlarından türetildi; tam depo klonu değildir. Main’de bulunmayan GlassControls/LibraryTheme/ModalSheet dosyaları Fırat dalında bulundu.

`audit/branches`: üç dalın main’e göre değişen 21 dosyası. `audit/integration-candidate`: main dosyaları üzerine yalnız bu mevcut öğrenci dosyaları alındı. Dosyalar önce mevcut öğrenci sürümlerinden alındı; daha sonra kullanıcının açık talebiyle yalnız üye doğrulaması ve ilgili testler düzeltildi. Metin aktarımında satır sonları normalleşebilir. İkili kaynaklar yerel JavaFX resources klasöründen alındı; uzak ikili kaynaklar byte düzeyinde doğrulanmadı. Bu aday Git merge işleminin veya tam depo senkronizasyonunun yerini tutmaz.

Üye dalının tüm commit’leri main’de bulunduğu için ayrı sürümle üzerine yazılmadı. Fırat'ın Swing bileşenleri main’in JavaFX uygulamasının yanına alındı; JavaFX ana pencere korundu.

## Birleştirme kararı

100 mevcut ve 2 ek regresyon testi geçti. Kaynak düzeyindeki eksik uygulama bağlantıları nedeniyle aday final ürün değildir. Normal Git erişimi sağlandığında orijinal commit’ler merge yöntemiyle korunmalı; tek toplu kaynak commit’i veya squash ile bireysel geçmiş kaybedilmemelidir. Çakışma çıkarsa öğrenciler karşılaştırmalı incelemeyle çözmelidir.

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
