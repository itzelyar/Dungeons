package com.dungeons;

import com.dungeons.entity.AshBomber;
import com.dungeons.entity.BoneKing;
import com.dungeons.entity.ChainWarden;
import com.dungeons.entity.DungeonGuard;
import com.dungeons.entity.ForgeGolem;
import com.dungeons.entity.FrostGiant;
import com.dungeons.entity.FrostWitch;
import com.dungeons.entity.GraveCrawler;
import com.dungeons.entity.IceHound;
import com.dungeons.entity.LivingFlame;
import com.dungeons.entity.Mimic;
import com.dungeons.entity.Shade;
import com.dungeons.entity.ShardGolem;
import com.dungeons.entity.Shot;
import com.dungeons.entity.SoulPriest;
import com.dungeons.item.BossWeapon;
import com.dungeons.world.DungeonCommand;
import com.dungeons.world.DungeonWorld;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.util.List;

/** Big dungeons deep below old towers, with fights, traps, puzzles, secrets and three bosses. */
@Mod(Dungeons.MODID)
public final class Dungeons {
    public static final String MODID = "dungeons";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    // ---- items
    public static final RegistryObject<Item> KEY_PIECE = ITEMS.register("key_piece",
            () -> new Item(new Item.Properties().setId(ITEMS.key("key_piece")).rarity(Rarity.UNCOMMON).fireResistant()));
    public static final RegistryObject<Item> BONE_SCYTHE = weapon("bone_scythe", BossWeapon.Kind.SCYTHE);
    public static final RegistryObject<Item> FROST_HAMMER = weapon("frost_hammer", BossWeapon.Kind.HAMMER);
    public static final RegistryObject<Item> FORGE_GAUNTLET = weapon("forge_gauntlet", BossWeapon.Kind.GAUNTLET);

    private static RegistryObject<Item> weapon(String name, BossWeapon.Kind kind) {
        return ITEMS.register(name, () -> new BossWeapon(kind, new Item.Properties().setId(ITEMS.key(name)).rarity(Rarity.EPIC).fireResistant()));
    }

    // ---- mobs
    public static final RegistryObject<EntityType<DungeonGuard>> GUARD = ENTITIES.register("dungeon_guard", () -> EntityType.Builder.of(DungeonGuard::new, MobCategory.MONSTER)
            .sized(0.7F, 2.0F).clientTrackingRange(8).build(ENTITIES.key("dungeon_guard")));
    public static final RegistryObject<EntityType<Mimic>> MIMIC = ENTITIES.register("mimic", () -> EntityType.Builder.of(Mimic::new, MobCategory.MONSTER)
            .sized(0.9F, 0.95F).clientTrackingRange(8).build(ENTITIES.key("mimic")));
    public static final RegistryObject<EntityType<BoneKing>> BONE_KING = ENTITIES.register("bone_king", () -> EntityType.Builder.of(BoneKing::new, MobCategory.MONSTER)
            .sized(0.8F, 2.2F).fireImmune().clientTrackingRange(10).build(ENTITIES.key("bone_king")));
    public static final RegistryObject<EntityType<FrostGiant>> FROST_GIANT = ENTITIES.register("frost_giant", () -> EntityType.Builder.of(FrostGiant::new, MobCategory.MONSTER)
            .sized(1.4F, 2.7F).fireImmune().clientTrackingRange(10).build(ENTITIES.key("frost_giant")));
    public static final RegistryObject<EntityType<ForgeGolem>> FORGE_GOLEM = ENTITIES.register("forge_golem", () -> EntityType.Builder.of(ForgeGolem::new, MobCategory.MONSTER)
            .sized(1.4F, 2.2F).fireImmune().clientTrackingRange(10).build(ENTITIES.key("forge_golem")));
    // the mobs of the fight rooms
    public static final RegistryObject<EntityType<GraveCrawler>> GRAVE_CRAWLER = ENTITIES.register("grave_crawler", () -> EntityType.Builder.of(GraveCrawler::new, MobCategory.MONSTER)
            .sized(0.70F, 1.90F).clientTrackingRange(8).build(ENTITIES.key("grave_crawler")));
    public static final RegistryObject<EntityType<SoulPriest>> SOUL_PRIEST = ENTITIES.register("soul_priest", () -> EntityType.Builder.of(SoulPriest::new, MobCategory.MONSTER)
            .sized(0.70F, 2.10F).clientTrackingRange(8).build(ENTITIES.key("soul_priest")));
    public static final RegistryObject<EntityType<Shade>> SHADE = ENTITIES.register("shade", () -> EntityType.Builder.of(Shade::new, MobCategory.MONSTER)
            .sized(0.60F, 1.95F).clientTrackingRange(8).build(ENTITIES.key("shade")));
    public static final RegistryObject<EntityType<IceHound>> ICE_HOUND = ENTITIES.register("ice_hound", () -> EntityType.Builder.of(IceHound::new, MobCategory.MONSTER)
            .sized(0.90F, 1.00F).clientTrackingRange(8).build(ENTITIES.key("ice_hound")));
    public static final RegistryObject<EntityType<FrostWitch>> FROST_WITCH = ENTITIES.register("frost_witch", () -> EntityType.Builder.of(FrostWitch::new, MobCategory.MONSTER)
            .sized(0.60F, 2.00F).clientTrackingRange(8).build(ENTITIES.key("frost_witch")));
    public static final RegistryObject<EntityType<ShardGolem>> SHARD_GOLEM = ENTITIES.register("shard_golem", () -> EntityType.Builder.of(ShardGolem::new, MobCategory.MONSTER)
            .sized(1.10F, 1.90F).clientTrackingRange(8).build(ENTITIES.key("shard_golem")));
    public static final RegistryObject<EntityType<AshBomber>> ASH_BOMBER = ENTITIES.register("ash_bomber", () -> EntityType.Builder.of(AshBomber::new, MobCategory.MONSTER)
            .sized(0.70F, 1.50F).fireImmune().clientTrackingRange(8).build(ENTITIES.key("ash_bomber")));
    public static final RegistryObject<EntityType<ChainWarden>> CHAIN_WARDEN = ENTITIES.register("chain_warden", () -> EntityType.Builder.of(ChainWarden::new, MobCategory.MONSTER)
            .sized(0.95F, 2.20F).fireImmune().clientTrackingRange(8).build(ENTITIES.key("chain_warden")));
    public static final RegistryObject<EntityType<LivingFlame>> LIVING_FLAME = ENTITIES.register("living_flame", () -> EntityType.Builder.of(LivingFlame::new, MobCategory.MONSTER)
            .sized(0.70F, 1.80F).fireImmune().clientTrackingRange(8).build(ENTITIES.key("living_flame")));
    /** Bones, ice and fire that the bosses throw. */
    public static final RegistryObject<EntityType<Shot>> SHOT = ENTITIES.register("shot", () -> EntityType.Builder.<Shot>of(Shot::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).fireImmune().noSave().clientTrackingRange(8).updateInterval(2).build(ENTITIES.key("shot")));

