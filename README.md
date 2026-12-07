# Kütüphane Ödünç ve İade Takip Sistemi

Java ve Veri Yapıları dersi için dört kişilik ekip başlangıç projesidir. Hedef;
kitap ve üye kayıtlarını yönetmek, ödünç/iade işlemlerini takip etmek, bekleme
kuyruğu oluşturmak ve kendi veri yapılarımızı kullanmaktır.

## Gereksinimler ve çalıştırma

- JDK 17 ve JavaFX 17 (JavaFX bağımlılıklarını Maven indirir)
- Maven 3.9+ (ilk derlemede eklentilerin indirilmesi için internet)
- Git; ekip deposu için GitHub hesabı
- JavaFX arayüzü için grafik masaüstü ortamı

Proje kökünde:

```sh
mvn clean verify
mvn javafx:run
```

NetBeans'te **Open Project** ile `pom.xml` bulunan klasörü açın. JDK 17 seçin;
uygulamayı Maven `javafx:run` hedefiyle başlatın. Girişten sonra sol menüden ana sayfaya,
kataloğa veya yetkinize göre kitap yönetimine geçebilirsiniz.

## Mevcut kapsam

İlk açılışta kitap kapağındaki **İlk kurulum** formundan yerel yönetici hesabını
oluşturun. Sonraki açılışlarda giriş ve kayıt formları doğrudan kapağın üzerinde
görünür. Başarılı girişte kitap videosu 24 kare/saniye zamanlamasıyla oynar. Ana sayfa aynı pencerede açılır ve videodan kalan açık kitap karesini gösterir.

- **Öğrenci ve Ziyaretçi** giriş formundaki **Kayıt ol** seçeneğiyle hesap açıp kitap kataloğunda arama yapabilir.
- **Personel** kitap kayıtlarını yönetebilir ve yönetim modüllerini görebilir.
- **Yönetici** kitap yönetimine ek olarak sol menünün altındaki **Personel yetkisi ver** seçeneğinden kayıtlı bir hesabı personele yükseltebilir.

Sol menünün altındaki **Çıkış yap** düğmesi oturumu kapatır, raf videosunu oynatır ve aynı pencerede giriş ekranına döner.
Giriş ve çıkış videoları Esc ile atlanabilir. Pencerenin X düğmesi uygulamadan çıkar.

Hesaplar çalışma klasöründeki `data/accounts.properties` dosyasında saklanır. Şifreler
tuzlu PBKDF2 özetleri olarak kaydedilir. Bu tek bilgisayarlı yerel kurulumdur. Kitap
kayıtları oturumlar arasında bellekte kalır ve uygulama kapatıldığında kaybolur.

Ana pencere ve menü geçişleri çalışır. Modeller Java 17 `record` türleridir;
alanlara `id()`, `title()` gibi erişilir. Modeller değişmezdir; güncelleme yeni
kayıt oluşturularak yapılacaktır. `Loan.returnedDate()` iade öncesinde null olabilir.

Fırat Oskay'ın kitap modülü: özel DynamicArray, kitap ekleme/silme/güncelleme,
ad/yazar/ISBN ile kısmi arama, toplam/mevcut stok ve FxCatalog ekranı hazırdır.
**Kitap yönetimi** sol menüden açılır. Kitap eklerken kimlik otomatik atanır.
Katalog yazarı, adı ve ISBN'yi aynı arama alanından tarar. Kitap düzenleme ve silme işlemleri satırın **⋯** menüsündedir. Ana sayfa kitap, raftaki kopya ve ödünçteki kopya sayılarını gösterir. Başlangıçta kayıt yoktur;
veriler bellektedir ve uygulama kapanınca silinir. ISBN ayraçları temizlenir; uzunluk/karakter denetimi
vardır, ISBN sağlama hanesi doğrulanmaz.

Üye yönetimi, ödünç/iade, bekleme kuyruğu ve kayıt/yükleme sayfaları JavaFX menüsünde geliştirme durumunu gösterir. Kitap işlemleri BookService üzerinden yürütülür.

