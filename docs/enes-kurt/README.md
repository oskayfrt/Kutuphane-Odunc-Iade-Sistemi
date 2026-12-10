# 3. Kişi — Ödünç Alma ve İade Modülü (Enes Kurt)

Bu modül; üyelerin kitap ödünç almasını, iade işlemlerini, tarih/gecikme takibini, gecikme ücreti hesaplamasını ve tüm işlem geçmişinin özel tek yönlü bağlı listede (`LinkedListCustom`) tutulmasını sağlar.

## Sprint 1: Tek Yönlü Bağlı Liste (`LinkedListCustom`) ve `Loan` Modeli
- `LinkedListCustom.java`: Hazır Java koleksiyonları kullanılmadan düğüm (`Node`) tabanlı generic bağlı liste yazıldı. `head`, `tail` ve `size` tutarlılığını koruyan ekleme (`addFirst`, `addLast`), silme (`remove`, `removeIfFirst`, `removeAt`), arama (`find`), güncelleme (`replaceFirst`) ve filtreleme (`filter`) metotları tamamlandı.
- `Loan.java`: Değişmez (`record`) yapı korunarak iade durumu (`isReturned`), yeni iade kaydı üretme (`withReturnedDate`), gecikme kontrolü (`isOverdue`) ve gecikme gün sayısı hesaplama (`overdueDays`) metotları eklendi.
- `LinkedListCustomTest.java`: Bağlı liste sınır durumları ve düğüm silme/ekleme tutarlılığı için JUnit 5 testleri yazıldı.

## Sprint 2: Ödünç ve İade Servisi (`LoanService`) ve Birim Testleri
- `LoanService.java`: `BookService` ve `MemberService` ile entegre çalışacak şekilde ödünç verme (`borrowBook`), stok düşürme/artırma (`borrowCopy` / `returnCopy`), mükerrer ödünç engelleme, iade alma (`returnBook`) ve geciken kitapları filtreleme (`findOverdueLoans`) iş kuralları kodlandı.
- `LoanServiceTest.java`: Ödünç alma, stok kontrolü, iade ve gecikme tespiti senaryolarını doğrulayan JUnit 5 testleri eklendi.

## Sprint 3: Kullanıcı Arayüzü (`LoanPanel`) ve Ana Pencere Entegrasyonu
- `LoanPanel.java`: Swing tabanlı ödünç verme ve iade alma ekranı, görünüm filtreleri (Tüm geçmiş, Aktif ödünçler, Geciken kitaplar, İade edilenler) ve arama çubuğu ile birlikte tasarlandı.
- `MainFrame.java`: "Ödünç / İade" menüsü `LoanPanel` ile bağlandı.

## Sprint 4: `LinkedListCustom` Veri Yapısı Genişletmeleri ve Sınır Durum Testleri
- `LinkedListCustom.java`: Özel `Iterable<T>` / `Iterator<T>` desteği, baş/son erişim (`getFirst`, `getLast`), sondan silme (`removeLast`), yerinde ters çevirme (`reverse` — $O(n)$ zaman, $O(1)$ ek alan), ek bellek ayırmadan sayım/sorgu (`count`, `anyMatch`), `toString()` ve tüm metotlar için Big-O Javadoc dokümantasyonu eklendi.
- `LinkedListCustomTest.java`: Yeni eklenen tüm metotlar, `for-each` yineleyici sınırları ve boş liste/geçersiz indeks hata durumları için JUnit 5 birim testleri genişletildi.

## Sprint 5: `LoanService` İş Kuralları, Gecikme Ücreti ve Genişletilmiş Testler
- `LoanService.java`: Ek liste oluşturmadan sayım metotları (`activeLoanCount`, `returnedLoanCount`, `overdueLoanCount`, `activeLoanCountForMember`), üye/kitap durum sorguları (`hasActiveLoan`, `hasOverdueLoansForMember`, `findActiveLoansByMemberId`), büyük/küçük harf duyarsız arama (`findByKeyword`), ters kronolojik listeleme (`findRecentLoansFirst`) ve gecikme ücreti hesaplama (`calculateOverdueFee`) eklendi.
- `LoanServiceTest.java`: Otomatik ID üretimi, hatalı tarih/süre doğrulamaları, kitap+üye üzerinden iade, gecikme ücreti hesabı ve arama senaryoları için JUnit 5 testleri eklendi.

## Sprint 6: `LoanPanel` İyileştirmeleri ve Teknik Dokümantasyon
- `LoanPanel.java`: Tabloya "Gecikme Ücreti" sütunu, "En yeni üstte" sıralama seçeneği (`LinkedListCustom.reverse()`), `Iterable` tabanlı toplam gecikme ücreti özeti ve $O(1)$ ek alanlı servis sayım metotları entegre edildi.
- `docs/enes-kurt/README.md`: Sprint 4–6 geliştirmeleri ve veri yapısı karmaşıklık özeti eklendi.

## `LinkedListCustom` Zaman Karmaşıklığı Özeti

| İşlem | Metot(lar) | Zaman Karmaşıklığı |
| :--- | :--- | :--- |
| Başa / Sona Ekleme | `addFirst`, `addLast`, `add` | `O(1)` |
| Baş / Son Erişim & Boyut | `getFirst`, `getLast`, `size`, `isEmpty`, `clear` | `O(1)` |
| Baştan Silme | `removeFirst` | `O(1)` |
| Sondan / İndeksten / Koşulla Silme | `removeLast`, `removeAt`, `remove`, `removeIfFirst` | `O(n)` |
| Arama, Filtreleme ve Sayım | `get`, `set`, `find`, `indexOf`, `filter`, `count`, `anyMatch` | `O(n)` |
| Yerinde Ters Çevirme | `reverse` | `O(n)` (Ek alan: `O(1)`) |