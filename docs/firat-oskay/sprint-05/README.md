# Sprint 05 · Kitap ekranı ve JavaFX geçişi

- **Geliştirici** Fırat Oskay
- **Dal** `firat-oskay/feature-kitap`
**İlk ekran** `b4e9f56` (Swing)

## Güncel JavaFX sürümü

İlk kitap ekranı Swing ile geliştirildi. PR #10 ile JavaFX geçişi ana dala eklendi. Güncel katalog `FxCatalog.java`, giriş ve ana pencere `FxLibrary.java`, video geçişleri `FxFilm.java` içinde yer alır. Uygulama `mvn javafx:run` ile açılır.

## Ekran akışı

- **Kitap ekle** kayıt formunu açar. Düzenleme ve silme işlemleri satırın **⋯** menüsündedir.
- **Ara**, ad, yazar veya ISBN eşleşmelerini listeler. **Temizle** arama filtresini kaldırır.
- Katalog, kayıtları sayfalar hâlinde gösterir. Kitap işlemleri ortak `BookService` örneği üzerinden yürütülür.

## İlk sürümün dosyaları ve sunum

`BookPanel.java` formu, kataloğu ve satır işlemlerini yönetir. `GlassControls.java`, `LibraryTheme.java` ve `ModalSheet.java` arayüz bileşenlerini sağlar. `BookPanelTest.java` iki otomatik test içerir.

Sunumda kitap ekleme, arama, satır menüsünden düzenleme ve silme onayı gösterilebilir.
