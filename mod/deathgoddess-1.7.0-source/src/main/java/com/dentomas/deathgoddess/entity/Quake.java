package com.dentomas.deathgoddess.entity;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/** The ground shaking under something very large: on a client, the screen of whoever is near enough shakes with it. */
public final class Quake {
    /**
     * @param strength how hard it shakes for someone standing on the spot
     * @param range    how far away it can still be felt at all
     */
    public static void at(Level level, Vec3 where, float strength, double range) {
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.dentomas.deathgoddess.client.Tremor.shake(where, strength, range));
        }
    }

    private Quake() {
    }
}
