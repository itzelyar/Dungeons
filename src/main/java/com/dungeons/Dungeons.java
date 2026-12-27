package com.dungeons;

import com.dungeons.entity.BoneKing;
import com.dungeons.entity.DungeonGuard;
import com.dungeons.entity.ForgeGolem;
import com.dungeons.entity.FrostGiant;
import com.dungeons.entity.Mimic;
import com.dungeons.entity.Shot;
import com.dungeons.item.BossWeapon;
import com.dungeons.world.DungeonCommand;
import com.dungeons.world.DungeonWorld;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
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
    /** Bones, ice and fire that the bosses throw. */
    public static final RegistryObject<EntityType<Shot>> SHOT = ENTITIES.register("shot", () -> EntityType.Builder.<Shot>of(Shot::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).fireImmune().noSave().clientTrackingRange(8).updateInterval(2).build(ENTITIES.key("shot")));

    public Dungeons(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        ITEMS.register(modBusGroup);
        ENTITIES.register(modBusGroup);
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        EntityAttributeCreationEvent.BUS.addListener(event -> {
            event.put(GUARD.get(), DungeonGuard.createAttributes().build());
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
        if (event.getTabKey() != CreativeModeTabs.COMBAT) return;
        event.accept(BONE_SCYTHE);
        event.accept(FROST_HAMMER);
        event.accept(FORGE_GAUNTLET);
        event.accept(KEY_PIECE);
    }
}
