package com.dungeons.world;

import com.dungeons.Dungeons;
import com.dungeons.world.Dungeon.Room;
import com.dungeons.world.Dungeon.RoomType;
import com.dungeons.world.Dungeon.Way;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Arrays;
import java.util.Random;

/** Puts the blocks of a dungeon into the world, one part after the other: the tower with the stairs, every room, and every way between them. */
final class DungeonBuilder {
    private DungeonBuilder() {}

    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    static final int TOWER = 7;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    // ------------------------------------------------------------------ which part is next

    static int parts(Dungeon d) { return 1 + d.rooms.size() + d.ways.size(); }

    static boolean isBuilt(Dungeon d, int part) { return (d.built & 1L << part) != 0; }

    /** Builds at most one part. Rooms come before the ways, because the ways cut the doors into the walls. */
    static boolean buildNext(ServerLevel level, Dungeon d) {
        int rooms = d.rooms.size();
        if (!isBuilt(d, 0)) return false; // the tower is built by DungeonWorld, it has to look for a good place first
        for (int part = 1; part < parts(d); part++) {
            if (isBuilt(d, part)) continue;
            if (part <= rooms) {
                Room room = d.rooms.get(part - 1);
                int r = room.half() + 2;
                if (!isLoaded(level, room.x - r, room.z - r, room.x + r, room.z + r)) continue;
                room(level, d, room);
                changed(level, d, room.x - r, room.z - r, room.x + r, room.z + r);
            } else {
                Way way = d.ways.get(part - 1 - rooms);
                if (!isBuilt(d, 1 + way.a().index) || !isBuilt(d, 1 + way.b().index)) continue;
                int mx = way.a().x + way.dx() * 11, mz = way.a().z + way.dz() * 11;
                if (!isLoaded(level, mx - 6, mz - 6, mx + 6, mz + 6)) continue;
                way(level, d, way);
                changed(level, d, mx - 6, mz - 6, mx + 6, mz + 6);
            }
            d.built |= 1L << part;
            return true;
        }
        return false;
    }

