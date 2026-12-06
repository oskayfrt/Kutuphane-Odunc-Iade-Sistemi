# Sprint 05 · Swing kitap ekranı

- **Geliştirici** Fırat Oskay
- **Dal** `firat-oskay/feature-kitap`
**İlgili kod güncellemesi** `ed415b7`

## Ekran akışı

- **Kitap ekle** kayıt formunu açar. Düzenleme ve silme işlemleri satırın **⋯** menüsündedir.
- **Ara**, ad, yazar veya ISBN eşleşmelerini listeler. **Temizle** arama filtresini kaldırır.
- Katalog, kayıtları sayfalar hâlinde gösterir. Kitap işlemleri ortak `BookService` örneği üzerinden yürütülür.

## Dosyalar ve sunum

`BookPanel.java` formu, kataloğu ve satır işlemlerini yönetir. `GlassControls.java`, `LibraryTheme.java` ve `ModalSheet.java` arayüz bileşenlerini sağlar. `BookPanelTest.java` iki otomatik test içerir.

Sunumda kitap ekleme, arama, satır menüsünden düzenleme ve silme onayı gösterilebilir.
