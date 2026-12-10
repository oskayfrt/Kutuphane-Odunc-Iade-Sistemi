# MacBook Air M4 sunum ve sözlü hazırlığı

## Sunum provası

Aşağıdaki 14 adım hedef akıştır; mevcut sürüm için tamamlandı olarak işaretlenmemiştir.

1. Native uygulamayı IDE olmadan açma: paket bekliyor.
2. Yöneticiyle giriş: masaüstü testi bekliyor.
3. Kitap ekleme/güncelleme: servis ve Swing testleri geçti, JavaFX prova bekliyor.
4. Üye ekleme: JavaFX bağlantısı eksik.
5. Ödünç verme: JavaFX bağlantısı eksik; boş üye hatası yerel adayda düzeltildi.
6. FIFO bekleme kuyruğu: entegrasyon eksik.
7. İade: servis testli, JavaFX bağlantısı eksik.
8. Stack işlem geçmişi: entegrasyon eksik.
9. Arama/sıralama: algoritma testleri geçti, gerçek ekran bağlantısı eksik.
10. Uygulamayı kapatıp yeniden açma: native prova bekliyor.
11. Verilerin korunması: FileStorage testli, uygulama entegrasyonu eksik.
12. Veri yapılarını kaynak koddan açıklama: aşağıdaki notlarla prova yapılabilir.
13. GitHub bireysel katkılarını gösterme: CONTRIBUTIONS belgesindeki kayıtlar kullanılabilir.
14. Teknik belgeyi sunma: mevcut belge final öncesi durum raporudur.

## Yunus Emre Kul için örnek sözlü sorular

Queue neden FIFO? İlk eklenen talep ilk çıkar. Dairesel dizide son indeks `(front+size)%capacity`; çıkarma front’u ilerletir. Büyümede elemanlar mantıksal sırayla yeni diziye taşınır. Enqueue amortize O(1), büyüme O(n), dequeue O(1). Kuyruk sınıfının mevcut üründe çağrılmadığı açıkça belirtilmeli.

Stack neden LIFO? Son işlem tepede saklanır. Push sona yazar, pop önce size azaltır ve o yuvayı null yapar. Pop O(1), push amortize O(1). Stack geçmişi, undo işlemiyle aynı şey değildir; mevcut üründe undo var denmemeli.

İkili arama neden sıralı veri ister? Karşılaştırma aramanın bir yarısını elemek için kullanılır. Yanlış sıra doğru sonucu garanti etmez. ISBN sıralaması String.compareTo ile uyumlu olmalı. Döngüde mid hesabı taşmayı azaltmak için low+(high-low)/2’dir.

Bubble ve insertion ne zaman hızlı? Zaten sıralı dizide erken çıkış veya kaydırma yapılmaması O(n) davranış sağlar. Ters sıralı dizide O(n²) olur. Merge sort dengeli bölme ve birleştirmeyle O(n log n), O(n) tampon kullanır. Kararlılık, eşit anahtarların ilk sırasını korumaktır.

FileStorage niçin UTF-8? Türkçe karakterlerin platform varsayılan kodlamasına bağlı bozulmasını önlemek için. Ayraç ve satır sonları kaçışla tek fiziksel kayıt satırında tutulur. Bozuk satır uyarıya, I/O hatası çağırana gider. Üç dosya tek atomik transaction değildir.

restoreAll neden üyeler-kitaplar-ödünçler sırasıyla? Ödünç kaydı hem üye hem kitap ister. Kitap stoğu önce tam kurulur; ödünçler yeniden oynatılarak mevcut stok hesaplanır. Yalnız boş servislere yüklenmelidir. Çok sayıda kayıt servis aramaları nedeniyle karesel maliyete ulaşabilir.

102 test neden final için yeterli değil? Testlerin kapsamadığı iş kuralı ve ekran bağlantısı eksik olabilir. Bu incelemede boş üye tablosuyla olmayan üyeye ödünç verme kabul edildi. Servis testi, kurulum ve gerçek kullanıcı akışının yerine geçmez.

Katkını nasıl anlatırsın? Önce veri yapısının amacını, ardından kendi metodunun bir örnek üzerinde adımlarını, sınır durumunu, karmaşıklığını ve ilgili commit/testi göster. Bilinmeyen ekran veya geçmiş çalışma hakkında sahiplik iddia etme.
