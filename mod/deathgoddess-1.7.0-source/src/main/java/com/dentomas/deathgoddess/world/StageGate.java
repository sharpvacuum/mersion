package com.dentomas.deathgoddess.world;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.GoddessConfig;
import com.dentomas.deathgoddess.registry.ModBlocks;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.mojang.math.Vector3f;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The way to her Stage and back. A door of bone is opened with an eye, once the Ender Dragon is dead;
 * whoever walks through its veil arrives before the one door that stands on the Stage, and that door
 * returns each traveller to wherever they came in from.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StageGate {
    public static final ResourceKey<Level> STAGE = ResourceKey.create(Registry.DIMENSION_REGISTRY, DeathGoddessMod.id("stage"));
    public static final TagKey<Item> KINDLING = TagKey.create(Registry.ITEM_REGISTRY, DeathGoddessMod.id("veil_kindling"));
    /** The lower corner of the opening of the door on the Stage, which faces the middle of the floor. */
    private static final BlockPos STAGE_DOOR = new BlockPos(0, StageChunkGenerator.FLOOR + 1, -52);
    private static final Vec3 ARRIVAL = new Vec3(1.0D, StageChunkGenerator.FLOOR + 1, -49.5D);
    private static final String ORIGIN = "DeathGoddessCameFrom";
    private static final DustParticleOptions MOTE = new DustParticleOptions(new Vector3f(0.55F, 0.04F, 0.08F), 1.2F);

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onUseOnBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        ItemStack stack = event.getItemStack();
        if (!stack.is(KINDLING) || !level.getBlockState(event.getPos()).is(VeilFrame.FRAME)) {
            return;
        }
        VeilFrame frame = locate(level, event.getPos(), event.getFace());
        if (frame == null || frame.isDrawn(level)) {
            // A bone block that is no part of a door: the eye is used as it always is.
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Player player = event.getEntity();
        Vec3 middle = Vec3.atCenterOf(frame.corner()).add(Vec3.atLowerCornerOf(frame.right().getNormal()).scale((frame.width() - 1) * 0.5D))
                .add(0.0D, (frame.height() - 1) * 0.5D, 0.0D);
        if (GoddessConfig.DOOR_NEEDS_DRAGON.get() && !player.isCreative() && !EndSeal.dragonHasFallen(server.getServer())) {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, middle.x, middle.y, middle.z, 14, frame.width() * 0.25D,
                    frame.height() * 0.25D, frame.width() * 0.25D, 0.01D);
            level.playSound(null, event.getPos(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 0.6F);
            player.displayClientMessage(Component.translatable("message.deathgoddess.door_refuses")
                    .withStyle(ChatFormatting.DARK_RED), true);
            return;
        }
        frame.draw(server);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        server.sendParticles(MOTE, middle.x, middle.y, middle.z, 60, frame.width() * 0.3D, frame.height() * 0.3D,
                frame.width() * 0.3D, 0.0D);
        level.playSound(null, event.getPos(), ModSounds.VEIL_STEP.get(), SoundSource.BLOCKS, 1.0F, 0.7F);
    }

    /** The door that the clicked block belongs to: the opening is on one side of it or another. */
    @Nullable
    private static VeilFrame locate(Level level, BlockPos clicked, @Nullable Direction face) {
        if (face != null) {
            VeilFrame frame = VeilFrame.find(level, clicked.relative(face));
            if (frame != null) {
                return frame;
            }
        }
        for (Direction side : Direction.values()) {
            VeilFrame frame = side == face ? null : VeilFrame.find(level, clicked.relative(side));
            if (frame != null) {
                return frame;
            }
        }
        return null;
    }

    /** Called for everything that stands in a veil. */
    public static void pass(Entity entity) {
        if (!(entity.level instanceof ServerLevel from) || entity.isPassenger() || entity.isVehicle() || !entity.canChangeDimensions()) {
            return;
        }
        if (entity.isOnPortalCooldown()) {
            // As with every portal: nothing that has just arrived is sent straight back.
            entity.setPortalCooldown();
            return;
        }
        MinecraftServer server = from.getServer();
        ServerLevel to;
        Vec3 at;
        float yaw;
        if (from.dimension() != STAGE) {
            to = server.getLevel(STAGE);
            if (to == null) {
                return;
            }
            if (entity instanceof ServerPlayer player) {
                remember(player, from);
            }
            raiseStageDoor(to);
            at = ARRIVAL;
            yaw = 0.0F;
        } else {
            CompoundTag origin = entity instanceof ServerPlayer player ? persisted(player).getCompound(ORIGIN) : new CompoundTag();
            ServerLevel home = origin.contains("Dim") ? server.getLevel(ResourceKey.create(Registry.DIMENSION_REGISTRY,
                    new ResourceLocation(origin.getString("Dim")))) : null;
            if (home != null) {
                to = home;
                at = new Vec3(origin.getDouble("X"), origin.getDouble("Y"), origin.getDouble("Z"));
                yaw = origin.getFloat("Yaw");
            } else {
                to = server.overworld();
                at = Vec3.atBottomCenterOf(to.getSharedSpawnPos());
                yaw = to.getSharedSpawnAngle();
            }
        }
        entity.setPortalCooldown();
        Entity arrived = entity.changeDimension(to, new Passage(at, yaw));
        if (arrived != null) {
            arrived.setPortalCooldown();
        }
    }

    private static CompoundTag persisted(Player player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG)) {
            data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        }
        return data.getCompound(Player.PERSISTED_NBT_TAG);
    }

    /** Kept through death, so that whoever dies on the Stage and returns still leaves by the door they first took. */
    private static void remember(ServerPlayer player, ServerLevel from) {
        CompoundTag origin = new CompoundTag();
        origin.putString("Dim", from.dimension().location().toString());
        origin.putDouble("X", player.getX());
        origin.putDouble("Y", player.getY());
        origin.putDouble("Z", player.getZ());
        origin.putFloat("Yaw", player.getYRot() + 180.0F);
        persisted(player).put(ORIGIN, origin);
    }

    /** Builds the one door of the Stage if it is not standing, or draws its veil again if that has been torn down. */
    private static void raiseStageDoor(ServerLevel stage) {
        VeilFrame standing = VeilFrame.find(stage, STAGE_DOOR, Direction.Axis.X);
        if (standing != null && standing.isDrawn(stage)) {
            return;
        }
        BlockState bone = Blocks.BONE_BLOCK.defaultBlockState();
        for (int x = -1; x <= 2; x++) {
            for (int y = -1; y <= 3; y++) {
                boolean opening = x >= 0 && x <= 1 && y >= 0 && y <= 2;
                stage.setBlock(STAGE_DOOR.offset(x, y, 0), opening ? Blocks.AIR.defaultBlockState() : bone, Block.UPDATE_ALL);
                // Room to step out, on both sides.
                for (int z = -2; z <= 3; z++) {
                    if (z != 0 && y >= 0) {
                        stage.setBlock(STAGE_DOOR.offset(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }
        VeilFrame built = VeilFrame.find(stage, STAGE_DOOR, Direction.Axis.X);
        if (built != null) {
            built.draw(stage);
        }
    }

    public static boolean isStage(Level level) {
        return level.dimension() == STAGE;
    }

    /** Sets the traveller down at a fixed spot; no portal is searched for or built at the other end. */
    private record Passage(Vec3 at, float yaw) implements ITeleporter {
        @Override
        public PortalInfo getPortalInfo(Entity entity, ServerLevel destination, Function<ServerLevel, PortalInfo> fallback) {
            return new PortalInfo(this.at, Vec3.ZERO, this.yaw, 0.0F);
        }

        @Override
        public Entity placeEntity(Entity entity, ServerLevel current, ServerLevel destination, float yaw,
                                  Function<Boolean, Entity> reposition) {
            return reposition.apply(false);
        }

        @Override
        public boolean isVanilla() {
            return false;
        }

        @Override
        public boolean playTeleportSound(ServerPlayer player, ServerLevel source, ServerLevel destination) {
            return false;
        }
    }

    private StageGate() {
    }
}
