# Sprint 01 - Kitap Modeli

## 1. Sprint Bilgileri

- Proje: Kütüphane Ödünç ve İade Takip Sistemi
- Geliştirici: Fırat Oskay
- Branch: `firat-oskay/feature-kitap`
- Rapor düzenleme tarihi: 23 Kasım 2026
- Sunum tarihi: Henüz belirlenmedi
- Durum: Mevcut uygulama hazır; bu rapor geriye dönük teknik açıklamadır.

## 2. Sprint Amacı

Kitabın hangi bilgileri taşıdığını belirlemek ve geçersiz bir kitap kaydının
oluşturulmasını önlemek. Bu aşamada arayüz yerine veri modeli açıklanır.

## 3. İlgili Dosyalar

| Dosya | Görevi |
| --- | --- |
| `src/main/java/tr/edu/kutuphane/model/Book.java` | Değişmez kitap kaydı ve alan doğrulama |
| `src/test/java/tr/edu/kutuphane/service/BookServiceTest.java` | Model doğrulamasını da içeren servis testleri |

## 4. Kullanılan Yapı

Java 17 `record` kullanılır. Alanlar `id`, `title`, `author`, `isbn`, `totalStock`
ve `availableStock` olur. Alanlar sonradan doğrudan değiştirilemez; güncelleme yeni
Book kaydı oluşturarak yapılır. Alanlara `title()` gibi erişilir.

## 5. Geliştirilen Metotlar ve Kurallar

| Metot / yapı | Açıklama |
| --- | --- |
| Altı parametreli oluşturucu | Alanları temizler ve stokları doğrular |
| Dört parametreli oluşturucu | Geriye uyumluluk için toplam/mevcut stoku 1 kabul eder |
| `normalizeIsbn` | Tire/boşluğu temizler, 10/13 hane biçimini kontrol eder |
| `required` | Zorunlu alanların null veya boş olmasını engeller |

Stok koşulu: `0 <= availableStock <= totalStock`. ISBN sağlama hanesi veya
kitabın gerçek bibliyografik kaydı doğrulanmaz; yalnızca biçim kontrol edilir.

## 6. Kontroller ve Sunum Örneği

`BookServiceTest.validatesModelAndInitialStock` boş kimlik/ad/yazar, bozuk ISBN
ve geçersiz stokları denetler. Bu, ayrı bir BookTest dosyası değildir.

```java
Book book = new Book("K1", "İnce Memed", "Yaşar Kemal", "9789750800001", 3, 3);
System.out.println(book.title());
System.out.println(book.availableStock());
```

ISBN burada biçim örneğidir. Sunumda geçerli bir kayıt ile boş başlık veya negatif
stok denemesini karşılaştırın. Model, kayıtlar arası ISBN tekilliğini kontrol etmez;
bu sorumluluk BookService'e aittir.

## 7. Sonuç ve Sonraki Aşama

Kitap modeli hazırdır. Sonraki rapor, birden çok Book kaydının kendi dizimizde
nasıl tutulduğunu açıklar. Sunum sonrası gerçek tarih ve geri bildirim buraya eklenir.
