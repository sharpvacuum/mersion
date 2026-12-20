package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.registry.ModSounds;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/**
 * What comes after her death in the last phase: the screen goes dark and the last words are said,
 * a verse at a time and a line at a time, over ash that keeps falling; then the names. It asks what
 * the player has done to Limbo by killing death, and does not answer.
 *
 * <p>It never pauses the game, and Esc leaves it at any moment.
 */
public final class Epilogue extends Screen {
    private static final int VERSES = 9;
    private static final int TITLE_TICKS = 150;
    /** Ticks between one line of a verse and the next, how long the whole verse is left to be read, and how long it takes to go. */
    private static final int LINE_EVERY = 26;
    private static final int LINE_FADE = 24;
    private static final int HOLD = 56;
    private static final int LEAVE = 26;
    private static final int GAP = 12;
    private static final int END_TICKS = 230;
    private static final int CREDITS_TICKS = 250;
    private static final int BONE = 0xE8DCC6;
    private static final int BLOOD = 0xD0101E;
    private static final int STONE = 0x8E8A88;

    /** One thing shown on its own: its lines, and the tick it begins and ends on. */
    private record Card(String[] lines, int from, int until, int kind) {
    }

    private static final int TITLE = 0;
    private static final int VERSE = 1;
    private static final int LAST = 2;
    private static final int CREDITS = 3;

    private final List<Card> cards = new ArrayList<>();
    private final List<float[]> ash = new ArrayList<>();
    private int length;
    private int age;
    @Nullable
    private SoundInstance music;

    public Epilogue() {
        super(Component.translatable("epilogue.deathgoddess.title"));
    }

    /** Shows it, unless the player has asked not to be shown it. */
    public static void open(Minecraft minecraft) {
        if (ClientConfig.EPILOGUE.get() && minecraft.screen == null) {
            minecraft.setScreen(new Epilogue());
        }
    }

    @Override
    protected void init() {
        if (!this.cards.isEmpty()) {
            return;
        }
        int at = 30;
        this.cards.add(new Card(new String[]{I18n.get("epilogue.deathgoddess.title")}, at, at + TITLE_TICKS, TITLE));
        at += TITLE_TICKS + GAP;
        for (int verse = 1; verse <= VERSES; verse++) {
            String[] lines = I18n.get("epilogue.deathgoddess." + verse).split("\n");
            int shown = lines.length * LINE_EVERY + HOLD + LEAVE;
            this.cards.add(new Card(lines, at, at + shown, VERSE));
            at += shown + GAP;
        }
        this.cards.add(new Card(I18n.get("epilogue.deathgoddess.end").split("\n"), at, at + END_TICKS, LAST));
        at += END_TICKS + GAP * 2;
        this.cards.add(new Card(new String[]{I18n.get("epilogue.deathgoddess.credits.name"),
                I18n.get("epilogue.deathgoddess.credits.author"), "", I18n.get("epilogue.deathgoddess.credits.thanks")}, at,
                at + CREDITS_TICKS, CREDITS));
        this.length = at + CREDITS_TICKS + 30;
        Minecraft minecraft = Minecraft.getInstance();
        // On the master channel, like her themes: these are the last bars of the fight, not the game's background.
        this.music = new SimpleSoundInstance(ModSounds.MUSIC_EPILOGUE.get().getLocation(), SoundSource.MASTER,
                ClientConfig.MUSIC_VOLUME.get().floatValue(), 1.0F, SoundInstance.createUnseededRandom(), false, 0,
                SoundInstance.Attenuation.NONE, 0.0D, 0.0D, 0.0D, true);
        if (ClientConfig.MUSIC.get()) {
            minecraft.getMusicManager().stopPlaying();
            minecraft.getSoundManager().play(this.music);
        }
    }

