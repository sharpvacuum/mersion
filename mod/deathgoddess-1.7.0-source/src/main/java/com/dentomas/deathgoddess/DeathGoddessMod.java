package com.dentomas.deathgoddess;

import com.dentomas.deathgoddess.client.ClientConfig;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.dentomas.deathgoddess.loot.TomeLootModifier;
import com.dentomas.deathgoddess.registry.ModBlocks;
import com.dentomas.deathgoddess.registry.ModEntities;
import com.dentomas.deathgoddess.registry.ModItems;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.dentomas.deathgoddess.world.StageChunkGenerator;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(DeathGoddessMod.MODID)
public class DeathGoddessMod {
    public static final String MODID = "deathgoddess";
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);
    private static final DeferredRegister<Codec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registry.CHUNK_GENERATOR_REGISTRY, MODID);

    static {
        LOOT_MODIFIERS.register("tomes_in_chests", TomeLootModifier.CODEC);
        CHUNK_GENERATORS.register("stage", () -> StageChunkGenerator.CODEC);
    }

    public DeathGoddessMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        CHUNK_GENERATORS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModItems.ITEMS.register(bus);
        ModSounds.SOUNDS.register(bus);
        LOOT_MODIFIERS.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, GoddessConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        bus.addListener(this::registerAttributes);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.GODDESS.get(), GoddessOfDeath.createAttributes().build());
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
