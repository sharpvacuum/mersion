package com.dentomas.deathgoddess.entity;

import com.dentomas.deathgoddess.DeathGoddessMod;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * While one of her cinematics holds the stage still, the players in it have no hands on the
 * controls. Nothing is allowed to hurt them until they have them back.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StageHold {
    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof Player player && !event.getSource().isBypassInvul() && GoddessOfDeath.holds(player)) {
            event.setCanceled(true);
        }
    }

    private StageHold() {
    }
}
