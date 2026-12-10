# Teknik Doküman - Sunum adayı

## 3. Proje özeti

Birleşmiş main 5dc90f1, gönderilen ececa21 ile aynı kaynak ağacına sahiptir. Bu main tabanında 102 test geçti. Kullanıcının açık talebiyle çalışma kopyasında eksik JavaFX işlevleri tamamlandı; sunum adayında 112 test geçti. Mac ARM64 uygulaması açılıp gerçek kullanıcı akışlarıyla kontrol edildi. DMG ve Windows EXE henüz üretilmedi.

## 4. Projenin amacı ve kapsamı

Kitap stoklarını, üye kimliklerini ve ödünç/iade geçmişini yönetmek; kullanılan veri yapılarının amacını ve maliyetini açıklamak temel amaçtır. Kapsam masaüstü yerel kullanımdır. Bu belge resmî onaylı öneri formunun yerini tutmaz; form görülmemiştir.

## 5. Fonksiyonel gereksinimler

Kitap ekleme/güncelleme/silme, üye ekleme/güncelleme/silme, ödünç/iade, stok denetimi, FIFO bekleme talepleri, LIFO işlem geçmişi, ortak arama/sıralama algoritmaları ve otomatik kayıt/yükleme JavaFX akışına bağlandı. Geçmişe bağlı kitap/üye silinemez; böylece yeniden yüklemede işlem kayıtlarının kaybolması önlenir. Yönetici/personel yönetim işlemlerine, öğrenci/ziyaretçi kataloğa erişir.

## 6. Fonksiyonel olmayan gereksinimler

Kullanıcıya yazılabilir veri dizini, UTF-8, görünür kayıt hataları, aynı veri dizinini iki uygulamanın eşzamanlı kullanmasını önleyen dosya kilidi ve harici Java gerektirmeyen paket hedeflenir. Mac native uygulama doğrulandı. Windows kurulumu ve DMG kurulum testi bekliyor. Ölçülmemiş performans iddiası yoktur.

## 7. Kullanılan teknolojiler

Kaynaklar Java 17 hedefiyle derlenir. Maven 3.9.11, JavaFX 17.0.12 ve JUnit 5.11.4 kullanılır. Bu sunum paketinin çalışma ortamı JDK 25.0.2 ARM64’tür; runtime uygulamaya dahildir. Windows iş akışı JDK 25 x64 kullanacak şekilde hazırlandı. JavaFX native jar’ları platforma özel seçilir.

## 8. Yazılım mimarisi

FxLibrary tek LibraryWorkspace oluşturur. Bu sınıf ortak BookService, MemberService ve LoanService örneklerini, QueueCustom bekleme taleplerini, StackCustom geçmişi ve FileStorage yaşam döngüsünü birleştirir. FxCatalog kitapları, FxOperations diğer işlemleri gösterir. Öğrencilerin temel servis ve veri yapıları korunmuştur. Swing ekranları önceki sürüm olarak kaynakta bulunur; standart başlatıcı JavaFX’tir.

## 9. Paket yapısı

Kök tr.edu.kutuphane; model, datastructures, service, algorithms, storage ve ui paketleri. Eklenen service/LibraryWorkspace.java uygulama entegrasyonunu, ui/FxOperations.java gerçek işlem ekranlarını içerir. packaging/build_native.py ve .github/workflows/native-packages.yml yalnız derleme/paketleme içindir.

## 10. UML sınıf diyagramı

Temel öğrenci servislerinin ilişkileri aşağıdaki şekildedir. Sunum sürümünde FxLibrary bu servisleri LibraryWorkspace üzerinden paylaşır. LibraryWorkspace ayrıca QueueCustom, StackCustom ve FileStorage sahibidir. FileStorage saveAll/restoreAll ile servisleri kullanır; GUI kayıt/depolama ayrıntılarını yönetmez.

## 11. Kullanım senaryosu diyagramı

Yönetici ve personel kitap, üye, ödünç, kuyruk, geçmiş ve kayıt ekranlarını kullanır. Yönetici ayrıca personel yetkisi verebilir. Öğrenci ve ziyaretçi yalnız katalog görür. Şekildeki hedef işlemler sunum adayında JavaFX’e bağlanmıştır. Bu oturumda yönetici akışı denendi; öğrenci/personel rol matrisi ayrıca tam GUI testi görmedi.

## 12. Ödünç ve iade işlem akışları

Ödünçte kayıtlı üye, kitap, tarih, mükerrer aktif ödünç ve stok denetlenir. Kitabın bekleme talebi varsa sıranın başındaki üye önceliklidir. İade Loan kaydını ve stoğu günceller. Kuyruk ekranındaki ilk talep, operatör tarafından seçilerek yeni ödünce dönüştürülür; otomatik teslim yapıldığı iddia edilmez. Her başarılı değişiklik geçmişe eklenip kaydedilir.

## 13. DynamicArray

