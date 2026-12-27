package com.dungeons.world;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * /dungeons: the dungeons near you. /dungeons rooms: all rooms of the nearest one. Only with cheats.
 * Click on a line to get the command that brings you there.
 */
public final class DungeonCommand {
    private DungeonCommand() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dungeons")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(context -> list(context.getSource()))
                .then(Commands.literal("rooms").executes(context -> rooms(context.getSource()))));
    }

    private static int list(CommandSourceStack source) {
        ServerLevel level = source.getServer().overworld();
        DungeonWorld world = DungeonWorld.get(level);
        BlockPos here = BlockPos.containing(source.getPosition());
        for (int i = 0; i < 9; i++) world.find(level, here.getX(), here.getZ(), 1);
        List<Dungeon> all = new ArrayList<>(world.all());
        all.sort(Comparator.comparingDouble(d -> Math.hypot(d.x - here.getX(), d.z - here.getZ())));
        int n = 0;
        for (Dungeon d : all) {
            if (n++ >= 8) break;
            int far = (int) Math.hypot(d.x - here.getX(), d.z - here.getZ());
            String y = d.y == 0 ? "~" : String.valueOf(d.y);
            String tp = "/tp @s " + d.x + " " + (d.y == 0 ? "120" : y) + " " + (d.z - 9);
            source.sendSuccess(() -> Component.translatable("command.dungeons.line", Component.translatable("dungeon.dungeons." + d.kind.id()), d.x, y, d.z, far)
                    .withStyle(s -> s.withColor(d.beaten ? 0x888888 : d.kind.color).withClickEvent(new ClickEvent.SuggestCommand(tp))), false);
        }
        return n;
    }

    private static int rooms(CommandSourceStack source) {
        ServerLevel level = source.getServer().overworld();
        double x = source.getPosition().x, z = source.getPosition().z;
        Dungeon d = null;
        for (Dungeon other : DungeonWorld.get(level).all()) if (d == null || Math.hypot(other.x - x, other.z - z) < Math.hypot(d.x - x, d.z - z)) d = other;
        if (d == null) return 0;
        for (Dungeon.Room room : d.rooms) {
            String name = room.type.name().toLowerCase(java.util.Locale.ROOT), tp = "/tp @s " + (room.x + 0.5) + " " + d.floor + " " + (room.z + 0.5 - (room.half() - 1));
            int color = room.key ? 0xFFE27A : 0xFFFFFF;
            boolean key = room.key, done = d.isDone(room);
            int floor = d.floor;
            source.sendSuccess(() -> Component.literal(name + ": " + room.x + " " + floor + " " + room.z + (key ? " (key)" : "") + (done ? " (done)" : "")).withStyle(s -> s.withColor(color).withClickEvent(new ClickEvent.SuggestCommand(tp))), false);
        }
        return d.rooms.size();
    }
}
