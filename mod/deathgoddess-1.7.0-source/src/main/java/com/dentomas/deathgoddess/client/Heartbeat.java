package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.dentomas.deathgoddess.world.StageGate;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The pulse of her Stage. The place has no sky of its own, only the one colour behind everything, and
 * that colour beats: black, then a red flush in two strokes like a heart, then black again. The heart
 * quickens with her: faster once she is enraged, faster still in the final act.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class Heartbeat {
    /** Length of one beat in ticks: at rest, with her enraged, and in the final act. */
    private static final float REST = 26.0F;
    private static final float ENRAGED = 19.0F;
    private static final float FINAL_ACT = 13.0F;
    /** Where in the beat the second, weaker stroke falls. */
    private static final float SECOND_STROKE = 0.3F;

    /** Position within the current beat, 0 to 1; kept as a phase so that a change of tempo does not make it jump. */
    private static float phase;
    private static float lastPhase;
    private static float period = REST;
    private static boolean onStage;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        onStage = minecraft.level != null && minecraft.player != null && minecraft.level.dimension() == StageGate.STAGE;
        if (!onStage) {
            phase = lastPhase = 0.0F;
            period = REST;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        float wanted = REST;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof GoddessOfDeath goddess && goddess.isAlive()) {
                wanted = goddess.isFinalAct() ? FINAL_ACT : goddess.isEnraged() ? ENRAGED : REST;
                break;
            }
        }
        period += (wanted - period) * 0.05F;
        lastPhase = phase;
        phase += 1.0F / period;
        boolean second = lastPhase < SECOND_STROKE && phase >= SECOND_STROKE;
        if (phase >= 1.0F) {
            phase -= 1.0F;
            lastPhase -= 1.0F;
            thump(minecraft, 1.0F);
        } else if (second) {
            thump(minecraft, 0.8F);
        }
    }

    private static void thump(Minecraft minecraft, float pitch) {
        float volume = ClientConfig.HEARTBEAT_VOLUME.get().floatValue();
        if (ClientConfig.HEARTBEAT.get() && volume > 0.0F && minecraft.player != null) {
            minecraft.level.playLocalSound(minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ(),
                    SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, volume, pitch, false);
        }
    }

    /** How red the Stage is at this point of the beat, 0 (black) to 1. */
    static float pulse(float at) {
        at = at - Mth.floor(at);
        return Math.min(1.0F, stroke(at) + 0.6F * stroke(at - SECOND_STROKE));
    }

    /** One stroke: a fast rise and a slower fall, starting at 0. */
    private static float stroke(float since) {
        if (since < 0.0F) {
            return 0.0F;
        }
        float rise = Math.min(1.0F, since / 0.05F);
        return rise * (float) Math.exp(-Math.max(0.0F, since - 0.05F) * 7.0F);
    }

    // Before SkyRift, whose torn sky is laid over whatever colour the place has.
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!onStage || !ClientConfig.HEARTBEAT.get()) {
            return;
        }
        float beat = pulse(Mth.lerp((float) event.getPartialTick(), lastPhase, phase));
        // Never quite black: a dying ember of red is left between two beats.
        event.setRed(0.035F + 0.5F * beat);
        event.setGreen(0.004F + 0.012F * beat);
        event.setBlue(0.008F + 0.03F * beat);
    }

    private Heartbeat() {
    }
}
