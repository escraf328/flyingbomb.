package com.example.flyingbomb.client;

import com.example.flyingbomb.FlyingBombMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

/**
 * Textura de la bomba dibujada por código (64x32), así no hace falta subir ningún .png.
 * Cuerpo negro, mecha con chispa naranja y alas grises con borde en forma de plumas.
 */
public final class FlyingBombTexture {

    private static ResourceLocation location;

    private FlyingBombTexture() {
    }

    public static ResourceLocation get() {
        TextureManager manager = Minecraft.getInstance().getTextureManager();
        if (location == null || manager.getTexture(location, null) == null) {
            NativeImage image = new NativeImage(NativeImage.Format.RGBA, 64, 32, true);
            paint(image);
            location = manager.register(FlyingBombMod.MODID + "_flying_bomb", new DynamicTexture(image));
        }
        return location;
    }

    // '.' = transparente, 'W' = claro, 'g' = medio, 'd' = oscuro
    private static final String[] WING = {
            "..ggg...",
            ".gWWWgg.",
            "gWWWWWWg",
            "gWWWWWWg",
            "gWWWWWWd",
            ".gWWgWgd",
            "..gd.gd.",
            "........"
    };

    private static void paint(NativeImage img) {
        int body = rgba(24, 24, 28, 255);
        int shadow = rgba(10, 10, 12, 255);
        int shine = rgba(80, 80, 94, 255);

        // ----- Cuerpo (0,0)-(32,16) -----
        fill(img, 0, 0, 32, 16, body);
        fill(img, 0, 14, 32, 16, shadow);        // sombra abajo en los lados
        fill(img, 10, 10, 13, 11, shine);        // brillo en la cara frontal
        fill(img, 10, 11, 11, 13, shine);
        fill(img, 18, 10, 20, 11, shine);        // brillo en el lado
        fill(img, 9, 1, 12, 2, shine);           // brillo arriba
        fill(img, 9, 2, 10, 3, shine);

        // ----- Mecha (0,16)-(8,22) -----
        fill(img, 0, 16, 8, 22, rgba(92, 70, 48, 255));
        fill(img, 0, 19, 8, 20, rgba(60, 45, 30, 255));
        fill(img, 4, 16, 6, 18, rgba(40, 30, 20, 255));
        fill(img, 2, 16, 4, 18, rgba(255, 150, 30, 255));   // chispa
        setPixel(img, 2, 16, rgba(255, 225, 90, 255));

        // ----- Alas (32,0)-(50,9) -----
        fill(img, 32, 0, 50, 9, rgba(170, 170, 180, 255));
        drawWing(img, 33, 1, false);
        drawWing(img, 42, 1, true);
    }

    private static void drawWing(NativeImage img, int x0, int y0, boolean reverse) {
        for (int r = 0; r < 8; r++) {
            String row = WING[r];
            for (int c = 0; c < 8; c++) {
                char ch = row.charAt(reverse ? 7 - c : c);
                int color;
                switch (ch) {
                    case 'W' -> color = rgba(228, 228, 234, 255);
                    case 'g' -> color = rgba(170, 170, 180, 255);
                    case 'd' -> color = rgba(115, 115, 128, 255);
                    default -> color = rgba(0, 0, 0, 0);
                }
                setPixel(img, x0 + c, y0 + r, color);
            }
        }
    }

    private static int rgba(int r, int g, int b, int a) {
        return (a << 24) | (b << 16) | (g << 8) | r;   // formato ABGR de NativeImage
    }

    private static void setPixel(NativeImage img, int x, int y, int color) {
        img.setPixelRGBA(x, y, color);
    }

    private static void fill(NativeImage img, int x0, int y0, int x1, int y1, int color) {
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
                img.setPixelRGBA(x, y, color);
            }
        }
    }
}
