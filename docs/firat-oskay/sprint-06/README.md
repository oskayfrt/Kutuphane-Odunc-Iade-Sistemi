# Sprint 06 · Test ve entegrasyon

- **Geliştirici** Fırat Oskay
**Doğrulama tarihi** 6 Aralık 2026

| Test dosyası | Test sayısı |
| --- | --- |
| `DynamicArrayTest.java` | 3 |
| `BookServiceTest.java` | 8 |
| `BookPanelTest.java` | 2 |

Kitap modülündeki 13 test dahil olmak üzere proje genelinde `mvn verify` ile 72 test geçti. Maven çalıştırması JAR dosyasını da üretti. Masaüstünde elle doğrulama bu çalıştırmanın kapsamı dışındaydı.

`MainFrame`, aynı `BookService` örneğini kitap ekranı ve ödünç servisiyle paylaşır. `borrowCopy` mevcut stoku azaltır ve `returnCopy` artırır. Sunumda dizi kapasitesinin büyümesi, mükerrer ISBN ve tükenen stok örnekleri gösterilebilir.
