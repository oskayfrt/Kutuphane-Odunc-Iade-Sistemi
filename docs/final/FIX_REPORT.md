# Üye doğrulama düzeltmesi

Kullanıcı, görev metnindeki önceki kaynak değiştirmeme sınırına ek olarak bu hatanın çalışma kopyasında düzeltilip test edilmesini açıkça istedi. Değişiklik yalnız `audit/integration-candidate` içinde yapıldı. Asıl masaüstü klasörü, uzak dallar ve PR kaynakları değiştirilmedi.

## Değişen davranış

Eski LoanService üye tablosu boşsa doğrulamadan dönüyordu. Ayrıca MemberService metodunu reflection ile arıyor, bazı hataları sessizce yutuyordu. Güncel aday doğrudan MemberService.findById çağırır; sonuç null ise IllegalArgumentException ile reddeder. Denetim stok azaltmadan ve ödünç eklemeden önce yürütülür.

LoanServiceTest kurulumuna M1 ve M2 örnek üyeleri eklendi. Var olan ödünç testleri artık kayıtlı üyelerle çalışır. Yeni iki regresyon testi boş depo ve dolu depoda bulunamayan üye senaryolarını, stok ve geçmişin değişmediğini doğrular.

## Doğrulama

- Eski kaynak + yeni regresyon testleri: 2 test, 1 beklenen başarısızlık. Boş depo senaryosunda IllegalArgumentException beklenirken işlem kabul edildi.
- Düzeltilmiş çalışma kopyası: clean verify, 102 test, 0 hata, 0 başarısızlık, 0 atlama.
- Ortam: macOS ARM64, JDK25, release17 derleme hedefi; Windows JavaFX API classifier, headless Swing. Gerçek Mac/Windows kurulum testi yapılmadı.
- Kayıtlar: audit/raw/regression-before.log ve audit/raw/candidate-fixed-verify.log.

Değişen kaynaklar: src/main/java/tr/edu/kutuphane/service/LoanService.java ve src/test/java/tr/edu/kutuphane/service/LoanServiceTest.java. İncelenebilir yama member-validation-fix.patch dosyasındadır. GitHub’a gönderim ve merge yapılmadı.

Bu düzeltme, JavaFX ekran entegrasyonu, gerçek bekleme kuyruğu/geçmiş kullanımı, otomatik kayıt/yükleme ve native paketleme eksiklerini tamamlamaz. Yapay zekâ destekli düzeltme ekipçe incelenmeli, anlaşılmalı ve ders kurallarına uygun biçimde beyan edilmelidir.
