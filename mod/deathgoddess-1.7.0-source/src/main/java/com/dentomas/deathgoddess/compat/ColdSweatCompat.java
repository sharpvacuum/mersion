package com.dentomas.deathgoddess.compat;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.world.StageGate;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import javax.annotation.Nullable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/**
 * Cold Sweat, when it is installed: her Stage is neither warm nor cold. The dimension's own temperature is
 * set to the middle of the habitable range by {@code data/deathgoddess/cold_sweat/world/dimension_temp/stage.json};
 * this keeps the body of whoever stands there at neutral whatever else (blocks, armour, a chill carried in from
 * outside) would move it. Cold Sweat is reached by reflection only, so the mod neither needs it nor breaks without it.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ColdSweatCompat {
    private static boolean resolved;
    @Nullable
    private static Method set;
    @Nullable
    private static Object core;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide || event.player.tickCount % 10 != 0
                || event.player.level.dimension() != StageGate.STAGE) {
            return;
        }
        neutralise(event.player);
    }

    private static void neutralise(LivingEntity entity) {
        if (!resolved) {
            resolve();
        }
        if (set == null) {
            return;
        }
        try {
            set.invoke(null, entity, core, 0.0D);
        } catch (ReflectiveOperationException | RuntimeException e) {
            set = null;
            LogUtils.getLogger().warn("Cold Sweat refused the Stage's neutral temperature; leaving it to the datapack entry", e);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void resolve() {
        resolved = true;
        if (!ModList.get().isLoaded("cold_sweat")) {
            return;
        }
        try {
            Class<?> temperature = Class.forName("com.momosoftworks.coldsweat.api.util.Temperature");
            Class trait = Class.forName("com.momosoftworks.coldsweat.api.util.Temperature$Trait");
            core = Enum.valueOf(trait, "CORE");
            set = temperature.getMethod("set", LivingEntity.class, trait, double.class);
        } catch (ReflectiveOperationException | RuntimeException e) {
            set = null;
            LogUtils.getLogger().warn("Cold Sweat is installed but its temperature API was not found", e);
        }
    }

    private ColdSweatCompat() {
    }
}