Object[] üzerinde indeks erişimi, size ve kapasite yönetimi vardır. Eklemede dolulukta kapasite büyür ve elemanlar taşınır. BookService kitapları bu yapıda tutar. findAll bağımsız dizi kopyası döndürerek iç yapının doğrudan değiştirilmesini önler.

## 14. LinkedListCustom

Tek yönlü Node zinciri, head/tail ve size kullanır. addLast tail ile O(1), indeksli get dolaşarak O(n)’dir. Güncel Enes dalında iterable dolaşma, filtreleme, ters çevirme ve uç işlemleri bulunur. LoanService ödünç kayıtlarını bu listede tutar. immutable Loan güncellemesi replaceFirst ile yapılır.

## 15. HashTableCustom

Object[] bucket ve Entry zincirleri kullanır. Anahtar hash’i floorMod ile indekse dönüştürülür; eşit anahtar eski değeri günceller. Yük faktörü 0.75 aşılınca kapasite iki katına çıkar ve girdiler yeniden dağıtılır. MemberService kimlikten erişim için kullanır. Beklenen sabit süre, kötü çakışmada doğrusal olur.

## 16. QueueCustom

QueueCustom dairesel dizi tabanlı FIFO yapısıdır. LibraryWorkspace gerçek bekleme taleplerini burada tutar. Aynı talep tekrarlanamaz; stokta kitap için bekleme talebi oluşturulmaz. Her kitapta ilk bekleyen önceliklidir. Talepler sırayı koruyarak görüntülenir, iptal edilebilir ve iade sonrası ödünce dönüştürülür. waiting.txt içinde kimlikler UTF-8/Base64 alanlarla saklanır.

## 17. StackCustom

StackCustom dizi tabanlı LIFO yapısıdır. Başarılı işlemler zaman bilgisiyle push edilir. history() yığını geçici bir StackCustom ile dolaşıp eski durumunu korur; son işlem üstte görünür. history.txt dosyasından yeniden yükleme LIFO sırasını korur. Geçmiş göstermek geri alma/undo değildir.

## 18. Arama algoritmaları

Katalogda genel servis aramasının yanında SearchAlgorithms.linearSearchByTitle ve binarySearchByIsbn seçenekleri vardır. İkili aramadan önce kitap kopyası aynı ISBN karşılaştırma sırasıyla sıralanır. Böylece sıralı girdi önkoşulu sağlanır. Boş sorgu tüm kayıtları gösterir. ISBN tam, başlık kısmi eşleşir.

## 19. Sıralama algoritmaları

Katalog seçenekleri: başlık için merge sort, yazar için insertion sort ve ISBN için bubble sort. İşlemler servisin iç yapısını açmayan DynamicArray kopyasında yürütülür. ISBN ikili araması merge sort ile ön sıralama yapar. Mevcut algoritma testleri korunmuştur.

## 20. Big-O zaman ve alan karmaşıklıkları

n eleman sayısı, S toplam metin boyudur. Metin karşılaştırmaları sabit uzunluk varsayılmadığında ayrıca maliyet taşır. Ölçüm yapılmadan bu tabloların gerçek süre olduğu söylenmez.

## 21. Dosya işlemleri ve veri kalıcılığı

FileStorage kitap/üye/ödünç için önceki UTF-8 TXT biçimini korur. LibraryWorkspace açılışta boş servislere restoreAll uygular; sonra bekleme ve geçmiş dosyalarını yükler. Her değişiklikten sonra save çağrılır. Ek dosyalar geçici dosya ve atomik taşıma (desteklenmiyorsa replace) kullanır. Beş dosya birlikte tek transaction değildir; elektrik kesintisine karşı tam crash recovery garantisi yoktur. Bozuk iş verisi sessizce üstüne yazılmaz; açılış açık hata verir. workspace.lock aynı dizinin iki süreç tarafından yazılmasını engeller.

## 22. Kullanıcı arayüzleri

JavaFX kitap yönetimi, gerçek üye formu/tablosu, ödünç ve iade seçimi, stokta olmayan kitap için bekleme talebi, FIFO karşılama, LIFO geçmişi ve kayıt yolu ekranı içerir. Katalog algoritma seçicileri eklenmiştir. İşlem hataları kullanıcıya gösterilir. Disk yazımı başarısızsa bellekteki değişikliğin kaydedilmemiş olabileceği belirtilir ve tekrar kayıt seçeneği sunulur.

## 23. Gerçek uygulama ekran görüntüleri

Gerçek Mac ARM64 .app üzerinde ilk kurulum, giriş, Türkçe kitap/üye ekleme, ödünç verme, bekleme talebi, kapatıp açma, iade, talebi ödünce dönüştürme ve geçmiş sırası gözlemlendi. Ekranlar canlı uygulamada incelendi; bu belgeye ayrıca ekran görüntüsü dosyaları eklenmedi. Önceki tasarım şekilleri kaynak ilişki çizimleridir, uygulama ekranı olarak gösterilmez.

## 24. Test senaryoları ve sonuçları

