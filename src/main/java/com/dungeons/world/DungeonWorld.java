package com.dungeons.world;

import com.dungeons.Config;
import com.dungeons.Dungeons;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

/**
 * All dungeons of the overworld. The world is cut into squares, and there is one dungeon in each.
 * It is built when a player comes near for the first time, so there are also dungeons in worlds that are older than this mod.
 * Places where players have lived, and villages, are left alone.
 */
public final class DungeonWorld extends SavedData {
    private static final Codec<DungeonWorld> CODEC = Codec.INT.listOf().listOf().xmap(DungeonWorld::new, DungeonWorld::numbers);
    private static final SavedDataType<DungeonWorld> TYPE = new SavedDataType<>(Dungeons.id("dungeons"), DungeonWorld::new, CODEC, null);
    /** This long (in ticks) somebody may have been around a place before we think that he lives there: 5 minutes. */
    private static final long LIVED = 20 * 60 * 5;

    private final List<Dungeon> dungeons = new ArrayList<>();

    private DungeonWorld() {}

    private DungeonWorld(List<List<Integer>> saved) {
        for (List<Integer> n : saved) if (n.size() >= 15) this.dungeons.add(Dungeon.load(n));
    }

    private List<List<Integer>> numbers() {
        List<List<Integer>> all = new ArrayList<>();
        for (Dungeon d : this.dungeons) all.add(d.save());
        return all;
    }

    public static DungeonWorld get(ServerLevel overworld) { return overworld.getDataStorage().computeIfAbsent(TYPE); }

    // ------------------------------------------------------------------ events

