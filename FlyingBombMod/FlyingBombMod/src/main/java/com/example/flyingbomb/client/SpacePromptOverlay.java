package com.example.flyingbomb.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/**
 * Dibuja en pantalla una tecla "ESPACIO" que parpadea mientras tienes una bomba encima.
 * Al pulsar espacio la tecla se hunde un momento. No muestra cuántas pulsaciones faltan.
 */
public class SpacePromptOverlay implements IGuiOverlay {

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!ClientInputHandler.hasBomb(mc.player)) return;

        Font font = mc.font;
        int w = 110;
        int h = 26;
        int x = (width - w) / 2;
        int y = height / 2 + 34;

        boolean pressed = ClientInputHandler.keyFlash > 0;
        boolean blink = (mc.player.tickCount / 3) % 2 == 0;

        int border = blink ? 0xFFFFD83A : 0xFFFFFFFF;
        int face = pressed ? 0xFF1E1E1E : 0xFF3F3F3F;
        int offset = pressed ? 3 : 0;

        // base de la tecla (sombra)
        g.fill(x, y + 3, x + w, y + h + 3, 0xFF0A0A0A);
        // tecla
        g.fill(x, y + offset, x + w, y + h + offset, border);
        g.fill(x + 2, y + offset + 2, x + w - 2, y + h + offset - 2, face);
        g.drawCenteredString(font, "ESPACIO", x + w / 2, y + offset + (h - 8) / 2, 0xFFFFFF);

        // aviso encima
        g.drawCenteredString(font, "¡PRESIONA!", width / 2, y - 14, blink ? 0xFF5555 : 0xFFFFFF);
    }
}
