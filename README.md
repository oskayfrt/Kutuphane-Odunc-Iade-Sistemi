# Kütüphane Ödünç ve İade Sistemi

JavaFX masaüstü uygulaması; kitap/üye yönetimi, ödünç/iade, FIFO bekleme kuyruğu, LIFO geçmiş ve UTF-8 dosya kalıcılığı içerir. Öğrenci servisleri ve özel veri yapıları korunur; LibraryWorkspace bunları ortak uygulama yaşam döngüsüne bağlar.

## Çalıştırma ve paketleme

Kaynak derleme hedefi Java17; native paketleyici JDK25 kullanır. Geliştirme: `mvn clean verify`, `mvn javafx:run`. İlk bağımlılık indirmesi internet ister. Son yerel doğrulama: 112 test, 0 hata. Mac native uygulamada temel sunum akışı ve yeniden açılış denendi. Windows masaüstü doğrulaması yoktur.

Mac: `bash packaging/Mac_Paketle.command`. Windows: Actions içindeki Native Windows package iş akışı, main’e alındıktan sonra elle çalıştırılır. Çıktılar dist klasöründe veya Actions artifact’ındadır. Paketler Java runtime içerir. Bu oturumda Mac app ZIP üretildi; DMG disk aygıtı erişiminde durdu, Windows EXE henüz üretilmedi.

Veriler Mac’te ~/Library/Application Support/KutuphaneSistemi, Windows’ta LOCALAPPDATA/KutuphaneSistemi altında tutulur. İlk açılışta yönetici oluşturulur; pakette sabit hesap/parola yoktur. Beş veri dosyası tek transaction değildir; crash recovery garantisi verilmez. Ad-hoc Mac imzası Developer ID/notarizasyon değildir.

## Belgeler ve katkılar

Teknik PDF/DOCX, test sonuçları, kullanım/sunum notları ve katkı raporu docs/final altındadır. Ekip: Fırat Oskay, Mehmet Okan Yazıcı, Enes Kurt ve Yunus Emre Kul. Ayrıntılı dosya/commit kanıtları CONTRIBUTIONS belgesindedir.

## Yapay zekâ ve dış kaynak bildirimi

ChatGPT/Codex inceleme, test, hata düzeltme ve belge hazırlamada kullanıldı. Kullanıcının açık talebiyle LibraryWorkspace, FxOperations, JavaFX entegrasyonu ve ek test/paketleme kodları da oluşturuldu. Ekip kodu incelemeli; dersin öğrenci tarafından anlama, yeniden yazma ve açıklama kurallarını yerine getirmelidir. Geçmiş ekip kullanımı her üye tarafından ayrıca doğrulanmalıdır. Paketleme, Oracle JDK25 jpackage resmî belgesine dayanır: https://docs.oracle.com/en/java/javase/25/docs/specs/man/jpackage.html .
