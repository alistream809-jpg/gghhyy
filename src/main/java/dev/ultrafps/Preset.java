package dev.ultrafps;

import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

public enum Preset {
    POTATO(5, 5, 0.5, ParticlesMode.MINIMAL, CloudRenderMode.OFF, false, GraphicsMode.FAST),
    LOW_END(7, 5, 0.75, ParticlesMode.MINIMAL, CloudRenderMode.OFF, false, GraphicsMode.FAST),
    BALANCED(10, 8, 1.0, ParticlesMode.DECREASED, CloudRenderMode.FAST, true, GraphicsMode.FANCY),
    HIGH_FPS(10, 6, 0.75, ParticlesMode.DECREASED, CloudRenderMode.OFF, false, GraphicsMode.FAST),
    EXTREME_FPS(6, 5, 0.5, ParticlesMode.MINIMAL, CloudRenderMode.OFF, false, GraphicsMode.FAST),
    SHADER(8, 5, 0.75, ParticlesMode.DECREASED, CloudRenderMode.OFF, false, GraphicsMode.FANCY);

    private final Snapshot values;

    Preset(int view, int sim, double entity, ParticlesMode particles, CloudRenderMode clouds,
           boolean shadows, GraphicsMode graphics) {
        // 260 = sınırsız FPS
        values = new Snapshot(view, sim, entity, particles, clouds, shadows, graphics, 260, false);
    }

    public Snapshot values() {
        return values;
    }
}
