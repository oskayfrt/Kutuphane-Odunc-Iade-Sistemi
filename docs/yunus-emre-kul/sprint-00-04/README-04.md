# Sprint 00-04 — Arama Algoritmaları (`SearchAlgorithms.java`)

| Alan | Bilgi |
|---|---|
| Proje | Java Swing Kütüphane Ödünç-İade Sistemi (Veri Yapıları dersi) |
| Sorumlu | 4. kişi |
| Sprint | 00-04 |
| Dosya | `src/main/java/tr/edu/kutuphane/algorithms/SearchAlgorithms.java` |
| Test | `src/test/java/tr/edu/kutuphane/algorithms/SearchAlgorithmsTest.java` (JUnit 5) |
| Durum | Tamamlandı. `mvn test` sonucu: 53 test başarılı (SearchAlgorithmsTest: 17 test) |

---

## 1. Amaç ve kapsam

Bu sprintte kütüphane sisteminin kitap listesi üzerinde kullanılacak iki arama algoritması **hazır arama metodu kullanılmadan** yazıldı:

1. **Linear Search (Doğrusal Arama)**
2. **Binary Search (İkili Arama)**

Projedeki takım kuralına uygun olarak çekirdek yapılarda hazır koleksiyon kullanılmadı. Kitaplar projenin kendi `DynamicArray<Book>` yapısı üzerinde aranır. Başlık eşleştirmesinde `String.contains` / `indexOf` yerine elle yazılmış bir yardımcı metot kullanıldı. Diğer ekip üyelerinin sınıflarında değişiklik yapılmadı.

Sıralama algoritmaları (Bubble, Insertion, Merge Sort) Sprint 00-05 kapsamındadır.

---

## 2. Genel kurallar (API sözleşmesi)

| Konu | Kural |
|---|---|
| Bulunamadı | Index döndüren metotlar `NOT_FOUND` (`-1`) döner |
| Kısmi arama sonucu | Eşleşme yoksa **boş** `DynamicArray` döner, `null` dönmez |
| `null` argüman | `IllegalArgumentException` fırlatılır |
| Binary search ön koşulu | Veri **artan sıralı** olmalıdır. Aksi halde sonuç güvenilmezdir |
| ISBN karşılaştırma | Aranan ISBN `Book` sınıfındaki gibi normalize edilir (boşluk ve tire silinir, harfler büyütülür). Tam eşleşme aranır |
| Başlık karşılaştırma | Kısmi eşleşme, büyük/küçük harf duyarsız |
| Birden çok eşleşme | Index döndüren metotlar **ilk** bulunan indeksi döner |

---

## 3. Yazılan metotlar

| Metot | Algoritma | Girdi | Çıktı |
|---|---|---|---|
| `linearSearch(int[], int)` | Linear | sırasız dizi, aranan sayı | indeks / -1 |
| `binarySearch(int[], int)` | Binary | artan sıralı dizi, aranan sayı | indeks / -1 |
| `linearSearchByIsbn(DynamicArray<Book>, String)` | Linear | kitap listesi, ISBN | indeks / -1 |
| `linearSearchByTitle(DynamicArray<Book>, String)` | Linear | kitap listesi, anahtar kelime | eşleşen kitaplar (`DynamicArray<Book>`) |
| `binarySearchByIsbn(DynamicArray<Book>, String)` | Binary | ISBN'e göre sıralı liste, ISBN | indeks / -1 |

Özel yardımcılar: `normalizeIsbn(String)`, `containsIgnoreCase(String, String)`.

---

## 4. Linear Search (Doğrusal Arama)

### 4.1 Çalışma mantığı
Elemanlara baştan sona sırayla bakılır. Aranan bulunursa indeksi döner. Dizi biterse `-1` döner.

### 4.2 Neden kullanıldı?
- Verinin sıralı olması gerekmez.
- Kitap listesi ekleme sırasına göre tutulur, ISBN'e göre sıralı değildir.
- Başlık gibi **kısmi** aramalarda binary search uygulanamaz.

### 4.3 Karmaşıklık
| | Değer |
|---|---|
| En iyi durum | O(1) |
| Ortalama / en kötü durum | O(n) |
| Alan | O(1) |

### 4.4 Alternatifler
Binary search, hash tablosu ile arama (`HashTableCustom`), ikili arama ağacı.

### 4.5 Sayısal örnek
`{7, 3, 9, 1, 5}` dizisinde `1` aranıyor:

| Adım | i | Eleman | Sonuç |
|---|---|---|---|
| 1 | 0 | 7 | eşleşmedi |
| 2 | 1 | 3 | eşleşmedi |
| 3 | 2 | 9 | eşleşmedi |
| 4 | 3 | 1 | bulundu, indeks 3 |

Toplam: 4 karşılaştırma.

### 4.6 Avantaj / dezavantaj
- (+) Basit, sıralama gerektirmez, her veride çalışır.
- (−) Veri büyüdükçe yavaşlar. En kötü durumda tüm elemanlara bakılır.

---

## 5. Binary Search (İkili Arama)

### 5.1 Çalışma mantığı
Dizi sıralıdır. Ortadaki elemana bakılır. Aranan büyükse sağ yarıya, küçükse sol yarıya geçilir. Her adımda aranacak bölge yarıya iner. `low > high` olursa eleman yoktur. Ortanca indeks `low + (high - low) / 2` ile hesaplanır, böylece taşma riski olmaz. Uygulama **iteratiftir**.

