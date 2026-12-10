# Akademik uygunluk raporu

Kaynak: Kullanıcının eklediği dört sayfalık Veri Yapıları dönem sonu proje kuralları. Bu belge ders onayı veya notlandırma kararı değildir.

| Madde | Konu | Kanıt ve durum |
|---|---|---|
| 1 | Dört kişilik takım | Dört ad ve modül katkısı mevcut; resmî başvuru/onay belgesi görülmedi. |
| 2 | Projeden sorumlu öğrenciler | Ders kayıt ve sorumluluk durumu bu depodan doğrulanamaz. |
| 3 | Proje konusu | Kütüphane sistemi mevcut; onaylanan öneri formu görülmedi. |
| 4 | Takipler | Bireysel katılım ve takip tutanakları sunulmadı. |
| 5 | Mazeretsiz katılmama | Takım/bireysel devamsızlık doğrulanamadı. |
| 6 | Tamamlanmış proje ve README | README var; JavaFX temel modül ve kalıcılık bağlantıları eksik, final teslim şartı sağlanmıyor. |
| 7 | Mazeret telafisi | Belge görülmedi; durum doğrulanamadı. |
| 8 | GitHub ve bireysel katkı | Ortak depo ve dört modül geçmişi var; katkı niteliğinin akademik değerlendirmesi öğretim elemanına aittir. |
| 9 | Bildirim tarihleri | 05.10.2026 takım, 12.10.2026 konu tarihleri PDF’de var; bildirimlerin gerçekleştiği doğrulanmadı. |
| 10 | Başvuru yöntemi | Form/e-posta teslimi doğrulanmadı. |
| 11 | Veri yapıları ve teknik beklenti | Beş özel yapı var. DynamicArray/HashTable/LinkedList servislerde kullanılıyor; Queue/Stack sunum adayında gerçek akışta kullanılıyor. Koleksiyon sınırları ayrıca duyurulacak. |
| 12 | Değerlendirme ve sorumluluk | İşlev eksikleri raporlandı. Ek puan çizelgesi görülmedi; sözlü açıklama öğrencilerce yapılmalı. |
| 13 | Takım/konu değişikliği | Değişiklik veya öğretim elemanı onayı hakkında kanıt yok. |
| 14 | Yapay zekâ ve kaynak bildirimi | Bu oturum inceleme, test, dosya karşılaştırma ve raporlama içindir. Kullanıcının sonraki açık talebiyle yalnız LoanService üye kontrolü ve ilgili testleri düzeltildi. Önceki kullanım hakkında doğrulanmamış beyan yapılmadı. |

## Hazır koleksiyon ve kütüphaneler

Temel kitap/üye/ödünç servisleri özel veri yapılarını kullanıyor. `service/AccountService.java:11,46,145` hazır `Properties` kullanıyor; hesap saklama kapsamındadır. `Arrays.fill` parola tamponlarını temizlemek için kullanılıyor, veri yapısını taklit etmiyor. JavaFX arayüz kontrollerinin kendi çocuk/öğe listeleri de framework kullanımıdır. Bunların izin sınırı ek ders duyurusu olmadan kesin ihlal veya kesin uygun diye nitelenemez. İncelenen üretim dosyalarında ArrayList/HashMap/LinkedList ile temel beş yapının taklit edildiği bulunmadı.

PDF hazır koleksiyonları veya JavaFX’i açıkça tümüyle yasaklamıyor; sınırların ayrıca duyurulacağını söylüyor. Mevcut sprint notlarındaki daha katı ifadeler, ders PDF’si yerine kanıt sayılmadı.

## Açık durumlar

QueueCustom ve StackCustom sunum adayında gerçek FIFO/LIFO işlevlerine bağlanmıştır. Onaylı temel işlev listesi, takip kayıtları, teslim yöntemi ve ayrı duyurular görülmeden tam akademik uygunluk ilan edilemez.

## Sunum sürümü güncellemesi
Queue/Stack artık gerçek iş akışında kullanılmaktadır. Kullanıcının açık talebiyle yeni kaynak kod üretildi; Ders kurallarına göre öğrencilerin kodu anlayarak kendilerinin yeniden yazması ve açıklaması yükümlülüğü sürer.
