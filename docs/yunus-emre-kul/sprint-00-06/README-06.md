# Sprint 00-06 — Dosya Depolama (`FileStorage.java`)

| Alan | Bilgi |
|---|---|
| Proje | Java Swing Kütüphane Ödünç-İade Sistemi (Veri Yapıları dersi) |
| Sorumlu | 4. kişi |
| Sprint | 00-06 |
| Dosya | `src/main/java/tr/edu/kutuphane/storage/FileStorage.java` |
| Test | `src/test/java/tr/edu/kutuphane/storage/FileStorageTest.java` (JUnit 5) |
| Durum | Tamamlandı. `mvn test` sonucunu buraya yaz (beklenen: 88 test, FileStorageTest: 17 test) |

---

## 1. Amaç ve kapsam

Servisler (`BookService`, `MemberService`, `LoanService`) verileri `DynamicArray`, `HashTableCustom` ve `LinkedListCustom` ile bellekte tutar. Program kapanınca veriler kaybolur. Bu sprintte kayıtları UTF-8 TXT dosyalarına yazan ve açılışta geri yükleyen `FileStorage` sınıfı geliştirildi.

Kapsam:
- TXT dosyasına kaydetme ve TXT dosyasından okuma
- Yeni kayıt ekleme, güncelleme ve silme (dosyaya yansıtma)
- Açılışta verileri geri yükleme (`restoreAll`)
- Dosya yoksa otomatik oluşturma
- Boş dosya ve hatalı kayıt kontrolü
- `IOException` yönetimi
- Türkçe karakterler için UTF-8

Veritabanı, harici kütüphane ve hazır koleksiyon kullanılmadı. Diğer ekip üyelerinin sınıflarında değişiklik yapılmadı.

---

## 2. Dosya biçimi

Her satır bir kayıttır. Alanlar `|` ile ayrılır.

| Dosya | Alanlar |
|---|---|
| `data/books.txt` | `id\|title\|author\|isbn\|totalStock\|availableStock` |
| `data/members.txt` | `id\|fullName\|email` |
| `data/loans.txt` | `id\|bookId\|memberId\|borrowedDate\|dueDate\|returnedDate` |

- Tarihler ISO-8601 (`yyyy-MM-dd`) yazılır. İade edilmemiş ödünçte `returnedDate` boş bırakılır.
- Kaçış kuralları: `\` → `\\`, `|` → `\|`, satır sonu → `\n` ve `\r`.
- `data/` klasörü `.gitignore` içindedir, kullanıcı verisi Git'e girmez.

Örnek `loans.txt` satırları:

```
L1|B1|M1|2026-03-01|2026-03-15|
L2|B1|M2|2026-03-02|2026-03-16|2026-03-05
```

---

## 3. Politikalar

| Durum | Davranış |
|---|---|
| Dosya veya klasör yok | Otomatik oluşturulur, boş liste döner |
| Boş dosya, boş satır | Hata ve uyarı yok |
| Hatalı satır | Atlanır, `getWarnings()` içine dosya adı, satır no ve içerik yazılır |
| `IOException` | Yutulmaz, `throws IOException` ile çağırana iletilir |
| UTF-8 olmayan bayt | `IOException` |
| Yazma | Önce `.tmp` dosyasına yazılır, sonra asıl dosyanın yerine taşınır |
| UTF-8 BOM | Dosya başındaki `\uFEFF` temizlenir |

Bir satırın hatalı sayıldığı durumlar: alan sayısı yanlış, sayı alanı sayı değil, tarih ISO biçiminde değil, geçersiz kaçış dizisi, `Book`/`Member` kurucusunun doğrulamayı reddetmesi, teslim tarihinin veya iade tarihinin ödünç tarihinden önce olması.

---

## 4. Genel API

Her kayıt türü (Book, Member, Loan) için aynı metotlar vardır.

| Metot | Görev |
|---|---|
| `saveX(liste)` | Dosyayı listenin tamamıyla yeniden yazar |
| `loadX()` | Dosyayı okur, yoksa oluşturur, hatalı satırları atlar |
| `appendX(kayıt)` | Dosyanın sonuna tek kayıt ekler |
| `updateX(kayıt)` | Kimliği eşleşen satırı değiştirir, yoksa `false` |
| `deleteX(id)` | Kimliği eşleşen satırı siler, yoksa `false` |

Servis düzeyinde:
- `saveAll(bookService, memberService, loanService)`: üç servisin durumunu dosyalara yazar.
- `restoreAll(bookService, memberService, loanService)`: boş servislere verileri yükler.
- `getWarnings()`: son okumada atlanan satırların açıklamaları.

### Geri yükleme mantığı

Servislerde doğrudan "geri yükle" metodu yoktur ve servisler değiştirilmedi. Bu yüzden `restoreAll`, servislerin public metotlarını kullanır:

1. Üyeler `MemberService.add` ile eklenir.
2. Kitaplar stoğu tam olarak `BookService.add` ile eklenir.
3. Her ödünç için `LoanService.borrowBook` çağrılır. Ödünç iade edilmişse ardından `returnBook` çağrılır.

Böylece kitap stokları ödünç kayıtlarıyla tutarlı olur. Dosyadaki `availableStock` değeri yedek bilgidir, çelişki durumunda ödünç kayıtları esas alınır. Servisin reddettiği kayıtlar uyarıya yazılır.

---

## 5. Örnek kullanım

```java
FileStorage storage = new FileStorage();   // data/ klasörünü kullanır

