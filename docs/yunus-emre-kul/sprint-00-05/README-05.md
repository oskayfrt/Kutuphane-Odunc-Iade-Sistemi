# Sprint 00-05 — Sıralama Algoritmaları (`SortAlgorithms.java`)

| Alan | Bilgi |
|---|---|
| Proje | Java Swing Kütüphane Ödünç-İade Sistemi (Veri Yapıları dersi) |
| Sorumlu | 4. kişi |
| Sprint | 00-05 |
| Dosya | `src/main/java/tr/edu/kutuphane/algorithms/SortAlgorithms.java` |
| Test | `src/test/java/tr/edu/kutuphane/algorithms/SortAlgorithmsTest.java` (JUnit 5) |
| Durum | Tamamlandı. `mvn test` sonucu: 71 test başarılı (SortAlgorithmsTest: 18 test) |

---

## 1. Amaç ve kapsam

Bu sprintte üç sıralama algoritması **hazır sıralama metodu kullanılmadan** (`Arrays.sort`, `Collections.sort` yok) yazıldı:

1. **Bubble Sort**
2. **Insertion Sort**
3. **Merge Sort**

Her algoritmanın iki sürümü vardır:
- `int[]` üzerinde (algoritmanın yalın hali, sayısal örnekler ve testler için)
- `DynamicArray<Book>` üzerinde (projenin kendi veri yapısı, `Comparator<Book>` ile)

`Comparator` yalnızca karşılaştırma kuralını taşır, sıralamayı yapmaz. Merge Sort'ta geçici dizi olarak düz Java dizisi (`Book[]`) kullanıldı. Mevcut sınıflarda ve diğer ekip üyelerinin dosyalarında değişiklik yapılmadı.

Sprint 00-04'te yazılan `binarySearchByIsbn`, bu sprintte sıralanan listeyle birlikte kullanılabilir hale geldi.

---

## 2. Genel kurallar (API sözleşmesi)

| Konu | Kural |
|---|---|
| Sıralama yönü | Hepsi **artan** sıralar |
| Yerinde sıralama | Metotlar `void`, verilen dizi/liste değişir |
| `null` argüman | `IllegalArgumentException` fırlatılır (dizi, liste ve comparator için) |
| Boş / tek elemanlı girdi | Hata vermez, olduğu gibi kalır |
| Kararlılık (stable) | Üç algoritma da kararlıdır, eşit anahtarlı kitapların sırası bozulmaz |
| Karşılaştırma sayacı | `getLastComparisonCount()` son sıralamadaki karşılaştırma sayısını verir (static, çok iş parçacığında güvenli değil) |

### Karşılaştırma kuralları

| Sabit | Kural |
|---|---|
| `BY_ISBN` | `String.compareTo`, `binarySearchByIsbn` ile aynı sıra |
| `BY_TITLE` | Başlık, büyük/küçük harf duyarsız (`compareToIgnoreCase`) |
| `BY_AUTHOR` | Yazar, büyük/küçük harf duyarsız (`compareToIgnoreCase`) |

---

## 3. Yazılan metotlar

| Metot | Girdi |
|---|---|
| `bubbleSort(int[])` | sayı dizisi |
| `insertionSort(int[])` | sayı dizisi |
| `mergeSort(int[])` | sayı dizisi |
| `bubbleSort(DynamicArray<Book>, Comparator<Book>)` | kitap listesi, karşılaştırma kuralı |
| `insertionSort(DynamicArray<Book>, Comparator<Book>)` | kitap listesi, karşılaştırma kuralı |
| `mergeSort(DynamicArray<Book>, Comparator<Book>)` | kitap listesi, karşılaştırma kuralı |
| `getLastComparisonCount()` | son sıralamadaki karşılaştırma sayısı |

Özel yardımcılar: `mergeSort(int[], int[], int, int)`, `merge(...)`, `checkNotNull(Object)`.

Kullanım örneği:

```java
SortAlgorithms.mergeSort(books, SortAlgorithms.BY_ISBN);
int index = SearchAlgorithms.binarySearchByIsbn(books, "9780000000003");
```

---

## 4. Bubble Sort (Kabarcık Sıralama)

### 4.1 Çalışma mantığı
Yan yana iki elemana bakılır, soldaki büyükse yer değiştirilir. Her turda en büyük eleman sona "kabarır". Bir turda hiç takas olmazsa dizi sıralıdır ve döngüden erken çıkılır.

### 4.2 Neden kullanıldı?
Çok basit ve kararlıdır. Sıralama mantığını anlamak ve diğer algoritmalarla kıyaslamak için temel bir referanstır.

### 4.3 Karmaşıklık
| | Değer |
|---|---|
| En iyi durum | O(n) (sıralı dizi, erken çıkış) |
| Ortalama / en kötü durum | O(n²) |
| Alan | O(1) |

