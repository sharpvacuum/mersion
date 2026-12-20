package com.dentomas.deathgoddess.registry;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.block.VeilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DeathGoddessMod.MODID);

    /** Like a Nether portal's surface it has no item: it exists only inside a door of bone. */
    public static final RegistryObject<Block> VEIL = BLOCKS.register("veil",
            () -> new VeilBlock(BlockBehaviour.Properties.of(Material.PORTAL).noCollission().strength(-1.0F)
                    .sound(SoundType.WOOL).lightLevel(state -> 7).noLootTable()));

    private ModBlocks() {
    }
}
