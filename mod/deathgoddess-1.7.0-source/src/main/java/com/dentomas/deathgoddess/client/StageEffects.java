package com.dentomas.deathgoddess.client;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * The sky of her Stage: no sun, no moon, no stars and no clouds, only the one colour of the place from
 * the ground to the top of the sky, the same at every hour.
 */
public class StageEffects extends DimensionSpecialEffects {
    public StageEffects() {
        super(Float.NaN, true, DimensionSpecialEffects.SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
        return color;
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Nullable
    @Override
    public float[] getSunriseColor(float timeOfDay, float partialTick) {
        return null;
    }
}
