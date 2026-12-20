package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.DeathBolt;
import com.dentomas.deathgoddess.entity.DeathMagic;
import com.dentomas.deathgoddess.client.render.GoddessRenderer;
import com.dentomas.deathgoddess.entity.DeathSigil;
import com.dentomas.deathgoddess.entity.EyeBeam;
import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Her two cinematics, played on each client from what the server syncs about her and nothing else.
 *
 * <p>The unveiling runs on the clock of the action of that name: the camera leaves the player, goes
 * to her face while she tears the veil off it, and a line appears a word at a time. The finale runs
 * on the clock of her death in the fifth phase: everyone who fought her runs at her, and all but the
 * one who took the most off her are thrown back before that one reaches her.
 *
 * <p>While either plays the player's own camera is a {@link CinematicCamera}, so the player cannot
 * move, and the server lets nothing hurt them (see {@code StageHold}). The players in the finale
 * are {@link Puppet}s and her attacks in it are sigils and blades made on this client only: they
 * look the part and do nothing.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class Cinematics {
    private enum Kind {
        UNVEILING, FINALE
    }

    private static final double RANGE = 70.0D;
    private static final DustParticleOptions CRIMSON = new DustParticleOptions(new Vector3f(0.6F, 0.05F, 0.12F), 1.6F);
    private static final DustParticleOptions DARK = new DustParticleOptions(new Vector3f(0.03F, 0.02F, 0.05F), 1.8F);
    private static final DustParticleOptions SHRED = new DustParticleOptions(new Vector3f(0.3F, 0.03F, 0.08F), 0.8F);
private static final ResourceLocation BARS = new ResourceLocation("textures/gui/bars.png");

    // ---- the unveiling, in ticks of the action
    /** It begins a moment into the action, once this client has been told which way she has turned for it. */
    private static final int UNVEIL_FROM = 8;
private static final int TEAR = GoddessOfDeath.UNVEIL_TEAR;
    private static final int UNVEIL_END = GoddessOfDeath.UNVEIL_RELEASE;
    private static final int WORDS_FROM = TEAR + 12;
    private static final int WORD_EVERY = 8;

    // ---- the finale, in ticks of her death
    private static final int KILL = GoddessOfDeath.FINALE_KILL;
    private static final int FINALE_END = GoddessOfDeath.FINALE_TICKS - 6;
    private static final double START = 26.0D;
    /** After the blow, in ticks from it: her threads let go of her one by one, the eye looks at her, and the light takes her. */
    private static final int[] THREADS_SNAP = {92, 104, 112, 120, 128};
    private static final int LAST_THREAD = 192;
    private static final int EYE_LOOKS = 150;
    private static final int LIGHT_FROM = GoddessRenderer.LAST_LIGHT_FROM;
    private static final int LIGHT_UNTIL = GoddessRenderer.LAST_LIGHT_UNTIL;
    private static final DustParticleOptions GILT = new DustParticleOptions(new Vector3f(1.0F, 0.84F, 0.55F), 1.5F);
    private static final int RUN_FROM = 30;
    /** He stands ready from here until the run, and goes over the crescent head first between these two. */
    private static final int READY_FROM = 6;
    private static final int VAULT_FROM = 113;
    private static final int VAULT_UNTIL = 125;
    /** How long he stays down on one knee where he lands, before he stands to watch her fall. */
    private static final int KNEEL_TICKS = 30;
    private static final int LEAP_FROM = 144;
    private static final int LEAP_UNTIL = 172;
    private static final int LAND_UNTIL = KILL + 24;
    private static final double RUN_TO = 4.4D;
    /** Where the one who reaches her holds on: against her chest, face to what was her face. */
    private static final double CLING = 0.62D;
    private static final double CLING_HEIGHT = 2.15D;
    private static final int BLADE_STRIKES = 60;
    private static final int GRAVES_OPEN = 88;
    private static final int CRESCENTS_FLY = 110;
    private static final int CRESCENTS_ARRIVE = 119;
    private static final int SWEEP_LANDS = 148;
    /** The lane each of the others runs in, and the tick on which each is thrown back. */
    private static final double[] LANES = {-1.1D, 5.2D, -5.4D, 3.3D, -3.4D};
    private static final int[] STRUCK = {BLADE_STRIKES, GRAVES_OPEN, CRESCENTS_ARRIVE, SWEEP_LANDS + 1, SWEEP_LANDS + 1};
    private static final int FLIGHT = 16;
    private static final int GET_UP = KILL + 16;

    @Nullable
    private static Kind kind;
    @Nullable
    private static GoddessOfDeath star;
    @Nullable
    private static CinematicCamera camera;
    private static CameraType formerView = CameraType.FIRST_PERSON;
    private static int clock;
    private static int lastShot;
    private static Vec3 origin = Vec3.ZERO;
    private static Vec3 forward = new Vec3(0.0D, 0.0D, 1.0D);
    private static Vec3 right = new Vec3(1.0D, 0.0D, 0.0D);
    private static float bearing;
    /** Where the player was looking from when the cinematic took the camera, to leave from and come back to. */
    private static Vec3 seat = Vec3.ZERO;
    private static float seatYaw;
    private static float seatPitch;
    private static float fov = 70.0F;
    private static float lastFov = 70.0F;
    private static float shake;
    private static float flash;
    private static int flashColour = 0xFFFFFF;
    /** Counts down after a cinematic, while the black it ended on lifts. */
    private static int afterglow;
    private static String[] words = new String[0];
    private static int wordsFrom;
    private static int wordsUntil;

    @Nullable
    private static Puppet hero;
    private static final List<Puppet> others = new ArrayList<>();
    /** Entities made for show on this client, with the tick of the cinematic on which each is taken away again. */
    private static final List<Prop> props = new ArrayList<>();
    private static int nextPropId = -9_400_000;

    private record Prop(Entity entity, int until) {
    }

    /** Where the camera is and what it looks at. */
    private record Shot(int id, Vec3 from, Vec3 at, float fov) {
    }

    public static boolean active() {
        return kind != null;
    }

    // ------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            forget();
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        if (afterglow > 0) {
            afterglow--;
        }
        flash = Math.max(0.0F, flash - 0.09F);
        shake *= 0.86F;
        if (kind == null) {
            if (minecraft.getCameraEntity() instanceof CinematicCamera) {
                minecraft.setCameraEntity(minecraft.player);
            }
            look(minecraft);
            return;
        }
        GoddessOfDeath goddess = star;
        if (goddess == null || goddess.isRemoved() || goddess.level != minecraft.level || !playing(kind, goddess)) {
            end(minecraft);
            return;
        }
        clock = kind == Kind.UNVEILING ? goddess.clientActionTicks() : goddess.dyingTicks;
        if (kind == Kind.UNVEILING) {
            unveilingTick(minecraft, goddess, clock);
        } else {
            finaleTick(minecraft, goddess, clock);
        }
        for (int i = props.size() - 1; i >= 0; i--) {
            if (clock >= props.get(i).until()) {
                minecraft.level.removeEntity(props.remove(i).entity().getId(), Entity.RemovalReason.DISCARDED);
            }
        }
        Shot shot = kind == Kind.UNVEILING ? unveilingShot(clock) : finaleShot(clock);
        aim(minecraft, shot);
        // The player comes back looking the way they were, whatever the mouse did meanwhile.
        minecraft.player.setYRot(seatYaw);
        minecraft.player.setXRot(seatPitch);
        minecraft.player.yRotO = seatYaw;
        minecraft.player.xRotO = seatPitch;
        keepInTouch(minecraft);
    }

    /** Looks for a cinematic of hers that has begun within sight. */
    private static void look(Minecraft minecraft) {
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof GoddessOfDeath goddess && goddess.distanceToSqr(minecraft.player) < RANGE * RANGE) {
                for (Kind each : Kind.values()) {
                    if (playing(each, goddess)) {
                        begin(minecraft, each, goddess);
                        return;
                    }
                }
            }
        }
    }

    private static boolean playing(Kind which, GoddessOfDeath goddess) {
        if (which == Kind.UNVEILING) {
return goddess.isAlive() && goddess.getAction() == GoddessAction.UNVEILING
                    && goddess.clientActionTicks() >= UNVEIL_FROM && goddess.clientActionTicks() < UNVEIL_END;
        }
        return goddess.isEternal() && goddess.dyingTicks > 0 && goddess.dyingTicks < FINALE_END;
    }

    private static void begin(Minecraft minecraft, Kind which, GoddessOfDeath goddess) {
        kind = which;
        star = goddess;
        origin = goddess.position();
        CompoundTag cast = goddess.finale();
bearing = which == Kind.FINALE && cast.contains("Bearing") ? cast.getFloat("Bearing") : goddess.settledYaw();
        forward = Vec3.directionFromRotation(0.0F, bearing);
        right = Vec3.directionFromRotation(0.0F, bearing + 90.0F);
        seat = minecraft.player.getEyePosition();
        seatYaw = minecraft.player.getYRot();
        seatPitch = minecraft.player.getXRot();
        formerView = minecraft.options.getCameraType();
        minecraft.options.setCameraType(CameraType.FIRST_PERSON);
        camera = new CinematicCamera(minecraft.level);
        camera.place(seat, seatYaw, seatPitch, true);
        minecraft.setCameraEntity(camera);
        lastShot = -1;
        fov = lastFov = 70.0F;
        shake = 0.0F;
        afterglow = 0;
        clock = which == Kind.UNVEILING ? goddess.clientActionTicks() : goddess.dyingTicks;
        if (which == Kind.UNVEILING) {
            words = I18n.get("cinematic.deathgoddess.unveiling").split(" ");
            wordsFrom = WORDS_FROM;
            wordsUntil = UNVEIL_END;
            // The player stays where they stood, for the shots wide enough to have them in.
            hero = puppet(minecraft, minecraft.player.getUUID());
            if (hero != null) {
                hero.place(minecraft.player.position(), 0.0D, minecraft.player.getYRot(), minecraft.player.getXRot());
            }
        } else {
            words = I18n.get("cinematic.deathgoddess.finale").split(" ");
            wordsFrom = KILL + 34;
            wordsUntil = KILL + 132;
            castFinale(minecraft, cast);
            flash(0x9B0A12, 1.0F);
        }
    }

    private static void end(Minecraft minecraft) {
        if (minecraft.level != null) {
            for (Prop prop : props) {
                minecraft.level.removeEntity(prop.entity().getId(), Entity.RemovalReason.DISCARDED);
            }
            if (minecraft.getCameraEntity() == camera && minecraft.player != null) {
                minecraft.setCameraEntity(minecraft.player);
            }
        }
        minecraft.options.setCameraType(formerView);
        // Seen through to its end, her death in the last phase is followed by the last words.
        boolean over = kind == Kind.FINALE && clock >= FINALE_END - 3;
        forget();
        afterglow = 12;
        if (over) {
            Epilogue.open(minecraft);
        }
    }

    private static void forget() {
        kind = null;
        star = null;
        camera = null;
        hero = null;
        others.clear();
        props.clear();
    }

    // ------------------------------------------------------------------ the stage

    /** A point given by how far in front of her it is, how far to her right, and how high off her ground. */
    private static Vec3 at(double ahead, double aside, double up) {
        return origin.add(forward.scale(ahead)).add(right.scale(aside)).add(0.0D, up, 0.0D);
    }

    /** The same, standing on whatever ground is there. */
    private static Vec3 onGround(ClientLevel level, double ahead, double aside, double up) {
        Vec3 flat = at(ahead, aside, 1.0D);
        Vec3 ground = DeathMagic.ground(level, flat);
        return new Vec3(flat.x, (ground == flat ? origin.y : ground.y) + up, flat.z);
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    /** From a to b between two ticks, eased at both ends. */
    private static double glide(float t, float from, float until, double a, double b) {
        return Mth.lerp(smooth((t - from) / (until - from)), a, b);
    }

    private static Vec3 glide(float t, float from, float until, Vec3 a, Vec3 b) {
        return a.lerp(b, smooth((t - from) / (until - from)));
    }

    private static void aim(Minecraft minecraft, Shot shot) {
        CinematicCamera cam = camera;
        if (cam == null) {
            return;
        }
        if (minecraft.getCameraEntity() != cam) {
            minecraft.setCameraEntity(cam);
        }
        Vec3 to = shot.at().subtract(shot.from());
        float yaw = (float) (Mth.atan2(-to.x, to.z) * Mth.RAD_TO_DEG);
        float pitch = (float) (-Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG);
        boolean cut = shot.id() != lastShot;
        lastShot = shot.id();
        Vec3 from = shot.from();
        if (shake > 0.01F) {
            from = from.add((Math.random() - 0.5D) * shake * 0.2D, (Math.random() - 0.5D) * shake * 0.2D,
                    (Math.random() - 0.5D) * shake * 0.2D);
            yaw += (float) (Math.random() - 0.5D) * shake * 2.0F;
            pitch += (float) (Math.random() - 0.5D) * shake * 2.0F;
        }
        cam.place(from, yaw, pitch, cut);
        lastFov = cut ? shot.fov() : fov;
        fov = shot.fov();
    }

    private static void flash(int colour, float strength) {
        flashColour = colour;
        flash = strength;
    }

    private static void sound(Vec3 where, SoundEvent sound, float volume, float pitch) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            level.playLocalSound(where.x, where.y, where.z, sound, SoundSource.HOSTILE, volume, pitch, false);
        }
    }

    private static void burst(ClientLevel level, ParticleOptions type, Vec3 where, int count, double spread, double speed) {
        for (int i = 0; i < count; i++) {
            level.addParticle(type, true, where.x + (Math.random() - 0.5D) * spread, where.y + (Math.random() - 0.5D) * spread,
                    where.z + (Math.random() - 0.5D) * spread, (Math.random() - 0.5D) * speed, Math.random() * speed,
                    (Math.random() - 0.5D) * speed);
        }
    }

    /** Puts something made for show into the level until the given tick of the cinematic. */
    private static void prop(ClientLevel level, Entity entity, int until) {
        entity.setId(nextPropId--);
        if (nextPropId < -9_900_000) {
            nextPropId = -9_400_000;
        }
        level.putNonPlayerEntity(entity.getId(), entity);
        props.add(new Prop(entity, until));
    }

    @Nullable
    private static Puppet puppet(Minecraft minecraft, UUID id) {
        ClientLevel level = minecraft.level;
        if (level == null) {
            return null;
        }
        Player real = level.getPlayerByUUID(id);
        if (real instanceof AbstractClientPlayer client) {
            return new Puppet(level, client.getGameProfile(), client);
        }
        // Out of sight: their skin is still known from the player list, their weapon is not.
        PlayerInfo info = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfo(id);
        GameProfile profile = info == null ? null : info.getProfile();
        return profile == null ? null : new Puppet(level, profile, null);
    }

    // ------------------------------------------------------------------ the unveiling

    private static void unveilingTick(Minecraft minecraft, GoddessOfDeath goddess, int t) {
        ClientLevel level = minecraft.level;
        Vec3 face = at(0.3D, 0.0D, t < TEAR ? 3.65D : 4.15D);
        turn(goddess);
if (hero != null) {
            hero.place(hero.position(), 0.0D, hero.getYRot(), hero.getXRot());
        }
        if (t >= 76 && t < TEAR) {
            // She strains at it, and it holds, and holds.
            shake = Math.max(shake, 0.25F + (t - 76) * 0.012F);
        }
        if (t == TEAR) {
            flash(0xFFFFFF, 1.0F);
            shake = 2.6F;
            // Behind her and to the sides, where the veil went: nothing between the camera and what it was hiding.
            burst(level, SHRED, at(-0.6D, 0.0D, 4.2D), 40, 1.6D, 0.3D);
}
        // One eye after another, each with its own small wet sound.
        int opened = t - TEAR - 5;
        if (opened >= 0 && opened % 4 == 0 && opened < 40) {
            sound(face, ModSounds.EYE_CAST.get(), 0.9F, 0.6F + opened * 0.012F);
        }
        if (t == TEAR + 46) {
            sound(face, ModSounds.WATCHED.get(), 1.0F, 0.8F);
        }
        int word = t - wordsFrom;
        if (word >= 0 && word % WORD_EVERY == 0 && word / WORD_EVERY < words.length) {
            // Each word lands like a slow heartbeat.
            sound(camera == null ? face : camera.position(), ModSounds.KNELL.get(), 0.35F, 0.5F);
        }
        if (t > TEAR && t % 2 == 0) {
            level.addParticle(ParticleTypes.SMOKE, face.x + (Math.random() - 0.5D) * 0.4D, face.y - 0.2D,
                    face.z + (Math.random() - 0.5D) * 0.4D, 0.0D, -0.03D, 0.0D);
        }
    }

    /**
     * Out of the player's eyes to a wide shot of her; in, slowly, as she lifts her head and takes hold
     * of the veil; a cut to her face the instant it tears; then back and up as she opens her arms.
     */
    private static Shot unveilingShot(int t) {
        Vec3 chest = at(0.0D, 0.0D, 2.6D);
        Vec3 wide = at(9.5D, 2.6D, 2.2D);
        Vec3 near = at(6.0D, 1.3D, 2.9D);
Vec3 close = at(3.0D, -0.5D, 3.6D);
        if (t < 32) {
            Vec3 seen = seat.add(Vec3.directionFromRotation(seatPitch, seatYaw).scale(8.0D));
            return new Shot(0, glide(t, UNVEIL_FROM, 32, seat, wide), glide(t, UNVEIL_FROM, 26, seen, chest), 70.0F);
        }
        if (t < 74) {
            return new Shot(0, glide(t, 32, 74, wide, near), glide(t, 32, 74, chest, at(0.0D, 0.0D, 3.1D)),
                    (float) glide(t, 32, 74, 70.0D, 60.0D));
        }
if (t < TEAR) {
            return new Shot(0, glide(t, 74, TEAR - 4, near, close),glide(t, 74, TEAR - 4, at(0.0D, 0.0D, 3.1D), at(0.25D, 0.0D, 3.65D)),
                    (float) glide(t, 74, TEAR, 60.0D, 46.0D));
        }
Vec3 eyes = at(0.25D, 0.0D, 4.12D);
        if (t < TEAR + 40) {
            // Nothing in the frame but the dark and what is in it.
return new Shot(1, glide(t, TEAR, TEAR + 40, at(2.0D, 0.0D, 4.1D), at(1.75D, 0.2D, 4.2D)),
                    glide(t, TEAR, TEAR + 40, eyes, at(0.25D, 0.0D, 4.22D)), 26.0F);
        }
        if (t < UNVEIL_END - 12) {
return new Shot(1, glide(t, TEAR + 40, UNVEIL_END - 16, at(1.75D, 0.2D, 4.2D), at(9.0D, -3.2D, 2.6D)),
                    glide(t, TEAR + 40, UNVEIL_END - 16, at(0.25D, 0.0D, 4.22D), at(0.0D, 0.0D, 3.9D)),
                    (float) glide(t, TEAR + 40, UNVEIL_END - 16, 26.0D, 72.0D));
        }
        return new Shot(1, at(9.0D, -3.2D, 2.6D), at(0.0D, 0.0D, 3.9D), 72.0F);
    }

    // ------------------------------------------------------------------ the finale

    private static void castFinale(Minecraft minecraft, CompoundTag cast) {
        UUID finisher = cast.hasUUID("Finisher") ? cast.getUUID("Finisher") : minecraft.player.getUUID();
        hero = puppet(minecraft, finisher);
        if (hero == null) {
            hero = puppet(minecraft, minecraft.player.getUUID());
        }
        ListTag list = cast.getList("Others", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < list.size() && others.size() < LANES.length; i++) {
            Puppet other = puppet(minecraft, NbtUtils.loadUUID(list.get(i)));
            if (other != null) {
                others.add(other);
            }
        }
    }

    private static double heroAhead(float t) {
        if (t <= RUN_FROM) {
            return START;
        }
        if (t <= LEAP_FROM) {
            return Mth.lerp((t - RUN_FROM) / (LEAP_FROM - RUN_FROM), START, RUN_TO);
        }
        if (t <= LEAP_UNTIL) {
            return glide(t, LEAP_FROM, LEAP_UNTIL, RUN_TO, CLING);
        }
        if (t <= KILL) {
            return CLING;
        }
        return glide(t, KILL, LAND_UNTIL, CLING, 6.0D);
    }

    /** The sidesteps: right, off the line of the blade; left, off the grave; and back to the middle for the last run. */
    private static double heroAside(float t) {
        if (t < 46) {
            return 0.0D;
        }
        if (t < 74) {
            return glide(t, 46, 57, 0.0D, 2.7D);
        }
        if (t < 124) {
            return glide(t, 74, 85, 2.7D, -2.5D);
        }
        return glide(t, 124, 142, -2.5D, 0.0D);
    }

    private static double heroUp(float t) {
        if (t >= VAULT_FROM && t <= VAULT_UNTIL) {
            // Over the crescent, high enough to go over it head first.
            return 1.9D * Mth.sin(Mth.PI * (t - VAULT_FROM) / (VAULT_UNTIL - VAULT_FROM));
        }
        if (t >= LEAP_FROM && t <= LEAP_UNTIL) {
            float s = (t - LEAP_FROM) / (LEAP_UNTIL - LEAP_FROM);
            return CLING_HEIGHT * s + 2.7D * Mth.sin(Mth.PI * s);
        }
        if (t > LEAP_UNTIL && t <= KILL) {
            return CLING_HEIGHT;
        }
        if (t > KILL && t <= LAND_UNTIL) {
            float s = (t - KILL) / (LAND_UNTIL - KILL);
            return CLING_HEIGHT * (1.0F - s) + 1.7D * Mth.sin(Mth.PI * s);
        }
        return 0.0D;
    }

    private static Vec3 heroAt(ClientLevel level, float t) {
        return onGround(level, heroAhead(t), heroAside(t), heroUp(t));
    }

    /** What the one in front is doing; nothing is a player's own way of standing. */
    @Nullable
    private static PuppetPose.Stance heroStance(int t) {
        if (t < READY_FROM) {
            return null;
        }
        if (t <= RUN_FROM) {
            return PuppetPose.Stance.READY;
        }
        if (t >= VAULT_FROM && t <= VAULT_UNTIL) {
            return PuppetPose.Stance.TUCK;
        }
        if (t < LEAP_FROM) {
            return PuppetPose.Stance.RUN;
        }
        if (t <= LEAP_UNTIL) {
            return PuppetPose.Stance.LEAP;
        }
        if (t <= KILL) {
            return PuppetPose.Stance.CLING;
        }
        if (t <= LAND_UNTIL) {
            return PuppetPose.Stance.TUCK;
        }
        return t <= LAND_UNTIL + KNEEL_TICKS ? PuppetPose.Stance.KNEEL : null;
    }

    /** Head over heels, in degrees: forwards over the crescent, and backwards off her once the blow is struck. */
    private static float heroFlip(float t) {
        if (t >= VAULT_FROM && t <= VAULT_UNTIL) {
            return -360.0F * smooth((t - VAULT_FROM) / (VAULT_UNTIL - VAULT_FROM));
        }
        if (t >= LEAP_FROM && t <= LEAP_UNTIL) {
            // Back under the weapon on the way up, over it on the way down.
            float s = (t - LEAP_FROM) / (LEAP_UNTIL - LEAP_FROM);
            return (s < 0.5F ? 14.0F : 28.0F) * Mth.sin(Mth.TWO_PI * s);
        }
        if (t > KILL && t <= LAND_UNTIL) {
            return 360.0F * smooth((t - KILL) / (LAND_UNTIL - KILL));
        }
        return 0.0F;
    }

    /** How far she has swung him out, hanging off her by one hand: once with the shove, once more as she gathers herself. */
    private static float heroFling(float t) {
        return Math.max(jolt(t, LEAP_UNTIL + 12, LEAP_UNTIL + 30, 0.9F), jolt(t, LEAP_UNTIL + 33, LEAP_UNTIL + 45, 0.5F));
    }

    /** Out fast and back slowly. */
    private static float jolt(float t, float from, float until, float amount) {
        if (t <= from || t >= until) {
            return 0.0F;
        }
        return amount * Mth.sin(Mth.PI * Mth.sqrt((t - from) / (until - from)));
    }

    private static double otherUp(int i, float t) {
        int struck = STRUCK[i];
        if (t <= struck) {
            return 0.0D;
        }
        float s = Mth.clamp((t - struck) / FLIGHT, 0.0F, 1.0F);
        return (struck > SWEEP_LANDS ? 3.2D : 2.2D) * Mth.sin(Mth.PI * s);
    }

    /** One of the others: in their lane a little behind the hero, until they are thrown back and stay down. */
    private static Vec3 otherAt(ClientLevel level, int i, float t) {
        int struck = STRUCK[i];
        float running = Math.min(t, struck);
        double ahead = Math.max(heroAhead(running - behind(i)), RUN_TO) + 0.9D;
        if (t <= struck) {
            return onGround(level, ahead, LANES[i], 0.0D);
        }
        boolean swept = struck > SWEEP_LANDS;
        float s = Mth.clamp((t - struck) / FLIGHT, 0.0F, 1.0F);
        float out = 1.0F - (1.0F - s) * (1.0F - s);
        double thrown = (swept ? 10.0D : 6.5D) * out;
        return onGround(level, ahead + thrown, LANES[i] + Math.signum(LANES[i]) * 2.5D * out, otherUp(i, t));
    }

    /** How many ticks after the one in front each of the others sets off. */
    private static float behind(int i) {
        return 3.0F + i * 2.0F;
    }

    @Nullable
    private static PuppetPose.Stance otherStance(int i, int t) {
        if (t < READY_FROM) {
            return null;
        }
        if (t <= RUN_FROM + behind(i)) {
            return PuppetPose.Stance.READY;
        }
        if (t < STRUCK[i]) {
            return PuppetPose.Stance.RUN;
        }
        // Sprawled a little before the ground, so that they are down when they reach it.
        if (t < STRUCK[i] + FLIGHT - 4) {
            return PuppetPose.Stance.THROWN;
        }
        return t < GET_UP + i * 5 ? PuppetPose.Stance.DOWN : PuppetPose.Stance.KNEEL;
    }

    /** Thrown onto their backs, the ones the sweep takes turning right over on the way; and up again onto a knee. */
    private static float otherFlip(int i, float t) {
        int struck = STRUCK[i];
        if (t <= struck) {
            return 0.0F;
        }
        if (t < struck + FLIGHT) {
            return (struck > SWEEP_LANDS ? 450.0F : 90.0F) * (t - struck) / FLIGHT;
        }
        return 90.0F * (1.0F - smooth((t - (GET_UP + i * 5)) / 8.0F));
    }

    /** A foot comes down: dust, and the sound of whatever it came down on. */
    private static void footfall(ClientLevel level, Puppet puppet, float volume) {
        level.addParticle(ParticleTypes.POOF, puppet.getX(), puppet.getY() + 0.05D, puppet.getZ(), 0.0D, 0.02D, 0.0D);
        BlockPos under = new BlockPos(puppet.getX(), puppet.getY() - 0.2D, puppet.getZ());
        BlockState ground = level.getBlockState(under);
        if (!ground.isAir()) {
            sound(puppet.position(), ground.getSoundType(level, under, puppet).getStepSound(), volume,
                    0.85F + (float) Math.random() * 0.3F);
        }
    }

    /** She faces the way the cinematic was laid out for, whatever her head would rather do. */
    private static void turn(GoddessOfDeath goddess) {
        goddess.setYRot(bearing);
        goddess.yRotO = bearing;
        goddess.yBodyRot = bearing;
        goddess.yBodyRotO = bearing;
        goddess.yHeadRot = bearing;
        goddess.yHeadRotO = bearing;
    }

    private static void finaleTick(Minecraft minecraft, GoddessOfDeath goddess, int t) {
        ClientLevel level = minecraft.level;
        Vec3 face = at(0.3D, 0.0D, 3.6D);
        float toHer = bearing + 180.0F;
        turn(goddess);

        Puppet lead = hero;
        if (lead != null) {
            lead.place(heroAt(level, t), heroUp(t), toHer, watching(t, 0));
            lead.setSprinting(t > RUN_FROM && t < LEAP_FROM);
            lead.act(heroStance(t));
            lead.flip(heroFlip(t));
            lead.fling(heroFling(t));
            if (lead.stepped() && heroUp(t) < 0.05D) {
                footfall(level, lead, 0.5F);
            }
            // Every time he leaves the ground or comes back to it, it shows.
            if (t == RUN_FROM + 1 || t == VAULT_FROM || t == VAULT_UNTIL || t == LEAP_FROM) {
                burst(level, ParticleTypes.POOF, lead.position().add(0.0D, 0.1D, 0.0D), t == LEAP_FROM ? 14 : 8, 0.7D, 0.04D);
            }
            if (t == LAND_UNTIL) {
                burst(level, ParticleTypes.POOF, lead.position().add(0.0D, 0.1D, 0.0D), 26, 1.6D, 0.06D);
                sound(lead.position(), SoundEvents.PLAYER_BIG_FALL, 1.0F, 0.8F);
                shake = Math.max(shake, 0.8F);
            }
        }
        for (int i = 0; i < others.size(); i++) {
            Puppet other = others.get(i);
            other.place(otherAt(level, i, t), otherUp(i, t), toHer, watching(t, i + 1));
            other.setSprinting(t > RUN_FROM && t < STRUCK[i]);
            other.act(otherStance(i, t));
            other.flip(otherFlip(i, t));
            if (other.stepped()) {
                footfall(level, other, 0.25F);
            }
            if (t == STRUCK[i]) {
                other.flinch();
                sound(other.position(), SoundEvents.PLAYER_HURT, 1.0F, 1.0F);
                burst(level, CRIMSON, other.position().add(0.0D, 1.0D, 0.0D), 16, 0.8D, 0.1D);
            }
            if (t == STRUCK[i] + FLIGHT) {
                burst(level, ParticleTypes.POOF, other.position().add(0.0D, 0.1D, 0.0D), 10, 1.2D, 0.04D);
                sound(other.position(), SoundEvents.PLAYER_SMALL_FALL, 0.8F, 0.9F);
            }
        }

        switch (t) {
            // She cuts down the line they are running along; the one in front steps out of it.
            case 24 -> {
                goddess.perform(GoddessAction.SEVERANCE);
                sound(origin, ModSounds.CAST_BLADE.get(), 3.0F, 1.0F);
            }
            case BLADE_STRIKES - 26 -> {
                for (float turn : new float[]{0.0F, -20.0F, 20.0F}) {
                    prop(level, DeathSigil.line(level, null, at(1.5D, 0.0D, 0.0D), bearing + turn, 30.0F, 2.6F, 26, 0.0F,
                            DeathSigil.BLADE), BLADE_STRIKES + DeathSigil.FADE_TICKS);
                }
            }
            case BLADE_STRIKES -> {
                sound(at(14.0D, 0.0D, 0.0D), ModSounds.BLADE_WAVE.get(), 4.0F, 1.0F);
                shake = 0.9F;
            }
            // Graves open where they will be; they are not there.
            case 52 -> {
                goddess.perform(GoddessAction.GRAVE_BLOOM);
                sound(origin, ModSounds.CAST_SIGIL.get(), 3.0F, 1.0F);
            }
            case GRAVES_OPEN - 26 -> {
                double ahead = heroAhead(GRAVES_OPEN);
                double[][] graves = {{ahead, 2.7D}, {ahead + 1.5D, LANES[1]}, {ahead - 4.0D, -6.0D}, {ahead + 5.0D, -2.0D},
                        {ahead - 5.0D, 5.5D}};
                for (double[] grave : graves) {
                    prop(level, DeathSigil.disc(level, null, at(grave[0], grave[1], 0.0D), 2.6F, 26, 0.0F, DeathSigil.PILLAR),
                            GRAVES_OPEN + DeathSigil.FADE_TICKS);
                }
            }
            case GRAVES_OPEN -> {
                sound(at(heroAhead(GRAVES_OPEN), 0.0D, 0.0D), ModSounds.SIGIL_ERUPT.get(), 4.0F, 1.0F);
                shake = 0.9F;
            }
            // Crescents, low over the ground: one for each of them, and the one in front goes over his.
            case CRESCENTS_FLY - 20 -> {
                goddess.perform(GoddessAction.CRESCENTS);
                sound(origin, ModSounds.CAST_BLADE.get(), 3.0F, 1.1F);
            }
            case CRESCENTS_FLY -> {
                Vec3 from = at(1.4D, 0.0D, 0.4D);
                double ahead = heroAhead(CRESCENTS_ARRIVE);
                double[][] marks = {{ahead, heroAside(CRESCENTS_ARRIVE)}, {ahead + 1.5D, LANES[2]}, {ahead, 6.5D}};
                for (double[] mark : marks) {
                    Vec3 to = at(mark[0], mark[1], 0.4D).subtract(from);
                    float speed = (float) (to.length() / (CRESCENTS_ARRIVE - CRESCENTS_FLY));
                    prop(level, DeathBolt.crescent(level, goddess, from, to, speed, 0.0F), CRESCENTS_FLY + 30);
                }
                sound(origin, ModSounds.BLADE_WAVE.get(), 3.0F, 1.2F);
            }
            // All six arms, at whoever is left in reach. Only one of them is in the air.
            case SWEEP_LANDS - 20 -> {
                goddess.perform(GoddessAction.SWEEP);
                if (lead != null) {
                    lead.strike();
                }
            }
            case SWEEP_LANDS -> {
                sound(origin, ModSounds.SWEEP.get(), 3.0F, 0.8F);
                burst(level, ParticleTypes.SWEEP_ATTACK, at(3.0D, 0.0D, 1.6D), 8, 3.0D, 0.0D);
                shake = 1.2F;
            }
            case LEAP_UNTIL -> {
                sound(face, SoundEvents.PLAYER_ATTACK_STRONG, 1.5F, 0.8F);
                sound(face, ModSounds.HURT.get(), 3.0F, 1.0F);
                shake = 1.4F;
                if (lead != null) {
                    lead.strike();
                }
            }
            // She tries to throw him off, and cannot.
            case LEAP_UNTIL + 8 -> goddess.perform(GoddessAction.REPEL);
            case LEAP_UNTIL + 30 -> goddess.perform(GoddessAction.PHASE);
            case KILL - 40, KILL - 22 -> {
                if (lead != null) {
                    lead.strike();
                }
                sound(face, SoundEvents.PLAYER_ATTACK_CRIT, 1.5F, 0.9F);
                sound(face, ModSounds.HURT.get(), 3.0F, 0.9F);
                burst(level, CRIMSON, face, 30, 0.8D, 0.2D);
                burst(level, DARK, face, 20, 0.6D, 0.15D);
                shake = 1.2F;
            }
            case KILL - 5 -> {
                if (lead != null) {
                    lead.strike();
                }
            }
            case KILL -> {
                sound(face, SoundEvents.PLAYER_ATTACK_CRIT, 2.0F, 0.7F);
                sound(face, ModSounds.GAZE_RELEASE.get(), 4.0F, 0.6F);
                burst(level, CRIMSON, face, 120, 1.6D, 0.5D);
                burst(level, DARK, face, 80, 1.2D, 0.4D);
                burst(level, ParticleTypes.LARGE_SMOKE, face, 40, 1.0D, 0.15D);
                flash(0xFFFFFF, 1.0F);
                shake = 3.0F;
            }
            default -> {
            }
        }
        if (t > LEAP_UNTIL && t < KILL && t % 2 == 0) {
            level.addParticle(DARK, face.x + (Math.random() - 0.5D) * 0.5D, face.y + (Math.random() - 0.5D) * 0.5D,
                    face.z + (Math.random() - 0.5D) * 0.5D, 0.0D, 0.0D, 0.0D);
        }
        if (t > KILL && t < KILL + 60 && t % 2 == 0) {
            // The eyes go out one by one.
            burst(level, CRIMSON, at(0.0D, 0.0D, 3.0D - (t - KILL) * 0.03D), 4, 1.4D, 0.1D);
        }
        if (t > KILL) {
            lastLight(level, t - KILL);
        }
    }

    /** How far up her threads have hauled her so many ticks after the blow, in blocks; the same curve her animation follows. */
    private static double hauled(float c) {
        float[] ticks = {0.0F, 40.0F, 84.0F, 112.0F, 160.0F, 200.0F, 260.0F, 330.0F};
        float[] blocks = {0.0F, -0.5F, -0.56F, 0.75F, 1.75F, 2.1F, 2.75F, 3.4F};
        for (int i = 1; i < ticks.length; i++) {
            if (c <= ticks[i]) {
                return Mth.lerp((c - ticks[i - 1]) / (ticks[i] - ticks[i - 1]), blocks[i - 1], blocks[i]);
            }
        }
        return blocks[blocks.length - 1];
    }

    /** A ring of particles on the flat, thrown outward. */
    private static void ring(ClientLevel level, ParticleOptions type, Vec3 center, double radius, int count, double speed) {
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * (i + Math.random()) / count;
            level.addParticle(type, true, center.x + Math.cos(angle) * radius, center.y, center.z + Math.sin(angle) * radius,
                    Math.cos(angle) * speed, 0.0D, Math.sin(angle) * speed);
        }
    }

    /**
     * Her end, after the blow: everything that her own animation and the sky do not show by themselves.
     * She folds over the wound and it pours out of her; the threads that held her up through the whole
     * fight let go one at a time; the eye beyond the sky looks at her once more; and then, from the
     * feet up, she is light, and then she is not there.
     */
    private static void lastLight(ClientLevel level, int c) {
        double lift = hauled(c);
        Vec3 chest = at(0.0D, 0.0D, 2.4D + lift);
        if (c >= 40 && c < 92) {
            // Doubled over: the dark she was full of runs out of her and spreads on the ground.
            if (c == 40) {
                sound(chest, ModSounds.HURT.get(), 3.0F, 0.6F);
            }
            if (c % 2 == 0) {
                burst(level, DARK, at(0.7D, 0.0D, 2.2D + lift), 3, 0.7D, 0.04D);
                level.addParticle(ParticleTypes.LARGE_SMOKE, true, origin.x + (Math.random() - 0.5D), origin.y + 2.0D,
                        origin.z + (Math.random() - 0.5D), 0.0D, -0.08D, 0.0D);
            }
            if (c % 4 == 0) {
                ring(level, ParticleTypes.SMOKE, at(0.0D, 0.0D, 0.15D), 0.8D + (c - 40) * 0.11D, 16, 0.02D);
            }
        }
        for (int i = 0; i <= THREADS_SNAP.length; i++) {
            int when = i < THREADS_SNAP.length ? THREADS_SNAP[i] : LAST_THREAD;
            if (c != when) {
                continue;
            }
            // A thread parts: the sound of it, and the loose end falling out of the sky past her.
            sound(chest, ModSounds.THREAD_YANK.get(), 2.5F, i < THREADS_SNAP.length ? 0.75F + i * 0.09F : 0.55F);
            double side = (i % 2 == 0 ? -1.0D : 1.0D) * (0.9D + (i % 3) * 0.45D);
            Vec3 wrist = at(0.2D, side, 3.2D + lift);
            for (int k = 0; k < 30; k++) {
                level.addParticle(DARK, true, wrist.x + (Math.random() - 0.5D) * 0.15D, wrist.y + k * 0.55D,
                        wrist.z + (Math.random() - 0.5D) * 0.15D, 0.0D, -0.05D - k * 0.006D, 0.0D);
            }
            burst(level, SHRED, wrist, 8, 0.5D, 0.1D);
            shake = Math.max(shake, 0.45F);
        }
        if (c == EYE_LOOKS) {
            // What watched the whole fight looks at her alone.
            prop(level, EyeBeam.show(level, at(0.0D, 0.0D, 0.0D), 26, LIGHT_UNTIL - EYE_LOOKS + 8, 2.6F), KILL + LIGHT_UNTIL + 10);
            sound(at(0.0D, 0.0D, 12.0D), ModSounds.BEAM_OPEN.get(), 4.0F, 0.6F);
        }
        if (c >= LIGHT_FROM && c < LIGHT_UNTIL) {
            // The line between what is still her and what is already light climbs her; everything above it sheds motes.
            float taken = (c - LIGHT_FROM) / (float) (LIGHT_UNTIL - LIGHT_FROM);
            double line = Mth.lerp(taken, 0.5D, 12.5D);
            double reach = line < lift + 2.0D ? 1.2D : 3.2D;
            for (int i = 0; i < 9; i++) {
                double angle = Math.random() * Math.PI * 2.0D;
                double radius = Math.sqrt(Math.random()) * reach;
                double x = origin.x + Math.cos(angle) * radius;
                double z = origin.z + Math.sin(angle) * radius;
                double y = origin.y + line + (Math.random() - 0.3D) * 0.8D;
                switch (i % 3) {
                    case 0 -> level.addParticle(ParticleTypes.END_ROD, true, x, y, z, Math.cos(angle) * 0.01D,
                            0.05D + Math.random() * 0.12D, Math.sin(angle) * 0.01D);
                    case 1 -> level.addParticle(GILT, true, x, y, z, 0.0D, 0.0D, 0.0D);
                    default -> level.addParticle(ParticleTypes.WHITE_ASH, true, x, y, z, 0.0D, 0.04D, 0.0D);
                }
            }
            if (c % 3 == 0) {
                // And what she kept all this time goes up past her, out through the wound in the sky.
                level.addParticle(ParticleTypes.SOUL, true, origin.x + (Math.random() - 0.5D) * 2.4D, origin.y + 0.4D + Math.random() * line,
                        origin.z + (Math.random() - 0.5D) * 2.4D, 0.0D, 0.16D + Math.random() * 0.14D, 0.0D);
            }
            if (c % 10 == 0) {
                ring(level, ParticleTypes.END_ROD, at(0.0D, 0.0D, 0.2D), 1.4D, 14, 0.07D);
            }
        }
        if (c == LIGHT_UNTIL) {
            // Gone. A light with nothing in the middle of it, and a wind outward along the ground.
            flash(0xFFF2DC, 1.0F);
            shake = Math.max(shake, 1.8F);
            Vec3 last = at(0.0D, 0.0D, 4.0D + lift);
            burst(level, ParticleTypes.END_ROD, last, 160, 2.5D, 0.5D);
            burst(level, GILT, last, 120, 5.0D, 0.0D);
            ring(level, ParticleTypes.END_ROD, at(0.0D, 0.0D, 0.3D), 1.5D, 70, 0.55D);
            ring(level, ParticleTypes.POOF, at(0.0D, 0.0D, 0.2D), 2.5D, 50, 0.4D);
            ring(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, at(0.0D, 0.0D, 0.2D), 3.5D, 40, 0.22D);
        }
        if (c > LIGHT_UNTIL && c % 2 == 0) {
            // What is left of her comes down as ash, over everyone who was there.
            for (int i = 0; i < 5; i++) {
                level.addParticle(i == 0 ? GILT : ParticleTypes.WHITE_ASH, true, origin.x + (Math.random() - 0.5D) * 26.0D,
                        origin.y + 3.0D + Math.random() * 9.0D, origin.z + (Math.random() - 0.5D) * 26.0D, 0.0D, -0.03D, 0.0D);
            }
        }
    }

    /** How far each of them has lifted their head to watch her go, in degrees: one after another, not as one. */
    private static float watching(int t, int who) {
        return -30.0F * smooth((t - KILL - 100 - who * 9) / 40.0F);
    }

    /**
     * While a cinematic holds the camera the game stops telling the server where the player is, and a
     * player it caught in the air would hang there on the server until it is over. A server that does
     * not allow flight throws out anyone who hangs in the air for four seconds, so the player's own
     * body, which is still falling on this side, goes on being reported.
     */
    private static void keepInTouch(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player != null && !player.isPassenger() && player.connection != null) {
            player.connection.send(new ServerboundMovePlayerPacket.PosRot(player.getX(), player.getY(), player.getZ(), seatYaw,
                    seatPitch, player.isOnGround()));
        }
    }

    private static Shot finaleShot(int t) {
        ClientLevel level = Minecraft.getInstance().level;
        Vec3 her = at(0.0D, 0.0D, 3.0D);
        Vec3 runner = heroAt(level, t).add(0.0D, 1.1D, 0.0D);
        if (t < RUN_FROM + 6) {
            // From behind them: the whole way they have to go, and her at the end of it.
            return new Shot(0, glide(t, 0, RUN_FROM + 6, at(START + 7.0D, 3.0D, 3.6D), at(START + 4.5D, 2.2D, 2.6D)), her, 62.0F);
        }
        if (t < BLADE_STRIKES + 6) {
            // Alongside the one in front, low, as the blade comes down the lane.
            return new Shot(1, runner.add(right.scale(5.5D)).add(forward.scale(-2.5D)).add(0.0D, 0.2D, 0.0D), runner, 66.0F);
        }
        if (t < GRAVES_OPEN + 8) {
            // Over their shoulders, running at her.
            return new Shot(2, runner.add(forward.scale(5.0D)).add(right.scale(-1.6D)).add(0.0D, 1.5D, 0.0D), her, 70.0F);
        }
        if (t < 128) {
            // From her feet, looking back at them through the crescents.
            return new Shot(3, glide(t, GRAVES_OPEN + 8, 128, at(2.6D, -4.6D, 0.9D), at(2.2D, -3.6D, 1.2D)), runner, 64.0F);
        }
        if (t < LEAP_FROM + 4) {
            return new Shot(4, at(3.4D, 9.5D, 2.2D), at(2.2D, 0.0D, 2.2D), 60.0F);
        }
        if (t < LEAP_UNTIL + 4) {
            // Round the leap, slowly.
            return new Shot(5, glide(t, LEAP_FROM + 4, LEAP_UNTIL + 4, at(6.0D, 4.6D, 3.6D), at(4.4D, -3.0D, 5.0D)), runner, 58.0F);
        }
        if (t < KILL) {
            // From the side: the two of them face to face, and the blade going in between.
            return new Shot(6, glide(t, LEAP_UNTIL + 4, KILL, at(4.9D, 2.9D, 3.3D), at(3.7D, 2.2D, 3.5D)), at(0.4D, 0.0D, 3.6D),
                    (float) glide(t, LEAP_UNTIL + 4, KILL, 52.0D, 42.0D));
}
        float c = t - KILL;
        if (t < LAND_UNTIL + 4) {
            return new Shot(7, at(8.5D, -3.4D, 0.9D), glide(t, KILL, LAND_UNTIL, at(0.4D, 0.0D, 3.4D), at(1.5D, 0.0D, 2.2D)), 66.0F);
        }
        if (c < 92) {
            // In, slowly, on her folded over what was done to her.
            return new Shot(8, glide(t, LAND_UNTIL + 4, KILL + 92, at(9.5D, -3.6D, 1.4D), at(6.2D, -2.2D, 1.7D)),
                    at(0.4D, 0.0D, 2.3D), (float) glide(t, LAND_UNTIL + 4, KILL + 92, 62.0D, 54.0D));
        }
        if (c < EYE_LOOKS) {
            // From the ground at her feet: the threads going one by one, and far above them what is watching.
            return new Shot(9, glide(t, KILL + 92, KILL + EYE_LOOKS, at(4.6D, 2.4D, 0.5D), at(3.6D, 1.6D, 0.7D)),
                    glide(t, KILL + 92, KILL + EYE_LOOKS, at(0.0D, 0.0D, 4.6D), at(0.0D, 0.0D, 7.0D)), 76.0F);
        }
        if (c < LIGHT_FROM + 36) {
            // Round her as the eye finds her and the light starts at her feet.
            return new Shot(10, glide(t, KILL + EYE_LOOKS, KILL + LIGHT_FROM + 36, at(10.5D, 8.0D, 2.6D), at(5.0D, 11.5D, 5.5D)),
                    at(0.0D, 0.0D, 4.4D), 64.0F);
        }
        if (c < LIGHT_UNTIL + 8) {
            // Over the shoulders of the ones who did it, as she goes.
            Vec3 held = at(0.0D, 0.0D, 4.6D + hauled(c));
            return new Shot(11, glide(t, KILL + LIGHT_FROM + 36, KILL + LIGHT_UNTIL + 8, at(11.5D, 1.9D, 2.3D), at(14.5D, 2.6D, 3.0D)),
                    held, (float) glide(t, KILL + LIGHT_FROM + 36, KILL + LIGHT_UNTIL + 8, 58.0D, 66.0D));
        }
        // And up, from where she was, to the eye shutting and the sky closing over it.
        return new Shot(12, at(15.0D, 2.6D, 3.0D), glide(t, KILL + LIGHT_UNTIL + 8, FINALE_END,
                at(0.0D, 0.0D, 8.0D), at(-6.0D, 0.0D, 34.0D)), 70.0F);
    }

    // ------------------------------------------------------------------ drawing

    /** The puppets are in no level, so nothing draws them but this. */
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (kind == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        Vec3 view = event.getCamera().getPosition();
        float partial = event.getPartialTick();
        PoseStack pose = event.getPoseStack();
        if (hero != null) {
            draw(hero, view, partial, pose, buffers);
        }
        for (Puppet other : others) {
            draw(other, view, partial, pose, buffers);
        }
    }

    /** With a renderer of their own, not the one the game keeps for players: see {@link PuppetRenderer}. */
    private static void draw(Puppet puppet, Vec3 view, float partial, PoseStack pose, MultiBufferSource buffers) {
        double x = Mth.lerp(partial, puppet.xo, puppet.getX());
        double y = Mth.lerp(partial, puppet.yo, puppet.getY());
        double z = Mth.lerp(partial, puppet.zo, puppet.getZ());
        float yaw = Mth.rotLerp(partial, puppet.yRotO, puppet.getYRot());
        PuppetRenderer renderer = PuppetRenderer.of(puppet);
        pose.pushPose();
        pose.translate(x - view.x, y - view.y, z - view.z);
        renderer.render(puppet, yaw, partial, pose, buffers, renderer.getPackedLightCoords(puppet, partial));
        pose.popPose();
    }

    /** In the finale the players themselves are replaced by their puppets. */
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (kind == Kind.FINALE && !(event.getEntity() instanceof Puppet)) {
            event.setCanceled(true);
        }
    }

    /** Names over the puppets only when there are several, to tell who struck the blow. */
    @SubscribeEvent
    public static void onRenderName(RenderNameTagEvent event) {
        if (event.getEntity() instanceof Puppet && (kind != Kind.FINALE || others.isEmpty())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (kind != null) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        // Nothing is clicked from a cinematic's camera, and nobody ever strikes themselves or a puppet: a server
        // answers a blow aimed at the one who struck it by throwing that player out.
        boolean away = minecraft.getCameraEntity() instanceof CinematicCamera;
        boolean self = minecraft.hitResult instanceof EntityHitResult hit
                && (hit.getEntity() == minecraft.player || hit.getEntity() instanceof Puppet);
        if (kind != null || away || self) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (kind != null) {
            event.setFOV(Mth.lerp((float) event.getPartialTick(), lastFov, fov));
        }
    }

    /** Nothing of the HUD shows during a cinematic but her own overlays and, while she lives, her bar. */
    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre event) {
        if (kind == null) {
            return;
        }
        ResourceLocation id = event.getOverlay().id();
        boolean bar = kind == Kind.UNVEILING && id.equals(VanillaGuiOverlay.BOSS_EVENT_PROGRESS.id());
        if (!bar && !id.getNamespace().equals(DeathGoddessMod.MODID)) {
            event.setCanceled(true);
        }
    }

    public static void renderOverlay(ForgeGui gui, PoseStack pose, float partialTick, int width, int height) {
        if (kind == null) {
            if (afterglow > 0) {
                GuiComponent.fill(pose, 0, 0, width, height, alpha((afterglow - partialTick) / 12.0F) << 24);
            }
            return;
        }
        float t = clock + partialTick;
        int end = kind == Kind.UNVEILING ? UNVEIL_END : FINALE_END;
        // The frame closes in at the start and stays.
        int band = (int) (height * 0.13F * smooth(t / 14.0F));
        GuiComponent.fill(pose, 0, 0, width, band, 0xFF000000);
        GuiComponent.fill(pose, 0, height - band, width, height, 0xFF000000);

        if (flash > 0.02F) {
            GuiComponent.fill(pose, 0, 0, width, height, alpha(flash * flash) << 24 | flashColour);
        }
        // And goes to black at the end, for the cut back to the player's own eyes; the line outlasts the picture.
        float out = (t - (end - 12)) / 10.0F;
        if (out > 0.0F) {
            GuiComponent.fill(pose, 0, 0, width, height, alpha(out) << 24);
        }
        line(pose, t, width, height, end);
    }

    /** The line, a word at a time: each fades up out of the dark a little below where it comes to rest. */
    private static void line(PoseStack pose, float t, int width, int height, int end) {
        if (words.length == 0 || t < wordsFrom) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        String whole = String.join(" ", words);
        float scale = Math.min(2.5F, width * 0.8F / Math.max(1, font.width(whole)));
        float fade = Mth.clamp((Math.min(end, wordsUntil) - 1 - t) / 10.0F, 0.0F, 1.0F);
if (fade <= 0.0F) {
            return;
        }
        pose.pushPose();
        pose.translate(width / 2.0F, height * (kind == Kind.UNVEILING ? 0.74F : 0.72F), 0.0F);
        pose.scale(scale, scale, 1.0F);
        float x = -font.width(whole) / 2.0F;
        for (int i = 0; i < words.length; i++) {
            float shown = Mth.clamp((t - wordsFrom - i * WORD_EVERY) / 10.0F, 0.0F, 1.0F);
            if (shown > 0.0F) {
                float lift = (1.0F - shown) * 4.0F;
                int ink = alpha(shown * fade);
                // The font takes an alpha of almost nothing for fully opaque, so it is never let that low.
                if (ink > 4) {
                    font.draw(pose, words[i], x + 0.6F, lift + 0.6F, ink << 24 | 0x3A0308);
                    font.draw(pose, words[i], x, lift, ink << 24 | (i == words.length - 1 ? 0xD0101E : 0xE8DCC6));
                }
            }
            x += font.width(words[i] + " ");
        }
        pose.popPose();
    }

    private static int alpha(float amount) {
        return Mth.clamp((int) (amount * 255.0F), 0, 255);
    }

    /** For {@link GoddessBossBar}: the texture the vanilla bars expect to find bound when it is their turn again. */
    static ResourceLocation bars() {
        return BARS;
    }

    private Cinematics() {
    }
}
