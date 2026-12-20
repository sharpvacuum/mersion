package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.entity.GoddessOfDeath;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * While she is near, the world is painted a little scarlet and dimmed, so that grass, sky and daylight
 * do not stand out brighter than she is. Every colour on screen is multiplied by a scarlet one, which
 * keeps what is dark dark, where a red wash laid over the picture would only turn it pink. It is drawn
 * under the whole of the HUD, which keeps its own colours.
 */
@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, value = Dist.CLIENT)
public final class ScarletVeil {
    private static final double RANGE = 64.0D;
    private static final ResourceLocation STAGE = DeathGoddessMod.id("stage");
    /** What white becomes at full strength. */
    private static final float RED = 0.94F;
    private static final float GREEN = 0.52F;
    private static final float BLUE = 0.56F;

    private static float strength;
    private static float lastStrength;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            strength = 0.0F;
            lastStrength = 0.0F;
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        boolean near = false;
        if (ClientConfig.SCARLET.get()) {
            for (Entity entity : minecraft.level.entitiesForRendering()) {
                if (entity instanceof GoddessOfDeath goddess && goddess.isAlive()
                        && goddess.distanceToSqr(minecraft.player) < RANGE * RANGE) {
                    near = true;
                    break;
                }
            }
        }
        lastStrength = strength;
        // In over two seconds, out over four: the colour comes back slowly once she is gone.
        strength = near ? Math.min(1.0F, strength + 0.025F) : Math.max(0.0F, strength - 0.0125F);
    }

    /** With the HUD hidden (F1) the overlay is skipped, so the tint is drawn here instead. */
    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || strength <= 0.0F || minecraft.level == null
                || !minecraft.options.hideGui || minecraft.screen != null) {
            return;
        }
        draw(new PoseStack(), event.renderTickTime, minecraft.getWindow().getGuiScaledWidth(),
                minecraft.getWindow().getGuiScaledHeight());
    }

    public static void renderOverlay(ForgeGui gui, PoseStack pose, float partialTick, int width, int height) {
        draw(pose, partialTick, width, height);
    }

    private static void draw(PoseStack pose, float partialTick, int width, int height) {
        float s = Mth.lerp(partialTick, lastStrength, strength) * ClientConfig.SCARLET_STRENGTH.get().floatValue();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.level.dimension().location().equals(STAGE)) {
            // Her Stage is scarlet and dim already; there the tint only takes the last of the other colours out.
            s *= 0.3F;
        }
        if (s <= 0.004F) {
            return;
        }
        float red = Mth.lerp(s, 1.0F, RED);
        float green = Mth.lerp(s, 1.0F, GREEN);
        float blue = Mth.lerp(s, 1.0F, BLUE);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        // result = what is already on screen x the colour of the quad
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ZERO,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f matrix = pose.last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        buffer.vertex(matrix, 0.0F, height, 0.0F).color(red, green, blue, 1.0F).endVertex();
        buffer.vertex(matrix, width, height, 0.0F).color(red, green, blue, 1.0F).endVertex();
        buffer.vertex(matrix, width, 0.0F, 0.0F).color(red, green, blue, 1.0F).endVertex();
        buffer.vertex(matrix, 0.0F, 0.0F, 0.0F).color(red, green, blue, 1.0F).endVertex();
        BufferUploader.drawWithShader(buffer.end());
        RenderSystem.enableTexture();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    private ScarletVeil() {
    }
}
