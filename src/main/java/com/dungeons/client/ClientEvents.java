package com.dungeons.client;

import com.dungeons.Dungeons;
import com.dungeons.client.MobModel.Kind;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Tells the game how to draw our mobs. */
@Mod.EventBusSubscriber(modid = Dungeons.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(Kind.GUARD.layer, Shapes::guard);
        event.registerLayerDefinition(Kind.BONE_KING.layer, Shapes::bone_king);
        event.registerLayerDefinition(Kind.FROST_GIANT.layer, Shapes::frost_giant);
        event.registerLayerDefinition(Kind.FORGE_GOLEM.layer, Shapes::forge_golem);
        event.registerLayerDefinition(MimicModel.LAYER, Shapes::mimic);
        event.registerLayerDefinition(ShotRenderer.LAYERS[0], Shapes::shot_bone);
        event.registerLayerDefinition(ShotRenderer.LAYERS[1], Shapes::shot_ice);
        event.registerLayerDefinition(ShotRenderer.LAYERS[2], Shapes::shot_fire);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Dungeons.GUARD.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.GUARD.layer), Kind.GUARD), 0.5F, "dungeon_guard_crypt", "dungeon_guard_frozen", "dungeon_guard_forge"));
        event.registerEntityRenderer(Dungeons.MIMIC.get(), c -> new DungeonMobRenderer<>(c, new MimicModel(c.bakeLayer(MimicModel.LAYER)), 0.0F, "mimic"));
        event.registerEntityRenderer(Dungeons.BONE_KING.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.BONE_KING.layer), Kind.BONE_KING), 0.8F, "bone_king"));
        event.registerEntityRenderer(Dungeons.FROST_GIANT.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.FROST_GIANT.layer), Kind.FROST_GIANT), 1.4F, "frost_giant"));
        event.registerEntityRenderer(Dungeons.FORGE_GOLEM.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.FORGE_GOLEM.layer), Kind.FORGE_GOLEM), 1.3F, "forge_golem", "forge_golem_hot"));
        event.registerEntityRenderer(Dungeons.SHOT.get(), ShotRenderer::new);
    }
}
