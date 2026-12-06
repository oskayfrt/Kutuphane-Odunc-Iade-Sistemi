# Sprint 03 - Kitap Kayıt İşlemleri

## 1. Sprint Bilgileri

- Proje: Kütüphane Ödünç ve İade Takip Sistemi
- Geliştirici: Fırat Oskay
- Branch: `firat-oskay/feature-kitap`
- Rapor düzenleme tarihi: 23 Kasım 2026
- Sunum tarihi: Henüz belirlenmedi
- Durum: Mevcut uygulama hazır; rapor geriye dönük açıklamadır.

## 2. Sprint Amacı

DynamicArray içinde kitap kayıtlarını yönetmek ve iş kurallarını Swing ekranından
ayırmak. Aynı kimlik veya ISBN ile ikinci kayıt eklenmesini önlemek.

## 3. İlgili Dosyalar

| Dosya | Görevi |
| --- | --- |
| `src/main/java/tr/edu/kutuphane/service/BookService.java` | Kitap kayıt işlemleri |
| `src/main/java/tr/edu/kutuphane/model/Book.java` | Kayıt türü |
| `src/main/java/tr/edu/kutuphane/datastructures/DynamicArray.java` | Kayıtların depolanması |
| `src/test/java/tr/edu/kutuphane/service/BookServiceTest.java` | Kayıt ve kural testleri |

## 4. Kullanılan Veri Yapısı

`DynamicArray<Book> books` yalnızca servisin içindedir. Bir kimliği bulmak veya
ISBN tekilliğini kontrol etmek için dizi doğrusal olarak dolaşılır: O(n).
`findAll()` bağımsız bir dizi döndürür; dışarıda bu kopyadan eleman silmek servisi etkilemez.

## 5. Geliştirilen Metotlar

| Metot | Açıklama |
| --- | --- |
| `add` | Benzersiz kimlik/ISBN ile kayıt ekler; yeni kitap tamamen mevcut stokla başlar |
| `update` | Kimliği korur; alanları ve toplam stoku günceller |
| `remove` | Ödünçte kopyası yoksa kaydı siler |
| `findById` | Kimlikle bulur, yoksa null döndürür |
| `findAll`, `count` | Anlık liste kopyası ve kayıt sayısı |
| `indexOf`, `requireIndex`, `checkUniqueIsbn` | Arama ve doğrulama yardımcıları |

Güncellemede doğrulamalar tamamlanmadan eski kayıt değiştirilmez. Geçersiz iş
kuralları `IllegalArgumentException`, `add(null)` ise `NullPointerException` üretir.

## 6. Kontroller ve Sunum Örneği

BookServiceTest içinde normalleştirilmiş ISBN, kopya listenin bağımsızlığı,
mükerrer kimlik/ISBN, başarısız güncellemede eski verinin korunması ve bulunamayan
kimlikler kontrol edilir. Servis testlerinin tamamı 8 testtir; Sprint 04 aynı dosyanın
arama/stok testlerini açıklar, bunlar ek 8 test olarak sayılmaz.

Sunum: K1 kaydı ekleyin, aynı kimlikle ikinci eklemeyi reddettirin, başlığı
güncelleyin ve ödünçte kopyası olmayan kaydı silin. Bu akışı servis kodu üzerinden izleyin.

## 7. Sonuç ve Sonraki Aşama

Kayıt yönetimi hazırdır. Sonraki rapor arama ve ödünç/iade stok sınırlarını açıklar.
Sunum sonrası tarih ve geri bildirim buraya eklenir.
