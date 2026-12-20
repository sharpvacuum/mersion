package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.DeathMagic;
import com.dentomas.deathgoddess.entity.EyeBeam;
import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.dentomas.deathgoddess.entity.SkyHand;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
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
 * The sky of her fifth phase and after: torn open over the arena, and behind the tear an eye the
 * size of the field. It is all painted by one fragment shader ({@code shaders/core/sky_eye}) on a
 * sheet hung over where she tore it; this class only decides how far the wound and the eye are
 * open, where the eye is looking, and what it is doing, from what the server syncs about her.
 *
 * <p>It looks at the player, mostly. In the Gaze of the Beyond it looks where its gaze falls, and
 * blinks when the ground is about to answer; at her death it watches her go, weeps, and shuts,
 * and the sky closes over it.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SkyEye {
    /** Half the width of the sheet in blocks; the shader's SHEET constant is twice this. */
    private static final float HALF = 260.0F;
    private static final double RANGE = 200.0D;
    /** How far from straight below the eye something has to be for it to have turned all the way towards it. */
    private static final float SIGHT = 34.0F;

    /** Set by {@link ClientSetup} once the shader has loaded. */
    @Nullable
    static ShaderInstance shader;

    private static Vec3 center = Vec3.ZERO;
    private static float turn;
    private static boolean placed;
    @Nullable
    private static ClientLevel seenIn;
    private static int ticks;
    private static int blink;
    private static int nextBlink = 120;

    private static float open;
    private static float lastOpen;
    private static float lid;
    private static float lastLid;
    private static float lookX;
    private static float lookZ;
    private static float lastLookX;
    private static float lastLookZ;
    private static float dilate;
    private static float lastDilate;
    private static float glow;
    private static float lastGlow;
    private static float weep;
    private static float lastWeep;

    /** True while the torn sky is over the arena, so that the plain parted sky of her older attacks is not drawn under it. */
    public static boolean covers() {
        return open > 0.05F;
    }

    /** How far the wound is open, 0 to 1, for whatever else wants to know that there is a sky to come out of. */
    public static float open(float partialTick) {
        return Mth.lerp(partialTick, lastOpen, open);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.level != seenIn) {
            // No world, or another one: whatever sky was torn is not this one.
            seenIn = minecraft.level;
            open = lastOpen = lid = lastLid = glow = lastGlow = weep = lastWeep = 0.0F;
            placed = false;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        ticks++;
        GoddessOfDeath goddess = null;
        double best = RANGE * RANGE;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof GoddessOfDeath each && each.isSundered() && !each.isRemoved()) {
                double distance = each.distanceToSqr(minecraft.player);
                if (distance < best) {
                    best = distance;
                    goddess = each;
                }
            }
        }
        lastOpen = open;
        lastLid = lid;
        lastLookX = lookX;
        lastLookZ = lookZ;
        lastDilate = dilate;
        lastGlow = glow;
        lastWeep = weep;

        float wantOpen = 0.0F;
        float wantLid = 0.0F;
        float wantDilate = 0.25F;
        float wantGlow = 0.0F;
        float wantWeep = 0.0F;
        Vec3 watched = minecraft.player.position();
        float keen = 0.08F;
        if (goddess != null) {
            Vec3 ground = DeathMagic.ground(minecraft.level, goddess.position());
            if (!placed) {
                placed = true;
                center = ground;
                turn = goddess.settledYaw();
                // Torn before this client ever saw her: it does not tear a second time.
                if (goddess.sunderedTicks > 200) {
                    open = lastOpen = 1.0F;
                    lid = lastLid = 1.0F;
                }
            } else if (goddess.isAlive() && goddess.getAction() == GoddessAction.NONE) {
                // The wound stays over her, wherever the fight wanders; it is never seen to move.
                Vec3 drift = ground.subtract(center);
                if (drift.horizontalDistanceSqr() > 20.0D * 20.0D) {
                    center = center.add(drift.x * 0.01D, drift.y * 0.01D, drift.z * 0.01D);
                }
            }
            wantOpen = 1.0F;
            wantLid = goddess.sunderedTicks > 46 ? 1.0F : 0.0F;
            GoddessAction action = goddess.getAction();
            int clock = goddess.clientActionTicks();
            int collapse = goddess.collapseTicks();
            if (!goddess.isAlive()) {
                // It watches her end. When the light has taken her it weeps, once, and shuts; the sky heals after it.
                watched = goddess.position().add(0.0D, 2.0D, 0.0D);
                keen = 0.3F;
                wantDilate = 1.0F;
                if (collapse > 150) {
                    wantWeep = collapse < 300 ? 1.0F : 0.0F;
                    wantGlow = collapse < 300 ? 0.7F : 0.0F;
                }
                if (collapse > 296) {
                    wantLid = 0.0F;
                }
                if (collapse > 312 || !goddess.isEternal() && goddess.dyingTicks > 40) {
                    wantOpen = 0.0F;
                    wantLid = 0.0F;
                }
            } else if (action == GoddessAction.GAZE_OF_THE_BEYOND) {
                wantDilate = 0.0F;
                wantGlow = clock > 24 && clock < 262 ? 1.0F : 0.0F;
                EyeBeam beam = gaze(minecraft);
                if (beam != null) {
                    watched = beam.position();
                    keen = 0.35F;
                }
                // It shuts for an instant each time the ground round its gazes is about to answer, and for good to weep.
                int since = (clock - 100) % 44;
                if (clock >= 100 && clock <= 240 && since >= 0 && since < 5) {
                    wantLid = 0.04F;
                } else if (clock >= 256 && clock < 268) {
                    wantLid = 0.0F;
                } else if (clock >= 268 && clock < 320) {
                    wantWeep = 1.0F;
                    wantDilate = 0.8F;
                    watched = center;
                }
            } else if (action == GoddessAction.STRIKE_OF_LIFE_AND_DEATH) {
                // Wide, to see everything its hands do.
                wantDilate = 0.75F;
                wantGlow = 0.25F;
                SkyHand hand = busiest(minecraft);
                if (hand != null) {
                    watched = hand.position().add(hand.reach(1.0F));
                    keen = 0.2F;
                }
            } else if (action == GoddessAction.PUNISHMENT_OF_THE_FIVE) {
                wantDilate = clock > GoddessOfDeath.SHARD_TORN ? 1.0F : 0.4F;
                watched = clock > GoddessOfDeath.SHARD_TORN ? center : goddess.position();
                keen = 0.15F;
            } else if (action == GoddessAction.SUNDERING) {
                watched = clock < GoddessOfDeath.SUNDER_SNAP - 30 ? goddess.position() : minecraft.player.position();
                wantDilate = clock > GoddessOfDeath.SUNDER_SNAP - 6 && clock < GoddessOfDeath.SUNDER_SNAP + 60 ? 1.0F : 0.2F;
                wantGlow = clock >= GoddessOfDeath.SUNDER_TOTEMS && clock < GoddessOfDeath.SUNDER_TOTEMS + 40 ? 0.8F : 0.0F;
            }
        } else {
            placed = open > 0.01F && placed;
        }
        // An eye blinks, even this one.
        if (blink > 0) {
            blink--;
            wantLid = Math.min(wantLid, 0.05F);
        } else if (--nextBlink <= 0) {
            blink = 4;
            nextBlink = 90 + (int) (Math.random() * 170.0D);
        }

        open += (wantOpen - open) * (wantOpen > open ? 0.035F : 0.03F);
        open = Math.abs(wantOpen - open) < 0.003F ? wantOpen : open;
        // Lids move fast and stop gently.
        lid += (wantLid - lid) * (wantLid < lid ? 0.55F : 0.22F);
        dilate += (wantDilate - dilate) * 0.12F;
        glow += (wantGlow - glow) * 0.1F;
        weep += (wantWeep - weep) * 0.08F;
        Vec3 offset = watched.subtract(center);
        float rad = turn * Mth.DEG_TO_RAD;
        // Into the frame of the sheet: x along the wound, z across it.
        float alongWound = (float) (offset.x * Mth.cos(rad) + offset.z * Mth.sin(rad)) / SIGHT;
        float acrossWound = (float) (-offset.x * Mth.sin(rad) + offset.z * Mth.cos(rad)) / SIGHT;
        float far = Mth.sqrt(alongWound * alongWound + acrossWound * acrossWound);
        if (far > 1.0F) {
            alongWound /= far;
            acrossWound /= far;
        }
        lookX += (alongWound - lookX) * keen;
        lookZ += (acrossWound - lookZ) * keen;
    }

    @Nullable
    private static EyeBeam gaze(Minecraft minecraft) {
        EyeBeam found = null;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof EyeBeam beam && beam.distanceToSqr(center) < RANGE * RANGE
                    && (found == null || beam.getId() < found.getId())) {
                found = beam;
            }
        }
        return found;
    }

    /** Whichever hand is furthest from where it waits: the one doing something. */
    @Nullable
    private static SkyHand busiest(Minecraft minecraft) {
        SkyHand found = null;
        double lowest = Double.MAX_VALUE;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof SkyHand hand && hand.reach(1.0F).y < lowest) {
                lowest = hand.reach(1.0F).y;
                found = hand;
            }
        }
        return found;
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        ShaderInstance sky = shader;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER || sky == null || (open <= 0.0F && lastOpen <= 0.0F)) {
            return;
        }
        float partialTick = event.getPartialTick();
        Vec3 camera = event.getCamera().getPosition();
        // At this stage the game has already put the camera's turn into the model-view matrix the shader is
        // given; the stack the event carries holds the same turn again, so the sheet gets one of its own.
        PoseStack pose = new PoseStack();
        pose.translate(center.x - camera.x, center.y + GoddessOfDeath.SKY_CEILING - camera.y, center.z - camera.z);
        // The wound lies across the way she faced when she tore it.
        pose.mulPose(Vector3f.YP.rotationDegrees(-turn));
        Matrix4f matrix = pose.last().pose();

        float wide = Mth.lerp(partialTick, lastOpen, open);
        sky.safeGetUniform("Time").set((ticks + partialTick) / 20.0F);
        // The cloud closes over first, and the wound opens in it after.
        sky.safeGetUniform("Storm").set(Mth.clamp(wide * 2.2F, 0.0F, 1.0F));
        sky.safeGetUniform("Open").set(Mth.clamp((wide - 0.25F) / 0.75F, 0.0F, 1.0F));
        sky.safeGetUniform("Lid").set(Mth.lerp(partialTick, lastLid, lid));
        sky.safeGetUniform("Look").set(Mth.lerp(partialTick, lastLookX, lookX), Mth.lerp(partialTick, lastLookZ, lookZ));
        sky.safeGetUniform("Dilate").set(Mth.lerp(partialTick, lastDilate, dilate));
        sky.safeGetUniform("Glow").set(Mth.lerp(partialTick, lastGlow, glow));
        sky.safeGetUniform("Weep").set(Mth.lerp(partialTick, lastWeep, weep));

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
        float partialTick = (float) event.getPartialTick();
        float amount = Mth.lerp(partialTick, lastOpen, open) * 0.72F;
        if (amount <= 0.0F) {
            return;
        }
        float flare = Mth.lerp(partialTick, lastGlow, glow);
        event.setRed(Mth.lerp(amount, event.getRed(), 0.10F + 0.22F * flare));
        event.setGreen(Mth.lerp(amount, event.getGreen(), 0.015F + 0.03F * flare));
        event.setBlue(Mth.lerp(amount, event.getBlue(), 0.035F));
    }

    private SkyEye() {
    }
}