    /** For creative mode, one for each mob of the fight rooms. */
    public static final List<RegistryObject<Item>> EGGS = List.of(
            egg("grave_crawler", GRAVE_CRAWLER),
            egg("soul_priest", SOUL_PRIEST),
            egg("shade", SHADE),
            egg("ice_hound", ICE_HOUND),
            egg("frost_witch", FROST_WITCH),
            egg("shard_golem", SHARD_GOLEM),
            egg("ash_bomber", ASH_BOMBER),
            egg("chain_warden", CHAIN_WARDEN),
            egg("living_flame", LIVING_FLAME));

    private static RegistryObject<Item> egg(String name, RegistryObject<? extends EntityType<? extends Mob>> type) {
        return ITEMS.register(name + "_spawn_egg", () -> new SpawnEggItem(new Item.Properties().setId(ITEMS.key(name + "_spawn_egg")).spawnEgg(type.get())));
    }

    public Dungeons(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        ITEMS.register(modBusGroup);
        ENTITIES.register(modBusGroup);
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        EntityAttributeCreationEvent.BUS.addListener(event -> {
            event.put(GUARD.get(), DungeonGuard.createAttributes().build());
            event.put(GRAVE_CRAWLER.get(), GraveCrawler.createAttributes().build());
            event.put(SOUL_PRIEST.get(), SoulPriest.createAttributes().build());
            event.put(SHADE.get(), Shade.createAttributes().build());
            event.put(ICE_HOUND.get(), IceHound.createAttributes().build());
            event.put(FROST_WITCH.get(), FrostWitch.createAttributes().build());
            event.put(SHARD_GOLEM.get(), ShardGolem.createAttributes().build());
            event.put(ASH_BOMBER.get(), AshBomber.createAttributes().build());
            event.put(CHAIN_WARDEN.get(), ChainWarden.createAttributes().build());
            event.put(LIVING_FLAME.get(), LivingFlame.createAttributes().build());
            event.put(MIMIC.get(), Mimic.createAttributes().build());
            event.put(BONE_KING.get(), BoneKing.createAttributes().build());
            event.put(FROST_GIANT.get(), FrostGiant.createAttributes().build());
            event.put(FORGE_GOLEM.get(), ForgeGolem.createAttributes().build());
        });
        BuildCreativeModeTabContentsEvent.BUS.addListener(Dungeons::addCreative);
        RegisterCommandsEvent.BUS.addListener(DungeonCommand::register);
        DungeonWorld.registerEvents();
        BossWeapon.registerEvents();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) EGGS.forEach(event::accept);
        if (event.getTabKey() != CreativeModeTabs.COMBAT) return;
        event.accept(BONE_SCYTHE);
        event.accept(FROST_HAMMER);
        event.accept(FORGE_GAUNTLET);
        event.accept(KEY_PIECE);
    }
}
