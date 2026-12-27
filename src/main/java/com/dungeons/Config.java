package com.dungeons;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/dungeons-common.toml */
public final class Config {
    private Config() {}

    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue GENERATE = B
            .comment("true = there are dungeons in the overworld")
            .define("dungeons", true);
    public static final ForgeConfigSpec.IntValue SPACING = B
            .comment("There is one dungeon in every square that is this many blocks wide. Don't change it in a world that already has dungeons")
            .defineInRange("oneDungeonPerBlocks", 450, 250, 100000);
    public static final ForgeConfigSpec.DoubleValue BOSS_HEALTH = B
            .comment("Health of the bosses. 1.0 = hard, 0.5 = half as much")
            .defineInRange("bossHealth", 1.0, 0.05, 100.0);
    public static final ForgeConfigSpec.DoubleValue BOSS_HEALTH_PER_PLAYER = B
            .comment("Every other player in the boss room gives the boss this much more health. 0.5 = 50%")
            .defineInRange("bossHealthPerPlayer", 0.5, 0.0, 10.0);
    public static final ForgeConfigSpec.DoubleValue DAMAGE = B
            .comment("Damage of bosses, guards, mimics and traps. 1.0 = hard, 0.5 = half as much")
            .defineInRange("damage", 1.0, 0.0, 100.0);
    public static final ForgeConfigSpec.DoubleValue MOBS = B
            .comment("How many mobs come in the fight rooms. 1.0 = hard, 0.5 = half as many")
            .defineInRange("mobs", 1.0, 0.1, 10.0);
    public static final ForgeConfigSpec.BooleanValue PROTECTED = B
            .comment("true = you can't break the walls of a dungeon until its boss is dead")
            .define("wallsAreProtected", true);

    public static final ForgeConfigSpec SPEC = B.build();

    public static float damage(double damage) { return (float) (damage * DAMAGE.get()); }
}