### 4.4 Alternatifler
Insertion Sort, Selection Sort, Merge Sort, Quick Sort.

### 4.5 Sayısal örnek
`{5, 3, 8, 1, 2}`:

| Tur | Karşılaştırmalar ve takaslar | Tur sonu |
|---|---|---|
| 1 | (5,3) takas, (5,8) yok, (8,1) takas, (8,2) takas | 3 5 1 2 **8** |
| 2 | (3,5) yok, (5,1) takas, (5,2) takas | 3 1 2 **5 8** |
| 3 | (3,1) takas, (3,2) takas | 1 2 **3 5 8** |
| 4 | (1,2) yok, takas olmadı, bitir | 1 2 3 5 8 |

Toplam **10 karşılaştırma**, 7 takas. Takas sayısı, dizideki ters sıralı çift (inversion) sayısına eşittir.

### 4.6 Avantaj / dezavantaj
- (+) Basit, yerinde, kararlı, sıralı dizide hızlı.
- (−) Büyük verilerde çok yavaş, çok sayıda takas yapar.

---

## 5. Insertion Sort (Araya Ekleme Sıralaması)

### 5.1 Çalışma mantığı
Dizinin sol kısmı sıralı kabul edilir. Sıradaki eleman (`key`) alınır, solundaki büyük elemanlar bir adım sağa kaydırılır ve `key` boşalan yere yerleştirilir.

### 5.2 Neden kullanıldı?
Küçük ve neredeyse sıralı verilerde hızlıdır, kararlıdır ve ek bellek istemez.

### 5.3 Karmaşıklık
| | Değer |
|---|---|
| En iyi durum | O(n) |
| Ortalama / en kötü durum | O(n²) |
| Alan | O(1) |

### 5.4 Alternatifler
Bubble Sort, Selection Sort, Merge Sort, Quick Sort.

### 5.5 Sayısal örnek
`{5, 3, 8, 1, 2}`:

| i | key | İşlem | Sonuç |
|---|---|---|---|
| 1 | 3 | 5 sağa kayar | 3 5 8 1 2 |
| 2 | 8 | kayma yok | 3 5 8 1 2 |
| 3 | 1 | 8, 5, 3 sağa kayar | 1 3 5 8 2 |
| 4 | 2 | 8, 5, 3 sağa kayar, 1 yerinde | 1 2 3 5 8 |

Toplam **9 karşılaştırma**, 7 kaydırma.

### 5.6 Avantaj / dezavantaj
- (+) Basit, kararlı, yerinde, sıralıya yakın veride çok hızlı. Takas yerine kaydırma yaptığı için genelde Bubble'dan az yazma yapar.
- (−) Ters sıralı ve büyük veride O(n²).

---

## 6. Merge Sort (Birleştirme Sıralaması)

### 6.1 Çalışma mantığı
Böl, sırala, birleştir. Dizi tek elemana inene kadar ikiye bölünür. Sıralı iki parça, başlarındaki elemanlar karşılaştırılarak tek sıralı parçada birleştirilir. Eşit elemanlarda soldaki önce alındığı (`<=`) için algoritma kararlıdır.

### 6.2 Neden kullanıldı?
Veri ne kadar karışık olursa olsun O(n log n) süre garantisi verir. Kararlıdır. Büyük kitap listeleri için en uygun seçenektir.

### 6.3 Karmaşıklık
| | Değer |
|---|---|
| Tüm durumlar | O(n log n) |
| Alan | O(n) (geçici dizi), ayrıca özyineleme için O(log n) yığın |

### 6.4 Alternatifler
Quick Sort, Heap Sort, Insertion Sort, Bubble Sort.

### 6.5 Sayısal örnek
`{5, 3, 8, 1, 2}`:

- Bölme: `[5,3,8] [1,2]` → `[5,3] [8]` → `[5] [3]`
- Birleştirme `[5]+[3]` → `[3,5]` (1 karşılaştırma)
- Birleştirme `[3,5]+[8]` → `[3,5,8]` (2 karşılaştırma)
- Birleştirme `[1]+[2]` → `[1,2]` (1 karşılaştırma)
- Birleştirme `[3,5,8]+[1,2]` → `[1,2,3,5,8]` (2 karşılaştırma)

Toplam **6 karşılaştırma**.

### 6.6 Avantaj / dezavantaj
- (+) Tahmin edilebilir hız, kararlı, büyük verilerde en iyisi.
- (−) Ek bellek ister, küçük dizilerde sabit maliyeti nedeniyle Insertion Sort'tan yavaş olabilir, kodu daha karmaşıktır.

---

## 7. Karşılaştırma özeti