    /** The game doesn't always tell the players about the new light, so the whole chunk is sent again a moment later. */
    static void changed(ServerLevel level, Dungeon d, int x0, int z0, int x1, int z1) {
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) d.sendAgain.put(new ChunkPos(cx, cz), level.getGameTime() + 60);
    }

    static void sendAgain(ServerLevel level, Dungeon d) {
        if (d.sendAgain.isEmpty()) return;
        d.sendAgain.entrySet().removeIf(e -> {
            if (level.getGameTime() < e.getValue()) return false;
            LevelChunk chunk = level.getChunkSource().getChunkNow(e.getKey().x(), e.getKey().z());
            if (chunk != null) {
                var packet = new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null);
                for (ServerPlayer p : level.getChunkSource().chunkMap.getPlayers(e.getKey(), false)) p.connection.send(packet);
            }
            return true;
        });
    }

    static boolean isLoaded(ServerLevel level, int x0, int z0, int x1, int z1) {
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
            for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) if (level.getChunkSource().getChunkNow(cx, cz) == null) return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ small tools

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, FLAGS);
    }

    private static void fill(ServerLevel level, int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = y1; y >= y0; y--) for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.setBlock(pos.set(x, y, z), state, FLAGS);
    }

    static ResourceKey<net.minecraft.world.level.storage.loot.LootTable> loot(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, Dungeons.id("chests/" + name));
    }

    /** A chest with loot, and maybe a key piece. */
    static void chest(ServerLevel level, BlockPos pos, String loot, boolean key) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest) {
            if (key) chest.setItem(13, new ItemStack(Dungeons.KEY_PIECE.get()));
            chest.setLootTable(loot(loot), level.getRandom().nextLong());
        }
    }

    /** Bars between two rooms, or air. at = 8 for the side of room a, 14 for the side of room b. */
    static void bars(ServerLevel level, Dungeon d, Way way, int at, boolean closed) {
        for (int side = -1; side <= 1; side++) {
            for (int y = 0; y < 4; y++) {
                BlockPos pos = new BlockPos(way.a().x + way.dx() * at + way.dz() * side, d.floor + y, way.a().z + way.dz() * at + way.dx() * side);
                if (closed) level.setBlock(pos, Block.updateFromNeighbourShapes(Blocks.IRON_BARS.defaultBlockState(), level, pos), Block.UPDATE_ALL);
                else if (level.getBlockState(pos).is(Blocks.IRON_BARS)) level.setBlock(pos, AIR, Block.UPDATE_ALL);
            }
        }
    }

    // ------------------------------------------------------------------ rooms

    private static void room(ServerLevel level, Dungeon d, Room room) {
        DungeonKind k = d.kind;
        Random random = new Random(d.seed + room.index * 341L);
        BlockState wall = k.wall(), floor = k.floor(), accent = k.accent(), pillar = k.pillar(), light = k.light();
        int h = room.half(), f = d.floor, top = f + room.height(), x = room.x, z = room.z;
        boolean stairs = room.type == RoomType.START; // they are already there
        for (int dx = -h - 1; dx <= h + 1; dx++) {
            for (int dz = -h - 1; dz <= h + 1; dz++) {
                boolean border = Math.abs(dx) == h + 1 || Math.abs(dz) == h + 1;
                boolean well = stairs && dx * dx + dz * dz < 31;
                if (well) continue;
                for (int y = top; y >= f - 2; y--) {
                    BlockState b;
                    if (y == f - 2 || y == top) b = wall;
                    else if (y == f - 1) b = border ? wall : Math.max(Math.abs(dx), Math.abs(dz)) == h ? accent : floor;
                    else if (border) b = y == f + 4 ? accent : wall;
                    else b = AIR;
                    set(level, x + dx, y, z + dz, b);
                }
            }
        }
        // pillars in the corners, lights in the ceiling
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                fill(level, x + sx * h, f, z + sz * h, x + sx * h, top - 1, z + sz * h, pillar);
                set(level, x + sx * (h - 2), top, z + sz * (h - 2), light);
            }
        }
        if (!stairs) set(level, x, top, z, light);
        if (room.type != RoomType.BOSS) {
            for (int i = -5; i <= 5; i += 10) { // and in the walls
                set(level, x - h - 1, f + 3, z + i, light);
                set(level, x + h + 1, f + 3, z + i, light);
                set(level, x + i, f + 3, z - h - 1, light);
                set(level, x + i, f + 3, z + h + 1, light);
            }
        }

        switch (room.type) {
            case FIGHT -> { // something to hide behind
                for (int i = 0; i < 4; i++) {
                    int px = x + (i % 2 == 0 ? -3 : 3), pz = z + (i / 2 == 0 ? -3 : 3);
                    if (random.nextInt(4) > 0) fill(level, px, f, pz, px, f + 1 + random.nextInt(2), pz, pillar);
                }
            }
            case ARROWS -> { // holes in the walls: the arrows come out there
                for (int i = -6; i <= 6; i += 2) {
                    if (Math.abs(i) < 2) continue;
                    set(level, x - h - 1, f + 1, z + i, accent);
                    set(level, x + h + 1, f + 1, z + i, accent);
                    set(level, x + i, f + 1, z - h - 1, accent);
                    set(level, x + i, f + 1, z + h + 1, accent);
                }
                chest(level, new BlockPos(x, f, z), k.id(), room.key);
            }
            case SPIKES -> {
                for (int dx = -h; dx <= h; dx++) for (int dz = -h; dz <= h; dz++) if (RoomLogic.isSpike(dx, dz, 0)) set(level, x + dx, f - 1, z + dz, wall);
                set(level, x, f - 1, z, accent);
                chest(level, new BlockPos(x, f, z), k.id(), room.key);
            }
            case FALLING -> {
                fill(level, x - 6, f - 8, z - 6, x + 6, f - 3, z + 6, wall);
                fill(level, x - 5, f - 6, z - 5, x + 5, f - 2, z + 5, AIR);
                for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
                    if (dx != -5 && (k == DungeonKind.FORGE || (dx + dz & 1) == 0)) set(level, x + dx, k == DungeonKind.FORGE ? f - 7 : f - 6, z + dz, k.pit());
                    boolean island = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                    if (island) fill(level, x + dx, f - 6, z + dz, x + dx, f - 1, z + dz, pillar);
                    else set(level, x + dx, f - 1, z + dz, k.falling());
                }
                // the way out
                for (int y = f - 6; y <= f - 1; y++) set(level, x - 5, y, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
                chest(level, new BlockPos(x, f, z), k.id(), room.key);
            }
            case BUTTONS -> {
                for (int i = 0; i < 4; i++) {
                    int px = x + RoomLogic.BUTTON_X[i], pz = z + RoomLogic.BUTTON_Z[i];
                    set(level, px, f, pz, accent);
                    set(level, px, f + 1, pz, DungeonKind.state(RoomLogic.BUTTON_COLOR[i]));
                    set(level, px, f + 2, pz, Blocks.REDSTONE_LAMP.defaultBlockState());
                }
            }
            case LAMPS -> {
                fill(level, x - 4, f - 1, z - 4, x + 4, f - 1, z + 4, accent);
                for (int i = 0; i < 9; i++) set(level, x + (i % 3 - 1) * 3, f - 1, z + (i / 3 - 1) * 3, Blocks.REDSTONE_LAMP.defaultBlockState());
            }
            case PATH -> {
                fill(level, x - 4, f - 1, z - 4, x + 4, f - 1, z + 4, k.falling());
                set(level, x, f - 1, z, accent);
            }
            case TREASURE, SECRET -> {
                fill(level, x - 4, f - 1, z - 4, x + 4, f - 1, z + 4, accent);
                for (int i = 0; i < 4; i++) fill(level, x + (i % 2 == 0 ? -5 : 5), f, z + (i / 2 == 0 ? -5 : 5), x + (i % 2 == 0 ? -5 : 5), f + 3, z + (i / 2 == 0 ? -5 : 5), pillar);
                if (room.type == RoomType.SECRET) {
                    chest(level, new BlockPos(x - 2, f, z), "treasure", false);
                    chest(level, new BlockPos(x + 2, f, z), "treasure", false);
                } else {
                    int mimic = random.nextInt(3); // one of the three chests has teeth
                    for (int i = 0; i < 3; i++) {
                        BlockPos pos = new BlockPos(x + (i - 1) * 3, f, z);
                        if (i == mimic) RoomLogic.spawnMimic(level, pos);
                        else chest(level, pos, "treasure", false);
                    }
                }
            }
            case BOSS -> bossRoom(level, d, room);
            default -> { }
        }
        decorate(level, d, room, random);
    }

    /** Lanterns on chains, and things next to the walls. */
    private static void decorate(ServerLevel level, Dungeon d, Room room, Random random) {
        DungeonKind k = d.kind;
        int h = room.half(), f = d.floor, top = f + room.height();
        BlockState chain = DungeonKind.state("iron_chain"), lantern = DungeonKind.state(k.lantern()).setValue(BlockStateProperties.HANGING, true);
        int[] places = room.type == RoomType.BOSS ? new int[] {-6, 6} : new int[] {-4, 4};
        for (int dx : places) {
            for (int dz : places) {
                int x = room.x + dx, z = room.z + dz, down = room.type == RoomType.BOSS ? 4 : 2;
                for (int i = 1; i < down; i++) set(level, x, top - i, z, chain);
                set(level, x, top - down, z, lantern);
            }
        }
        for (int sx = -1; sx <= 1; sx += 2) { // cobwebs or ice in the corners
            for (int sz = -1; sz <= 1; sz += 2) {
                if (random.nextInt(3) == 0 || k == DungeonKind.FORGE) continue;
                BlockState b = DungeonKind.state(k == DungeonKind.CRYPT ? "cobweb" : "packed_ice");
                set(level, room.x + sx * (h - 1), top - 1, room.z + sz * h, b);
                set(level, room.x + sx * h, top - 1, room.z + sz * (h - 1), b);
            }
        }
        if (room.type == RoomType.ARROWS || room.type == RoomType.SPIKES || room.type == RoomType.FALLING) return; // nothing should be in the way there
        String[] things = k.things();
        for (int i = 0; i < h; i++) {
            int along = 3 + random.nextInt(h - 3), side = random.nextInt(4);
            if (random.nextBoolean()) along = -along;
            int x = room.x + (side == 0 ? h : side == 1 ? -h : along), z = room.z + (side == 2 ? h : side == 3 ? -h : along);
            if (!level.getBlockState(new BlockPos(x, f, z)).isAir()) continue;
            BlockState b = DungeonKind.state(things[random.nextInt(things.length)]);
            if (b.hasProperty(BlockStateProperties.CANDLES)) b = b.setValue(BlockStateProperties.CANDLES, 1 + random.nextInt(4)).setValue(BlockStateProperties.LIT, true);
            if (b.hasProperty(BlockStateProperties.LAYERS)) b = b.setValue(BlockStateProperties.LAYERS, 1 + random.nextInt(4));
            if (b.hasProperty(BlockStateProperties.ROTATION_16)) b = b.setValue(BlockStateProperties.ROTATION_16, random.nextInt(16));
            if (b.hasProperty(BlockStateProperties.WATERLOGGED)) b = b.setValue(BlockStateProperties.WATERLOGGED, false);
            set(level, x, f, z, b);
        }
    }

    private static void bossRoom(ServerLevel level, Dungeon d, Room room) {
        DungeonKind k = d.kind;
        int x = room.x, z = room.z, f = d.floor, top = f + room.height();
        for (int dx = -15; dx <= 15; dx++) {
            for (int dz = -15; dz <= 15; dz++) {
                double r = Math.sqrt(dx * dx + dz * dz);
                if (Math.abs(r - 11.0) < 0.6 || Math.abs(r - 5.0) < 0.5 || r < 5.0 && (Math.abs(dx) == Math.abs(dz) || dx == 0 || dz == 0)) set(level, x + dx, f - 1, z + dz, k.accent());
            }
        }
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                int px = x + sx * 10, pz = z + sz * 10;
                fill(level, px, f, pz, px + sx, top - 1, pz + sz, k.pillar());
                fill(level, Math.min(px, px + sx), f, Math.min(pz, pz + sz), Math.max(px, px + sx), top - 1, Math.max(pz, pz + sz), k.pillar());
                fill(level, Math.min(px, px + sx), f + 5, Math.min(pz, pz + sz), Math.max(px, px + sx), f + 5, Math.max(pz, pz + sz), k.light());
                set(level, x + sx * 5, top, z + sz * 5, k.light());
            }
        }
        for (int i = 0; i < 8; i++) { // and in the floor
            double a = Math.PI / 8.0 + Math.PI * i / 4.0;
            set(level, x + (int) Math.round(Math.cos(a) * 8.0), f - 1, z + (int) Math.round(Math.sin(a) * 8.0), k.light());
        }
        for (int i = -12; i <= 12; i += 4) { // lights in the walls
            set(level, x - 16, f + 3, z + i, k.light());
            set(level, x + 16, f + 3, z + i, k.light());
            set(level, x + i, f + 3, z + 16, k.light());
            if (i != 0) set(level, x + i, f + 3, z - 16, k.light());
        }
        set(level, x, f - 1, z, DungeonKind.state("lodestone")); // with three key pieces he comes again
    }

    // ------------------------------------------------------------------ ways

    private static void way(ServerLevel level, Dungeon d, Way way) {
        DungeonKind k = d.kind;
        int f = d.floor, dx = way.dx(), dz = way.dz();
        for (int along = Dungeon.HALF + 1; along <= Dungeon.CELL - Dungeon.HALF - 1; along++) {
            for (int side = -2; side <= 2; side++) {
                int x = way.a().x + dx * along + dz * side, z = way.a().z + dz * along + dx * side;
                boolean door = along == Dungeon.HALF + 1 || along == Dungeon.CELL - Dungeon.HALF - 1;
                for (int y = f - 2; y <= f + 4; y++) {
                    boolean inside = Math.abs(side) < 2 && y >= f && y < f + 4;
                    if (door && !inside && y != f - 1) {
                        if (y == f + 4 || Math.abs(side) == 2 && y >= f) set(level, x, y, z, k.accent()); // a frame
                        continue;
                    }
                    set(level, x, y, z, inside ? AIR : y == f - 1 && Math.abs(side) < 2 ? k.floor() : k.wall());
                }
            }
        }
        int mx = way.a().x + dx * 11, mz = way.a().z + dz * 11;
        set(level, mx, f + 4, mz, k.light());
        if (way.isSecret()) { // no frame, and a wall that looks a bit different
            for (int side = -2; side <= 2; side++) {
                for (int y = f; y <= f + 4; y++) {
                    int x = way.a().x + dx * 8 + dz * side, z = way.a().z + dz * 8 + dx * side;
                    set(level, x, y, z, y == f + 4 ? k.accent() : Math.abs(side) == 2 ? k.wall() : k.weak());
                }
            }
        }
        if (way.isBoss()) door(level, d, true);
    }

    /** The door to the boss, in the middle of the last way. */
    static void door(ServerLevel level, Dungeon d, boolean closed) {
        Room before = d.ways.get(d.ways.size() - 1).a();
        for (int side = -1; side <= 1; side++) {
            for (int y = 0; y < 4; y++) {
                BlockState b = !closed ? AIR : side == 0 && y == 1 ? DungeonKind.state("lodestone") : (side + y & 1) == 0 ? d.kind.accent() : d.kind.pillar();
                set(level, before.x + side, d.floor + y, before.z + 11, b);
            }
        }
    }

    static boolean isDoor(Dungeon d, BlockPos pos) {
        Room before = d.ways.get(d.ways.size() - 1).a();
        return pos.getZ() == before.z + 11 && Math.abs(pos.getX() - before.x) <= 1 && pos.getY() >= d.floor && pos.getY() < d.floor + 4;
    }

    // ------------------------------------------------------------------ the tower and the stairs

    /** Most of the ground around the tower is this high. */
    static int ground(ServerLevel level, int x, int z) {
        int[] heights = new int[25];
        for (int i = 0; i < 25; i++) heights[i] = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + (i % 5 - 2) * 3, z + (i / 5 - 2) * 3);
        Arrays.sort(heights);
        return Math.max(heights[12], level.getSeaLevel() + 1);
    }

    /** One full turn of the stairs goes down this far. */
    private static final int TURN = 8;

    static void tower(ServerLevel level, Dungeon d) {
        DungeonKind k = d.kind;
        Random random = new Random(d.seed ^ 77L);
        BlockState wall = k.wall(), accent = k.accent(), slab = k.slab();
        int s = ground(level, d.x, d.z), f = d.floor;
        d.y = s;
        double[] broken = new double[16];
        for (int i = 0; i < 16; i++) broken[i] = random.nextInt(6);

        for (int dx = -TOWER; dx <= TOWER; dx++) {
            for (int dz = -TOWER; dz <= TOWER; dz++) {
                double r = Math.sqrt(dx * dx + dz * dz), turn = (Math.atan2(dz, dx) / (Math.PI * 2.0) + 1.0) % 1.0;
                int x = d.x + dx, z = d.z + dz;
                if (r > TOWER + 0.3) continue;
                // above the ground
                for (int y = s + 20; y >= s; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).isAir()) level.setBlock(pos, AIR, FLAGS);
                }
                boolean ring = r >= 4.3 && r < 5.6;
                if (r >= 5.6) { // some old stones on the ground
                    if (level.getBlockState(new BlockPos(x, s - 1, z)).isAir() || random.nextInt(3) > 0) set(level, x, s - 1, z, random.nextInt(3) == 0 ? accent : wall);
                    if (random.nextInt(9) == 0) set(level, x, s, z, random.nextBoolean() ? slab : wall);
                    for (int y = s - 2; y > s - 9; y--) if (!level.getBlockState(new BlockPos(x, y, z)).isAir()) break; else set(level, x, y, z, wall);
                    continue;
                }
                if (ring) {
                    int high = 9 + (int) broken[(int) (turn * 16) % 16];
                    for (int y = 0; y < high; y++) {
                        boolean door = dz < 0 && Math.abs(dx) <= 1 && y < 3;
                        boolean window = y >= 5 && y <= 6 && (Math.abs(dx) == 0 || Math.abs(dz) == 0);
                        if (!door && !window) set(level, x, s + y, z, y == 4 || y == 8 ? accent : wall);
                    }
                    for (int y = s - 1; y >= f - 2; y--) {
                        if (y < f + Dungeon.HEIGHT && y >= f) set(level, x, y, z, AIR); // here is the first room
                        else set(level, x, y, z, y == f - 1 ? k.floor() : (s - y) % 8 == 5 && (dx == 0 || dz == 0) ? k.light() : wall);
                    }
                    continue;
                }
                // the stairs go down around a pillar in the middle
                for (int y = s - 1; y >= f; y--) set(level, x, y, z, AIR);
                set(level, x, f - 1, z, accent);
                set(level, x, f - 2, z, wall);
                if (r < 1.5) {
                    for (int y = f; y < s + 3; y++) set(level, x, y, z, (s - y) % 8 == 0 && r < 1.2 ? k.light() : k.pillar());
                    continue;
                }
                for (int round = 0; ; round++) {
                    double high = s - (round + turn) * TURN;
                    double step = Math.floor(high * 2.0) / 2.0; // half blocks, so that you never have to jump
                    if (step <= f) break;
                    int whole = (int) Math.floor(step);
                    if (step > whole) {
                        set(level, x, whole, z, slab);
                        set(level, x, whole - 1 >= f ? whole - 1 : f - 1, z, whole - 1 >= f ? wall : accent);
                    } else {
                        set(level, x, whole - 1, z, wall);
                    }
                }
                if (turn > 0.45) set(level, x, s - 1, z, wall); // the floor of the tower, the rest is the hole for the stairs
            }
        }
        for (int i = 0; i < 4; i++) { // you see it at night too
            int lx = d.x + (i == 0 ? 5 : i == 1 ? -5 : 0), lz = d.z + (i == 2 ? 5 : i == 3 ? -5 : 0);
            set(level, lx, s + 8, lz, k.light());
        }
    }

    static BlockPos exit(Dungeon d) { return new BlockPos(d.x, d.y, d.z - 7); }
}