    @Override
    public void tick() {
        this.age++;
        if (this.age >= this.length) {
            this.onClose();
            return;
        }
        // Ash, falling slowly and a little sideways, each flake at its own depth.
        if (this.ash.size() < 90 && this.age % 2 == 0) {
            float depth = 0.35F + (float) Math.random() * 0.65F;
            this.ash.add(new float[]{(float) Math.random(), -0.03F, ((float) Math.random() - 0.5F) * 0.0012F,
                    (0.0012F + (float) Math.random() * 0.002F) * depth, depth, (float) Math.random() * 6.28F});
        }
        for (int i = this.ash.size() - 1; i >= 0; i--) {
            float[] flake = this.ash.get(i);
            flake[0] += flake[2] + Mth.sin(this.age * 0.03F + flake[5]) * 0.0006F;
            flake[1] += flake[3];
            if (flake[1] > 1.04F) {
                this.ash.remove(i);
            }
        }
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        float t = this.age + partialTick;
        // Out of the black the cinematic ended on, to a dark the world can only just be seen through.
        float dark = Mth.lerp(Mth.clamp((t - 40.0F) / 80.0F, 0.0F, 1.0F), 1.0F, 0.86F);
        float leaving = Mth.clamp((this.length - t) / 30.0F, 0.0F, 1.0F);
        GuiComponent.fill(pose, 0, 0, this.width, this.height, alpha(dark * leaving) << 24);
        for (float[] flake : this.ash) {
            int size = flake[4] > 0.75F ? 2 : 1;
            int x = Math.round(flake[0] * this.width);
            int y = Math.round(flake[1] * this.height);
            GuiComponent.fill(pose, x, y, x + size, y + size, alpha(flake[4] * 0.5F * leaving) << 24 | STONE);
        }
        for (Card card : this.cards) {
            if (t >= card.from() && t < card.until()) {
                this.card(pose, card, t);
            }
        }
        if (t > 60.0F) {
            String skip = I18n.get("epilogue.deathgoddess.skip");
            int ink = alpha(0.35F * leaving * Mth.clamp((t - 60.0F) / 40.0F, 0.0F, 1.0F));
            if (ink > 4) {
                this.font.draw(pose, skip, this.width - this.font.width(skip) - 6.0F, this.height - 14.0F, ink << 24 | STONE);
            }
        }
    }

    private void card(PoseStack pose, Card card, float t) {
        Font font = this.font;
        String[] lines = card.lines();
        float since = t - card.from();
        float gone = Mth.clamp((card.until() - t) / LEAVE, 0.0F, 1.0F);
        boolean verse = card.kind() == VERSE || card.kind() == LAST;
        float scale = card.kind() == TITLE ? 2.6F : card.kind() == LAST ? 1.9F : card.kind() == CREDITS ? 1.5F : 1.35F;
        int widest = 1;
        for (String line : lines) {
            widest = Math.max(widest, font.width(line));
        }
        // Never wider than the screen, whatever the language.
        scale = Math.min(scale, this.width * 0.9F / widest);
        float lineHeight = (font.lineHeight + 5.0F) * scale;
        float top = this.height / 2.0F - lines.length * lineHeight / 2.0F;
        for (int i = 0; i < lines.length; i++) {
            // A verse is said a line at a time; everything else arrives whole.
            float shown = Mth.clamp((since - (verse ? i * LINE_EVERY : i * 8.0F)) / (verse ? LINE_FADE : 40.0F), 0.0F, 1.0F);
            int ink = alpha(shown * gone);
            if (ink <= 4 || lines[i].isEmpty()) {
                continue;
            }
            float own = card.kind() == CREDITS && i == 0 ? scale * 1.5F : scale;
            boolean red = card.kind() == TITLE || card.kind() == LAST && i == lines.length - 1
                    || card.kind() == VERSE && i == lines.length - 1;
            int colour = card.kind() == CREDITS && i > 0 ? STONE : red ? BLOOD : BONE;
            pose.pushPose();
            // Each line rises a little out of the dark into its place.
            pose.translate(this.width / 2.0F, top + i * lineHeight + (1.0F - shown) * 5.0F, 0.0F);
            pose.scale(own, own, 1.0F);
            float x = -font.width(lines[i]) / 2.0F;
            font.draw(pose, lines[i], x + 0.6F, 0.6F, ink << 24 | 0x1A0204);
            font.draw(pose, lines[i], x, 0.0F, ink << 24 | colour);
            pose.popPose();
        }
    }

    private static int alpha(float amount) {
        return Mth.clamp((int) (amount * 255.0F), 0, 255);
    }

    @Override
    public void removed() {
        if (this.music != null) {
            Minecraft.getInstance().getSoundManager().stop(this.music);
            this.music = null;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