Fırat'ın sprint raporu ve servis sözleşmesi: [Kitap modülü](docs/firat-oskay/README.md).
Otomatik testler `mvn clean test`, proje paketi `mvn clean verify` ile üretilir. JavaFX bağımlılıklarıyla başlatmak için `mvn javafx:run` kullanın.

## Doğrulama

- Java 17 ile Maven doğrulamasında 71 test geçti.
- Geçici yönetici ve öğrenci hesaplarıyla 11 JavaFX ekran kontrolü geçti. Giriş ve çıkış animasyonları, aynı pencerede giriş ekranına dönüş, 780 × 580 pencerede çıkış düğmesi, kitap ekleme, arama, filtreyi temizleme ve salt okunur öğrenci kataloğu kontrol edildi.
- Yöneticiyle düzenleme ve silme adımları bu JavaFX ekran kontrolüne dahil edilmedi.

## Paket yapısı

Sabit kök paket: `tr.edu.kutuphane`. Tüm kaynaklar `src/main/java` altındadır.

```text
pom.xml
src/main/java/tr/edu/kutuphane/
├── Main.java
├── model/          Book.java, Member.java, Loan.java
├── datastructures/ DynamicArray.java, LinkedListCustom.java,
│                   QueueCustom.java, StackCustom.java, HashTableCustom.java
├── service/        AccountService.java, BookService.java, MemberService.java, LoanService.java
├── algorithms/     SearchAlgorithms.java, SortAlgorithms.java
├── storage/        FileStorage.java
└── ui/             FxLibrary.java, FxCatalog.java, FxFilm.java
```

## Dört kişilik görev dağılımı

| Üye | Sorumluluk |
| --- | --- |
| Fırat Oskay | Kitap yönetimi, BookService, kitap ekranı, DynamicArray |
| 2. kişi | Üye yönetimi, MemberService, üye paneli, HashTableCustom |
| 3. kişi | Ödünç/iade, LoanService, işlem paneli, LinkedListCustom |
| 4. kişi | MainFrame, QueueCustom, StackCustom, arama/sıralama, FileStorage, entegrasyon |

## Ekip çalışma kuralları

- Paket ve mevcut sınıf isimlerini değiştirmeyin. Yeni arayüz panelleri `ui` paketine eklenir.
- `LinkedList`, `Queue`, `Stack`, `HashMap` veya başka hazır koleksiyonlarla temel
  veri yapılarını taklit etmeyin. Diziler ve kendi düğüm sınıflarınızı kullanın.
- Yeni metot imzalarını birlikte kararlaştırın; sınır durumlarını ve hata
  davranışlarını belgeleyin. TODO'ları çalışan uygulama ve anlamlı testlerle tamamlayın.
- İş kuralları servislerde, kullanıcı etkileşimi JavaFX ekranlarında yer alır.
  Ortak BookService/MemberService örnekleri LoanService'e aktarılır.
- Her kişi `feature/kitap`, `feature/uye`, `feature/odunc-iade` veya
  `feature/entegrasyon` dalında çalışsın. Küçük commit'ler ve pull request kullanın.
- Birleştirme öncesinde `mvn clean verify` çalıştırın; menüleri elle kontrol edin.
- `target/`, derlenmiş dosyalar, kişisel IDE ayarları, yerel yapılandırmalar ve
  `data/` altındaki kullanıcı kayıtları Git'e dahil edilmez.

## GitHub deposunu başlatma

GitHub'da boş depo oluşturduktan sonra proje kökünde (URL'yi kendi deponuzla değiştirin):

```sh
git init
git add .
git commit -m "Kütüphane sistemi başlangıç projesi"
git branch -M main
git remote add origin https://github.com/EKIP/KutuphaneSistemi.git
git push -u origin main
```

Gönderimden önce `git status` ile dosyaları inceleyin. Bu başlangıç hazırlığı
GitHub'a otomatik gönderim yapmaz.
