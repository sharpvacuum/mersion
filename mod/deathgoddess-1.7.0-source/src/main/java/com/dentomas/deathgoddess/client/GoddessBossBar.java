package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.gui.ScreenUtils;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Her health bar, drawn in place of the vanilla one: a bar hung on threads like she is, with an eye
 * at either end, that changes with her five phases. Blood in the first three; in the fourth a dark
 * with eyes opening in it; in the fifth bone, cracked. What a blow takes off it lingers a moment
 * before it goes, and under it five marks show how far the fight has come.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class GoddessBossBar {
    private static final int WIDTH = 204;
    private static final int HEIGHT = 7;
    /** How far down the next boss bar starts. */
    private static final int ROOM = 37;
    private static final String NAME_KEY = "entity.deathgoddess.goddess_of_death";
    private static final int BONE = 0xE8DCC6;
    private static final int FRAME = 0xB9AD98;
    private static final int PLATE = 0x0D0407;

    /** Colours of the fill, top and bottom, of the edge it wears, and of her name, for phases 1 to 6. */
    private static final int[] FILL_TOP = {0xB5182B, 0xD91E33, 0x9B1450, 0x1A0B26, 0x3A0A18, 0xF2EADB};
    private static final int[] FILL_BOTTOM = {0x5E0A16, 0x7A0E1C, 0x3D0A2A, 0x050208, 0x0C0206, 0xA89C88};
    private static final int[] EDGE = {0xFF5060, 0xFF6A70, 0xE04090, 0xC0101E, 0xFFB060, 0xFFFFFF};
    private static final int[] NAME = {BONE, 0xF0C8C0, 0xE890B8, 0xFFFFFF, 0xFFD8B0, 0xFFF4E4};
    private static final int PHASES = 6;

    private static final Map<UUID, State> STATES = new HashMap<>();

    /** What each bar showed a moment ago. */
    private static final class State {
        float shown;
        float trail;
        float flash;
        float heal;
        int phase;
        float change;
        long seen;
    }

    @SubscribeEvent
    public static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        LerpingBossEvent bar = event.getBossEvent();
        GoddessOfDeath goddess = find(minecraft, bar.getId());
        int phase;
        if (goddess != null) {
            phase = goddess.phase();
        } else if (isHers(bar.getName())) {
            // Too far away to see: her bar still tells her phase by the colour the server gave it.
            phase = phaseOf(bar.getColor());
        } else {
            return;
        }
        event.setCanceled(true);
        event.setIncrement(ROOM);
        State state = update(bar, phase);
        draw(event.getPoseStack(), event.getWindow().getGuiScaledWidth(), event.getY(), bar, state, phase,
                goddess != null && goddess.collapseTicks() > 0);
        // The vanilla bars after hers expect their own texture to be bound still.
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, Cinematics.bars());
    }

    @Nullable
    private static GoddessOfDeath find(Minecraft minecraft, UUID id) {
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof GoddessOfDeath goddess && goddess.barId().isPresent() && goddess.barId().get().equals(id)) {
                return goddess;
            }
        }
        return null;
    }

    private static boolean isHers(Component name) {
        return name.getContents() instanceof TranslatableContents contents && NAME_KEY.equals(contents.getKey());
    }

    private static int phaseOf(BossEvent.BossBarColor colour) {
        return switch (colour) {
            case PURPLE -> 3;
            case WHITE -> 4;
            case BLUE -> 5;
            case YELLOW -> 6;
            default -> 1;
        };
    }

    private static State update(LerpingBossEvent bar, int phase) {
        long now = Util.getMillis();
        State state = STATES.get(bar.getId());
        if (state == null) {
            if (STATES.size() > 16) {
                // Bars of fights long over.
                for (Iterator<State> it = STATES.values().iterator(); it.hasNext(); ) {
                    if (now - it.next().seen > 60_000L) {
                        it.remove();
                    }
                }
            }
            state = new State();
            state.shown = state.trail = bar.getProgress();
            state.phase = phase;
            state.seen = now;
            STATES.put(bar.getId(), state);
        }
        float dt = Mth.clamp((now - state.seen) / 1000.0F, 0.0F, 0.25F);
        state.seen = now;
        float progress = bar.getProgress();
        if (progress < state.shown - 0.0005F) {
            state.flash = 1.0F;
        } else if (progress > state.shown + 0.0005F) {
            state.heal = 1.0F;
        }
        state.shown = progress;
        // The part just lost hangs on for a breath, then drains after the rest.
        state.trail = progress >= state.trail ? progress : Math.max(progress, state.trail - dt * (0.05F + (state.trail - progress) * 0.9F));
        state.flash = Math.max(0.0F, state.flash - dt * 3.5F);
        state.heal = Math.max(0.0F, state.heal - dt * 1.5F);
        if (phase != state.phase) {
            state.phase = phase;
            state.change = 1.0F;
        }
        state.change = Math.max(0.0F, state.change - dt * 0.7F);
        return state;
    }

    private static void draw(PoseStack pose, int screenWidth, int y, LerpingBossEvent bar, State state, int phase,
                             boolean dead) {
        Font font = Minecraft.getInstance().font;
        float time = Util.getMillis() / 1000.0F;
        int index = Mth.clamp(phase, 1, PHASES) - 1;
        int left = (screenWidth - WIDTH) / 2;
        int top = y + 3;
        int right = left + WIDTH;
        int bottom = top + HEIGHT;
        float beat = phase >= 2 ? 0.5F + 0.5F * Mth.sin(time * (phase >= 3 ? 7.0F : 3.6F)) : 0.0F;
        Matrix4f matrix = pose.last().pose();

        // The threads it hangs from: six, like her wrists. Taut and red once the hand above has taken them up.
        int thread = phase >= 3 ? rgb(0x7A1020, 0xC0101E, beat) : 0x1A1014;
        for (int i = 0; i < 6; i++) {
            int x = left + 4 + i * (WIDTH - 9) / 5;
            int sway = phase >= 3 ? 0 : Math.round(Mth.sin(time * 1.3F + i * 1.9F));
            GuiComponent.fill(pose, x + sway, 0, x + sway + 1, top - 3, 0xB0000000 | thread);
            GuiComponent.fill(pose, x, top - 3, x + 1, top - 1, 0xFF000000 | thread);
        }

        // The plate and its frame.
        GuiComponent.fill(pose, left - 3, top - 2, right + 3, bottom + 2, 0xE6000000 | PLATE);
        int frame = rgb(FRAME, 0xFFFFFF, state.flash * 0.8F);
        if (phase >= 5) {
            frame = rgb(frame, 0xC0101E, 0.35F + 0.35F * beat);
        }
        GuiComponent.fill(pose, left - 3, top - 2, right + 3, top - 1, 0xFF000000 | frame);
        GuiComponent.fill(pose, left - 3, bottom + 1, right + 3, bottom + 2, 0xFF000000 | frame);
        GuiComponent.fill(pose, left - 1, top, right + 1, bottom, 0xFF000000);

        // What is left of her, and behind its edge what the last blow took.
        int full = Math.round(WIDTH * Mth.clamp(state.shown, 0.0F, 1.0F));
        int trail = Math.round(WIDTH * Mth.clamp(state.trail, 0.0F, 1.0F));
        if (trail > full) {
            GuiComponent.fill(pose, left + full, top, left + trail, bottom, 0xFF000000 | rgb(0xFFE8D8, EDGE[index], 0.4F));
        }
        if (full > 0) {
            int topColour = rgb(FILL_TOP[index], EDGE[index], 0.25F * beat + 0.5F * state.heal);
            int bottomColour = rgb(FILL_BOTTOM[index], EDGE[index], 0.3F * state.heal);
            ScreenUtils.drawGradientRect(matrix, 0, left, top, left + full, bottom, 0xFF000000 | topColour, 0xFF000000 | bottomColour);
            GuiComponent.fill(pose, left, top, left + full, top + 1, 0x50FFFFFF);
            // A slow light that crosses it, as over something wet.
            int sheen = left + (int) ((time * 34.0F) % (WIDTH + 60)) - 30;
            int from = Math.max(left, sheen);
            int until = Math.min(left + full, sheen + 14);
            if (until > from) {
                GuiComponent.fill(pose, from, top + 1, until, bottom - 1, phase == 4 || phase == 5 ? 0x30C0101E : 0x30FFFFFF);
            }
            GuiComponent.fill(pose, left + full - 1, top, left + full, bottom, 0xFF000000 | EDGE[index]);
            if (phase == 4) {
                eyesInTheDark(pose, left, top, full, time);
            } else if (phase == 5) {
                tornSky(pose, left, top, full, time);
            } else if (phase == 6) {
                cracks(pose, left, top, full, time);
            }
        }
        // Tenths, so that a glance tells how much is left.
        for (int i = 1; i < 10; i++) {
            int x = left + WIDTH * i / 10;
            GuiComponent.fill(pose, x, top, x + 1, top + 2, 0x90000000);
            GuiComponent.fill(pose, x, bottom - 2, x + 1, bottom, 0x90000000);
        }

        // An eye at either end. They are shut once she is dead.
        float lids = dead ? 0.0F : blink(time, 0);
        eye(pose, left - 9, top + HEIGHT / 2, phase, lids, beat, state.flash);
        eye(pose, right + 9, top + HEIGHT / 2, phase, dead ? 0.0F : blink(time, 3), beat, state.flash);

        // Six marks under it: one for every phase reached.
        int marks = left + WIDTH / 2 - 32;
        for (int i = 0; i < PHASES; i++) {
            boolean reached = i < phase;
            boolean current = i == phase - 1;
            int colour = !reached ? 0x2A1A1E : current ? rgb(EDGE[index], 0xFFFFFF, 0.5F * beat + state.change) : 0x8A1020;
            diamond(pose, marks + i * 13, bottom + 6, current ? 3 : 2, 0xFF000000 | colour);
        }

        // Her name, over it all. A change of phase runs through it like a shiver.
        Component name = bar.getName();
        int width = font.width(name);
        float jolt = state.change * state.change;
        float nameX = (screenWidth - width) / 2.0F + (jolt > 0.0F ? Mth.sin(time * 60.0F) * 2.0F * jolt : 0.0F);
        float nameY = y - 9;
        if (phase >= 4) {
            // Something behind the letters that does not quite keep still.
            font.draw(pose, name, nameX + Mth.sin(time * 2.3F) * 1.2F, nameY + Mth.cos(time * 1.7F) * 0.8F, 0x70C0101E);
        }
        font.drawShadow(pose, name, nameX, nameY, 0xFF000000 | rgb(NAME[index], 0xC0101E, phase >= 5 ? 0.5F * beat : 0.0F));
    }

    /** Fourth phase: small eyes that open here and there in the dark of the bar, look, and shut. */
    private static void eyesInTheDark(PoseStack pose, int left, int top, int full, float time) {
        for (int i = 0; i < 9; i++) {
            int x = left + 8 + i * 23 + (int) (hash(i, 5) * 9.0F);
            if (x + 5 > left + full - 2) {
                break;
            }
            float cycle = (time * (0.35F + 0.3F * hash(i, 9)) + hash(i, 13) * 7.0F) % 4.0F;
            if (cycle > 2.6F) {
                continue;
            }
            boolean half = cycle < 0.15F || cycle > 2.45F;
            int look = (int) (hash(i, (int) (time * 0.8F) + 31) * 3.0F) - 1;
            if (half) {
                GuiComponent.fill(pose, x, top + 3, x + 5, top + 4, 0xFFB9AD98);
            } else {
                GuiComponent.fill(pose, x + 1, top + 2, x + 4, top + 5, 0xFFE8DCC6);
                GuiComponent.fill(pose, x, top + 3, x + 5, top + 4, 0xFFE8DCC6);
                GuiComponent.fill(pose, x + 2 + look, top + 3, x + 3 + look, top + 4, 0xFFD0101E);
            }
        }
    }

    /**
     * Fifth phase: the dark of the bar is torn along its length, light comes through the tear, and in the
     * middle of it, where the tear is widest, something looks back and forth.
     */
    private static void tornSky(PoseStack pose, int left, int top, int full, float time) {
        int mid = top + HEIGHT / 2;
        int light = 0xFF000000 | rgb(0xC0101E, 0xFFB060, 0.5F + 0.5F * Mth.sin(time * 4.0F));
        for (int x = left + 2; x < left + full - 2; x++) {
            int at = x - left;
            // Ragged: the seam wanders a pixel either way, and gapes towards the middle of the bar.
            int wander = Math.round(hash(at / 3, 61) * 2.0F - 1.0F);
            float gape = 1.0F - Math.abs(at - WIDTH / 2.0F) / (WIDTH / 2.0F);
            int half = gape > 0.86F ? 2 : gape > 0.5F ? 1 : 0;
            GuiComponent.fill(pose, x, mid + wander - half, x + 1, mid + wander + half + 1, half > 0 ? 0xFF120208 : light);
            if (half > 0) {
                GuiComponent.fill(pose, x, mid + wander - half - 1, x + 1, mid + wander - half, light);
                GuiComponent.fill(pose, x, mid + wander + half + 1, x + 1, mid + wander + half + 2, light);
            }
        }
        int eye = left + WIDTH / 2 + Math.round(Mth.sin(time * 0.9F) * 5.0F);
        if (eye + 2 < left + full - 2 && (time % 6.0F) > 0.2F) {
            GuiComponent.fill(pose, eye - 2, mid - 1, eye + 3, mid + 2, 0xFFE8DCC6);
            GuiComponent.fill(pose, eye - 1, mid - 1, eye + 2, mid + 2, 0xFFD0401E);
            GuiComponent.fill(pose, eye, mid - 1, eye + 1, mid + 2, 0xFF000000);
        }
    }

    /** Sixth phase: the bone is cracked through, and the cracks are lit from inside. */
    private static void cracks(PoseStack pose, int left, int top, int full, float time) {
        int glow = 0xFF000000 | rgb(0x7A0E1C, 0xFF3040, 0.5F + 0.5F * Mth.sin(time * 6.0F));
        for (int i = 0; i < 12; i++) {
            int x = left + 6 + i * 17 + (int) (hash(i, 41) * 8.0F);
            int lean = hash(i, 43) > 0.5F ? 1 : -1;
            for (int step = 0; step < HEIGHT; step++) {
                int px = x + lean * (step / 2) + (hash(i, 47 + step) > 0.7F ? 1 : 0);
                if (px >= left && px < left + full - 1) {
                    GuiComponent.fill(pose, px, top + step, px + 1, top + step + 1, glow);
                }
            }
        }
    }

    /** An almond eleven pixels wide. */
    private static void eye(PoseStack pose, int cx, int cy, int phase, float lids, float beat, float flash) {
        int rim = 0xFF000000 | rgb(FRAME, 0xFFFFFF, flash);
        int[] half = {1, 3, 4, 5, 4, 3, 1};
        for (int row = 0; row < half.length; row++) {
            GuiComponent.fill(pose, cx - half[row] - 1, cy - 3 + row, cx + half[row] + 2, cy - 2 + row, rim);
        }
        int white = phase >= 4 ? 0xFFE8DCC6 : 0xFF2A060C;
        int open = Math.round(2.0F * lids);
        for (int row = 1; row < half.length - 1; row++) {
            if (Math.abs(row - 3) <= open && (open > 0 || row == 3)) {
                GuiComponent.fill(pose, cx - half[row], cy - 3 + row, cx + half[row] + 1, cy - 2 + row, open > 0 ? white : 0xFF0D0407);
            } else {
                GuiComponent.fill(pose, cx - half[row], cy - 3 + row, cx + half[row] + 1, cy - 2 + row, 0xFF0D0407);
            }
        }
        if (open > 0) {
            int iris = 0xFF000000 | rgb(0xC0101E, 0xFF5060, beat);
            GuiComponent.fill(pose, cx - 1, cy - open + (open > 1 ? 1 : 0), cx + 2, cy + open + (open > 1 ? 0 : 1), iris);
            GuiComponent.fill(pose, cx, cy - (open > 1 ? 1 : 0), cx + 1, cy + 1, 0xFF000000);
        }
    }

    private static float blink(float time, int salt) {
        float cycle = (time + salt * 1.7F) % (5.0F + salt);
        return cycle < 0.24F ? Math.abs(cycle - 0.12F) / 0.12F : 1.0F;
    }

    private static void diamond(PoseStack pose, int cx, int cy, int radius, int colour) {
        for (int row = -radius; row <= radius; row++) {
            int half = radius - Math.abs(row);
            GuiComponent.fill(pose, cx - half, cy + row, cx + half + 1, cy + row + 1, colour);
        }
    }

    private static int rgb(int from, int to, float amount) {
        amount = Mth.clamp(amount, 0.0F, 1.0F);
        int r = (int) Mth.lerp(amount, from >> 16 & 255, to >> 16 & 255);
        int g = (int) Mth.lerp(amount, from >> 8 & 255, to >> 8 & 255);
        int b = (int) Mth.lerp(amount, from & 255, to & 255);
        return r << 16 | g << 8 | b;
    }

    private static float hash(int a, int b) {
        return Mth.frac(Mth.sin(a * 12.9898F + b * 78.233F) * 43758.547F);
    }

    private GoddessBossBar() {
    }
}
