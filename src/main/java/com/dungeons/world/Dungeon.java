package com.dungeons.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * One dungeon: a tower on the ground, stairs down into the first room, ten more rooms in a random order, and the boss.
 * Only a few numbers are saved. The rooms are worked out again from the seed every time, and always come out the same.
 */
public final class Dungeon {
    /** Rooms stand on a grid. A room is 15 x 15 inside, and 7 high. */
    public static final int CELL = 22, HALF = 7, HEIGHT = 7, COLUMNS = 4, ROWS = 4;
    /** The boss room is 31 x 31 inside, and 14 high. */
    public static final int BOSS_HALF = 15, BOSS_HEIGHT = 14, BOSS_AWAY = 8 + 6 + BOSS_HALF + 1;

    public enum RoomType { START, FIGHT, ARROWS, SPIKES, FALLING, BUTTONS, LAMPS, PATH, TREASURE, SECRET, BOSS }

    public static final class Room {
        public final int index, column, row, x, z;
        public RoomType type;
        /** This room has one of the three key pieces. */
        public boolean key;
        int links;

        Room(int index, int column, int row, int x, int z) {
            this.index = index;
            this.column = column;
            this.row = row;
            this.x = x;
            this.z = z;
        }

        public int half() { return this.type == RoomType.BOSS ? BOSS_HALF : HALF; }

        public int height() { return this.type == RoomType.BOSS ? BOSS_HEIGHT : HEIGHT; }
    }

    /** From room a to room b. dx, dz = the direction from a to b. */
    public record Way(Room a, Room b, int dx, int dz) {
        public boolean isSecret() { return this.b.type == RoomType.SECRET; }

        public boolean isBoss() { return this.b.type == RoomType.BOSS; }
    }

    public final int regionX, regionZ;
    public final DungeonKind kind;
    public final long seed;
    /** The tower. y is 0 until it is built. */
    public int x, y, z;
    /** You walk on the blocks below this height. */
    public final int floor;
    int attempt;

    // saved
    long built;         // one bit for each part, see DungeonBuilder.parts
    int done;           // one bit for each room
    public int keys;    // key pieces in the door
    public boolean beaten;

    public final List<Room> rooms = new ArrayList<>();
    public final List<Way> ways = new ArrayList<>();
    /** What is going on right now. Not saved. */
    final RoomLogic logic = new RoomLogic(this);
    /** Chunks with new rooms, and when to send them to the players once more. */
    final Map<ChunkPos, Long> sendAgain = new HashMap<>();

    Dungeon(int regionX, int regionZ, DungeonKind kind, long seed, int x, int z, int floor) {
        this.regionX = regionX;
        this.regionZ = regionZ;
        this.kind = kind;
        this.seed = seed;
        this.x = x;
        this.z = z;
        this.floor = floor;
        this.plan();
    }

    // ------------------------------------------------------------------ saving

    static Dungeon load(List<Integer> n) {
        Dungeon d = new Dungeon(n.get(0), n.get(1), DungeonKind.values()[Math.floorMod(n.get(2), DungeonKind.values().length)], (long) n.get(3) << 32 | n.get(4) & 0xFFFFFFFFL, n.get(5), n.get(7), n.get(8));
        d.y = n.get(6);
        d.built = (long) n.get(9) << 32 | n.get(10) & 0xFFFFFFFFL;
        d.done = n.get(11);
        d.keys = n.get(12);
        d.beaten = n.get(13) != 0;
        d.attempt = n.get(14);
        return d;
    }

    List<Integer> save() {
        return List.of(this.regionX, this.regionZ, this.kind.ordinal(), (int) (this.seed >> 32), (int) this.seed, this.x, this.y, this.z, this.floor,
                (int) (this.built >> 32), (int) this.built, this.done, this.keys, this.beaten ? 1 : 0, this.attempt);
    }

    // ------------------------------------------------------------------ the plan

