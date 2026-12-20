package com.dentomas.deathgoddess.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

/**
 * The render types she is drawn with while part of her is not there: the giant of the Punishment
 * of the Five, who fades to nothing below the waist, and her coming apart and together from one
 * end to the other. Both use the {@code goddess_fade} shader, the game's own entity shader with a
 * line added below which she fades out; the wounds and eyes that glow on her fade with her.
 *
 * <p>It extends {@link RenderType} only to reach the pieces render types are built from.
 */
public final class GoddessFade extends RenderType {
    /** Set by {@code ClientSetup} once the shader has loaded; without it she is drawn whole, as ever. */
    @Nullable
    public static ShaderInstance shader;

    private static final ShaderStateShard SHADER = new ShaderStateShard(() -> shader);
    private static final List<RenderType> MADE = new ArrayList<>();

    private static final Function<ResourceLocation, RenderType> BODY = Util.memoize(texture -> remember(create(
            "deathgoddess_fade", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, true, true,
            CompositeState.builder()
                    .setShaderState(SHADER)
                    .setTextureState(new TextureStateShard(texture, false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(OVERLAY)
                    .setTexturingState(new TexturingStateShard("deathgoddess_fade_lit", () -> emissive(0.0F), () -> {
                    }))
                    .createCompositeState(true))));

    private static final Function<ResourceLocation, RenderType> GLOW = Util.memoize(texture -> remember(create(
            "deathgoddess_fade_glow", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true,
            CompositeState.builder()
                    .setShaderState(SHADER)
                    .setTextureState(new TextureStateShard(texture, false, false))
                    .setTransparencyState(ADDITIVE_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .setTexturingState(new TexturingStateShard("deathgoddess_fade_glowing", () -> emissive(1.0F), () -> {
                    }))
                    .createCompositeState(false))));

    private GoddessFade() {
        super("deathgoddess_fade_unused", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, false, () -> {
        }, () -> {
        });
    }

    private static RenderType remember(RenderType type) {
        MADE.add(type);
        return type;
    }

    private static void emissive(float amount) {
        ShaderInstance fade = shader;
        if (fade != null) {
            fade.safeGetUniform("Emissive").set(amount);
        }
    }

    public static boolean ready() {
        return shader != null;
    }

    /** Her body, lit as any entity is. */
    public static RenderType body(ResourceLocation texture) {
        return BODY.apply(texture);
    }

    /** What glows on her, added over the body. */
    public static RenderType glow(ResourceLocation texture) {
        return GLOW.apply(texture);
    }

    /**
     * Where the line is for whatever is drawn next.
     *
     * @param lineY the height of the line, in blocks above the camera
     * @param range blocks above the line at which she is whole; negative for whole below it instead
     * @param rough how far the line is broken up, in blocks
     * @param veil  how much of her there is at all, 0 to 1
     */
    public static void set(float lineY, float range, float rough, float veil, float edgeRed, float edgeGreen, float edgeBlue,
                           float edge) {
        ShaderInstance fade = shader;
        if (fade == null) {
            return;
        }
        fade.safeGetUniform("FadeY").set(lineY);
        fade.safeGetUniform("FadeRange").set(Math.abs(range) < 0.01F ? 0.01F : range);
        fade.safeGetUniform("Rough").set(rough);
        fade.safeGetUniform("Veil").set(veil);
        fade.safeGetUniform("Edge").set(edgeRed, edgeGreen, edgeBlue, edge);
    }

    /** Draws what has been collected with the line as it is now, so that the next thing drawn can have its own. */
    public static void flush(MultiBufferSource buffers) {
        if (buffers instanceof MultiBufferSource.BufferSource source) {
            for (RenderType type : MADE) {
                source.endBatch(type);
            }
        }
    }
}
