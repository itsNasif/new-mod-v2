package com.example.clientplus;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.lwjgl.glfw.GLFW;

@Mod(ClientPlus.MODID)
public class ClientPlus {
    public static final String MODID = "clientplus";
    private static final String CAT = "key.categories.clientplus";

    public static final KeyMapping OPEN_MENU = new KeyMapping("key.clientplus.open_menu",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CAT);
    public static final KeyMapping TOGGLE_HUD = new KeyMapping("key.clientplus.toggle_hud",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, CAT);
    public static final KeyMapping TOGGLE_HITBOX = new KeyMapping("key.clientplus.toggle_hitbox",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, CAT);
    public static final KeyMapping OPACITY_UP = new KeyMapping("key.clientplus.opacity_up",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, CAT);
    public static final KeyMapping OPACITY_DOWN = new KeyMapping("key.clientplus.opacity_down",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_BRACKET, CAT);

    public ClientPlus() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModEvents {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent e) {
            e.register(OPEN_MENU);
            e.register(TOGGLE_HUD);
            e.register(TOGGLE_HITBOX);
            e.register(OPACITY_UP);
            e.register(OPACITY_DOWN);
        }
    }
}