| | Bubble | Insertion | Merge |
|---|---|---|---|
| En iyi | O(n) | O(n) | O(n log n) |
| Ortalama | O(n²) | O(n²) | O(n log n) |
| En kötü | O(n²) | O(n²) | O(n log n) |
| Alan | O(1) | O(1) | O(n) |
| Kararlı | Evet | Evet | Evet |
| `{5,3,8,1,2}` için karşılaştırma (testle doğrulandı) | 10 | 9 | 6 |

---

## 8. Test senaryoları (JUnit 5)

`SortAlgorithmsTest` içinde 18 test vardır:

| Grup | Senaryolar |
|---|---|
| `int[]` sıralama | sırasız, zaten sıralı, ters sıralı, tekrar eden, negatif sayılar, boş, tek eleman, çift ve tek uzunluk. Her senaryo üç algoritmayla denendi |
| Hata durumları | `null` dizi, `null` liste, `null` comparator için `IllegalArgumentException` |
| Karşılaştırma sayacı | `{5,3,8,1,2}` için 10 / 9 / 6. Sıralı dizide Bubble ve Insertion için n-1 |
| Book sıralama | Üç algoritma ile ISBN, Merge ile başlık, Insertion ile yazar sıralaması |
| Kararlılık | Başlığı eşit üç kitabın sırasının korunması |
| Entegrasyon | Sıralama sonrası `binarySearchByIsbn` ile arama |
| Boş liste | Üç algoritma boş listede hata vermez |

Çalıştırma:

```bash
mvn -Dtest=SortAlgorithmsTest test
mvn clean verify
```

**Sonuç:** 71 test, hata ve başarısızlık yok.

---

## 9. Projede elde edilen sonuçlar

### 9.1 Doğrulama
- Üç algoritma hem `int[]` hem `DynamicArray<Book>` üzerinde doğru çalıştı.
- Sınır durumları (boş, tek eleman, tekrar, negatif, `null`) testlerle doğrulandı.
- Kararlılık, test ile doğrulandı.
- Sıralanan liste `binarySearchByIsbn` ile sorunsuz arandı. Sprint 00-04 ve 00-05 birlikte çalışıyor.

### 9.2 Karşılaştırma ölçümleri
Rastgele dizilerde karşılaştırma sayıları (`getLastComparisonCount()` ile ölçülecek):

| Eleman sayısı (n) | Bubble | Insertion | Merge |
|---|---|---|---|
| 100 | _doldurulacak_ | _doldurulacak_ | _doldurulacak_ |
| 1.000 | _doldurulacak_ | _doldurulacak_ | _doldurulacak_ |
| 5.000 | _doldurulacak_ | _doldurulacak_ | _doldurulacak_ |

Süre ölçümü (`System.nanoTime()` ile, ms):

| Eleman sayısı (n) | Bubble | Insertion | Merge |
|---|---|---|---|
| 100 | _doldurulacak_ | _doldurulacak_ | _doldurulacak_ |
| 1.000 | _doldurulacak_ | _doldurulacak_ | _doldurulacak_ |
| 5.000 | _doldurulacak_ | _doldurulacak_ | _doldurulacak_ |

### 9.3 Çıkarımlar
- Küçük listelerde üç algoritma arasındaki fark pratikte hissedilmez.
- Liste büyüdükçe Merge Sort belirgin şekilde öne geçer (beklenen: O(n log n) ve O(n²) farkı).
- Sıralama bir kez yapılıp çok kez ISBN araması yapılacaksa, sıralama + ikili arama, tekrarlı doğrusal aramadan avantajlıdır.
- Başlık/yazar gibi kısmi aramalar için sıralama gerekmez, doğrusal arama kullanılır.

---

## 10. Tasarım kararları ve bilinen sınırlamalar

- Sıralama yönü yalnızca artandır. Azalan sıralama istenirse `Comparator` tersine çevrilerek ya da yeni sabit eklenerek yapılabilir.
- `BY_TITLE` ve `BY_AUTHOR` Türkçe harflerde (`İ/ı`) yerel ayara özgü bir kural uygulamaz.
- `comparisonCount` static bir alandır. Aynı anda birden fazla iş parçacığında kullanılırsa sonuçlar karışabilir.
- Merge Sort, `DynamicArray<Book>` için listeyi önce `Book[]` dizisine kopyalar, sıralar ve geri yazar. Bu ek O(n) bellek kullanır.
- Sıralama sonuçları UI'a (`BookPanel`) henüz bağlanmadı. Entegrasyon sonraki aşamalarda yapılacak.

---

## 11. Sonraki adım

Sunum PDF'inin hazırlanması. Sprint 00-04 ve 00-05'in özeti, karmaşıklık karşılaştırması ve ölçüm sonuçları sunuma taşınacaktır.
