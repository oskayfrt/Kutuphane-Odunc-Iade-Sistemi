# Sprint 02 - DynamicArray (Özel Dinamik Dizi)

## 1. Sprint Bilgileri

- Proje: Kütüphane Ödünç ve İade Takip Sistemi
- Geliştirici: Fırat Oskay
- Branch: `firat-oskay/feature-kitap`
- Rapor düzenleme tarihi: 23 Kasım 2026
- Sunum tarihi: Henüz belirlenmedi
- Durum: Mevcut uygulama ve testler hazır; rapor geriye dönük açıklamadır.

## 2. Sprint Amacı

Kitapları hazır ArrayList kullanmadan saklamak. Sabit uzunluklu Java dizisini,
dolduğunda yeni ve daha büyük bir diziye taşıyarak büyütmek.

## 3. İlgili Dosyalar

| Dosya | Görevi |
| --- | --- |
| `src/main/java/tr/edu/kutuphane/datastructures/DynamicArray.java` | Genel türde dinamik dizi |
| `src/test/java/tr/edu/kutuphane/datastructures/DynamicArrayTest.java` | Üç dizi testi |

## 4. Kullanılan Veri Yapısı

- `elements`: Başlangıçta 8 hücreli `Object[]` depolama dizisi.
- `size`: Gerçekte kayıtlı eleman sayısı; kapasiteyle aynı olmak zorunda değildir.
- Dolu aralık `[0, size)` olur. Null eleman kabul edilir.
- Kapasite dolduğunda iki kat uzunlukta dizi ayrılır ve elemanlar döngüyle kopyalanır.
- Silinen elemanın sağındakiler sola kaydırılır; son dolu hücre null yapılır.

## 5. Geliştirilen Metotlar

| Metot | Görev | Zaman karmaşıklığı |
| --- | --- | --- |
| `size`, `isEmpty` | Boyut/boşluk bilgisi | O(1) |
| `add` | Sona ekleme, gerekirse kapasite artırma | Amortize O(1), büyütmede O(n) |
| `get`, `set` | İndeksle erişim/değiştirme | O(1) |
| `remove` | Elemanı kaldırıp kalanları kaydırma | En kötü O(n) |
| `checkIndex` | Negatif veya boyut dışındaki indeksi reddetme | O(1) |

## 6. Kontroller ve Sunum Örneği

Üç test: 100 elemanla büyüme ve sıra; baş/orta/son silme, değiştirme ve yeniden
kullanım; geçersiz indekslerin mevcut veriyi bozmadan reddedilmesi.

```sh
mvn -Dtest=DynamicArrayTest test
```

Sunumda önce 8, ardından 9. elemanı ekleyin: boyut 9, iç kapasite 16 olur.
`[A, B, C]` dizisinden B silindiğinde `[A, C]` kaldığını gösterin. Kapasite alanı
private olduğundan büyümeyi kaynak kod veya hata ayıklayıcı üzerinden inceleyin.

## 7. Sonuç ve Sonraki Aşama

Hazır koleksiyon olmadan çalışan saklama yapısı hazırdır. Sonraki aşama bu yapıyı
kitap servisinde kullanmaktır. Sunum sonrası tarih ve geri bildirim buraya eklenir.