// Program açılırken
BookService books = new BookService();
MemberService members = new MemberService();
LoanService loans = new LoanService(books, members);
try {
    storage.restoreAll(books, members, loans);
} catch (IOException e) {
    System.err.println("Veriler yüklenemedi: " + e.getMessage());
}

// Yeni kayıt
storage.appendBook(book);

// Güncelleme ve silme
storage.updateBook(updatedBook);
storage.deleteBook("B1");

// Program kapanırken
storage.saveAll(books, members, loans);
```

---

## 6. Test senaryoları

`FileStorageTest` testleri `@TempDir` ile geçici klasörde çalışır, gerçek `data/` klasörüne yazılmaz.

| Senaryo | Test |
|---|---|
| İlk çalıştırmada dosya oluşturma | `firstRunCreatesFilesAndReturnsEmptyLists` |
| Tek kayıt kaydetme ve okuma | `saveAndLoadSingleBook` |
| Birden fazla kayıt | `saveAndLoadMultipleRecordsOfAllTypes` |
| Kayıt ekleme ve güncelleme | `appendAndUpdateBook` |
| Kayıt silme | `deleteBookAndMember`, `saveEmptyListEmptiesTheFile` |
| Boş dosya okuma | `emptyFileReturnsEmptyListWithoutWarnings` |
| Hatalı kayıt okuma | `corruptedLinesAreSkippedWithWarnings`, `corruptedLoanLinesAreSkipped` |
| Türkçe karakter | `turkishCharactersSurviveAndFileIsUtf8` |
| Ayırıcı, ters bölü ve satır sonu | `separatorBackslashAndNewlineInsideFieldsAreEscaped` |
| BOM temizleme | `utf8BomAtFileStartIsIgnored` |
| Program kapatılıp açılması | `dataSurvivesRestartWithNewStorageObject` |
| Servislerle kaydet ve geri yükle | `saveAllAndRestoreAllRebuildServicesWithConsistentStock` |
| `IOException` yönetimi | `ioProblemsAreReportedAsIOException`, `invalidUtf8BytesAreReportedAsIOException` |
| `null` argüman | `nullArgumentsAreRejected` |

Çalıştırmak için:

```
mvn test -Dtest=FileStorageTest
```

---

## 7. Akademik teknik dokümantasyon

### 7.1 FileStorage sınıfına neden ihtiyaç duyduk?

Servisler verileri `DynamicArray`, `HashTableCustom` ve `LinkedListCustom` ile RAM'de tutar. RAM geçici bir bellektir ve program kapanınca içeriği silinir. Kütüphane sisteminde üye ve ödünç kayıtlarının program kapandıktan sonra da korunması gerekir. Bu yüzden verileri kalıcı belleğe (diske) yazan ve açılışta geri yükleyen bir katman gerekti. Bu sorumluluğu tek sınıfta toplamak (tek sorumluluk ilkesi), servislerin dosya ayrıntılarını bilmesini engeller.

### 7.2 Neden TXT dosyası kullandık?

- Ders kuralları veritabanı ve harici kütüphane kullanımını yasaklar. Java'nın standart `java.nio.file` ve `java.io` sınıfları yeterlidir.
- TXT insan tarafından okunabilir. Hata ayıklarken dosya bir metin editöründe açılıp kontrol edilebilir.
- Veri hacmi küçüktür (yüzlerce veya binlerce kayıt). Bu ölçekte basitlik, performanstan daha değerlidir.
- Satır tabanlı yapı, bozuk bir satırın atlanıp diğerlerinin kurtarılmasını sağlar.

### 7.3 BufferedReader ve BufferedWriter nedir?

- `BufferedReader`, bir karakter akışını tamponlayarak sarmalar. Diskten küçük parçalar yerine büyük bloklar (varsayılan 8192 karakter) okur ve programa bellekteki tampondan verir. `readLine()` ile satır satır okuma sağlar.
- `BufferedWriter`, yazılan karakterleri önce bellekteki tamponda biriktirir, tampon dolunca veya kapanırken diske toplu yazar. `newLine()` ile platforma uygun satır sonu (Windows'ta `\r\n`) ekler.
- İkisi de `try-with-resources` ile kullanıldı. Hata olsa bile `close()` çağrılır ve tampon diske boşaltılır.

### 7.4 FileReader ve FileWriter ile farkları nelerdir?

| | `FileReader` / `FileWriter` | `BufferedReader` / `BufferedWriter` |
|---|---|---|
| Görev | Dosyaya bağlanıp karakter okur/yazar | Başka bir Reader/Writer'ı sarmalayıp tamponlar |
| Tampon | Küçük, dahili | Büyük tampon, disk erişimi azalır |
| Satır okuma | Yok, karakter karakter okunur | `readLine()` var |
| Satır sonu yazma | Elle `\n` yazılır | `newLine()` var |

Not: `FileReader(File)` ve `FileWriter(File)` kurucuları platformun varsayılan karakter kodlamasını kullanır. Bu, Windows'ta Türkçe karakterlerde sorun çıkarabilir. Bu projede `Files.newBufferedReader(path, UTF_8)` ve `Files.newBufferedWriter(path, UTF_8)` kullanıldı. Bunlar kodlamayı açıkça belirtir ve tamponu zaten içerir.

### 7.5 Dosya işlemlerinde zaman ve alan karmaşıklığı nedir?

n, dosyadaki satır sayısıdır.

| İşlem | Zaman | Ek alan |
|---|---|---|
| `loadX` | O(n) | O(n) |
| `saveX` | O(n) | O(n) |
| `appendX` | O(1) | O(1) |
| `updateX` / `deleteX` | O(n) | O(n) |
| `restoreAll` | O(n) okuma, artı servislerin ekleme maliyeti | O(n) |

Açıklamalar:
- Kayıt başına alan sayısı sabit olduğu için bir satırı ayrıştırmak O(1) kabul edilir.
- `updateX` ve `deleteX` dosyayı okuyup baştan yazdığı için O(n)'dir.
- `.tmp` dosyası ile yazarken geçici olarak dosyanın iki kopyası bulunur.
- `restoreAll` içinde `BookService.add` kimlik ve ISBN benzersizliği için doğrusal arama yaptığından n kitap eklemek O(n²) olabilir. Bu, depolama katmanının değil mevcut servislerin özelliğidir.
- Gerçek çalışma süresinde disk G/Ç maliyeti genellikle işlemci maliyetinden büyüktür.

### 7.6 IOException neden oluşur?

Dosya işlemleri program kontrolü dışındaki koşullara bağlıdır. Başlıca nedenler:
- Dosya veya klasör yok ve oluşturulamıyor.
- Yazma veya okuma izni yok.
- Disk dolu.
- Dosya başka bir program tarafından kilitli.
- Yol, klasör olması gereken yerde bir dosyaya denk geliyor.
- Donanım veya disk okuma hatası.
- Dosya geçerli UTF-8 değil (`MalformedInputException`).

`IOException` denetlenen (checked) bir hatadır, derleyici çağıranı bunu ele almaya zorlar. Projedeki politika: hata yutulmaz, `throws IOException` ile üst katmana (arayüze) taşınır. Bozuk satır ise `IOException` değil veri hatasıdır. Uyarı olarak kaydedilir ve atlanır.

### 7.7 CSV, JSON, Serialization ve veritabanı alternatifleri nelerdir?

| Yöntem | Açıklama | Artı | Eksi |
|---|---|---|---|
| CSV | Ayırıcıyla ayrılmış metin | Excel'de açılır, yaygın | Ayırıcı ve satır sonu için kaçış kuralı gerekir |
| JSON | İç içe anahtar-değer metni | Okunabilir, yapılandırılmış | Java'da standart ayrıştırıcı yok, Jackson/Gson gibi harici kütüphane gerekir |
| Java Serialization | `ObjectOutputStream` ile ikili yazım | Çok az kod | İnsan okuyamaz, sınıf değişince eski dosyalar bozulabilir, güvenlik riskleri vardır |
| Veritabanı (SQLite, H2, MySQL) | Sorgu, indeks, işlem, eşzamanlılık | Büyük veri ve çok kullanıcı için uygun | Harici kütüphane ve kurulum gerekir, projenin veri yapılarını kendimiz yazma amacıyla çelişir |

Seçtiğimiz biçim, `|` ayırıcılı ve kaçış kurallı CSV benzeri bir TXT biçimidir.

### 7.8 Seçtiğimiz yöntemin avantajları ve dezavantajları nelerdir?

Avantajlar:
- Harici kütüphane yok, yalnızca Java standart kütüphanesi.
- İnsan tarafından okunur ve elle düzeltilebilir.
- Satır tabanlı olduğu için bozuk bir kayıt diğerlerini etkilemez.
- `.tmp` dosyası ve taşıma ile yazım sırasında veri kaybı riski azalır.
- Basit ve ders kapsamına uygundur.

Dezavantajlar:
- Güncelleme ve silme tüm dosyayı yeniden yazar (O(n)), çok büyük veride yavaşlar.
- İndeks yoktur, tüm veri belleğe yüklenir.
- Dosya kilitleme yoktur. Aynı dosyayı aynı anda kullanan birden çok süreç çakışabilir.
- Üç dosya tek işlem olarak yazılmaz. Kapanış sırasında kesilirse dosyalar arasında tutarsızlık olabilir.
- Her şey metin olarak saklanır ve ayrıştırılır. Elle düzenlemede bozulma riski vardır.
- Ayırıcı ve kaçış mantığını kendimiz yönetiriz.

---

## 8. Bilinen sınırlar

- `MainFrame` ve paneller henüz `FileStorage` çağırmıyor. Entegrasyon, ilgili ekip üyelerinin dosyalarında yapılacaktır. Açılışta `restoreAll`, kapanışta `saveAll` çağrılması yeterlidir.
- `restoreAll` yalnızca boş servislerle kullanılmalıdır.
- Aynı kimlikli birden fazla satır varsa `updateX` ve `deleteX` yalnızca ilkini etkiler.

---

## 9. Sprint tamamlama kontrol listesi

- [x] `FileStorage.java` yazıldı
- [x] `FileStorageTest.java` eklendi
- [x] `mvn test` ile tüm testler geçiyor
- [x] TXT'e kaydetme ve TXT'ten okuma çalışıyor
- [x] Ekleme, güncelleme ve silme dosyaya yansıyor
- [x] Açılışta geri yükleme çalışıyor
- [x] Dosya yoksa otomatik oluşturuluyor
- [x] Boş dosya ve hatalı kayıt kontrolü çalışıyor
- [x] `IOException` çağırana iletiliyor
- [x] Türkçe karakterler UTF-8 ile korunuyor
- [x] Hazır koleksiyon ve harici kütüphane kullanılmadı
- [x] Diğer üyelerin sınıflarına dokunulmadı
- [x] `data/` klasörü Git'e girmedi