    public static void registerEvents() {
        TickEvent.LevelTickEvent.Post.BUS.addListener(event -> {
            if (event.level() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD && Config.GENERATE.get()) get(level).tick(level, level.getGameTime());
        });
        // only the mobs of the dungeon, no creepers in dark corners
        MobSpawnEvent.SpawnPlacementCheck.BUS.addListener(event -> {
            if (event.getSpawnReason() == EntitySpawnReason.NATURAL && event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD && get(level).at(event.getPos()) != null) event.setResult(Result.DENY);
        });
        BlockEvent.BreakEvent.BUS.addListener((Predicate<BlockEvent.BreakEvent>) event -> {
            if (!(event.getPlayer() instanceof ServerPlayer player) || player.level().dimension() != Level.OVERWORLD || player.isCreative() || !Config.PROTECTED.get()) return false;
            Dungeon d = get(player.level()).at(event.getPos());
            if (d == null || d.beaten || !d.kind.isProtected(event.getState())) return false;
            player.sendOverlayMessage(Component.translatable("message.dungeons.protected"));
            return true;
        });
        PlayerInteractEvent.RightClickBlock.BUS.addListener((Predicate<PlayerInteractEvent.RightClickBlock>) event -> {
            if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND || player.level().dimension() != Level.OVERWORLD || player.isSpectator()) return false;
            DungeonWorld world = get(player.level());
            Dungeon d = world.at(event.getPos());
            if (d == null || !d.logic.onClick(player.level(), player, event.getPos())) return false;
            world.setDirty();
            return true;
        });
    }

    /** The dungeon this block belongs to, or null. */
    public Dungeon at(BlockPos pos) {
        for (Dungeon d : this.dungeons) if (d.contains(pos)) return d;
        return null;
    }

    public List<Dungeon> all() { return List.copyOf(this.dungeons); }

    // ------------------------------------------------------------------ every tick

    private void tick(ServerLevel level, long now) {
        if (now % 20 == 0) {
            for (ServerPlayer player : level.players()) this.find(level, player.getBlockX(), player.getBlockZ(), 1);
        }
        for (Dungeon d : this.dungeons) {
            List<ServerPlayer> near = new ArrayList<>();
            for (ServerPlayer p : level.players()) if (Math.abs(p.getX() - d.x) < 230.0 && Math.abs(p.getZ() - d.z - 60) < 230.0) near.add(p);
            if (near.isEmpty()) {
                d.logic.forget(level);
                continue;
            }
            if (!DungeonBuilder.isBuilt(d, 0)) {
                if (now % 20 == 0) this.startBuilding(level, d);
            } else if (DungeonBuilder.buildNext(level, d)) {
                this.setDirty();
            }
            DungeonBuilder.sendAgain(level, d);
            if (d.logic.tick(level, near, now)) this.setDirty();
        }
    }

    /** Makes sure that all squares around this place have their dungeon. */
    void find(ServerLevel level, int x, int z, int around) {
        int size = Config.SPACING.get();
        for (int rx = Math.floorDiv(x, size) - around; rx <= Math.floorDiv(x, size) + around; rx++) {
            for (int rz = Math.floorDiv(z, size) - around; rz <= Math.floorDiv(z, size) + around; rz++) {
                boolean known = false;
                for (Dungeon d : this.dungeons) known |= d.regionX == rx && d.regionZ == rz;
                if (known) continue;
                this.dungeons.add(this.plan(level, rx, rz, 0));
                this.setDirty();
                return; // one each second, it takes some time to look for a good place
            }
        }
    }

    /** Looks for the next good place in this square: dry, flat, and with enough ground above the rooms. */
    private Dungeon plan(ServerLevel level, int rx, int rz, int attempt) {
        int size = Config.SPACING.get(), edge = 80;
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        for (int tries = 0; ; tries++) {
            long seed = level.getSeed() * 6364136223846793005L + rx * 341873128712L + rz * 132897987541L + ++attempt * 1442695040888963407L;
            Random random = new Random(seed);
            int x = rx * size + edge + random.nextInt(Math.max(1, size - 2 * edge)), z = rz * size + 20 + random.nextInt(Math.max(1, size - 160));
            int low = Integer.MAX_VALUE, near = Integer.MAX_VALUE, nearHigh = Integer.MIN_VALUE;
            for (int dx = -70; dx <= 70; dx += 35) {
                for (int dz = 0; dz <= 112; dz += 28) low = Math.min(low, this.height(level, generator, x + dx, z + dz));
            }
            for (int[] c : new int[][] {{0, 0}, {-6, -6}, {6, -6}, {-6, 6}, {6, 6}}) {
                int y = this.height(level, generator, x + c[0], z + c[1]);
                near = Math.min(near, y);
                nearHigh = Math.max(nearHigh, y);
            }
            boolean dry = near >= level.getSeaLevel(), flat = nearHigh - near <= 3;
            if (!(dry && flat) && tries < 60) continue;
            int floor = Math.max(level.getMinY() + 12, Math.min(low - 22, near - 30));
            Dungeon d = new Dungeon(rx, rz, this.kind(level, new BlockPos(x, near, z)), seed, x, z, floor);
            d.attempt = attempt;
            return d;
        }
    }

    private int height(ServerLevel level, ChunkGenerator generator, int x, int z) {
        return generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, level.getChunkSource().randomState());
    }

    private DungeonKind kind(ServerLevel level, BlockPos pos) {
        var biome = level.getBiome(pos);
        Biome b = biome.value();
        if (b.coldEnoughToSnow(pos, level.getSeaLevel())) return DungeonKind.FROZEN;
        if (biome.is(Biomes.DESERT) || biome.is(BiomeTags.IS_BADLANDS) || biome.is(BiomeTags.IS_SAVANNA)) return DungeonKind.FORGE;
        return DungeonKind.CRYPT;
    }

    private void startBuilding(ServerLevel level, Dungeon d) {
        int r = DungeonBuilder.TOWER + 2;
        if (!DungeonBuilder.isLoaded(level, d.x - r, d.z - r, d.x + r, d.z + r)) return;
        boolean lived = false;
        for (int cx = d.x - r >> 4; cx <= d.x + r >> 4; cx++) {
            for (int cz = d.z - r >> 4; cz <= d.z + r >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                lived |= chunk != null && chunk.getInhabitedTime() > LIVED;
            }
        }
        if (d.attempt < 400 && (lived || this.isTaken(level, d.x, d.z, r) || this.isTakenBelow(level, d))) {
            this.dungeons.set(this.dungeons.indexOf(d), this.plan(level, d.regionX, d.regionZ, d.attempt));
            this.setDirty();
            return;
        }
        for (ServerPlayer p : level.players()) if (Math.abs(p.getX() - d.x) < r + 1 && Math.abs(p.getZ() - d.z) < r + 1) return; // nobody should be inside of a wall
        DungeonBuilder.tower(level, d);
        DungeonBuilder.changed(level, d, d.x - r, d.z - r, d.x + r, d.z + r);
        d.built |= 1L;
        this.setDirty();
        Dungeons.LOGGER.info("Built a dungeon ({}) at {} {} {}, floor {}", d.kind.id(), d.x, d.y, d.z, d.floor);
    }

    /** Is there a village or something else? What is deep below the ground doesn't matter. */
    private boolean isTaken(ServerLevel level, int x, int z, int r) {
        int bottom = DungeonBuilder.ground(level, x, z) - 5;
        for (int cx = x - r >> 4; cx <= x + r >> 4; cx++) {
            for (int cz = z - r >> 4; cz <= z + r >> 4; cz++) {
                for (StructureStart start : level.structureManager().startsForStructure(new ChunkPos(cx, cz), structure -> true)) {
                    BoundingBox box = start.getBoundingBox();
                    if (start.isValid() && box.maxY() >= bottom && box.intersects(x - r, z - r, x + r, z + r)) return true;
                }
            }
        }
        return false;
    }

    /** Is there a stronghold, an ancient city or trial chambers where the rooms should be? Old mineshafts don't matter. */
    private boolean isTakenBelow(ServerLevel level, Dungeon d) {
        int x0 = d.x, x1 = d.x, z0 = d.z, z1 = d.z;
        for (Dungeon.Room room : d.rooms) {
            int r = room.half() + 2;
            x0 = Math.min(x0, room.x - r);
            x1 = Math.max(x1, room.x + r);
            z0 = Math.min(z0, room.z - r);
            z1 = Math.max(z1, room.z + r);
        }
        var names = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
            for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                if (level.getChunkSource().getChunkNow(cx, cz) == null) continue;
                for (StructureStart start : level.structureManager().startsForStructure(new ChunkPos(cx, cz), structure -> !String.valueOf(names.getKey(structure)).contains("mineshaft"))) {
                    BoundingBox box = start.getBoundingBox();
                    if (start.isValid() && box.maxY() >= d.floor - 9 && box.minY() <= d.floor + 15 && box.intersects(x0, z0, x1, z1)) return true;
                }
            }
        }
        return false;
    }
}