### 5.2 Neden kullanıldı?
ISBN'e göre sıralı büyük kitap listelerinde doğrusal aramadan çok daha az karşılaştırma yapar.

### 5.3 Karmaşıklık
| | Değer |
|---|---|
| En iyi durum | O(1) |
| Ortalama / en kötü durum | O(log n) |
| Alan | O(1) (iteratif) |

Ön koşul olan sıralama en az O(n log n) maliyetlidir.

### 5.4 Alternatifler
Linear search, interpolation search, hash tablosu, ikili arama ağacı.

### 5.5 Sayısal örnek
`{1, 3, 5, 7, 9, 11, 13}` dizisinde `11` aranıyor:

| Adım | low | high | mid | array[mid] | Karar |
|---|---|---|---|---|---|
| 1 | 0 | 6 | 3 | 7 | 7 < 11, sağa geç, low = 4 |
| 2 | 4 | 6 | 5 | 11 | bulundu, indeks 5 |

Toplam: 2 karşılaştırma (doğrusal arama 6 yapardı).

### 5.6 Avantaj / dezavantaj
- (+) Çok hızlıdır, ek bellek istemez.
- (−) Veri sıralı olmak zorundadır. Sık ekleme/silmede sıralı tutmak maliyetlidir. Dizi tabanlı yapı gerektirir.

---

## 6. Test senaryoları (JUnit 5)

`SearchAlgorithmsTest` içinde 17 test vardır:

| Grup | Senaryolar |
|---|---|
| `linearSearch` | ortadaki, ilk ve son eleman, olmayan eleman, boş dizi, tekrar eden eleman (ilk indeks), `null` |
| `binarySearch` | ilk / orta / son eleman, araya düşen değer, dizi dışı küçük ve büyük değer, tek elemanlı dizi, boş dizi, `null` |
| `linearSearchByIsbn` | tireli ve boşluklu giriş, olmayan ISBN |
| `linearSearchByTitle` | kısmi eşleşme, büyük/küçük harf farkı, eşleşme yok (boş liste), boş anahtar (hepsini döner) |
| `binarySearchByIsbn` | sıralı listede bulma, olmayan ISBN, boş liste |
| Hata durumları | `null` parametreler için `IllegalArgumentException` |

Çalıştırma:

```bash
mvn test
mvn -Dtest=SearchAlgorithmsTest test
mvn clean verify
```

**Sonuç:** 53 test, hata ve başarısızlık yok.

---

## 7. Projede elde edilen sonuçlar

### 7.1 Doğrulama
- Her iki algoritma `int[]` üzerinde ve proje modeli (`Book`, `DynamicArray`) üzerinde doğru çalıştı.
- Bulunamadı, boş girdi, tek eleman ve `null` gibi sınır durumları testlerle doğrulandı.
- Mevcut sınıflarda değişiklik yapılmadı, entegrasyon sorunu çıkmadı.

### 7.2 Karşılaştırma ölçümleri
En kötü durumda (aranan eleman yok) yapılan karşılaştırma sayıları. Ölçümler programa sayaç eklenerek alınıp tabloya yazılacaktır:

| Eleman sayısı (n) | Linear (ölçülen) | Binary (ölçülen) | Binary (kuramsal ≈ log₂ n) |
|---|---|---|---|
| 10 | _doldurulacak_ | _doldurulacak_ | ≈ 4 |
| 100 | _doldurulacak_ | _doldurulacak_ | ≈ 7 |
| 1.000 | _doldurulacak_ | _doldurulacak_ | ≈ 10 |
| 10.000 | _doldurulacak_ | _doldurulacak_ | ≈ 14 |

### 7.3 Çıkarımlar
- Sıralanmamış listede ve kısmi başlık aramasında **linear search** tek uygun seçenektir.
- ISBN gibi tekil anahtarda, liste sıralıysa **binary search** büyük listelerde belirgin avantaj sağlar.
- Binary search'ün kazancı sıralama maliyetiyle birlikte değerlendirilmelidir. Sıralı liste bir kez hazırlanıp çok kez aranıyorsa kazançlıdır.

---

## 8. Tasarım kararları ve bilinen sınırlamalar

- Binary search sıralı olmayan listede hata vermez, yanlış sonuç dönebilir. Sorumluluk çağıran koddadır (kural Javadoc'ta belirtildi).
- ISBN sıralaması `String.compareTo` sırasına göredir. Sıralama algoritmaları da aynı karşılaştırmayı kullanmalıdır (Sprint 00-05).
- Büyük/küçük harf duyarsızlığı `Character.toLowerCase` ile yapılır. Türkçeye özgü `İ/ı` harfleri için ayrı bir kural eklenmedi.
- Arama sonuçları `UI`'a (`BookPanel`) henüz bağlanmadı. Entegrasyon sonraki aşamalarda yapılacak.

---

## 9. Sonraki adım

**Sprint 00-05 — `SortAlgorithms.java`:** Bubble Sort, Insertion Sort, Merge Sort. Sıralanmış listeler `binarySearchByIsbn` ile birlikte kullanılacak ve algoritmalar sıralama süreleri / karşılaştırma sayıları açısından kıyaslanacaktır.
