package dev.ultrafps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ultrafps.json");

    public boolean firstRun = true;
    public String preset = "CUSTOM";
    public boolean stabilizer = true;
    public int targetFps = 60;
    public boolean backgroundLimit = true;

    public boolean hud = true, ram = true, cpu = true, ping = true, chunks = true;
    public int hudPosition = 0;      // 0 üst orta, 1 sol üst, 2 sağ üst
    public float hudScale = 1.0f;
    public int hudOpacity = 50;      // arka plan yüzdesi

    /** Mod ilk açıldığında oyuncunun kendi grafik ayarları. */
    public Snapshot original;

    public static Config load() {
        if (Files.exists(FILE)) {
            try {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            } catch (IOException | RuntimeException e) {
                UltraFps.LOG.error("Ayar dosyası okunamadı, varsayılanlar kullanılıyor", e);
            }
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            UltraFps.LOG.error("Ayarlar kaydedilemedi", e);
        }
    }
}
