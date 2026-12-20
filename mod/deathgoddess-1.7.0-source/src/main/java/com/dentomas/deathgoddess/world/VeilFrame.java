package com.dentomas.deathgoddess.world;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.block.VeilBlock;
import com.dentomas.deathgoddess.registry.ModBlocks;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A door to her Stage: an upright rectangle of air at least two wide and three high, closed in on all
 * four sides by blocks of the {@link #FRAME} tag, the way a Nether portal is closed in by obsidian.
 */
public final class VeilFrame {
    public static final TagKey<Block> FRAME = TagKey.create(Registry.BLOCK_REGISTRY, DeathGoddessMod.id("veil_frame"));
    private static final int MAX = 21;

    private final Direction.Axis axis;
    private final Direction right;
    private final BlockPos corner;
    private final int width;
    private final int height;

    private VeilFrame(Direction.Axis axis, BlockPos corner, int width, int height) {
        this.axis = axis;
        this.right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        this.corner = corner;
        this.width = width;
        this.height = height;
    }

    /** The frame whose opening holds {@code inside}, standing along either horizontal axis. */
    @Nullable
    public static VeilFrame find(BlockGetter level, BlockPos inside) {
        VeilFrame frame = find(level, inside, Direction.Axis.X);
        return frame != null ? frame : find(level, inside, Direction.Axis.Z);
    }

    @Nullable
    public static VeilFrame find(BlockGetter level, BlockPos inside, Direction.Axis axis) {
        if (!isOpening(level, inside)) {
            return null;
        }
        Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        BlockPos corner = inside;
        for (int i = 0; i < MAX && isOpening(level, corner.below()); i++) {
            corner = corner.below();
        }
        for (int i = 0; i < MAX && isOpening(level, corner.relative(right.getOpposite())); i++) {
            corner = corner.relative(right.getOpposite());
        }
        int width = 0;
        while (width <= MAX && isOpening(level, corner.relative(right, width))) {
            width++;
        }
        int height = 0;
        while (height <= MAX && isOpening(level, corner.above(height))) {
            height++;
        }
        if (width < 2 || width > MAX || height < 3 || height > MAX) {
            return null;
        }
        for (int y = 0; y < height; y++) {
            if (!isFrame(level, corner.above(y).relative(right, -1)) || !isFrame(level, corner.above(y).relative(right, width))) {
                return null;
            }
            for (int x = 0; x < width; x++) {
                if (!isOpening(level, corner.above(y).relative(right, x))) {
                    return null;
                }
            }
        }
        for (int x = 0; x < width; x++) {
            if (!isFrame(level, corner.below().relative(right, x)) || !isFrame(level, corner.above(height).relative(right, x))) {
                return null;
            }
        }
        return new VeilFrame(axis, corner, width, height);
    }

    private static boolean isOpening(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(ModBlocks.VEIL.get());
    }

    private static boolean isFrame(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).is(FRAME);
    }

    /** True if the veil is drawn across the whole opening. */
    public boolean isDrawn(BlockGetter level) {
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                if (!level.getBlockState(this.corner.above(y).relative(this.right, x)).is(ModBlocks.VEIL.get())) {
                    return false;
                }
            }
        }
        return true;
    }

    public void draw(LevelAccessor level) {
        BlockState veil = ModBlocks.VEIL.get().defaultBlockState().setValue(VeilBlock.AXIS, this.axis);
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                // No shape updates: the veil checks its frame on every one, and the frame is not whole until the end.
                level.setBlock(this.corner.above(y).relative(this.right, x), veil, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    public BlockPos corner() {
        return this.corner;
    }

    public int width() {
        return this.width;
    }

    public int height() {
        return this.height;
    }

    public Direction right() {
        return this.right;
    }
}
