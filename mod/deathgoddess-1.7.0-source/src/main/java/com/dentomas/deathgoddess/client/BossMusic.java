package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Her music: one theme for each of the first three phases of the fight and one for the fourth and
 * fifth together. The first fades in when a living Goddess comes near, and each loops until its
 * phase is over. While she gathers herself for the next phase the theme drains away, and the new
 * one begins at full strength on the burst; the last begins as the veil comes off. It fades out
 * over her death, or once she is left far behind.
 *
 * <p>The themes belong to the fight, not to the game's background music: they play on the master
 * channel, so a Music slider at zero does not silence them, and while one plays every other piece
 * of music is stopped and kept from starting: the game's own, music discs, and whatever other mods
 * play as music or as streamed ambient tracks.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class BossMusic {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final double START_RANGE = 48.0D;
    /** Wider than the start range so that stepping back and forth across the edge does not restart it. */
    private static final double STOP_RANGE = 72.0D;
    private static final float FADE_IN = 1.0F / 40.0F;
    /** Five seconds: exactly as long as she takes to come apart. */
    private static final float FADE_OUT = 1.0F / GoddessOfDeath.DEATH_TICKS;
    /** A second and a half: the shorter of the two wind-ups, so it is always silent by the burst. */
    private static final float DRAIN = 1.0F / 30.0F;
    /** Whatever is left of a theme that has been replaced goes quickly. */
    private static final float RELEASE = 1.0F / 20.0F;
    private static final int RETRY_TICKS = 100;

    @Nullable
    private static Theme playing;
    private static int retry;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            playing = null;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        // Leaving the world, or a sound engine reload, stops every sound without telling the instance.
        if (playing != null && (playing.isStopped() || !minecraft.getSoundManager().isActive(playing))) {
            playing = null;
            retry = RETRY_TICKS;
        }
        if (playing != null) {
            GoddessOfDeath boss = playing.boss;
            if (boss != null && phase(boss) != playing.phase) {
                playing.released = true;
                playing = start(minecraft, boss, 1.0F);
            }
            if (ClientConfig.SILENCE_OTHER_MUSIC.get()) {
                // The game's music manager would otherwise count down to its next track and start it.
                minecraft.getMusicManager().stopPlaying();
            }
        } else if (retry > 0) {
            retry--;
        } else if (ClientConfig.MUSIC.get()) {
            GoddessOfDeath boss = nearest(minecraft, START_RANGE);
            if (boss != null) {
                if (ClientConfig.SILENCE_OTHER_MUSIC.get()) {
                    silence(minecraft);
                }
                playing = start(minecraft, boss, 0.0F);
            }
        }
    }

    /** Stops whatever music is already playing; what tries to start later is turned away in {@link #onPlaySound}. */
    private static void silence(Minecraft minecraft) {
        minecraft.getMusicManager().stopPlaying();
        SoundManager sounds = minecraft.getSoundManager();
        sounds.stop(null, SoundSource.MUSIC);
        // Coarse, but there is no telling a disc or another mod's track from a short sound once it is playing.
        sounds.stop(null, SoundSource.RECORDS);
        sounds.stop(null, SoundSource.AMBIENT);
    }

    private static Theme start(Minecraft minecraft, GoddessOfDeath boss, float volume) {
        Theme theme = new Theme(boss, phase(boss), volume);
        LOGGER.debug("Goddess of Death theme: phase {}", theme.phase + 1);
        minecraft.getSoundManager().play(theme);
        return theme;
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (playing != null && sound != null && !(sound instanceof Theme) && ClientConfig.SILENCE_OTHER_MUSIC.get()
                && isMusic(sound)) {
            event.setSound(null);
        }
    }

    private static boolean isMusic(SoundInstance sound) {
        SoundSource source = sound.getSource();
        if (source == SoundSource.MUSIC) {
            return true;
        }
        if (source != SoundSource.RECORDS && source != SoundSource.AMBIENT) {
            return false;
        }
        // A disc or a long ambient track is streamed; a note block or a cave noise is not.
        try {
            return sound.resolve(Minecraft.getInstance().getSoundManager()) != null && sound.getSound() != null
                    && sound.getSound().shouldStream();
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** 0 to 3: the fourth and fifth phases share a theme, so it plays on through the change between them. */
    private static int phase(GoddessOfDeath boss) {
        return boss.isUnveiled() || boss.isEternal() ? 3 : boss.isFinalAct() ? 2 : boss.isEnraged() ? 1 : 0;
    }

    private static SoundEvent track(int phase) {
        return switch (phase) {
            case 1 -> ModSounds.MUSIC_PHASE_2.get();
            case 2 -> ModSounds.MUSIC_PHASE_3.get();
            case 3 -> ModSounds.MUSIC_PHASE_4.get();
            default -> ModSounds.MUSIC.get();
        };
    }

    /** True from the start of a phase change until the burst, or the tearing of the veil, that completes it. */
    private static boolean gathering(GoddessOfDeath boss) {
        GoddessAction action = boss.getAction();
        return action == GoddessAction.PHASE && !boss.isEnraged()
                || action == GoddessAction.FINAL_ACT && !boss.isFinalAct()
                || action == GoddessAction.UNVEILING && !boss.isUnveiled()
                || action == GoddessAction.SUNDERING && !boss.isSundered();
    }

    @Nullable
    private static GoddessOfDeath nearest(Minecraft minecraft, double range) {
        GoddessOfDeath nearest = null;
        double best = range * range;
        if (minecraft.level == null || minecraft.player == null) {
            return null;
        }
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof GoddessOfDeath goddess && goddess.isPerforming()) {
                double distance = goddess.distanceToSqr(minecraft.player);
                if (distance < best) {
                    best = distance;
                    nearest = goddess;
                }
            }
        }
        return nearest;
    }

    private static final class Theme extends AbstractTickableSoundInstance {
        private final int phase;
        @Nullable
        private GoddessOfDeath boss;
        /** Replaced by the theme of another phase; all that is left to do is fade. */
        private boolean released;

        Theme(GoddessOfDeath boss, int phase, float volume) {
            super(track(phase), SoundSource.MASTER, SoundInstance.createUnseededRandom());
            this.boss = boss;
            this.phase = phase;
            this.looping = true;
            this.delay = 0;
            this.volume = volume;
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
        }

        /** The first theme starts at nothing and fades in; without this the engine would refuse to start it. */
        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public float getVolume() {
            return super.getVolume() * ClientConfig.MUSIC_VOLUME.get().floatValue();
        }

        @Override
        public void tick() {
            if (this.released) {
                this.fade(RELEASE);
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            if (this.boss == null || !this.boss.isPerforming() || this.boss.level != minecraft.level || minecraft.player == null
                    || this.boss.distanceToSqr(minecraft.player) > STOP_RANGE * STOP_RANGE) {
                // Perhaps another one is still standing.
                this.boss = nearest(minecraft, STOP_RANGE);
            }
            if (this.boss == null) {
                this.fade(FADE_OUT);
            } else if (gathering(this.boss)) {
                this.volume = Math.max(0.0F, this.volume - DRAIN);
            } else {
                this.volume = Math.min(1.0F, this.volume + FADE_IN);
            }
        }

        private void fade(float step) {
            this.volume -= step;
            if (this.volume <= 0.0F) {
                this.volume = 0.0F;
                this.stop();
            }
        }
    }

    private BossMusic() {
    }
}
