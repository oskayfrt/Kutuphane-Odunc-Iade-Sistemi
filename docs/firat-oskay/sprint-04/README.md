# Sprint 04 - Arama ve Stok Takibi

## 1. Sprint Bilgileri

- Proje: Kütüphane Ödünç ve İade Takip Sistemi
- Geliştirici: Fırat Oskay
- Branch: `firat-oskay/feature-kitap`
- Rapor düzenleme tarihi: 23 Kasım 2026
- Sunum tarihi: Henüz belirlenmedi
- Durum: Kitap tarafındaki kod hazır; gerçek LoanService bağlantısı bu yerel sürümde yok.

## 2. Sprint Amacı

Kitapları ad, yazar ve ISBN'ye göre aramak; toplam, mevcut ve ödünçteki kopya
sayılarının tutarlı kalmasını sağlamak.

## 3. İlgili Dosyalar

| Dosya | Görevi |
| --- | --- |
| `src/main/java/tr/edu/kutuphane/service/BookService.java` | Arama ve stok işlemleri |
| `src/main/java/tr/edu/kutuphane/model/Book.java` | Toplam/mevcut stok alanları |
| `src/test/java/tr/edu/kutuphane/service/BookServiceTest.java` | Arama ve stok sınır testleri |

## 4. Kullanılan Algoritma ve Kurallar

Arama, dizi üzerinde O(n) doğrusal taramadır; kısmi eşleşme kullanılır. `TITLE`,
`AUTHOR`, `ISBN` seçenekleri vardır. Türkçe harfler Türkçe locale ile küçültülür.
ISBN sorgusunda boşluk/tireler temizlenir. Boş sorgu bütün kayıtları getirir.
Ortak SearchAlgorithms ve SortAlgorithms bu çalışma kapsamında değiştirilmemiştir.

`ödünçte = toplam - mevcut`. Mevcut stok sıfırın altına veya toplamın üstüne çıkamaz.
Toplam stok güncellenirken ödünçteki kopya sayısı korunur.

## 5. Geliştirilen Metotlar

| Metot | Açıklama |
| --- | --- |
| `search(query, field)` | Sonuçları yeni DynamicArray içinde döndürür |
| `borrowCopy(id)` | Uygun kopya varsa mevcut stoku bir azaltır |
| `returnCopy(id)` | İade bekleyen kopya varsa mevcut stoku bir artırır |
| `update` | Yeni toplamdan ödünçteki adedi çıkarıp mevcut stoku hesaplar |
| `remove` | Ödünçte kopyası olan kitabın silinmesini engeller |

LoanService, üye ve aktif ödünç kaydını kendisi doğrulamalıdır. Bu metotlar tek
başına gerçek ödünç işlemi veya işlem geçmişi oluşturmaz.

## 6. Kontroller ve Sunum Örneği

Servis testleri Türkçe ad/yazar aramasını, kısmi ISBN'yi, boş/sonuçsuz sorguyu,
stok tükenmesini, fazla iadeyi, sıfır stok kaydını ve ödünçteki adedin korunmasını denetler.

Sunum: toplam 3/mevcut 3 ile başlayın. `borrowCopy` sonrası 3/2 olur.
Toplamı 5 yapınca mevcut 4 olur; ödünçte hâlâ 1 kopya vardır. Bu durumda toplamı
0 yapmak ve kitabı silmek reddedilir. `returnCopy` sonrası mevcut 5 olur.

## 7. Sonuç ve Sonraki Aşama

Kitap stok API'si hazırdır. Sonraki rapor, bu servis işlevlerinin Swing ekranında
nasıl kullanıldığını açıklar. Sunum sonrası tarih ve geri bildirim buraya eklenir.
