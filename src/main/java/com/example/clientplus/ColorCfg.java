package com.example.clientplus;

import net.minecraftforge.common.ForgeConfigSpec;

/** An RGBA color stored in the config as four 0-255 ints. */
public class ColorCfg {
    public final ForgeConfigSpec.IntValue r, g, b, a;

    public ColorCfg(ForgeConfigSpec.Builder bld, String name, int r, int g, int b, int a) {
        bld.push(name);
        this.r = bld.defineInRange("red", r, 0, 255);
        this.g = bld.defineInRange("green", g, 0, 255);
        this.b = bld.defineInRange("blue", b, 0, 255);
        this.a = bld.defineInRange("opacity", a, 0, 255);
        bld.pop();
    }

    public float fr() { return r.get() / 255f; }
    public float fg() { return g.get() / 255f; }
    public float fb() { return b.get() / 255f; }
    public float fa() { return a.get() / 255f; }

    public int argb() { return (a.get() << 24) | (r.get() << 16) | (g.get() << 8) | b.get(); }
    public int abgr() { return (a.get() << 24) | (b.get() << 16) | (g.get() << 8) | r.get(); }
}
