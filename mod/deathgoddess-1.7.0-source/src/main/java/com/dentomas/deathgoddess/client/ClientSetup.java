package com.dentomas.deathgoddess.client;

import com.dentomas.deathgoddess.DeathGoddessMod;
import com.dentomas.deathgoddess.client.model.GoddessModelLayer;
import com.dentomas.deathgoddess.client.model.GoddessPhaseLayers;
import com.dentomas.deathgoddess.client.render.DeadHandRenderer;
import com.dentomas.deathgoddess.client.render.DeathBoltRenderer;
import com.dentomas.deathgoddess.client.render.DeathSigilRenderer;
import com.dentomas.deathgoddess.client.render.FissureRenderer;
import com.dentomas.deathgoddess.client.render.GoddessRenderer;
import com.dentomas.deathgoddess.client.render.MeteorRenderer;
import com.dentomas.deathgoddess.client.render.OmenEyeRenderer;
import com.dentomas.deathgoddess.client.render.WatchingEyeRenderer;
import com.dentomas.deathgoddess.registry.ModEntities;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DeathGoddessMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    public static final ModelLayerLocation GODDESS_LAYER =
            new ModelLayerLocation(DeathGoddessMod.id("goddess_of_death"), "main");
    public static final ModelLayerLocation GODDESS_UNVEILED_LAYER =
            new ModelLayerLocation(DeathGoddessMod.id("goddess_of_death"), "unveiled");
    public static final ModelLayerLocation GODDESS_ETERNAL_LAYER =
            new ModelLayerLocation(DeathGoddessMod.id("goddess_of_death"), "eternal");

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GODDESS_LAYER, GoddessModelLayer::create);
        event.registerLayerDefinition(GODDESS_UNVEILED_LAYER, GoddessPhaseLayers::createUnveiled);
        event.registerLayerDefinition(GODDESS_ETERNAL_LAYER, GoddessPhaseLayers::createEternal);
event.registerLayerDefinition(DeadHandRenderer.LAYER, DeadHandRenderer::createLayer);
        event.registerLayerDefinition(MeteorRenderer.LAYER, MeteorRenderer::createLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GODDESS.get(), GoddessRenderer::new);
        event.registerEntityRenderer(ModEntities.WATCHING_EYE.get(), WatchingEyeRenderer::new);
        event.registerEntityRenderer(ModEntities.DEATH_SIGIL.get(), DeathSigilRenderer::new);
        event.registerEntityRenderer(ModEntities.DEATH_CRESCENT.get(), DeathBoltRenderer::new);
        event.registerEntityRenderer(ModEntities.DEATH_ORB.get(), DeathBoltRenderer::new);
        event.registerEntityRenderer(ModEntities.SOUL_LANCE.get(), DeathBoltRenderer::new);
        event.registerEntityRenderer(ModEntities.OMEN_EYE.get(), OmenEyeRenderer::new);
        event.registerEntityRenderer(ModEntities.FISSURE.get(), FissureRenderer::new);
        event.registerEntityRenderer(ModEntities.DEAD_HAND.get(), DeadHandRenderer::new);
        event.registerEntityRenderer(ModEntities.METEOR.get(), MeteorRenderer::new);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerBelowAll("scarlet", ScarletVeil::renderOverlay);
        event.registerAboveAll("watched", WatchedEffects::renderOverlay);
        event.registerAboveAll("doom_warning", DoomWarning::renderOverlay);
        // Under the boss bar, so that hers stays in view over the black of a cinematic.
        event.registerBelow(VanillaGuiOverlay.BOSS_EVENT_PROGRESS.id(), "cinematic", Cinematics::renderOverlay);
}

    @SubscribeEvent
    public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(DeathGoddessMod.id("stage"), new StageEffects());
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceManager(), DeathGoddessMod.id("sky_rift"),
                    DefaultVertexFormat.POSITION_TEX), shader -> SkyRift.shader = shader);
        } catch (IOException | RuntimeException e) {
            // Without it the sky simply does not part; a failed reload would take the whole game down.
            SkyRift.shader = null;
            LogUtils.getLogger().error("The sky_rift shader could not be loaded; the sky rift will not be drawn", e);
        }
    }

    /** Fired whenever the entity models have been baked again. */
    @SubscribeEvent
    public static void onModelsBaked(EntityRenderersEvent.AddLayers event) {
        PuppetRenderer.forget();
    }

    private ClientSetup() {
    }
}
