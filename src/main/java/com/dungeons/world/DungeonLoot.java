package com.dungeons.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/** Drops the content of a chest on the floor. */
public final class DungeonLoot {
    private DungeonLoot() {}

    public static void drop(ServerLevel level, String name, Vec3 at) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(DungeonBuilder.loot(name));
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, at).create(LootContextParamSets.CHEST);
        table.getRandomItems(params, stack -> level.addFreshEntity(new ItemEntity(level, at.x, at.y + 0.5, at.z, stack)));
    }
}
