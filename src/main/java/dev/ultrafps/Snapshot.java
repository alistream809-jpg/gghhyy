package dev.ultrafps;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

/** Bir grafik ayarı kümesi. */
public record Snapshot(int view, int simulation, double entity, ParticlesMode particles,
                       CloudRenderMode clouds, boolean entityShadows, GraphicsMode graphics,
                       int maxFps, boolean vsync) {

    public static Snapshot capture(GameOptions o) {
        return new Snapshot(o.getViewDistance().getValue(), o.getSimulationDistance().getValue(),
                o.getEntityDistanceScaling().getValue(), o.getParticles().getValue(),
                o.getCloudRenderMode().getValue(), o.getEntityShadows().getValue(),
                o.getGraphicsMode().getValue(), o.getMaxFps().getValue(), o.getEnableVsync().getValue());
    }

    public void apply(MinecraftClient client) {
        GameOptions o = client.options;
        boolean reload = o.getGraphicsMode().getValue() != graphics;
        o.getViewDistance().setValue(view);
        o.getSimulationDistance().setValue(simulation);
        o.getEntityDistanceScaling().setValue(entity);
        o.getParticles().setValue(particles);
        o.getCloudRenderMode().setValue(clouds);
        o.getEntityShadows().setValue(entityShadows);
        o.getGraphicsMode().setValue(graphics);
        o.getMaxFps().setValue(maxFps);
        o.getEnableVsync().setValue(vsync);
        o.write();
        if (reload && client.world != null) client.worldRenderer.reload();
    }
}
