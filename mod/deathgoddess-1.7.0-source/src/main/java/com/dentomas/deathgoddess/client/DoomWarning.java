package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.GoddessAction;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.dentomas.deathgoddess.registry.ModSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.gui.ScreenUtils;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The warning that fills the screen when one of her great attacks begins: a line of large letters
 * the colour of blood, running, over a red that closes in from the top and bottom edges.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class DoomWarning {
    private static final double RANGE = 72.0D;
    private static final int DURATION = 76;
    private static final int FADE_IN = 5;
    private static final int FADE_OUT = 20;
    private static final int BLOOD = 0x9B0A12;
    private static final int DRIED = 0x3A0308;
    private static final int DRIPS = 14;

    /** What each Goddess in view was doing a tick ago, by entity id. */
    private static final Map<Integer, GoddessAction> watched = new HashMap<>();
    @Nullable
    private static Component title;
    @Nullable
    private static Component subtitle;
    private static int age;
    private static int seed;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            watched.clear();
            title = null;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        Map<Integer, GoddessAction> now = new HashMap<>();
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof GoddessOfDeath goddess && goddess.isAlive()) {
                GoddessAction action = goddess.getAction();
                now.put(goddess.getId(), action);
                if (action != watched.get(goddess.getId()) && goddess.distanceToSqr(minecraft.player) < RANGE * RANGE) {
                    announce(minecraft, action);
                }
            }
        }
        watched.clear();
        watched.putAll(now);
        if (title != null && ++age >= DURATION) {
            title = null;
        }
    }

    private static void announce(Minecraft minecraft, GoddessAction action) {
        boolean great = switch (action) {
            case GRASP_OF_THE_DEAD, FALLING_SKY, MIDNIGHT, UNBLINKING, LAST_BREATH, ETERNITY, THOUSAND_DEATHS,
                    STRIKE_OF_LIFE_AND_DEATH, PUNISHMENT_OF_THE_FIVE, GAZE_OF_THE_BEYOND -> true;
            default -> false;
        };
        if (!great) {
            return;
        }
        // The attacks of her last two phases are always announced; the setting only quiets the older two.
        boolean always = action != GoddessAction.GRASP_OF_THE_DEAD && action != GoddessAction.FALLING_SKY;
        if (!always && !ClientConfig.WARNINGS.get()) {
            return;
        }
String key = "warning.deathgoddess." + action.id();
        title = Component.translatable(key);
        subtitle = Component.translatable(key + ".sub");
        age = 0;
        seed = minecraft.player == null ? 0 : minecraft.player.tickCount;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.WARNING.get(), 1.0F, 1.0F));
    }

    /** With the HUD hidden (F1) the overlay is skipped, so the warning is drawn here instead. */
    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || title == null || minecraft.level == null
                || !minecraft.options.hideGui || minecraft.screen != null) {
            return;
        }
        RenderSystem.disableDepthTest();
        draw(new PoseStack(), event.renderTickTime, minecraft.getWindow().getGuiScaledWidth(),
                minecraft.getWindow().getGuiScaledHeight());
        RenderSystem.enableDepthTest();
    }

    public static void renderOverlay(ForgeGui gui, PoseStack pose, float partialTick, int width, int height) {
        draw(pose, partialTick, width, height);
    }

    private static void draw(PoseStack pose, float partialTick, int width, int height) {
        Component line = title;
        if (line == null) {
            return;
        }
        float time = age + partialTick;
        float alpha = Mth.clamp(time / FADE_IN, 0.0F, 1.0F) * Mth.clamp((DURATION - time) / FADE_OUT, 0.0F, 1.0F);
        if (alpha <= 0.02F) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        // Red closing in from above and below, beating.
        float beat = 0.75F + 0.25F * Mth.sin(time * 0.45F);
        int edge = (int) (215.0F * alpha * beat) << 24 | BLOOD;
        int band = height / 3;
        ScreenUtils.drawGradientRect(pose.last().pose(), 0, 0, 0, width, band, edge, BLOOD);
        ScreenUtils.drawGradientRect(pose.last().pose(), 0, 0, height - band, width, height, BLOOD, edge);

        // As large as fits, and it lands with a jolt.
        float scale = Math.min(4.0F, width * 0.86F / Math.max(1, font.width(line)));
        float slam = 1.0F + 0.35F * (1.0F - Mth.clamp(time / 6.0F, 0.0F, 1.0F));
        float shake = Math.max(0.0F, 1.0F - time / 14.0F);
        float left = -font.width(line) / 2.0F;
        int ink = alphaOf(alpha) << 24;

        pose.pushPose();
        pose.translate(width / 2.0F + Mth.sin(time * 2.9F) * 2.0F * shake, height * 0.27F + Mth.cos(time * 3.7F) * 2.0F * shake, 0.0F);
        pose.scale(scale * slam, scale * slam, 1.0F);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    font.draw(pose, line, left + dx * 0.6F, dy * 0.6F, ink | 0x0A0002);
                }
            }
        }
        font.draw(pose, line, left + 0.5F, 0.5F, ink | DRIED);
        font.draw(pose, line, left, 0.0F, ink | BLOOD);
        // It runs: each drip starts under the letters, lengthens at its own pace and ends in a bead.
        int span = font.width(line);
        for (int i = 0; i < DRIPS; i++) {
            float at = hash(seed, i);
            float pace = 0.25F + 0.75F * hash(seed + 7, i);
            float length = Math.min(time * 0.22F * pace, 4.0F + 14.0F * pace);
            int x = (int) (left + at * span);
            int top = font.lineHeight - 2;
            GuiComponent.fill(pose, x, top, x + 1, top + (int) length, ink | BLOOD);
            GuiComponent.fill(pose, x, top + (int) length, x + 1, top + (int) length + 1, ink | DRIED);
        }
        pose.popPose();

        Component second = subtitle;
        if (second != null && time > 8.0F) {
            float fade = alpha * Mth.clamp((time - 8.0F) / 8.0F, 0.0F, 1.0F);
            pose.pushPose();
            pose.translate(width / 2.0F, height * 0.27F + font.lineHeight * scale + 18.0F, 0.0F);
            pose.scale(1.5F, 1.5F, 1.0F);
            font.drawShadow(pose, second, -font.width(second) / 2.0F, 0.0F, alphaOf(fade) << 24 | 0xFF7A7A);
            pose.popPose();
        }
    }

    /** The font treats an alpha of almost nothing as fully opaque, so it is never allowed that low. */
    private static int alphaOf(float alpha) {
        return Mth.clamp((int) (alpha * 255.0F), 5, 255);
    }

    private static float hash(int a, int b) {
        return Mth.frac(Mth.sin(a * 12.9898F + b * 78.233F) * 43758.547F);
    }

    private DoomWarning() {
    }
}
