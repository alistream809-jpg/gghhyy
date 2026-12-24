package dev.ultrafps;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.function.Supplier;

public final class PanelScreen extends Screen {
    private int index;

    public PanelScreen() {
        super(Text.literal("Ultra FPS Engine"));
    }

    @Override
    protected void init() {
        index = 0;
        Config c = UltraFps.config;
        for (Preset p : Preset.values()) {
            button(() -> (c.preset.equals(p.name()) ? "> " : "") + p.name(), () -> UltraFps.applyPreset(client, p));
        }
        button(() -> "Orijinal ayarlara dön", () -> UltraFps.restoreOriginal(client));
        button(() -> "FPS dengeleyici: " + onOff(c.stabilizer), () -> {
            c.stabilizer = !c.stabilizer;
            if (!c.stabilizer) UltraFps.stabilizer.restoreAll();
        });
        button(() -> "Hedef FPS: " + c.targetFps, () -> c.targetFps = switch (c.targetFps) {
            case 30 -> 60;
            case 60 -> 120;
            case 120 -> 144;
            case 144 -> 240;
            default -> 30;
        });
        button(() -> "Arka planda FPS sınırı: " + onOff(c.backgroundLimit), () -> c.backgroundLimit = !c.backgroundLimit);
        button(() -> "VSync: " + onOff(client.options.getEnableVsync().getValue()), () -> {
            var v = client.options.getEnableVsync();
            v.setValue(!v.getValue());
            client.options.write();
        });
        button(() -> "FPS göstergesi: " + onOff(c.hud), () -> c.hud = !c.hud);
        button(() -> "RAM: " + onOff(c.ram), () -> c.ram = !c.ram);
        button(() -> "CPU: " + onOff(c.cpu), () -> c.cpu = !c.cpu);
        button(() -> "Ping: " + onOff(c.ping), () -> c.ping = !c.ping);
        button(() -> "Chunk: " + onOff(c.chunks), () -> c.chunks = !c.chunks);
        button(() -> "Konum: " + new String[]{"Üst orta", "Sol üst", "Sağ üst"}[c.hudPosition % 3],
                () -> c.hudPosition = (c.hudPosition + 1) % 3);
        button(() -> "Boyut: " + c.hudScale, () -> c.hudScale = c.hudScale >= 1.5f ? 0.75f : c.hudScale + 0.25f);
        button(() -> "Saydamlık: %" + c.hudOpacity, () -> c.hudOpacity = (c.hudOpacity + 25) % 125);
    }

    private static String onOff(boolean value) {
        return value ? "Açık" : "Kapalı";
    }

    private void button(Supplier<String> label, Runnable action) {
        int x = width / 2 - 155 + (index % 2) * 160;
        int y = 28 + (index / 2) * 18;
        index++;
        addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
            action.run();
            UltraFps.config.save();
            clearAndInit();
        }).dimensions(x, y, 150, 16).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, UltraFps.hardware, width / 2, 18, 0xFFAAAAAA);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
