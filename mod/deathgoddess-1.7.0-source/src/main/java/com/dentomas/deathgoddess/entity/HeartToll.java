package com.dentomas.deathgoddess.entity;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.registry.ModEntities;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What she takes from every player when the sky is torn: their Totems of Undying, which burn, and a
 * share of their hearts, which turn to stone. The hearts are held by an attribute modifier that is
 * never saved, and are given back as soon as she is dead or the player is no longer anywhere near her.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HeartToll {
    public static final UUID STONE_HEARTS_ID =
            UUID.nameUUIDFromBytes("deathgoddess:stone_hearts".getBytes(StandardCharsets.UTF_8));
    /** How far from her a player keeps their hearts of stone. */
    private static final double RANGE = 192.0D;

    /** Turns this share of the player's hearts to stone. @return false if they already are, or nothing was taken */
    public static boolean burn(ServerPlayer player, float share) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health == null || share <= 0.0F || health.getModifier(STONE_HEARTS_ID) != null) {
            return false;
        }
        health.addTransientModifier(new AttributeModifier(STONE_HEARTS_ID, "Goddess of Death: hearts of stone", -share,
                AttributeModifier.Operation.MULTIPLY_TOTAL));
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
        return true;
    }

    public static void restore(Player player) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.removeModifier(STONE_HEARTS_ID);
        }
    }

    /** The share of the player's hearts that is stone at the moment, 0 to 1; works on either side. */
    public static float stoneShare(@Nullable Player player) {
        AttributeInstance health = player == null ? null : player.getAttribute(Attributes.MAX_HEALTH);
        AttributeModifier modifier = health == null ? null : health.getModifier(STONE_HEARTS_ID);
        return modifier == null ? 0.0F : (float) Math.min(0.99D, Math.max(0.0D, -modifier.getAmount()));
    }

    /** Burns every Totem of Undying the player carries, in hand, in the pack or on the cursor. @return how many */
    public static int burnTotems(Player player) {
        Inventory inventory = player.getInventory();
        int burnt = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(Items.TOTEM_OF_UNDYING)) {
                burnt += stack.getCount();
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
        ItemStack carried = player.containerMenu.getCarried();
        if (carried.is(Items.TOTEM_OF_UNDYING)) {
            burnt += carried.getCount();
            player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        if (burnt > 0) {
            player.containerMenu.broadcastChanges();
        }
        return burnt;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level.isClientSide || player.tickCount % 40 != 0
                || stoneShare(player) <= 0.0F || !(player.level instanceof ServerLevel level)) {
            return;
        }
        for (GoddessOfDeath goddess : level.getEntities(ModEntities.GODDESS.get(), GoddessOfDeath::isSundered)) {
            if (goddess.isAlive() && goddess.distanceToSqr(player) < RANGE * RANGE) {
                return;
            }
        }
        // She is dead, or far away: what she turned to stone is flesh again.
        restore(player);
    }

    private HeartToll() {
    }
}
