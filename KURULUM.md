# Ultra FPS Engine 0.1.0 (kaynak kod, henüz derlenmedi ve test edilmedi)

## JAR'ı almak (bilgisayara bir şey kurmadan)
1. github.com'da yeni bir depo açın.
2. Zip'in içindekileri depoya yükleyin. `.github` klasörü de gitmeli (gizli klasördür).
   Görünmüyorsa: Add file > Create new file, ad: `.github/workflows/build.yml`, içeriği yapıştırın.
3. Actions sekmesinde `build` işini açın. Bitince alttan `ultra-fps-engine-jar` dosyasını indirin.
4. Hata verirse kırmızı adımdaki hata satırlarını bana gönderin.

Yerelde: JDK 21 ve Gradle 8.10.2 ile `gradle build` (çıktı: build/libs/).

## Kurulum
1. Minecraft 1.21.1 için Fabric Loader kurun.
2. `mods` klasörüne: bu mod (`-sources` olmayan JAR), Fabric API.
3. Asıl FPS artışı için 1.21.1 sürümleri: Sodium, Lithium, FerriteCore, ImmediatelyFast,
   EntityCulling, ModernFix. Shader için Iris.
4. Oyunda Sağ Shift ile paneli açın.

İlk açılışta mod, RAM'e göre bir profil uygular. Önceki ayarlarınız saklanır
ve paneldeki "Orijinal ayarlara dön" ile geri yüklenir.
