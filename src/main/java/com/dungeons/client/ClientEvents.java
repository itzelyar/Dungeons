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
        event.registerLayerDefinition(Kind.GRAVE_CRAWLER.layer, Shapes::grave_crawler);
        event.registerLayerDefinition(Kind.SOUL_PRIEST.layer, Shapes::soul_priest);
        event.registerLayerDefinition(Kind.SHADE.layer, Shapes::shade);
        event.registerLayerDefinition(Kind.FROST_WITCH.layer, Shapes::frost_witch);
        event.registerLayerDefinition(Kind.SHARD_GOLEM.layer, Shapes::shard_golem);
        event.registerLayerDefinition(Kind.ASH_BOMBER.layer, Shapes::ash_bomber);
        event.registerLayerDefinition(Kind.CHAIN_WARDEN.layer, Shapes::chain_warden);
        event.registerLayerDefinition(Kind.LIVING_FLAME.layer, Shapes::living_flame);
        event.registerLayerDefinition(HoundModel.LAYER, Shapes::ice_hound);
        event.registerLayerDefinition(MimicModel.LAYER, Shapes::mimic);
        event.registerLayerDefinition(ShotRenderer.LAYERS[0], Shapes::shot_bone);
        event.registerLayerDefinition(ShotRenderer.LAYERS[1], Shapes::shot_ice);
        event.registerLayerDefinition(ShotRenderer.LAYERS[2], Shapes::shot_fire);
        event.registerLayerDefinition(ShotRenderer.LAYERS[3], Shapes::shot_bomb);
        event.registerLayerDefinition(ShotRenderer.LAYERS[4], Shapes::shot_soul);
        event.registerLayerDefinition(ShotRenderer.LAYERS[5], Shapes::shot_shard);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Dungeons.GUARD.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.GUARD.layer), Kind.GUARD), 0.5F, "dungeon_guard_crypt", "dungeon_guard_frozen", "dungeon_guard_forge"));
        event.registerEntityRenderer(Dungeons.GRAVE_CRAWLER.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.GRAVE_CRAWLER.layer), Kind.GRAVE_CRAWLER), 0.45F, "grave_crawler"));
        event.registerEntityRenderer(Dungeons.SOUL_PRIEST.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.SOUL_PRIEST.layer), Kind.SOUL_PRIEST), 0.45F, "soul_priest"));
        event.registerEntityRenderer(Dungeons.SHADE.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.SHADE.layer), Kind.SHADE), 0.39F, "shade"));
        event.registerEntityRenderer(Dungeons.FROST_WITCH.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.FROST_WITCH.layer), Kind.FROST_WITCH), 0.39F, "frost_witch"));
        event.registerEntityRenderer(Dungeons.SHARD_GOLEM.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.SHARD_GOLEM.layer), Kind.SHARD_GOLEM), 0.72F, "shard_golem"));
        event.registerEntityRenderer(Dungeons.ASH_BOMBER.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.ASH_BOMBER.layer), Kind.ASH_BOMBER), 0.45F, "ash_bomber"));
        event.registerEntityRenderer(Dungeons.CHAIN_WARDEN.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.CHAIN_WARDEN.layer), Kind.CHAIN_WARDEN), 0.62F, "chain_warden"));
        event.registerEntityRenderer(Dungeons.LIVING_FLAME.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.LIVING_FLAME.layer), Kind.LIVING_FLAME), 0.45F, "living_flame"));
        event.registerEntityRenderer(Dungeons.ICE_HOUND.get(), c -> new DungeonMobRenderer<>(c, new HoundModel(c.bakeLayer(HoundModel.LAYER)), 0.55F, "ice_hound"));
        event.registerEntityRenderer(Dungeons.MIMIC.get(), c -> new DungeonMobRenderer<>(c, new MimicModel(c.bakeLayer(MimicModel.LAYER)), 0.0F, "mimic"));
        event.registerEntityRenderer(Dungeons.BONE_KING.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.BONE_KING.layer), Kind.BONE_KING), 0.8F, "bone_king"));
        event.registerEntityRenderer(Dungeons.FROST_GIANT.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.FROST_GIANT.layer), Kind.FROST_GIANT), 1.4F, "frost_giant"));
        event.registerEntityRenderer(Dungeons.FORGE_GOLEM.get(), c -> new DungeonMobRenderer<>(c, new MobModel(c.bakeLayer(Kind.FORGE_GOLEM.layer), Kind.FORGE_GOLEM), 1.3F, "forge_golem", "forge_golem_hot"));
        event.registerEntityRenderer(Dungeons.SHOT.get(), ShotRenderer::new);
    }
}
