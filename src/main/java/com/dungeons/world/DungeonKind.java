package com.dungeons.world;

import com.dungeons.Dungeons;
import com.dungeons.entity.DungeonBoss;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.Supplier;

/** The three dungeons: what they are built of, and who lives there. */
public enum DungeonKind {
    CRYPT("stone_bricks", "deepslate_tiles", "chiseled_stone_bricks", "bone_block", "ochre_froglight", "cracked_stone_bricks", "cracked_deepslate_tiles", "stone_brick_slab", "pointed_dripstone", 0xE8E0C0,
            () -> List.of(Dungeons.GRAVE_CRAWLER.get(), Dungeons.SHADE.get(), Dungeons.SOUL_PRIEST.get()), () -> Dungeons.BONE_KING.get()),
    FROZEN("packed_ice", "polished_diorite", "quartz_bricks", "blue_ice", "sea_lantern", "light_blue_concrete", "light_blue_stained_glass", "polished_diorite_slab", "pointed_dripstone", 0x9FE4FF,
            () -> List.of(Dungeons.ICE_HOUND.get(), Dungeons.FROST_WITCH.get(), Dungeons.SHARD_GOLEM.get()), () -> Dungeons.FROST_GIANT.get()),
    FORGE("polished_blackstone_bricks", "nether_bricks", "chiseled_polished_blackstone", "polished_basalt", "shroomlight", "cracked_polished_blackstone_bricks", "cracked_nether_bricks", "polished_blackstone_brick_slab", "magma_block", 0xFF8A30,
            () -> List.of(Dungeons.ASH_BOMBER.get(), Dungeons.LIVING_FLAME.get(), Dungeons.CHAIN_WARDEN.get()), () -> Dungeons.FORGE_GOLEM.get());

    private final String wall, floor, accent, pillar, light, weak, falling, slab, pit;
    public final int color;
    private final Supplier<List<EntityType<?>>> mobs;
    private final Supplier<EntityType<? extends DungeonBoss>> boss;

    DungeonKind(String wall, String floor, String accent, String pillar, String light, String weak, String falling, String slab, String pit, int color,
                Supplier<List<EntityType<?>>> mobs, Supplier<EntityType<? extends DungeonBoss>> boss) {
        this.wall = wall;
        this.floor = floor;
        this.accent = accent;
        this.pillar = pillar;
        this.light = light;
        this.weak = weak;
        this.falling = falling;
        this.slab = slab;
        this.pit = pit;
        this.color = color;
        this.mobs = mobs;
        this.boss = boss;
    }

    public static Block block(String name) { return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name)); }

    public static BlockState state(String name) { return block(name).defaultBlockState(); }

    public BlockState wall() { return state(this.wall); }
    public BlockState floor() { return state(this.floor); }
    public BlockState accent() { return state(this.accent); }
    public BlockState pillar() { return state(this.pillar); }
    public BlockState light() { return state(this.light); }
    /** The wall in front of a secret room. It looks a bit different, and you can break it. */
    public BlockState weak() { return state(this.weak); }
    /** The floor that falls down when you stand on it. */
    public BlockState falling() { return state(this.falling); }
    public BlockState slab() { return state(this.slab); }
    /** What you land on when you fall down. */
    public BlockState pit() { return state(this.pit); }

    /** Nobody can break these before the boss is dead. */
    public boolean isProtected(BlockState state) {
        if (state.is(block(this.weak))) return false;
        for (String name : new String[] {this.wall, this.floor, this.accent, this.pillar, this.light, this.falling, this.slab, this.pit, "iron_bars", "lodestone", "redstone_lamp", "ladder",
                "red_concrete", "yellow_concrete", "lime_concrete", "blue_concrete"}) {
            if (state.is(block(name))) return true;
        }
        return false;
    }

    /** What hangs from the ceiling. */
    public String lantern() { return this == FROZEN ? "soul_lantern" : "lantern"; }

    /** Things that stand next to the walls. */
    public String[] things() {
        return switch (this) {
            case CRYPT -> new String[] {"cobweb", "skeleton_skull", "candle", "cobweb", "bone_block", "cauldron", "soul_campfire"};
            case FROZEN -> new String[] {"snow", "snow", "snow_block", "blue_ice", "snow", "white_candle", "soul_campfire"};
            case FORGE -> new String[] {"lava_cauldron", "campfire", "anvil", "magma_block", "blast_furnace", "polished_basalt", "red_candle"};
        };
    }

    /** Three different mobs, each with its own ability. */
    public List<EntityType<?>> mobs() { return this.mobs.get(); }

    public EntityType<? extends DungeonBoss> boss() { return this.boss.get(); }

    public String id() { return this.name().toLowerCase(java.util.Locale.ROOT); }
}
