# Kütüphane Sistemi Teknik Dokümanı

Final öncesi inceleme sürümü.

## 3. Proje özeti

Dört kişilik ekip Java ile kitap, üye ve ödünç kayıtları üzerinde özel veri yapılarını uygulamayı amaçlar. Güncel öğrenci dosyalarından hazırlanan ayrı adayda 100 mevcut ve 2 ek regresyon testi geçti. JavaFX ana uygulamasında işlem bağlantıları eksik olduğundan v1.0.0 henüz final teslimine hazır değildir.

## 4. Projenin amacı ve kapsamı

Kitap stoklarını, üye kimliklerini ve ödünç/iade geçmişini yönetmek; kullanılan veri yapılarının amacını ve maliyetini açıklamak temel amaçtır. Kapsam masaüstü yerel kullanımdır. Bu belge resmî onaylı öneri formunun yerini tutmaz; form görülmemiştir.

## 5. Fonksiyonel gereksinimler

Kitap ve üye CRUD, ödünç/iade, geçersiz işlem engelleme, bekleme kuyruğu, işlem geçmişi, arama/sıralama ve veri kalıcılığı hedeflenir. Hesap sistemi kaynakta mevcuttur. Servislerin varlığı, JavaFX ekranından bütün işlevlere erişilebildiği anlamına gelmez. Kritik açıklar SOURCE_ISSUES belgesindedir.

## 6. Fonksiyonel olmayan gereksinimler

Türkçe karakter, anlaşılır hata davranışı, bireysel katkının izlenebilirliği, Mac ARM64 ve Windows x64 çalışma, yazılabilir veri yolu ve IDE/harici Java gerektirmeyen kurulum hedeflenir. Platform kurulumları ve performans hedefleri bu oturumda doğrulanmadı; ölçülmemiş süre/kapasite iddiası yoktur.

## 7. Kullanılan teknolojiler

POM: Java 17 derleme hedefi, JavaFX 17.0.12, JUnit Jupiter 5.11.4; Maven compiler 3.13.0, surefire 3.5.4, jar 3.4.2, javafx plugin 0.0.8. Test hostu OpenJDK 25.0.2 ve Maven 3.9.11’dir. Swing modülleri JavaFX ekranlarının yanında kalmıştır.

## 8. Yazılım mimarisi

Model katmanı değişmez Book, Member, Loan record’larını içerir. Servisler iş kurallarını ve özel yapıları tutar. Arayüz kullanıcı olaylarını servislere yönlendirmeyi amaçlar. LoanService aynı BookService ve MemberService örneklerini alır. FileStorage servislerin public API’sini kullanır; uygulama yaşam döngüsü henüz onu çağırmaz.

## 9. Paket yapısı

Kök tr.edu.kutuphane; model, datastructures, service, algorithms, storage ve ui paketleri bulunur. Main, JavaFX Application.launch ile FxLibrary’yi açar. Swing MainFrame ayrı bir pencere sınıfıdır, standart başlangıç noktası değildir. Maven resources içinde CSS ve görsel/animasyon dosyaları vardır.

## 10. UML sınıf diyagramı

Şekil 1, incelenen öğrenci kaynaklarındaki temel bağımlılıkları gösterir. FileStorage okları public servis API’si kullanımını gösterir; GUI’nin FileStorage çağırdığını iddia etmez. Her servisin veri yapısı kutuda belirtilmiştir.

## 11. Kullanım senaryosu diyagramı

Şekil 2 kaynakta görülen rol ayrımını ve hedef işlemleri ayırır. Öğrenci/ziyaretçi katalog, personel kitap işlemleri, yönetici yetkilendirme akışına sahiptir. Üye/ödünç/kuyruk/kayıt işlemlerinin JavaFX bağlantıları tamamlanmamıştır. Rol erişimi gerçek masaüstünde test edilmemiştir.

## 12. Ödünç ve iade işlem akışları

Şekil 3 servis düzeyini gösterir. borrowBook kimlik/tarihleri, mükerrer aktif ödüncü ve stoku denetler; stoğu düşürüp listeye Loan ekler. Eski sürümde boş üye tablosunda atlanan varlık denetimi çalışma kopyasında doğrudan findById ile düzeltildi; üye yoksa işlem reddedilir. returnBook kaydı/tarihi denetler, yeni returnedDate kaydıyla listeyi günceller, stoğu artırır. Kalıcılık bu servis çağrılarının kendiliğinden sonucu değildir.

## 13. DynamicArray

