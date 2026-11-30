package com.example.clientplus;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED, FPS, CPS, COORDS, PING, ARMOR,
            POTIONS, KEYSTROKES, COMBO, REACH,
            HITBOX, HITBOX_PLAYERS_ONLY, BLOCK_OUTLINE, BLOCK_FILL, HIT_COLOR_ENABLED;
    public static final ForgeConfigSpec.IntValue HUD_SCALE, HUD_X, HUD_Y, HITBOX_REACH;
    public static final ColorCfg HB_NORMAL, HB_REACH, HB_AIMED, OUTLINE, FILL, HIT_COLOR;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.push("hud");
        HUD_ENABLED = b.define("enabled", true);
        HUD_SCALE = b.defineInRange("scalePercent", 100, 50, 200);
        HUD_X = b.defineInRange("x", 4, 0, 1000);
        HUD_Y = b.defineInRange("y", 4, 0, 1000);
        FPS = b.define("fps", true);
        CPS = b.define("cps", true);
        COORDS = b.define("coordinates", true);
        PING = b.define("ping", true);
        ARMOR = b.define("armorStatus", true);
        POTIONS = b.define("potionEffects", true);
        KEYSTROKES = b.define("keystrokes", true);
        COMBO = b.define("comboCounter", true);
        REACH = b.define("reachDisplay", true);
        b.pop();

        b.push("hitbox");
        HITBOX = b.define("enabled", false);
        HITBOX_PLAYERS_ONLY = b.define("playersOnly", true);
        // distance in tenths of a block (30 = 3.0 blocks)
        HITBOX_REACH = b.defineInRange("reachTenths", 30, 25, 60);
        HB_NORMAL = new ColorCfg(b, "normalColor", 255, 255, 255, 255);
        HB_REACH = new ColorCfg(b, "inReachColor", 255, 170, 0, 255);
        HB_AIMED = new ColorCfg(b, "aimedColor", 255, 0, 0, 255);
        b.pop();

        b.push("block");
        BLOCK_OUTLINE = b.define("outlineEnabled", true);
        OUTLINE = new ColorCfg(b, "outlineColor", 0, 200, 255, 204);
        BLOCK_FILL = b.define("overlayEnabled", true);
        FILL = new ColorCfg(b, "overlayColor", 0, 200, 255, 60);
        b.pop();

        b.push("hitColor");
        HIT_COLOR_ENABLED = b.define("enabled", false);
        HIT_COLOR = new ColorCfg(b, "color", 255, 0, 0, 178);
        b.pop();

        SPEC = b.build();
    }
}
