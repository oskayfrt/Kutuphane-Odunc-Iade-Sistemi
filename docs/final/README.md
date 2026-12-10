# Final teslim hazırlığı

Durum: **final teslimine hazır değil**. Bu klasör inceleme ve teknik dokümanları içerir. Asıl proje README’si mevcut öğrenci çalışmasını korumak için değiştirilmedi.

Kaynak proje Java 17 hedefi, JavaFX 17.0.12, Maven ve JUnit 5 kullanır. Ağ ve doğru platform bağımlılıkları bulunan bir geliştirme ortamında proje kökünden `mvn clean test`, `mvn clean verify`, `mvn javafx:run` çalıştırılır. İlk Maven çalışması internet isteyebilir. Bunlar bağımsız kurulum talimatı değildir.

Önce INTEGRATION_REPORT, TEST_REPORT ve SOURCE_ISSUES belgeleri okunmalıdır. Teknik belge doğrulanmış davranışı ve kalan işleri ayırır. Native kurulum dosyası henüz yoktur.

Yapay zekâ kullanım bildirimi: ChatGPT/Codex bu oturumda depo karşılaştırması, test yürütme, hata inceleme ve dokümantasyon için kullanıldı. Kullanıcının açık talebiyle üye doğrulama hatası ve testleri yerel adayda düzeltildi. Önceki ekip kullanımını her üye kendi çalışması için açıklamalıdır. Dış kaynaklar gerçek kullanım kapsamıyla README’ye ekipçe işlenmelidir.

Kişisel kullanıcı kayıtları ve şifreler gönderilmez. Örnek veri `sample-data` altındadır; hesap/parola içermez. Mevcut data, zip, IDE, cache ve derleme dosyaları topluca `git add .` ile gönderilmemelidir.