    private void plan() {
        Random random = new Random(this.seed);
        Room[][] grid = new Room[COLUMNS][ROWS];
        int startColumn = random.nextInt(COLUMNS);
        Room start = this.add(grid, startColumn, 0, startColumn);
        start.type = RoomType.START;

        // a way from the start to the last row
        Room last = start;
        while (last.row < ROWS - 1) {
            List<int[]> next = new ArrayList<>();
            if (random.nextInt(5) < 3) next.add(new int[] {0, 1});
            for (int side : new int[] {-1, 1}) {
                int c = last.column + side;
                if (c >= 0 && c < COLUMNS && grid[c][last.row] == null) next.add(new int[] {side, 0});
            }
            if (next.isEmpty()) next.add(new int[] {0, 1});
            int[] go = next.get(random.nextInt(next.size()));
            last = this.connect(grid, last, go[0], go[1], startColumn);
        }
        Room beforeBoss = last;
        // more rooms at the sides, until there are eleven
        while (this.rooms.size() < 11) {
            Room from = this.rooms.get(random.nextInt(this.rooms.size()));
            int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            int[] go = sides[random.nextInt(4)];
            int c = from.column + go[0], r = from.row + go[1];
            if (c < 0 || r < 0 || c >= COLUMNS || r >= ROWS || grid[c][r] != null) continue;
            this.connect(grid, from, go[0], go[1], startColumn);
        }
        // the secret room is one at the end of a way, but not the one in front of the boss
        List<Room> ends = new ArrayList<>();
        for (Room room : this.rooms) if (room.links == 1 && room != start && room != beforeBoss) ends.add(room);
        Room secret = ends.isEmpty() ? null : ends.get(random.nextInt(ends.size()));
        if (secret != null) secret.type = RoomType.SECRET;
        // two more ways, so that it isn't always the same way back
        for (int i = 0, added = 0; i < 40 && added < 2; i++) {
            Room a = this.rooms.get(random.nextInt(this.rooms.size()));
            int[] go = random.nextBoolean() ? new int[] {1, 0} : new int[] {0, 1};
            int c = a.column + go[0], r = a.row + go[1];
            Room b = c < COLUMNS && r < ROWS ? grid[c][r] : null;
            if (b == null || a == secret || b == secret || a == start || b == start || this.isConnected(a, b)) continue;
            this.ways.add(new Way(a, b, go[0], go[1]));
            added++;
        }

        List<RoomType> types = new ArrayList<>(List.of(RoomType.FIGHT, RoomType.FIGHT, RoomType.FIGHT, RoomType.ARROWS, RoomType.SPIKES, RoomType.FALLING, RoomType.TREASURE));
        List<RoomType> puzzles = new ArrayList<>(List.of(RoomType.BUTTONS, RoomType.LAMPS, RoomType.PATH));
        Collections.shuffle(puzzles, random);
        types.addAll(puzzles.subList(0, secret == null ? 3 : 2));
        Collections.shuffle(types, random);
        int n = 0;
        for (Room room : this.rooms) if (room.type == null) room.type = types.get(n++);
        // one key piece is in a fight room, one in a trap room and one in a puzzle room
        this.giveKey(random, RoomType.FIGHT);
        this.giveKey(random, RoomType.ARROWS, RoomType.SPIKES, RoomType.FALLING);
        this.giveKey(random, RoomType.BUTTONS, RoomType.LAMPS, RoomType.PATH);

        Room boss = new Room(this.rooms.size(), beforeBoss.column, ROWS, beforeBoss.x, beforeBoss.z + BOSS_AWAY);
        boss.type = RoomType.BOSS;
        this.rooms.add(boss);
        this.ways.add(new Way(beforeBoss, boss, 0, 1));
    }

    private void giveKey(Random random, RoomType... types) {
        List<Room> fit = new ArrayList<>();
        for (Room room : this.rooms) if (Arrays.asList(types).contains(room.type)) fit.add(room);
        fit.get(random.nextInt(fit.size())).key = true;
    }

    private Room add(Room[][] grid, int column, int row, int startColumn) {
        Room room = new Room(this.rooms.size(), column, row, this.x + (column - startColumn) * CELL, this.z + row * CELL);
        grid[column][row] = room;
        this.rooms.add(room);
        return room;
    }

    private Room connect(Room[][] grid, Room from, int dx, int dz, int startColumn) {
        Room to = this.add(grid, from.column + dx, from.row + dz, startColumn);
        this.ways.add(new Way(from, to, dx, dz));
        from.links++;
        to.links++;
        return to;
    }

    private boolean isConnected(Room a, Room b) {
        for (Way way : this.ways) if (way.a == a && way.b == b || way.a == b && way.b == a) return true;
        return false;
    }

    // ------------------------------------------------------------------ questions

    public Room boss() { return this.rooms.get(this.rooms.size() - 1); }

    public boolean isDone(Room room) { return (this.done & 1 << room.index) != 0; }

    /** The inside of a room, with one block of space around it. */
    public AABB box(Room room, double bigger) {
        return new AABB(room.x - room.half() - bigger, this.floor - 1 - bigger, room.z - room.half() - bigger, room.x + room.half() + 1 + bigger, this.floor + room.height() + bigger, room.z + room.half() + 1 + bigger);
    }

    /** Is this block a part of the dungeon below the ground? */
    public boolean contains(BlockPos p) {
        if (p.getY() < this.floor - 8 || this.y == 0 || p.getY() >= this.y - 1) return false;
        double dx = p.getX() - this.x, dz = p.getZ() - this.z;
        if (dx * dx + dz * dz < 40.0) return true; // the stairs
        for (Room room : this.rooms) {
            int r = room.half() + 1;
            if (Math.abs(p.getX() - room.x) <= r && Math.abs(p.getZ() - room.z) <= r && p.getY() <= this.floor + room.height()) return true;
        }
        for (Way way : this.ways) {
            int alongX = (p.getX() - way.a.x) * way.dx + (p.getZ() - way.a.z) * way.dz, side = Math.abs((p.getX() - way.a.x) * way.dz) + Math.abs((p.getZ() - way.a.z) * way.dx);
            if (alongX >= HALF + 1 && alongX <= CELL - HALF - 1 && side <= 2 && p.getY() <= this.floor + 4) return true;
        }
        return false;
    }
}
