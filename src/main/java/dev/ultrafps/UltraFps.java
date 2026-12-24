package dev.ultrafps;

import com.mojang.blaze3d.platform.GlDebugInfo;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class UltraFps implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("UltraFPS");
    public static final Stabilizer stabilizer = new Stabilizer();
    public static final Stats stats = new Stats();
    public static Config config;
    public static String hardware = "";

    private int ticks;
    private boolean throttled;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.ultrafps.panel",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.ultrafps"));

        ClientLifecycleEvents.CLIENT_STARTED.register(this::started);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            stabilizer.restoreAll();
            client.options.write();
            config.save();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            stabilizer.restoreAll();
            stats.reset();
        }));
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            stats.frame();
            Hud.draw(context, config, stats);
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new PanelScreen());
            }
            boolean limit = config.backgroundLimit && !client.isWindowFocused();
            if (limit) {
                client.getWindow().setFramerateLimit(15);
                throttled = true;
            } else if (throttled) {
                client.getWindow().setFramerateLimit(client.options.getMaxFps().getValue());
                throttled = false;
            }
            if (++ticks % 20 == 0) {
                stats.update();
                stabilizer.update(client, config);
            }
        });
    }

    private void started(MinecraftClient client) {
        double ram = Stats.totalRamGb();
        String gpu = GlDebugInfo.getRenderer();
        // Java'ya ayrılacak önerilen bellek (işletim sistemine pay bırakılır)
        int heap = ram < 5 ? 2 : ram < 7 ? 3 : ram < 12 ? 4 : ram < 24 ? 6 : 8;
        hardware = String.format("RAM %.0f GB | Önerilen Java belleği: -Xmx%dG", ram, heap);
        LOG.info("CPU: {} | GPU: {} | {}", GlDebugInfo.getCpuInfo(), gpu, hardware);
        if (FabricLoader.getInstance().isModLoaded("optifabric")) {
            LOG.warn("OptiFabric algılandı: Sodium ve Iris ile uyumsuzdur.");
        }
        for (String id : new String[]{"sodium", "lithium", "ferritecore", "immediatelyfast",
                "entityculling", "modernfix", "iris"}) {
            LOG.info("{}: {}", id, FabricLoader.getInstance().isModLoaded(id) ? "yüklü" : "yok");
        }
        if (config.original == null) config.original = Snapshot.capture(client.options);
        if (config.firstRun) {
            config.firstRun = false;
            Preset p = ram < 5 ? Preset.POTATO : ram < 7 ? Preset.LOW_END
                    : ram < 12 ? Preset.BALANCED : Preset.HIGH_FPS;
            applyPreset(client, p);
        }
        config.save();
    }

    public static void applyPreset(MinecraftClient client, Preset preset) {
        stabilizer.restoreAll();
        preset.values().apply(client);
        config.preset = preset.name();
        config.save();
    }

    public static void restoreOriginal(MinecraftClient client) {
        stabilizer.restoreAll();
        config.stabilizer = false;
        if (config.original != null) config.original.apply(client);
        config.preset = "CUSTOM";
        config.save();
    }
}