Object[] üzerinde indeks erişimi, size ve kapasite yönetimi vardır. Eklemede dolulukta kapasite büyür ve elemanlar taşınır. BookService kitapları bu yapıda tutar. findAll bağımsız dizi kopyası döndürerek iç yapının doğrudan değiştirilmesini önler.

## 14. LinkedListCustom

Tek yönlü Node zinciri, head/tail ve size kullanır. addLast tail ile O(1), indeksli get dolaşarak O(n)’dir. Güncel Enes dalında iterable dolaşma, filtreleme, ters çevirme ve uç işlemleri bulunur. LoanService ödünç kayıtlarını bu listede tutar. immutable Loan güncellemesi replaceFirst ile yapılır.

## 15. HashTableCustom

Object[] bucket ve Entry zincirleri kullanır. Anahtar hash’i floorMod ile indekse dönüştürülür; eşit anahtar eski değeri günceller. Yük faktörü 0.75 aşılınca kapasite iki katına çıkar ve girdiler yeniden dağıtılır. MemberService kimlikten erişim için kullanır. Beklenen sabit süre, kötü çakışmada doğrusal olur.

## 16. QueueCustom

Dairesel Object[] dizisinde front ve size bulunur. enqueue arka indeksi mod hesabıyla bulur; dequeue front’u ilerletir ve boşalan referansı temizler. Dolulukta mantıksal FIFO sırası korunarak yeni diziye kopyalanır. Mevcut üretim akışında çağrılmadığından bekleme kuyruğu tamamlandı denemez.

## 17. StackCustom

Object[] ve size ile dizi tabanlı LIFO uygulanır. push son boş yuvaya yazar; pop size azaltıp tepeden alır ve referansı null yapar. Büyüme diziyi kopyalar. Mevcut uygulamada çağrılmadığı için işlem geçmişi ekranı tamamlanmış değildir.

## 18. Arama algoritmaları

Doğrusal int araması, artan int dizisinde iteratif ikili arama, normalize ISBN ile doğrusal/ikili arama ve başlıkta kısmi büyük-küçük harf duyarsız arama mevcuttur. NOT_FOUND -1’dir; null argüman IllegalArgumentException üretir. Başlık araması karakter döngüleri kullanır; Türkçe yerel sıralama garantisi değildir. Üretim ekranları bu ortak sınıfı henüz çağırmıyor.

## 19. Sıralama algoritmaları

Bubble sort takas yapılmayan turda erken biter. Insertion sort elemanı sol sıralı aralıkta kaydırır. Merge sort özyinelemeli bölme ve tamponla birleştirme yapar. int[] ve DynamicArray<Book> sürümleri vardır. BY_ISBN, BY_TITLE, BY_AUTHOR karşılaştırıcıları bulunur. Eşitlikte sıralamayı koruyan karşılaştırmalar kullanılır. Son çağrının comparisonCount sayacı ölçüm içindir, eşzamanlı kullanım garantisi verilmez.

## 20. Big-O zaman ve alan karmaşıklıkları

| Yapı veya algoritma | Zaman | Ek alan ve koşul |
|---|---|---|
| DynamicArray get/set | O(1) | O(1) işlem alanı |
| DynamicArray add | Amortize O(1), büyümede O(n) | Toplam kapasite O(n) |
| DynamicArray remove | O(n) | Kaydırma; O(1) işlem alanı |
| LinkedList addFirst/addLast | O(1) | Düğüm başına O(1), toplam O(n) |
| LinkedList get/find/removeLast/reverse | O(n) | reverse yerinde O(1); filter kopyası O(n) |
| HashTable get/put/remove | Beklenen O(1), kötü O(n) | Çakışma zincirleri ve yeniden boyutlandırma; toplam O(n) |
| Queue enqueue | Amortize O(1), büyümede O(n) | Dairesel dizi; toplam O(n) |
| Queue dequeue/peek | O(1) | O(1) işlem alanı |
| Stack push | Amortize O(1), büyümede O(n) | Toplam O(n) |
| Stack pop/peek | O(1) | O(1) işlem alanı |
| Doğrusal int/ISBN arama | O(n), ISBN karşılaştırma uzunluğu ayrıca etkiler | O(1) |
| Başlıkta kısmi arama | O(n × L × K) üst sınır | Sonuç için O(n); L başlık, K anahtar uzunluğu |
| İkili arama | O(log n) karşılaştırma | O(1); dizi artan sıralı olmalı |
| Bubble / insertion | İyi O(n), ortalama/kötü O(n²) | O(1); uygulamadaki karşılaştırma ile kararlı |
| Merge sort | O(n log n) | O(n) tampon, O(log n) çağrı yığını |
| Dosya oku/yaz/güncelle/sil | Toplam metin boyuna göre O(S) | Satırlar bellekte tutulduğu için O(S) |
| restoreAll | Okuma O(S), servisler nedeniyle kitap/ödünç sayısında karesel maliyet oluşabilir | O(S+n); üç dosyalı atomik işlem değildir |

