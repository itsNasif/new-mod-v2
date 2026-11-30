package com.example.clientplus;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

public class SettingsScreen extends Screen {
    private static final String[] PAGES = {"Modules", "Hitbox", "Block", "Hit Color"};
    private static int page = 0;

    private record Swatch(int x, int y, int w, int h, ColorCfg c, String title) {}
    private final List<Swatch> swatches = new ArrayList<>();

    public SettingsScreen() {
        super(Component.literal("Client Plus"));
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        Config.SPEC.save();
        super.onClose();
    }

    // ---------- helpers ----------

    private void toggle(int x, int y, int w, String label, ForgeConfigSpec.BooleanValue v) {
        addRenderableWidget(Button.builder(
                Component.literal(label + ": " + (v.get() ? "ON" : "OFF")),
                btn -> {
                    v.set(!v.get());
                    btn.setMessage(Component.literal(label + ": " + (v.get() ? "ON" : "OFF")));
                }).bounds(x, y, w, 20).build());
    }

    private void slider(int x, int y, int w, String label, ForgeConfigSpec.IntValue v, int min, int max,
                        java.util.function.IntFunction<String> fmt) {
        addRenderableWidget(new IntSlider(x, y, w, 20, label, v, min, max, fmt));
    }

    /** Swatch + Red/Green/Blue/Opacity sliders. */
    private void colorColumn(int x, int y, int w, String title, ColorCfg c) {
        swatches.add(new Swatch(x, y, w, 10, c, title));
        int sy = y + 14;
        slider(x, sy, w, "Red", c.r, 0, 255, String::valueOf);
        slider(x, sy + 22, w, "Green", c.g, 0, 255, String::valueOf);
        slider(x, sy + 44, w, "Blue", c.b, 0, 255, String::valueOf);
        slider(x, sy + 66, w, "Opacity", c.a, 0, 255, v -> Math.round(v * 100f / 255f) + "%");
    }

    // ---------- layout ----------

    @Override
    protected void init() {
        swatches.clear();
        int cx = width / 2;

        int tabW = 80;
        int total = PAGES.length * (tabW + 4) - 4;
        int tx = (width - total) / 2;
        for (int i = 0; i < PAGES.length; i++) {
            final int idx = i;
            addRenderableWidget(Button.builder(
                    Component.literal((i == page ? "> " : "") + PAGES[i]),
                    b -> { page = idx; rebuildWidgets(); })
                    .bounds(tx + i * (tabW + 4), 8, tabW, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(cx - 50, height - 26, 100, 20).build());

        int c1 = cx - 155, c2 = cx + 5, cw = 150;

        switch (page) {
            case 0 -> {
                toggle(c1, 36, cw, "HUD", Config.HUD_ENABLED);
                toggle(c2, 36, cw, "FPS", Config.FPS);
                toggle(c1, 60, cw, "CPS", Config.CPS);
                toggle(c2, 60, cw, "Coordinates", Config.COORDS);
                toggle(c1, 84, cw, "Ping", Config.PING);
                toggle(c2, 84, cw, "Combo", Config.COMBO);
                toggle(c1, 108, cw, "Reach Display", Config.REACH);
                toggle(c2, 108, cw, "Armor Status", Config.ARMOR);
                toggle(c1, 132, cw, "Potion Effects", Config.POTIONS);
                toggle(c2, 132, cw, "Keystrokes", Config.KEYSTROKES);
                slider(c1, 164, cw, "HUD Scale", Config.HUD_SCALE, 50, 200, v -> v + "%");
                slider(c2, 164, cw, "HUD X", Config.HUD_X, 0, 1000, String::valueOf);
                slider(c1, 188, cw, "HUD Y", Config.HUD_Y, 0, 1000, String::valueOf);
            }
            case 1 -> {
                toggle(c1, 36, cw, "Hitboxes", Config.HITBOX);
                toggle(c2, 36, cw, "Players only", Config.HITBOX_PLAYERS_ONLY);
                slider(c1, 60, 310, "In-reach distance", Config.HITBOX_REACH, 25, 60,
                        v -> String.format("%.1f blocks", v / 10.0));
                int w = 104, gap = 6;
                int sx = (width - (3 * w + 2 * gap)) / 2;
                colorColumn(sx, 100, w, "Normal", Config.HB_NORMAL);
                colorColumn(sx + w + gap, 100, w, "In reach", Config.HB_REACH);
                colorColumn(sx + 2 * (w + gap), 100, w, "Aimed at", Config.HB_AIMED);
            }
            case 2 -> {
                toggle(c1, 36, cw, "Block Outline", Config.BLOCK_OUTLINE);
                toggle(c2, 36, cw, "Block Overlay", Config.BLOCK_FILL);
                colorColumn(c1, 66, cw, "Outline color", Config.OUTLINE);
                colorColumn(c2, 66, cw, "Overlay color", Config.FILL);
            }
            case 3 -> {
                toggle(cx - 75, 36, 150, "Hit Color", Config.HIT_COLOR_ENABLED);
                colorColumn(cx - 75, 66, 150, "Hurt flash color", Config.HIT_COLOR);
            }
        }
    }

    // ---------- render ----------

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x77000000);
        super.render(g, mx, my, pt);

        for (Swatch s : swatches) {
            g.drawString(font, s.title(), s.x(), s.y() - 10, 0xFFFFFF, true);
            g.fill(s.x() - 1, s.y() - 1, s.x() + s.w() + 1, s.y() + s.h() + 1, 0xFFFFFFFF);
            g.fill(s.x(), s.y(), s.x() + s.w(), s.y() + s.h(), 0xFF333333);
            g.fill(s.x(), s.y(), s.x() + s.w(), s.y() + s.h(), s.c().argb());
        }

        if (page == 1) {
            g.drawCenteredString(font, "Hitbox turns orange when a player is in reach, red when you aim at them.",
                    width / 2, 84, 0xAAAAAA);
        } else if (page == 2) {
            g.drawCenteredString(font, "Hotkeys: [ and ] lower / raise the block overlay opacity.",
                    width / 2, height - 40, 0xAAAAAA);
        } else if (page == 3) {
            g.drawCenteredString(font, "Changes the colour of the damage flash on hurt players and mobs.",
                    width / 2, height - 40, 0xAAAAAA);
        }
    }
}
