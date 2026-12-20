package com.dentomas.deathgoddess.entity;

import com.dentomas.deathgoddess.DeathGoddessMod;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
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

    private static final String GUARD = DeathGoddessMod.MODID + "_stage_hold";

    /**
     * A server throws out, without asking anything, a player whose client says it struck the player
     * themselves, which is what a client looking through a cinematic's camera may find under its
     * crosshair. Such a click is dropped before the server reads it, and so is every click from a
     * player a cinematic is holding still.
     */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.connection == null) {
            return;
        }
        // Whoever comes back from a death is another player object on the same connection.
        ServerGamePacketListenerImpl listener = player.connection;
        Channel channel = listener.connection.channel();
        if (channel == null || channel.pipeline().get(GUARD) != null || channel.pipeline().get("packet_handler") == null) {
            return;
        }
        channel.pipeline().addBefore("packet_handler", GUARD, new ChannelInboundHandlerAdapter() {
            @Override
            public void channelRead(ChannelHandlerContext context, Object message) throws Exception {
                if (message instanceof ServerboundInteractPacket packet
                        && (aimedAt(packet) == listener.player.getId() || GoddessOfDeath.holds(listener.player))) {
                    return;
                }
                super.channelRead(context, message);
            }
        });
    }

    /** The id of the entity a click was aimed at, which the packet keeps to itself but writes first. */
    private static int aimedAt(ServerboundInteractPacket packet) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer(16));
        try {
            packet.write(buffer);
            return buffer.readVarInt();
        } finally {
            buffer.release();
        }
    }

    private StageHold() {
    }
}
