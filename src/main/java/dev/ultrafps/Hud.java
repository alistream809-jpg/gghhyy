package dev.ultrafps;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class Hud {
    private Hud() {}

    public static void draw(DrawContext context, Config c, Stats stats) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!c.hud || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) return;

        int fps = client.getCurrentFps();
        int color = fps >= c.targetFps ? 0xFF55FF55 : fps >= c.targetFps / 2 ? 0xFFFFFF55 : 0xFFFF5555;
        StringBuilder text = new StringBuilder(String.format("FPS %d | Ort %.0f | %%1 %.0f",
                fps, stats.average, stats.onePercentLow));
        if (c.ram) {
            Runtime r = Runtime.getRuntime();
            text.append(String.format(" | RAM %d/%d MB",
                    (r.totalMemory() - r.freeMemory()) >> 20, r.maxMemory() >> 20));
        }
        if (c.cpu && stats.cpu >= 0) text.append(String.format(" | CPU %.0f%%", stats.cpu));
        if (c.ping && client.getNetworkHandler() != null && client.player != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) text.append(" | Ping ").append(entry.getLatency()).append(" ms");
        }
        if (c.chunks && client.world != null) {
            text.append(" | Chunk ").append(client.worldRenderer.getCompletedChunkCount());
        }

        String line = text.toString();
        int width = client.textRenderer.getWidth(line) + 8;
        int screen = (int) (context.getScaledWindowWidth() / c.hudScale);
        int x = switch (c.hudPosition) {
            case 1 -> 2;
            case 2 -> screen - width - 2;
            default -> (screen - width) / 2;
        };
        var matrices = context.getMatrices();
        matrices.push();
        matrices.scale(c.hudScale, c.hudScale, 1);
        context.fill(x, 2, x + width, 15, (c.hudOpacity * 255 / 100) << 24);
        context.drawTextWithShadow(client.textRenderer, line, x + 4, 5, color);
        matrices.pop();
    }
}
