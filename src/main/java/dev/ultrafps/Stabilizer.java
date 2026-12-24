package dev.ultrafps;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.ParticlesMode;

import java.util.ArrayDeque;
import java.util.Deque;

/** FPS hedefin altına düşünce ayarları kademeli azaltır, toparlanınca geri alır. */
public final class Stabilizer {
    private final Deque<Runnable> undo = new ArrayDeque<>();
    private int low, high, cooldown = 15;

    /** Saniyede bir çağrılır. */
    public void update(MinecraftClient client, Config config) {
        if (!config.stabilizer || client.world == null || client.currentScreen != null
                || !client.isWindowFocused()) {
            low = high = 0;
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        int fps = client.getCurrentFps();
        int target = Math.min(config.targetFps, client.options.getMaxFps().getValue());
        low = fps < target * 0.85 ? low + 1 : 0;
        high = fps >= target * 1.25 ? high + 1 : 0;

        if (low >= 4) {
            reduce(client);
            low = 0;
            cooldown = 8;
        } else if (high >= 15 && !undo.isEmpty()) {
            undo.pop().run();
            high = 0;
            cooldown = 8;
        }
    }

    private void reduce(MinecraftClient client) {
        var particles = client.options.getParticles();
        var entity = client.options.getEntityDistanceScaling();
        var view = client.options.getViewDistance();

        if (particles.getValue() != ParticlesMode.MINIMAL) {
            ParticlesMode old = particles.getValue();
            particles.setValue(ParticlesMode.MINIMAL);
            undo.push(() -> particles.setValue(old));
        } else if (entity.getValue() > 0.5) {
            double old = entity.getValue();
            entity.setValue(Math.max(0.5, old - 0.25));
            undo.push(() -> entity.setValue(old));
        } else if (view.getValue() > 6) {
            int old = view.getValue();
            view.setValue(old - 1);
            undo.push(() -> view.setValue(old));
        }
    }

    public void restoreAll() {
        while (!undo.isEmpty()) undo.pop().run();
        low = high = 0;
        cooldown = 15;
    }
}
