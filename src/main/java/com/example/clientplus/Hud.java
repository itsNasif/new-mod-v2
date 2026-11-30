package com.example.clientplus;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

@Mod.EventBusSubscriber(modid = ClientPlus.MODID, value = Dist.CLIENT)
public class Hud {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();
    private static int combo = 0, prevHurt = 0, frames = 0, fps = 0;
    private static long lastFpsTime = 0, lastHitTime = 0;
    private static double lastReach = -1;

    // ---------- input / tick ----------

    @SubscribeEvent
    public static void onMouse(InputEvent.MouseButton.Pre e) {
        if (e.getAction() != GLFW.GLFW_PRESS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.player == null) return;
        long now = System.currentTimeMillis();
        if (e.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            LEFT.add(now);
            if (mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity) {
                lastReach = ehr.getLocation().distanceTo(mc.player.getEyePosition());
                combo++;
                lastHitTime = now;
            }
        } else if (e.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            RIGHT.add(now);
        }
    }

    private static void adjustOverlayOpacity(Minecraft mc, int delta) {
        int v = Mth.clamp(Config.FILL.a.get() + delta, 0, 255);
        Config.FILL.a.set(v);
        Config.SPEC.save();
        if (mc.player != null) {
            mc.player.displayClientMessage(
                    Component.literal("Block overlay opacity: " + Math.round(v * 100f / 255f) + "%"), true);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();

        HitColor.apply();

        while (ClientPlus.OPEN_MENU.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new SettingsScreen());
        }
        while (ClientPlus.TOGGLE_HUD.consumeClick()) {
            Config.HUD_ENABLED.set(!Config.HUD_ENABLED.get());
            Config.SPEC.save();
        }
        while (ClientPlus.TOGGLE_HITBOX.consumeClick()) {
            Config.HITBOX.set(!Config.HITBOX.get());
            Config.SPEC.save();
        }
        while (ClientPlus.OPACITY_UP.consumeClick()) adjustOverlayOpacity(mc, 15);
        while (ClientPlus.OPACITY_DOWN.consumeClick()) adjustOverlayOpacity(mc, -15);

        if (mc.player == null) return;
        // reset combo when you get hurt, or after 3s without a hit
        if (mc.player.hurtTime > prevHurt) combo = 0;
        prevHurt = mc.player.hurtTime;
        if (combo > 0 && System.currentTimeMillis() - lastHitTime > 3000) combo = 0;
    }

    // ---------- HUD ----------