n eleman sayısı, S toplam metin boyudur. Metin karşılaştırmaları sabit uzunluk varsayılmadığında ayrıca maliyet taşır. Ölçüm yapılmadan bu tabloların gerçek süre olduğu söylenmez.

## 21. Dosya işlemleri ve veri kalıcılığı

FileStorage kitapları 6, üyeleri 3, ödünçleri 6 alanla UTF-8 TXT olarak saklar. Ayraç |; ters bölü, ayraç ve satır sonları kaçışlanır. Tarihler ISO-8601’dir. Eksik dosya oluşturulur; bozuk satırlar uyarıya alınır, I/O hataları çağırana iletilir. Önce geçici dosyaya yazıp replace ile taşır; ATOMIC_MOVE veya üç dosyada ortak transaction garantisi yoktur. restoreAll önce üyeler, tam stoklu kitaplar, sonra ödünçleri yeniden oynatır. GUI yaşam döngüsü bağlantısı eksiktir.

## 22. Kullanıcı arayüzleri

JavaFX FxLibrary ilk kurulum/giriş/kayıt, menü, FxCatalog ve animasyon geçişlerini içerir. Swing BookPanel, MemberPanel, LoanPanel ve MainFrame de depoda bulunur. JavaFX menüsündeki üye/ödünç seçenekleri modül sayacı gösterir; Swing panelleri otomatik olarak bu menülere bağlanmaz. Kuyruk ve kayıt menüleri geliştirme mesajıdır.

## 23. Gerçek uygulama ekran görüntüleri

Bu oturumda gerçek uygulama masaüstü görüntüsü alınamadı. Mac native JavaFX jar’ları eksiktir; headless test gerçek pencere değildir. Önceki bir oturumun doğrulanmamış görüntüleri veya yapay ekran görselleri eklenmedi. Final belgeye, ekran entegrasyonu sonrası M4 üzerinde doğrulanan gerçek ekranlar eklenmelidir.

## 24. Test senaryoları ve sonuçları

| Test sınıfı | Test | Başarısız | Hata |
|---|---:|---:|---:|
| SearchAlgorithmsTest | 17 | 0 | 0 |
| SortAlgorithmsTest | 18 | 0 | 0 |
| DynamicArrayTest | 3 | 0 | 0 |
| HashTableCustomTest | 5 | 0 | 0 |
| LinkedListCustomTest | 9 | 0 | 0 |
| QueueCustomTest | 2 | 0 | 0 |
| StackCustomTest | 3 | 0 | 0 |
| BookServiceTest | 8 | 0 | 0 |
| LoanServiceTest | 11 | 0 | 0 |
| MemberServiceTest | 7 | 0 | 0 |
| FileStorageTest | 17 | 0 | 0 |
| BookPanelTest | 2 | 0 | 0 |

Toplam 102 test geçti. Komut Windows JavaFX API classifier ve java.awt.headless=true ile yerel macOS/JDK25 üzerinde yürütüldü. Normal Mac clean test/verify bağımlılık çözümlemesinde engellendi. Boş üye tablosunda olmayan üyeye ödünç verme hatası gözlendi ve yerel adayda düzeltildi. Yeni regresyon testinin eski sürümde başarısızlığı ayrıca doğrulandı. TEST_REPORT ortam ve kapsamı ayrıntılar.

## 25. Bireysel görev dağılımı

| Ekip üyesi | Kanıtlanan kapsam | GitHub kaydı |
|---|---|---|
| Fırat Oskay | Kitap servisi, DynamicArray, kitap ekranları ve sprint raporları | firat-oskay/feature-kitap; 90fd8b7209421a009950d3542b1ded1ffb758946, oskayfrt |
| Mehmet Okan Yazıcı | Üye servisi, HashTableCustom, üye paneli, adla arama | Main’e birleşen PR #11; 41ca47c57dee2246020c27f69314fdc125991c70, okan4436-code |
| Enes Kurt | LinkedListCustom, LoanService, LoanPanel, ödünç/iade ve gecikme | feature/odunc-iade; 3852857167131c24a53a2057c7ba9cbdd08fe148, Enes Kurt |
| Yunus Emre Kul | QueueCustom, StackCustom, arama/sıralama, FileStorage ve ilgili testler | yunusemrekul/feature; bf115d78772ffe0fc7b4dceb2ea0f1267e746acb, EmreBEYS |

