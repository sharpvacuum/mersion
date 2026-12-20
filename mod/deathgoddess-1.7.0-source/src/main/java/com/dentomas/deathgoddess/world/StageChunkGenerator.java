package com.dentomas.deathgoddess.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Her Stage. In the middle a round black floor in a dead field, level to the last block, because she
 * is fought there and her magic is drawn on the ground. Around the field stands the world the players
 * came from, at a distance and wrong: its hills lean in over a wall of earth like the rows of a
 * theatre, its trees are bare, and beyond them the land hangs upside down in the sky with its forests
 * growing downward. It is the same in every world; nothing of it depends on the seed.
 */
public class StageChunkGenerator extends ChunkGenerator {
    public static final Codec<StageChunkGenerator> CODEC = RecordCodecBuilder.create(instance -> commonCodec(instance)
            .and(BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource))
            .apply(instance, StageChunkGenerator::new));

    /** The highest solid block of the field; whoever stands on it stands one above. */
    public static final int FLOOR = 63;
    /** The black floor in the middle, the red ring that edges it, and where the level field ends. */
    private static final double FLOOR_RADIUS = 12.0D;
    private static final double RING_RADIUS = 13.5D;
    public static final double FIELD_RADIUS = 60.0D;
    /**
     * The land in the sky begins over the wall and hangs low over the rows behind it, where it can be seen
     * from the floor without looking up. Over the field itself there is none, and nothing of it comes
     * lower than this: the sky above her has to be free to part.
     */
    private static final double SKY_FROM = 67.0D;
    private static final int SKY_LOWEST = FLOOR + 36;

    private static final SimplexNoise ROWS = new SimplexNoise(RandomSource.create(0x5E7A1L));
    private static final SimplexNoise ROUGH = new SimplexNoise(RandomSource.create(0x5E7A2L));
    private static final SimplexNoise SKY_MASK = new SimplexNoise(RandomSource.create(0x5E7A3L));
    private static final SimplexNoise SKY_SAG = new SimplexNoise(RandomSource.create(0x5E7A4L));

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState();
    private static final BlockState DEEPSLATE = Blocks.DEEPSLATE.defaultBlockState();
    private static final BlockState STONE = Blocks.STONE.defaultBlockState();
    private static final BlockState DIRT = Blocks.DIRT.defaultBlockState();
    private static final BlockState GRASS = Blocks.GRASS_BLOCK.defaultBlockState();
    private static final BlockState LOG = Blocks.OAK_LOG.defaultBlockState();
    private static final BlockState LEAVES = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    private static final BlockState ROOTS = Blocks.HANGING_ROOTS.defaultBlockState();

    public StageChunkGenerator(Registry<StructureSet> structureSets, BiomeSource biomeSource) {
        // No structure of any mod is ever placed here.
        super(structureSets, Optional.of(HolderSet.direct()), biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static double smooth(double t) {
        t = Mth.clamp(t, 0.0D, 1.0D);
        return t * t * (3.0D - 2.0D * t);
    }

    private static int hash(int x, int z, int salt) {
        return Mth.murmurHash3Mixer(x * 73428767 ^ z * 912931 ^ salt * 19349663) & 0x7FFFFFFF;
    }

    /** The highest solid block of the ground in this column. */
    public static int groundTop(int x, int z) {
        double out = Math.sqrt((double) x * x + (double) z * z) - FIELD_RADIUS;
        if (out <= 0.0D) {
            return FLOOR;
        }
        // A wall of earth round the field, then rows rising behind it for as far as anyone can see.
        double wall = smooth(out / 7.0D) * 10.0D;
        double rows = Math.min(1.0D, out / 40.0D) * (14.0D + 10.0D * ROWS.getValue(x * 0.012D, z * 0.012D));
        double rough = Math.min(1.0D, out / 6.0D) * 2.5D * ROUGH.getValue(x * 0.06D, z * 0.06D);
        return FLOOR + (int) Math.round(wall + rows + rough);
    }

    /** The lowest and the highest block of the land that hangs in the sky over this column, or null. */
    private static int[] skyLand(int x, int z) {
        double out = Math.sqrt((double) x * x + (double) z * z) - SKY_FROM;
        if (out <= 0.0D) {
            return null;
        }
        double thickness = (SKY_MASK.getValue(x * 0.007D, z * 0.007D) + 0.62D) * 20.0D * Math.min(1.0D, out / 12.0D);
        if (thickness < 1.0D) {
            return null;
        }
        // It hangs lowest just behind the wall and draws away upward farther out, like the far side of a bowl.
        double middle = SKY_LOWEST + 14.0D + Math.min(40.0D, out * 0.35D) + 9.0D * SKY_SAG.getValue(x * 0.02D, z * 0.02D);
        int bottom = Math.max(SKY_LOWEST, (int) Math.round(middle - thickness * 0.6D));
        return new int[]{bottom, Math.max(bottom, (int) Math.round(middle + thickness * 0.4D))};
    }

    private static BlockState groundBlock(int x, int y, int z, int top) {
        if (y == 0) {
            return BEDROCK;
        }
        double radius = Math.sqrt((double) x * x + (double) z * z);
        if (radius > FIELD_RADIUS) {
            return y == top ? GRASS : y >= top - 3 ? DIRT : y < 24 ? DEEPSLATE : STONE;
        }
        if (y < top) {
            return y >= top - 3 ? DIRT : DEEPSLATE;
        }
        if (radius <= FLOOR_RADIUS) {
            // The boards she stands on, with one seam worked into them.
            return (radius > 5.5D && radius <= 6.5D ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE).defaultBlockState();
        }
        if (radius <= RING_RADIUS) {
            return Blocks.RED_NETHER_BRICKS.defaultBlockState();
        }
        // Dark earth: nothing on this ground is to be lighter than she is.
        int roll = hash(x, z, 1) % 100;
        return (roll < 72 ? Blocks.SOUL_SOIL : roll < 90 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT).defaultBlockState();
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structures, ChunkAccess chunk) {
        Heightmap floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = minX + dx;
                int z = minZ + dz;
                int top = groundTop(x, z);
                for (int y = 0; y <= top; y++) {
                    put(chunk, floor, surface, pos.set(x, y, z), groundBlock(x, y, z, top));
                }
                boolean outside = (double) x * x + (double) z * z > (FIELD_RADIUS + 5.0D) * (FIELD_RADIUS + 5.0D);
                if (outside && hash(x, z, 2) % 70 == 0) {
                    // What is left of the trees out there.
                    int height = 3 + hash(x, z, 3) % 5;
                    for (int y = top + 1; y <= top + height; y++) {
                        put(chunk, floor, surface, pos.set(x, y, z), LOG);
                    }
                }
                int[] sky = skyLand(x, z);
                if (sky != null) {
                    for (int y = sky[0]; y <= sky[1]; y++) {
                        // Grass undermost and stone on top: this is ground, the wrong way up.
                        put(chunk, floor, surface, pos.set(x, y, z), y == sky[0] ? GRASS : y <= sky[0] + 3 ? DIRT : STONE);
                    }
                    if (hash(x, z, 4) % 6 == 0) {
                        put(chunk, floor, surface, pos.set(x, sky[0] - 1, z), ROOTS);
                    }
                }
            }
        }
        // Trees hanging from that land, kept clear of the chunk's edge so that each is whole within its chunk.
        for (int dx = 2; dx <= 13; dx++) {
            for (int dz = 2; dz <= 13; dz++) {
                int x = minX + dx;
                int z = minZ + dz;
                int[] sky = hash(x, z, 5) % 48 == 0 ? skyLand(x, z) : null;
                if (sky != null) {
                    hangTree(chunk, floor, surface, pos, x, sky[0] - 1, z, 4 + hash(x, z, 6) % 4);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    private static void hangTree(ChunkAccess chunk, Heightmap floor, Heightmap surface, BlockPos.MutableBlockPos pos, int x, int from,
                                 int z, int length) {
        int tip = from - length + 1;
        for (int layer = 0; layer < 4; layer++) {
            // The crown, widest where the trunk enters it and narrowing downward.
            int reach = layer < 2 ? 2 : 1;
            int y = tip + 1 - layer;
            for (int ox = -reach; ox <= reach; ox++) {
                for (int oz = -reach; oz <= reach; oz++) {
                    boolean corner = Math.abs(ox) == reach && Math.abs(oz) == reach;
                    if ((!corner || hash(x + ox, z + oz, 7 + layer) % 2 == 0) && chunk.getBlockState(pos.set(x + ox, y, z + oz)).isAir()) {
                        put(chunk, floor, surface, pos, LEAVES);
                    }
                }
            }
        }
        for (int y = from; y >= tip; y--) {
            put(chunk, floor, surface, pos.set(x, y, z), LOG);
        }
    }

    private static void put(ChunkAccess chunk, Heightmap floor, Heightmap surface, BlockPos pos, BlockState state) {
        chunk.setBlockState(pos, state, false);
        floor.update(pos.getX() & 15, pos.getY(), pos.getZ() & 15, state);
        surface.update(pos.getX() & 15, pos.getY(), pos.getZ() & 15, state);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return groundTop(x, z) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int top = groundTop(x, z);
        BlockState[] column = new BlockState[top + 1];
        for (int y = 0; y <= top; y++) {
            column[y] = groundBlock(x, y, z, top);
        }
        return new NoiseColumn(0, column);
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState random, BiomeManager biomes, StructureManager structures,
                             ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState random, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public int getGenDepth() {
        return 256;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public void addDebugScreenInfo(List<String> lines, RandomState random, BlockPos pos) {
    }
}
