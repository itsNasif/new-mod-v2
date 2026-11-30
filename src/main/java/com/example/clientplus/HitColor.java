package com.example.clientplus;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

import java.lang.reflect.Field;

/**
 * Changes the colour of the "damage flash" on hurt entities by rewriting the hurt rows
 * of the vanilla overlay texture. No mixins needed.
 */
public class HitColor {
    private static final int VANILLA = -1291845632; // 0xB2FF0000 (ABGR)
    private static int applied = VANILLA;
    private static Field texField;
    private static boolean failed = false;

    public static void apply() {
        if (failed) return;
        int target = Config.HIT_COLOR_ENABLED.get() ? Config.HIT_COLOR.abgr() : VANILLA;
        if (target == applied) return;
        try {
            OverlayTexture ot = Minecraft.getInstance().gameRenderer.overlayTexture();
            if (texField == null) {
                for (Field f : OverlayTexture.class.getDeclaredFields()) {
                    if (f.getType() == DynamicTexture.class) {
                        f.setAccessible(true);
                        texField = f;
                        break;
                    }
                }
            }
            if (texField == null) { failed = true; return; }
            DynamicTexture tex = (DynamicTexture) texField.get(ot);
            NativeImage img = tex.getPixels();
            if (img == null) return;
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 16; x++) {
                    img.setPixelRGBA(x, y, target);
                }
            }
            tex.upload();
            applied = target;
        } catch (Throwable t) {
            failed = true;
            t.printStackTrace();
        }
    }
}
