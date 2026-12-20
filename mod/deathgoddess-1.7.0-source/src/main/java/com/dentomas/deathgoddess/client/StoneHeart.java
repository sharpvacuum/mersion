package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.dentomas.deathgoddess.entity.HeartToll;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What a player sees when she snaps her fingers at the sundering: their own heart, large in the
 * middle of the screen, caught by fire from one side, charred, and then hardening after the fire
 * until it is grey stone with red veins that still, slowly, beat. The heart is painted by the
 * {@code stone_heart} shader; this class runs its clock and draws the sparks, the dark behind it
 * and the line under it.
 *
 * <p>For as long as the hearts are stone afterwards, they are shown as stone on the health bar too.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class StoneHeart {
    private static final ResourceLocation ICONS = DeathGoddessMod.id("textures/gui/stone_heart.png");
    private static final double RANGE = 72.0D;
    private static final int LENGTH = 156;
    private static final int BURN_FROM = 14;
    private static final int BURN_UNTIL = 58;
    private static final int STONE_FROM = 46;
    private static final int STONE_UNTIL = 92;
    private static final int FADE_FROM = 132;

    /** Set by {@link ClientSetup} once the shader has loaded. */
    @Nullable
    static ShaderInstance shader;

    /** The clock of every sundering in view a tick ago, by entity id, to catch the tick the fingers snap. */
    private static final Map<Integer, Integer> clocks = new HashMap<>();
    private static final List<float[]> sparks = new ArrayList<>();
    private static int age = -1;

    /** True while the animation is on the screen. */
    public static boolean playing() {
        return age >= 0;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            clocks.clear();
            sparks.clear();
            age = -1;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        Map<Integer, Integer> now = new HashMap<>();
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof GoddessOfDeath goddess && goddess.isAlive() && goddess.getAction() == GoddessAction.SUNDERING) {
                int clock = goddess.clientActionTicks();
                Integer before = clocks.get(goddess.getId());
                now.put(goddess.getId(), clock);
                if (before != null && before < GoddessOfDeath.SUNDER_SNAP && clock >= GoddessOfDeath.SUNDER_SNAP
                        && goddess.distanceToSqr(minecraft.player) < RANGE * RANGE && mortal(minecraft)) {
                    begin(minecraft);
                }
            }
        }
        clocks.clear();
        clocks.putAll(now);
        if (age < 0) {
            return;
        }
        if (++age >= LENGTH) {
            age = -1;
            sparks.clear();
            return;
        }
        // Sparks thrown off the burning side, rising; in units of the heart's own size, from its middle.
        if (age >= BURN_FROM && age < BURN_UNTIL + 6) {
            float front = 1.0F - (age - BURN_FROM) / (float) (BURN_UNTIL - BURN_FROM);
            for (int i = 0; i < 3; i++) {
                float x = Mth.clamp(front * 0.9F - 0.45F + ((float) Math.random() - 0.5F) * 0.3F, -0.5F, 0.5F);
                sparks.add(new float[]{x, ((float) Math.random() - 0.5F) * 0.6F, ((float) Math.random() - 0.5F) * 0.012F,
                        -0.012F - (float) Math.random() * 0.02F, 0.0F, 14.0F + (float) Math.random() * 16.0F});
            }
        }
        for (Iterator<float[]> it = sparks.iterator(); it.hasNext(); ) {
            float[] spark = it.next();
            spark[0] += spark[2];
            spark[1] += spark[3];
            spark[2] *= 0.96F;
            if (++spark[4] >= spark[5]) {
                it.remove();
            }
        }
    }

    /** She burns the hearts of those she can hurt: not of whoever is only watching. */
    private static boolean mortal(Minecraft minecraft) {
        GameType mode = minecraft.gameMode == null ? null : minecraft.gameMode.getPlayerMode();
        return mode != GameType.CREATIVE && mode != GameType.SPECTATOR;
    }

    private static void begin(Minecraft minecraft) {
        age = 0;
        sparks.clear();
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.HEART_STONE.get(), 1.0F, 1.0F));
    }

    private static float ramp(float t, float from, float until) {
        return Mth.clamp((t - from) / (until - from), 0.0F, 1.0F);
    }

    /** A heartbeat: two swells close together, then a rest. {@code period} is the length of one in ticks. */
    private static float beat(float t, float period) {
        float at = (t % period) / period;
        float first = Math.max(0.0F, 1.0F - Math.abs(at - 0.08F) / 0.08F);
        float second = Math.max(0.0F, 1.0F - Math.abs(at - 0.3F) / 0.1F) * 0.7F;
        return Math.max(first, second);
    }

    public static void renderOverlay(ForgeGui gui, PoseStack pose, float partialTick, int width, int height) {
        ShaderInstance heart = shader;
        if (age < 0 || heart == null) {
            return;
        }
        float t = age + partialTick;
        float alpha = ramp(t, 0.0F, 9.0F) * (1.0F - ramp(t, FADE_FROM, LENGTH - 2.0F));
        if (alpha <= 0.0F) {
            return;
        }
        float burn = ramp(t, BURN_FROM, BURN_UNTIL);
        float stone = ramp(t, STONE_FROM, STONE_UNTIL);
        // It beats fast while it is flesh, falters as it burns, and is slow once it is stone.
        float quick = beat(t, 13.0F) * (1.0F - stone);
        float slow = beat(Math.max(0.0F, t - STONE_UNTIL), 34.0F) * ramp(t, STONE_UNTIL, STONE_UNTIL + 4.0F);

        // The world goes dark behind it.
        GuiComponent.fill(pose, 0, 0, width, height, (int) (150.0F * alpha) << 24);

        float size = Math.min(width, height) * 0.5F;
        // It shudders while the fire is in it.
        float shudder = burn * (1.0F - burn) * 4.0F * (1.0F - stone);
        float centerX = width / 2.0F + Mth.sin(t * 2.3F) * shudder * 2.0F;
        float centerY = height * 0.45F + Mth.cos(t * 3.1F) * shudder * 1.5F;
        float left = centerX - size / 2.0F;
        float top = centerY - size / 2.0F;

        heart.safeGetUniform("Time").set(t / 20.0F);
        heart.safeGetUniform("Burn").set(burn);
        heart.safeGetUniform("Stone").set(stone);
        heart.safeGetUniform("Veins").set(0.25F + 0.75F * slow);
        heart.safeGetUniform("Beat").set(quick + slow * 0.45F);
        heart.safeGetUniform("Alpha").set(alpha);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> heart);
        Matrix4f matrix = pose.last().pose();
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.vertex(matrix, left, top + size, 0.0F).uv(0.0F, 1.0F).endVertex();
        builder.vertex(matrix, left + size, top + size, 0.0F).uv(1.0F, 1.0F).endVertex();
        builder.vertex(matrix, left + size, top, 0.0F).uv(1.0F, 0.0F).endVertex();
        builder.vertex(matrix, left, top, 0.0F).uv(0.0F, 0.0F).endVertex();
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);

        // The sparks: square, like everything here, white-hot when new and dull red before they go out.
        int pixel = Math.max(2, Math.round(size / 46.0F));
        for (float[] spark : sparks) {
            float lived = (spark[4] + partialTick) / spark[5];
            int x = Math.round(centerX + spark[0] * size * 0.78F);
            int y = Math.round(centerY + spark[1] * size * 0.78F);
            int red = 255;
            int green = (int) Mth.lerp(lived, 230.0F, 40.0F);
            int blue = (int) Mth.lerp(lived, 150.0F, 10.0F);
            int ink = (int) (255.0F * alpha * (1.0F - lived * lived));
            if (ink > 4) {
                GuiComponent.fill(pose, x, y, x + pixel, y + pixel, ink << 24 | red << 16 | green << 8 | blue);
            }
        }

        // The line, once it is stone.
        float said = ramp(t, STONE_UNTIL + 2.0F, STONE_UNTIL + 16.0F) * alpha;
        int ink = (int) (said * 255.0F);
        if (ink > 4) {
            Font font = Minecraft.getInstance().font;
            String line = I18n.get("cinematic.deathgoddess.stone_heart");
            float scale = Math.min(2.0F, width * 0.8F / Math.max(1, font.width(line)));
            pose.pushPose();
            pose.translate(width / 2.0F, top + size + 6.0F, 0.0F);
            pose.scale(scale, scale, 1.0F);
            float x = -font.width(line) / 2.0F;
            font.draw(pose, line, x + 0.6F, 0.6F, ink << 24 | 0x1A0204);
            font.draw(pose, line, x, 0.0F, ink << 24 | 0xB8B4B0);
            pose.popPose();
        }
        RenderSystem.disableBlend();
    }

    /** Over the health bar: every heart she turned to stone, grey where the red ones stop. */
    public static void renderHud(ForgeGui gui, PoseStack pose, float partialTick, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui || !gui.shouldDrawSurvivalElements()) {
            return;
        }
        float share = HeartToll.stoneShare(player);
        float max = player.getMaxHealth();
        int stone = Math.round((max / (1.0F - share) - max) / 2.0F);
        if (share <= 0.0F || stone <= 0) {
            return;
        }
        // Laid out as the game lays its own hearts out, in rows of ten squeezed together when there are many.
        int absorb = Mth.ceil(player.getAbsorptionAmount());
        int rows = Mth.ceil((max + absorb) / 2.0F / 10.0F);
        int rowHeight = Math.max(10 - (rows - 2), 3);
        int taken = rows * rowHeight + (rowHeight != 10 ? 10 - rowHeight : 0);
        int left = width / 2 - 91;
        int top = height - (gui.leftHeight - taken);
        int first = Mth.ceil(max / 2.0F) + Mth.ceil(absorb / 2.0F);
        // The veins in them light with a slow beat, one heart after another.
        float time = player.tickCount + partialTick;
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, ICONS);
        RenderSystem.enableBlend();
        for (int i = 0; i < stone; i++) {
            int index = first + i;
            boolean lit = beat(time + i * 3.0F, 34.0F) > 0.3F;
            GuiComponent.blit(pose, left + index % 10 * 8, top - index / 10 * rowHeight, lit ? 9 : 0, 0, 9, 9, 18, 9);
        }
        RenderSystem.disableBlend();
        int more = (first + stone + 9) / 10 - rows;
        if (more > 0) {
            // Room for the rows they took, so that the armour is drawn above them and not through them.
            gui.leftHeight += more * rowHeight;
        }
        RenderSystem.setShaderTexture(0, GuiComponent.GUI_ICONS_LOCATION);
    }

    private StoneHeart() {
    }
}
