package com.dentomas.deathgoddess.item;

import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Something of hers that was left behind in the world. A relic does nothing but be found, and say one
 * line about itself; a few of them can still be heard when they are used.
 */
public class RelicItem extends Item {
    @Nullable
    private final Supplier<SoundEvent> voice;
    private final float pitch;

    public RelicItem(Properties properties) {
        this(properties, null, 1.0F);
    }

    public RelicItem(Properties properties, @Nullable Supplier<SoundEvent> voice, float pitch) {
        super(properties);
        this.voice = voice;
        this.pitch = pitch;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".lore").withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.voice == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), this.voice.get(), SoundSource.PLAYERS, 0.6F, this.pitch);
            player.getCooldowns().addCooldown(this, 120);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
