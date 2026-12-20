package com.dentomas.deathgoddess.registry;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.item.MourningEffigyItem;
import com.dentomas.deathgoddess.item.RelicItem;
import com.dentomas.deathgoddess.item.TomeItem;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DeathGoddessMod.MODID);

    public static final RegistryObject<Item> GODDESS_SPAWN_EGG = ITEMS.register("goddess_of_death_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GODDESS, 0x3B0713, 0x080608,
                    new Item.Properties().tab(CreativeModeTab.TAB_MISC)));

    public static final RegistryObject<Item> MOURNING_EFFIGY = ITEMS.register("mourning_effigy",
            () -> new MourningEffigyItem(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(1)
                    .rarity(Rarity.RARE)));

    public static final RegistryObject<Item> EYE_OF_OBLIVION = ITEMS.register("eye_of_oblivion",
            () -> new Item(new Item.Properties().tab(CreativeModeTab.TAB_MISC).rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> TOME = ITEMS.register("tome",
            () -> new TomeItem(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> SEVERED_THREAD = relic("severed_thread", null, 1.0F);
    public static final RegistryObject<Item> PORCELAIN_SHARD = relic("porcelain_shard", null, 1.0F);
    public static final RegistryObject<Item> SILENT_BELL = relic("silent_bell", ModSounds.KNELL, 1.5F);
    public static final RegistryObject<Item> BROKEN_MUSIC_BOX = relic("broken_music_box", ModSounds.DANSE, 1.0F);
    public static final RegistryObject<Item> GLASS_EYE = relic("glass_eye", null, 1.0F);
    public static final RegistryObject<Item> SCRAP_OF_VEIL = relic("scrap_of_veil", null, 1.0F);
    /** Everything that can turn up in a loot chest beside the tomes. */
    public static final List<RegistryObject<Item>> RELICS = List.of(SEVERED_THREAD, PORCELAIN_SHARD, SILENT_BELL,
            BROKEN_MUSIC_BOX, GLASS_EYE, SCRAP_OF_VEIL);

    private static RegistryObject<Item> relic(String name, @Nullable Supplier<SoundEvent> voice, float pitch) {
        return ITEMS.register(name, () -> new RelicItem(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(16)
                .rarity(Rarity.UNCOMMON), voice, pitch));
    }

    private ModItems() {
    }
}
