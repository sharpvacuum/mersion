package com.dentomas.deathgoddess.world;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.GoddessConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The way to the End is held shut until enough Lords have fallen: no traveller is taken there, by the
 * portal in a stronghold or by any other road. The Ender Dragon, in turn, holds her doors shut.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EndSeal {
    private static final String DRAGON = "minecraft:ender_dragon";
    private static final Map<UUID, Long> told = new HashMap<>();

    /** True once travel to the End is allowed in this world. */
    public static boolean isBroken(MinecraftServer server) {
        return LordLedger.get(server).kills() >= GoddessConfig.LORDS_FOR_THE_END.get();
    }

    /** True once the Ender Dragon has been killed in this world, whichever way the pack runs that fight. */
    public static boolean dragonHasFallen(MinecraftServer server) {
        if (LordLedger.get(server).hasFallen(DRAGON)) {
            return true;
        }
        ServerLevel end = server.getLevel(Level.END);
        if (end == null || end.dragonFight() == null) {
            return false;
        }
        // For worlds whose Dragon died before the ledger knew of it. Until somebody has set foot in the End the
        // fight has not looked at its own island yet and calls the Dragon dead by default, so that does not count.
        CompoundTag fight = end.dragonFight().saveData();
        return !fight.getBoolean("NeedsStateScanning") && fight.getBoolean("PreviouslyKilled");
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onTravel(EntityTravelToDimensionEvent event) {
        Entity entity = event.getEntity();
        MinecraftServer server = entity.getServer();
        if (server == null || event.getDimension() != Level.END || entity.level.dimension() == Level.END
                || isBroken(server)) {
            return;
        }
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        event.setCanceled(true);
        if (entity instanceof ServerPlayer player) {
            // A portal asks again on every tick the traveller stands in it.
            long now = server.getTickCount();
            Long last = told.get(player.getUUID());
            if (last == null || now - last >= 60L) {
                told.put(player.getUUID(), now);
                player.displayClientMessage(Component.translatable("message.deathgoddess.end_sealed",
                        LordLedger.get(server).kills(), GoddessConfig.LORDS_FOR_THE_END.get())
                        .withStyle(ChatFormatting.DARK_RED), true);
            }
        }
    }

    /** Called for every Lord that falls, with the count of deaths before and after it. */
    static void lordFell(MinecraftServer server, int before, int after) {
        int needed = GoddessConfig.LORDS_FOR_THE_END.get();
        if (needed <= 0 || before >= needed) {
            return;
        }
        Component message = after >= needed
                ? Component.translatable("message.deathgoddess.end_unsealed").withStyle(ChatFormatting.DARK_RED)
                : Component.translatable("message.deathgoddess.lord_fell", after, needed).withStyle(ChatFormatting.GRAY);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        told.clear();
    }

    private EndSeal() {
    }
}