Takip katılımı, resmî hesap eşleştirmesi ve geçmiş yapay zekâ kullanımı bu teknik incelemeden çıkarılamaz.

## 26. GitHub geliştirme süreci

| Dal | Main’den ileride | Main’den geride |
|---|---:|---:|
| firat-oskay/feature-kitap | 17 | 4 |
| feature/odunc-iade | 6 | 22 |
| yunusemrekul/feature | 1 | 10 |
| mehmet-okan-yazici/feature-uye-yonetimi | 0 | 1 |

Main 41ca47c tabanlı release/v1.0.0 dalı ve #12, #13, #14 inceleme PR’ları oluşturuldu; birleşmedi. Git fetch DNS hatası verdi. Yerel aday, GitHub metin okumalarından elde edilen dosya bileşimidir; gerçek Git merge veya eksiksiz klon değildir. Otomatik merge onayı reddedildi. Kullanıcı tercihiyle sonraki connector yazma işlemleri durduruldu.

## 27. macOS kurulum ve kullanım kılavuzu

ARM64 DMG/.app üretilmedi; kurulum yapılmış gibi talimat verilmez. Hedef ad KutuphaneSistemi-1.0.0-arm64.dmg’dir. Engeller çözülünce native runner, Java runtime ve JavaFX ARM64 dahil paket üretimi, Applications’a taşıma, IDE/Java olmadan çevrimdışı açma ve yeniden açılış testi yapılmalıdır. İmza/noter işlemi yapılmadı; sistem güvenliği kapatılmadı.

## 28. Windows kurulum ve kullanım kılavuzu

x64 EXE üretilmedi. Hedef ad KutuphaneSistemi-1.0.0-x64.exe’dir. Windows native runner’da jpackage ve uygun WiX ile üretim, ardından gerçek Windows 10/11 üzerinde kurulum, Start menüsü, Türkçe veri, yeniden açılış ve kaldırma doğrulanmalıdır. Bu oturumdaki Windows classifier kullanımı Windows’ta çalışma testi değildir.

## 29. Yapay zekâ kullanım bildirimi

ChatGPT/Codex bu oturumda depo ve dosya karşılaştırması, mevcut testlerin yürütülmesi, hata analizi, raporlama ve belge hazırlamada kullanıldı. Kullanıcının açık talebiyle çalışma kopyasında LoanService üye doğrulaması ve ilgili testleri düzeltildi. Bu destek kaynak değişikliği içerir ve öğrenci tarafından incelenip anlaşılmalıdır. Ekip üyelerinin daha önce hangi aracı nasıl kullandığı doğrulanmadı; her üye kendi kullanımını gerçek kapsamıyla açıklamalıdır. Ders kurallarının öğrenci tarafından anlama, yeniden yazma ve açıklama yükümlülüğü geçerlidir.

## 30. Kaynakça

Birincil kaynaklar: kullanıcının eklediği Veri Yapıları dönem sonu proje kuralları, 4 sayfa; bu oturumda okunan görev metni; oskayfrt/Kutuphane-Odunc-Iade-Sistemi deposunun main 41ca47c ve CONTRIBUTIONS tablosundaki dal SHA’ları; yerel Maven ham kayıtları ve JUnit XML dosyaları. Depo: https://github.com/oskayfrt/Kutuphane-Odunc-Iade-Sistemi . Harici algoritma anlatımı veya doğrulanmamış performans verisi kaynak olarak kullanılmadı.

## 31. Sonuç ve değerlendirme

Servis/veri yapısı/algoritma/depolama temeli test edilebilir durumdadır; ayrı adayda 102 test geçti. JavaFX’e üye/ödünç bağlantıları, kalıcılık, kuyruk, stack ve ortak algoritmaların gerçek kullanım entegrasyonu eksiktir. Boş üye tablosunda ödünç verme hatası kullanıcının açık talebiyle çalışma kopyasında düzeltildi ve test edildi; GitHub’a gönderilmedi. Native paketler ve gerçek platform testleri olmadan proje kapatılmış veya v1.0.0 yayımlanmış sayılamaz. Bu belge final öncesi doğrulanmış durum raporudur.
