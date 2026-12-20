package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The parted sky of the falling-sky attack. A lid of dark, turning cloud closes over the arena and
 * is torn open above the Goddess; all of it is painted by one fragment shader
 * ({@code shaders/core/sky_rift}) on a single sheet hung over her, and the meteors come down through
 * the gap. The fog takes on the colour of what is behind the cloud while it lasts.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SkyRift {
    /** Half the width of the sheet in blocks; the shader's SHEET constant is twice this. */
    private static final float HALF = 260.0F;
    /** Action ticks at which the lid, having closed, is torn. */
    private static final int OPEN_FROM = 34;

    /** Set by {@link ClientSetup} once the shader has loaded. */
    @Nullable
    static ShaderInstance shader;

    private static Vec3 center = Vec3.ZERO;
    private static float storm;
    private static float lastStorm;
    private static float open;
    private static float lastOpen;
    private static int ticks;
    private static boolean seen;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            storm = lastStorm = open = lastOpen = 0.0F;
            seen = false;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        GoddessOfDeath caster = null;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof GoddessOfDeath goddess &&goddess.isAlive()
                    && (goddess.getAction() == GoddessAction.FALLING_SKY || goddess.getAction() == GoddessAction.ETERNITY)) {
                caster = goddess;
                break;
            }
        }
        // It lasts exactly as long as the action does on the server, however the two clocks drift apart.
        boolean closing = caster == null;
        if (caster != null && !seen) {
            // She starts on the ground and rises; the sheet stays where she started.
            center = caster.position();
        }
        seen = caster != null;
        lastStorm = storm;
        lastOpen = open;
        storm += ((closing ? 0.0F : 1.0F) - storm) * (closing ? 0.06F : 0.09F);
        open += ((!closing && caster.clientActionTicks() >= OPEN_FROM ? 1.0F : 0.0F) - open) * 0.07F;
        if (storm < 0.004F) {
            storm = 0.0F;
        }
        ticks++;
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        ShaderInstance sky = shader;
        // After the weather, so that it lies over the game's own clouds, which hang above it.
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER || sky == null || (storm <= 0.0F && lastStorm <= 0.0F)) {
            return;
        }
        if (SkyEye.covers()) {
            // From the fifth phase on the sky is torn already: the stones come out of that wound, not out of a second one.
            return;
        }
        float partialTick = event.getPartialTick();
        Vec3 camera = event.getCamera().getPosition();
        // At this stage the game has already put the camera's turn into the model-view matrix the shader is
        // given; the stack the event carries holds the same turn again, so the sheet gets one of its own.
        PoseStack pose = new PoseStack();
        pose.translate(center.x - camera.x, center.y + GoddessOfDeath.SKY_CEILING - camera.y, center.z - camera.z);
        Matrix4f matrix = pose.last().pose();

        sky.safeGetUniform("Time").set((ticks + partialTick) / 20.0F);
        sky.safeGetUniform("Storm").set(Mth.lerp(partialTick, lastStorm, storm));
        sky.safeGetUniform("Open").set(Mth.lerp(partialTick, lastOpen, open));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(() -> sky);
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.vertex(matrix, -HALF, 0.0F, -HALF).uv(0.0F, 0.0F).endVertex();
        builder.vertex(matrix, -HALF, 0.0F, HALF).uv(0.0F, 1.0F).endVertex();
        builder.vertex(matrix, HALF, 0.0F, HALF).uv(1.0F, 1.0F).endVertex();
        builder.vertex(matrix, HALF, 0.0F, -HALF).uv(1.0F, 0.0F).endVertex();
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float amount = Mth.lerp((float) event.getPartialTick(), lastStorm, storm) * 0.7F;
        if (amount <= 0.0F || SkyEye.covers()) {
            return;
        }
        float glow = Mth.lerp((float) event.getPartialTick(), lastOpen, open);
        event.setRed(Mth.lerp(amount, event.getRed(), 0.07F + 0.2F * glow));
        event.setGreen(Mth.lerp(amount, event.getGreen(), 0.02F));
        event.setBlue(Mth.lerp(amount, event.getBlue(), 0.03F));
    }

    private SkyRift() {
    }
}
