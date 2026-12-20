package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The screen shaking when something the size of the sky hits the ground near the player: the hands
 * of the Strike of Life and Death, the piece of sky of the Punishment of the Five. A cinematic has
 * its own shake and is left alone.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class Tremor {
    private static float shake;
    private static float lastShake;
    private static int ticks;

    /** Called through {@code Quake}; fades with distance and is nothing at all beyond {@code range}. */
    public static void shake(Vec3 where, float strength, double range) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !ClientConfig.SCREEN_SHAKE.get()) {
            return;
        }
        double near = 1.0D - Math.sqrt(minecraft.player.distanceToSqr(where)) / range;
        if (near > 0.0D) {
            shake = Math.max(shake, (float) (strength * near * near));
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.isPaused()) {
            return;
        }
        if (minecraft.level == null) {
            shake = lastShake = 0.0F;
            return;
        }
        ticks++;
        lastShake = shake;
        shake = shake < 0.02F ? 0.0F : shake * 0.9F;
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        float amount = lastShake + (shake - lastShake) * (float) event.getPartialTick();
        if (amount <= 0.01F || Cinematics.active()) {
            return;
        }
        // Three sines that never quite line up: a shudder, not a wobble.
        float time = ticks + (float) event.getPartialTick();
        event.setPitch(event.getPitch() + (float) Math.sin(time * 3.9F + 1.0F) * amount * 1.1F);
        event.setYaw(event.getYaw() + (float) Math.sin(time * 3.1F + 2.0F) * amount * 0.8F);
        event.setRoll(event.getRoll() + (float) Math.sin(time * 2.7F) * amount * 1.3F);
    }

    private Tremor() {
    }
}