    private static int cps(Deque<Long> q) {
        long now = System.currentTimeMillis();
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
        return q.size();
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post e) {
        long now = System.currentTimeMillis();
        frames++;
        if (now - lastFpsTime >= 1000) { fps = frames; frames = 0; lastFpsTime = now; }

        if (!Config.HUD_ENABLED.get()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.getDebugOverlay().showDebugScreen()) return;

        GuiGraphics g = e.getGuiGraphics();
        Font f = mc.font;
        float s = Config.HUD_SCALE.get() / 100f;
        int sw = (int) (e.getWindow().getGuiScaledWidth() / s);
        int sh = (int) (e.getWindow().getGuiScaledHeight() / s);

        g.pose().pushPose();
        g.pose().scale(s, s, 1f);

        List<String> lines = new ArrayList<>();
        if (Config.FPS.get()) lines.add("FPS: " + fps);
        if (Config.CPS.get()) lines.add("CPS: " + cps(LEFT) + " | " + cps(RIGHT));
        if (Config.COORDS.get()) lines.add(String.format("XYZ: %.1f / %.1f / %.1f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        if (Config.PING.get() && mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) lines.add("Ping: " + info.getLatency() + " ms");
        }
        if (Config.COMBO.get()) lines.add("Combo: " + combo);
        if (Config.REACH.get()) lines.add("Reach: " + (lastReach < 0 ? "-" : String.format("%.2f", lastReach)));

        int x = Config.HUD_X.get(), y = Config.HUD_Y.get();
        for (String line : lines) {
            g.drawString(f, line, x, y, 0xFFFFFF, true);
            y += 10;
        }

        if (Config.KEYSTROKES.get()) drawKeystrokes(g, f, mc, 6, sh - 90);

        int ry = 40;
        if (Config.ARMOR.get()) {
            for (int i = 3; i >= 0; i--) {
                ItemStack st = mc.player.getInventory().armor.get(i);
                if (st.isEmpty()) continue;
                g.renderItem(st, sw - 20, ry);
                g.renderItemDecorations(f, st, sw - 20, ry);
                if (st.isDamageableItem()) {
                    String d = String.valueOf(st.getMaxDamage() - st.getDamageValue());
                    g.drawString(f, d, sw - 24 - f.width(d), ry + 4, 0xFFFFFF, true);
                }
                ry += 18;
            }
            ry += 6;
        }

        if (Config.POTIONS.get()) {
            for (MobEffectInstance inst : mc.player.getActiveEffects()) {
                String name = inst.getEffect().getDisplayName().getString();
                if (inst.getAmplifier() > 0) name += " " + (inst.getAmplifier() + 1);
                String t = name + " " + MobEffectUtil.formatDuration(inst, 1.0f, 1.0f).getString();
                g.drawString(f, t, sw - 4 - f.width(t), ry, 0xFFFFFF, true);
                ry += 10;
            }
        }

        g.pose().popPose();
    }

    private static void box(GuiGraphics g, Font f, int x, int y, int w, int h, String label, boolean down) {
        g.fill(x, y, x + w, y + h, down ? 0x99FFFFFF : 0x99000000);
        g.drawCenteredString(f, label, x + w / 2, y + (h - 8) / 2, down ? 0x000000 : 0xFFFFFF);
    }

    private static void drawKeystrokes(GuiGraphics g, Font f, Minecraft mc, int x, int y) {
        var o = mc.options;
        box(g, f, x + 24, y, 22, 22, "W", o.keyUp.isDown());
        box(g, f, x, y + 24, 22, 22, "A", o.keyLeft.isDown());
        box(g, f, x + 24, y + 24, 22, 22, "S", o.keyDown.isDown());
        box(g, f, x + 48, y + 24, 22, 22, "D", o.keyRight.isDown());
        box(g, f, x, y + 48, 34, 22, "LMB " + cps(LEFT), o.keyAttack.isDown());
        box(g, f, x + 36, y + 48, 34, 22, "RMB " + cps(RIGHT), o.keyUse.isDown());
        box(g, f, x, y + 72, 70, 14, "SPACE", o.keyJump.isDown());
    }

    // ---------- custom hitboxes (colour changes when in reach / aimed at) ----------

    private static double distToBox(Vec3 p, AABB b) {
        double dx = Math.max(Math.max(b.minX - p.x, 0), p.x - b.maxX);
        double dy = Math.max(Math.max(b.minY - p.y, 0), p.y - b.maxY);
        double dz = Math.max(Math.max(b.minZ - p.z, 0), p.z - b.maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    @SubscribeEvent
    public static void onLevelStage(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        if (!Config.HITBOX.get()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        mc.getEntityRenderDispatcher().setRenderHitBoxes(false); // we draw our own

        PoseStack ps = e.getPoseStack();
        Vec3 cam = e.getCamera().getPosition();
        float pt = e.getPartialTick();
        Vec3 eye = mc.player.getEyePosition(pt);
        double reach = Config.HITBOX_REACH.get() / 10.0;
        Entity target = mc.crosshairPickEntity;
        boolean playersOnly = Config.HITBOX_PLAYERS_ONLY.get();

        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.lines());

        for (Entity ent : mc.level.entitiesForRendering()) {
            if (ent == mc.player && mc.options.getCameraType().isFirstPerson()) continue;
            if (playersOnly && !(ent instanceof Player)) continue;

            double ix = Mth.lerp(pt, ent.xOld, ent.getX()) - ent.getX();
            double iy = Mth.lerp(pt, ent.yOld, ent.getY()) - ent.getY();
            double iz = Mth.lerp(pt, ent.zOld, ent.getZ()) - ent.getZ();
            AABB bb = ent.getBoundingBox().move(ix, iy, iz);

            double dist = distToBox(eye, bb);
            if (dist > 96) continue;

            ColorCfg c = Config.HB_NORMAL;
            if (ent != mc.player && dist <= reach) {
                c = (ent == target) ? Config.HB_AIMED : Config.HB_REACH;
            }

            ps.pushPose();
            ps.translate(-cam.x, -cam.y, -cam.z);
            LevelRenderer.renderLineBox(ps, vc, bb, c.fr(), c.fg(), c.fb(), c.fa());
            ps.popPose();
        }
        buf.endBatch(RenderType.lines());
    }

    // ---------- block outline + filled overlay ----------

    @SubscribeEvent
    public static void onBlockHighlight(RenderHighlightEvent.Block e) {
        if (!Config.BLOCK_OUTLINE.get() && !Config.BLOCK_FILL.get()) return;
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) return;

        e.setCanceled(true); // replace vanilla outline with ours
        BlockHitResult hit = e.getTarget();
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || !level.getWorldBorder().isWithinBounds(pos)) return;

        Vec3 cam = e.getCamera().getPosition();
        VoxelShape shape = state.getShape(level, pos, CollisionContext.of(e.getCamera().getEntity()));
        PoseStack ps = e.getPoseStack();
        MultiBufferSource src = e.getMultiBufferSource();
        double ox = pos.getX() - cam.x, oy = pos.getY() - cam.y, oz = pos.getZ() - cam.z;

        if (Config.BLOCK_OUTLINE.get()) {
            VertexConsumer vc = src.getBuffer(RenderType.lines());
            PoseStack.Pose pose = ps.last();
            ColorCfg c = Config.OUTLINE;
            float r = c.fr(), gr = c.fg(), b = c.fb(), a = c.fa();
            shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
                float dx = (float) (x2 - x1), dy = (float) (y2 - y1), dz = (float) (z2 - z1);
                float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
                dx /= len; dy /= len; dz /= len;
                vc.vertex(pose.pose(), (float) (x1 + ox), (float) (y1 + oy), (float) (z1 + oz))
                        .color(r, gr, b, a).normal(pose.normal(), dx, dy, dz).endVertex();
                vc.vertex(pose.pose(), (float) (x2 + ox), (float) (y2 + oy), (float) (z2 + oz))
                        .color(r, gr, b, a).normal(pose.normal(), dx, dy, dz).endVertex();
            });
        }

        if (Config.BLOCK_FILL.get()) {
            ColorCfg c = Config.FILL;
            float r = c.fr(), gr = c.fg(), b = c.fb(), a = c.fa();
            final double eps = 0.002;
            shape.forAllBoxes((x1, y1, z1, x2, y2, z2) ->
                    DebugRenderer.renderFilledBox(ps, src,
                            x1 + ox - eps, y1 + oy - eps, z1 + oz - eps,
                            x2 + ox + eps, y2 + oy + eps, z2 + oz + eps,
                            r, gr, b, a));
        }
    }
}
