# Test raporu

10 Aralık 2026. Test edilen sürüm: `audit/integration-candidate`, resmi birleşmiş release değildir.

## Ortam ve sonuç

macOS ARM64, OpenJDK 25.0.2, Maven 3.9.11; derleyici `release=17`. JDK 17 üzerinde çalışma bu oturumda doğrulanmadı. Bağımlılıklar yerel önbelleklerden ayrı `audit/m2` alanına kopyalandı. Çalışan JavaFX native bağımlılıkları Windows içindir; Mac native bağımlılıkları yoktur.

`mvn -o -Djavafx.platform=win -Djava.awt.headless=true -Dmaven.repo.local=<audit/m2> clean verify`: **102 test, 0 başarısızlık, 0 hata, 0 atlama**. JAR üretildi; native bağımlılık engelinden sonraki düzeltme doğrulamasında yeniden üretildi. JAR tek başına runtime içeren bağımsız kurulum paketi değildir.

Bu, JavaFX penceresinin çalıştığını veya Windows üzerinde test yapıldığını göstermez. Windows sınıflandırıcısı yalnızca önbellekteki API jar’larıyla derlemeyi mümkün kıldı. Swing panel testleri headless JRootPane ve olay işleyicileri üzerinden çalıştı.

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

## Diğer çalışmalar

- Ana yerel kopyanın BookService ve DynamicArray testleri: 11/11 geçti.
- Varsayılan `mvn clean test` ve `mvn clean verify`, offline önbellekte mac-aarch64 JavaFX 17.0.12 jar’ları bulunmadığı için derleme öncesinde engellendi.
- İlk grafik test denemesi native masaüstü ortamında JVM sonlanmasıyla bitti; kaynak hatası sayılmadı. Headless çalışma yukarıdaki sonucu verdi.
- Boş MemberService ile mevcut kitaba `MISSING` üyesi adına ödünç verme, JShell local yürütmesinde kabul edildi: memberCount=0, loanForMissingMember=MISSING, loanCount=1. Bu bir iş kuralı hatasıdır. JShell kapanışında preferences yazma hatası oluştu ve süreç kesildi; işlem çıktısı yukarıdaki davranışı kaydetmiştir.

## Kapsam sınırları

FileStorage testleri boş/bozuk dosya, UTF-8, Türkçe karakter, BOM, kaçışlar, I/O hatası ve yeni nesneyle yeniden yükleme içerir. Bunlar uygulamayı kapatıp yeniden açma testi değildir. GUI bu sınıfı henüz çağırmıyor.

Giriş/kayıt/çıkış, yönetici/personel yetkileri, gerçek JavaFX CRUD, kuyruk/geçmiş ekranları, Mac kurulum/açılış, Windows kurulum/kaldırma ve çevrimdışı native uygulama çalışması doğrulanmadı.

Ham kayıtlar `audit/raw`, JUnit XML kanıtları `audit/evidence/surefire` altındadır. Başarılı test sayısı gerçek fonksiyonel eksiklikleri kapatmaz.
