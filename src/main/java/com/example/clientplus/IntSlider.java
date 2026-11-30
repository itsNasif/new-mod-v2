package com.example.clientplus;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.function.IntFunction;

public class IntSlider extends AbstractSliderButton {
    private final String label;
    private final ForgeConfigSpec.IntValue cfg;
    private final int min, max;
    private final IntFunction<String> fmt;

    public IntSlider(int x, int y, int w, int h, String label, ForgeConfigSpec.IntValue cfg,
                     int min, int max, IntFunction<String> fmt) {
        super(x, y, w, h, Component.empty(), (double) (cfg.get() - min) / (max - min));
        this.label = label;
        this.cfg = cfg;
        this.min = min;
        this.max = max;
        this.fmt = fmt;
        updateMessage();
    }

    private int current() {
        return min + (int) Math.round(this.value * (max - min));
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.literal(label + ": " + fmt.apply(current())));
    }

    @Override
    protected void applyValue() {
        cfg.set(current());
    }
}
