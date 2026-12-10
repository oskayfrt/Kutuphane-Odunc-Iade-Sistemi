# Native paketleme durumu

macOS ve Windows paketleme engelli. Kritik GUI ve kalıcılık eksiklerini taşıyan ürünü final kurulum paketi olarak sunmak uygun değildir. Mac JavaFX 17.0.12 ARM64 bağımlılıkları da mevcut önbellekte yoktur; ağ erişimi çözümlenmedi.

## Engeller giderildiğinde uygulanacak adımlar

1. Öğrenci düzeltmelerini orijinal Git geçmişi korunarak release dalına birleştirin.
2. JDK 17 ile platformun kendi native JavaFX bağımlılıklarını kullanarak test/verify yürütün.
3. macOS ARM64 üzerinde runtime içeren jpackage app-image ve DMG üretin. Uygulama adı/sürüm 1.0.0, ikon ve kullanıcı veri dizinini doğrulayın.
4. Windows x64 runner’da Maven testleri, bağımlılık toplama ve jpackage EXE üretimi yürütün. Windows installer için runner’da uygun WiX sürümü bulunmalı.
5. CI çıktısını gerçek masaüstü kurulum testiyle karıştırmayın. Windows 10/11’de kurulum, başlatma, Türkçe veri, kapanış/yeniden açılış ve kaldırma kontrol edilmeli.
6. Mac’te IDE ve harici Java olmadan, ağ kapalıyken açılış/yeniden açılış kontrol edilmeli. İmza/noter durumu release açıklamasında açıkça belirtilmeli.
7. Ancak kritik testler ve akademik eksikler giderilince tag ve final release hazırlanmalı.

İşlevler ve gerçek platform testleri henüz eksikken otomatik yayın yapan CI eklenmedi. Paketler, ikon ve imza hazırmış gibi gösterilmedi.
