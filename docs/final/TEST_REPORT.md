# Sunum sürümü test raporu

10 Aralık 2026. Main 5dc90f1: 102 test geçti. Yerel presentation/v1.0.0: 112 test, 0 hata, 0 başarısızlık, 0 atlama.

Ortam: macOS ARM64, JDK25.0.2, Maven3.9.11, Java17 derleme hedefi, JavaFX17.0.12 mac-aarch64. Swing testleri headless, JavaFX uygulaması ayrıca gerçek masaüstünde denendi.

Doğrulanan GUI akışı: ilk yönetici oluşturma, giriş/çıkış, Türkçe üye ve kitap ekleme, ödünç, stok sıfırlanması, ikinci üyeye bekleme talebi, kapatıp açma sonrası kitap/üye/ödünç/kuyruğun korunması, iade, sıradaki talebe ödünç, LIFO işlem geçmişi. Arama/sıralama algoritmalarının birim testleri var; yeni algoritma seçicilerinin tüm kombinasyonları GUI’de tek tek denenmedi. Öğrenci/personel yetki matrisi, üye/kitap silme ve tüm hata diyalogları için tam masaüstü matrisi tamamlanmadı.

LibraryWorkspaceTest ek 10 test: yeniden açılış; FIFO önceliği ve tekrar talep; iptal sırası; kuyruk/geçmiş görüntüleme; geçmiş kayıtlarının silinmesini engelleme; ikinci süreç kilidi; olmayan üye; bozuk veri korunması; kuyruk koşulları; disk hatasının raporlanması.

Mac runtime dahil .app açıldı ve taşınabilir ZIP üretildi. İmza yerel ad-hoc; Developer ID/notarizasyon yok. DMG üretimi hdiutil disk aygıtı erişiminde başarısız. Windows workflow hazır ama çalıştırılmadı; EXE ve gerçek Windows test sonucu yok. Yeni kaynaklar henüz GitHub’a gönderilmedi.