Toplam 112 test, 0 başarısızlık, 0 hata, 0 atlama. Bu kez gerçek mac-aarch64 JavaFX bağımlılıkları kullanıldı. Host macOS ARM64/JDK25; Swing testleri headless çalıştı. Ek 10 LibraryWorkspace testi yeniden açılış, stok/ödünç/kuyruk/geçmiş, FIFO önceliği, tekrar talep, iptal, yapıların tüketilmemesi, geçmiş bağlantılarının korunması, veri kilidi, bozuk dosya ve kayıt hatası davranışını kapsar. Ayrıca gerçek Mac UI akışı denendi. Windows masaüstü testi yapılmadı.

## 25. Bireysel görev dağılımı

Öğrenci modülleri ve commit geçmişleri korunur. Aşağıdaki tablo önceki katkı kanıtlarını gösterir. Kullanıcının bu oturumdaki açık talebi üzerine LibraryWorkspace, FxOperations ve JavaFX entegrasyonu ChatGPT/Codex desteğiyle eklendi; bu ek çalışma geriye dönük olarak diğer öğrencilere atfedilmez. Her üyenin kendi kodunu açıklaması ve kullanım bildirimini doğrulaması gerekir.

## 26. GitHub geliştirme süreci

GitHub main: 5dc90f14229ae49f74acf2646e41574b52dc3cef. Sunum geliştirmesi yerel presentation/v1.0.0 dalındadır; bu yeni değişiklikler henüz GitHub’a gönderilmedi. Kullanıcı tercihiyle connector üzerinden yazma yapılmadı. Yerel Git gönderim komutu hazırlanacaktır; normal push kullanılır, force push yapılmaz. Git geçmişi korunur. DMG/EXE doğrulanmadan final release yayımlanmaz.

## 27. macOS kurulum ve kullanım kılavuzu

KutuphaneSistemi-1.0.0-arm64-app.zip runtime dahil uygulamadır. Arşivi açıp .app dosyasını Applications’a taşıyın ve açın. Bu Mac üzerinde geçici sunum hesabı oluşturulmuştur; hesap paket içine gömülü değildir. Yeni bilgisayar ilk kurulum formunu gösterir. Veri yolu ~/Library/Application Support/KutuphaneSistemi. Paket ad-hoc imza doğrulamasından geçti; Apple Developer ID ve notarizasyon yoktur. DMG üretimi ortamın disk aygıtı erişiminde durdu; packaging/Mac_Paketle.command kendi Terminal’inizde üretir. Sistem güvenliği genel olarak kapatılmaz.

## 28. Windows kurulum ve kullanım kılavuzu

Windows EXE bu Mac üzerinde üretilemez. Native Windows package iş akışı windows-2022 üzerinde JDK25, Maven ve WiX ile EXE/portable ZIP üretmek için hazırlandı. Henüz uzak runner’da çalıştırılmadı; başarı iddiası yoktur. Workflow main’e alındıktan sonra Actions üzerinden elle başlatılmalıdır. Windows 10/11 kurulum, kaldırma, Türkçe veri ve yeniden açılış testi ayrıca gerekir. Veri yolu LOCALAPPDATA/KutuphaneSistemi.

## 29. Yapay zekâ kullanım bildirimi

ChatGPT/Codex depo inceleme, hata ayıklama, test ve belge hazırlamada kullanıldı. Kullanıcı açıkça çalışma kopyasında üye doğrulamasının ve sonrasında eksik JavaFX/kuyruk/geçmiş/kayıt işlevlerinin tamamlanmasını istedi. Bu nedenle sunum adayında yapay zekâ destekli yeni kaynak kod ve testler vardır; yalnız belge desteği alındığı söylenemez. Ekip bu kodu incelemeli, anlayarak dersin öğrenci tarafından yeniden yazma ve açıklama kurallarına uymalıdır. Geçmiş ekip kullanımı hakkında doğrulanmamış beyan yoktur.

## 30. Kaynakça

Birincil kaynaklar: kullanıcının dört sayfalık Veri Yapıları proje kuralları ve görev metni; oskayfrt/Kutuphane-Odunc-Iade-Sistemi main 5dc90f1; yerel presentation/v1.0.0 kaynakları ve JUnit XML kayıtları. Native paketleme: Oracle JDK25 jpackage belgesi, https://docs.oracle.com/en/java/javase/25/docs/specs/man/jpackage.html . Proje: https://github.com/oskayfrt/Kutuphane-Odunc-Iade-Sistemi .

## 31. Sonuç ve değerlendirme

Main üzerinde 102 test; geliştirilmiş yerel sunum adayında 112 test geçti. Mac uygulamasının gerçek ödünç/iade, FIFO/LIFO ve yeniden açılış akışı doğrulandı. Taşınabilir Mac paketi hazırdır. DMG üretimi ve Windows EXE/masaüstü doğrulaması tamamlanmadığından iki platformlu final release tamamlandı denemez. Sunum geliştirmesi henüz GitHub main’e alınmamıştır.