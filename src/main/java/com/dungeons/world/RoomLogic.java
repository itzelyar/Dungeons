package com.dungeons.world;

import com.dungeons.Config;
import com.dungeons.Dungeons;
import com.dungeons.entity.DungeonBoss;
import com.dungeons.entity.Fx;
import com.dungeons.entity.Mimic;
import com.dungeons.entity.RoomMob;
import com.dungeons.world.Dungeon.Room;
import com.dungeons.world.Dungeon.RoomType;
import com.dungeons.world.Dungeon.Way;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** What happens in the rooms: fights, traps, puzzles and the boss. A room only does something while a player is in it. */
final class RoomLogic {
    /** All mobs that a room has called have this tag. */
    static final String MOB_TAG = "dungeons_room";
    static final int[] BUTTON_X = {-4, 4, -4, 4}, BUTTON_Z = {-4, -4, 4, 4};
    static final String[] BUTTON_COLOR = {"red_concrete", "yellow_concrete", "lime_concrete", "blue_concrete"};
    private static final float[] BUTTON_PITCH = {0.6F, 0.8F, 1.0F, 1.3F};

    private final Dungeon d;
    /** One for each room where a player is or was a moment ago. */
    private final Map<Room, Running> running = new HashMap<>();

    RoomLogic(Dungeon d) { this.d = d; }

    private static final class Running {
        int time, empty;
        boolean started;
        // fights
        int wave, pause;
        // falling floor: when a piece breaks, and when it comes back
        final Map<BlockPos, Integer> falls = new HashMap<>();
        // spikes: who was hit already
        final Set<UUID> hit = new HashSet<>();
        // puzzles
        int[] order = {};
        int pressed, show;
        final List<int[]> path = new ArrayList<>();
        int step;
        boolean ready;
    }

    /** Nobody is near any more. A player who has died is gone in the same moment, so everything must be put back now. */
    void forget(ServerLevel level) {
        this.running.forEach((room, r) -> {
            int half = room.half() + 1;
            if (DungeonBuilder.isLoaded(level, room.x - half, room.z - half, room.x + half, room.z + half)) this.leave(level, room, r);
        });
        this.running.clear();
    }

    /** The doors belong to the room too: the boss can push you there. */
    private boolean isInside(ServerPlayer p, Room room) {
        if (!p.isAlive() || p.isSpectator()) return false;
        double x = Math.abs(p.getX() - room.x - 0.5), z = Math.abs(p.getZ() - room.z - 0.5), y = p.getY() - this.d.floor;
        return Math.max(x, z) < room.half() + 1.4 && y > (room.type == RoomType.FALLING ? -8.0 : -1.0) && y < room.height();
    }

    // ------------------------------------------------------------------ every tick

    /** Returns true when something has to be saved. */
    boolean tick(ServerLevel level, List<ServerPlayer> near, long now) {
        boolean dirty = false;
        for (Room room : this.d.rooms) {
            if (!DungeonBuilder.isBuilt(this.d, 1 + room.index)) continue;
            List<ServerPlayer> inside = new ArrayList<>();
            for (ServerPlayer p : near) if (this.isInside(p, room)) inside.add(p);
            Running r = this.running.get(room);
            if (r == null) {
                if (inside.isEmpty()) continue;
                this.running.put(room, r = new Running());
                this.enter(level, room, inside);
            }
            if (inside.isEmpty()) {
                if (++r.empty >= 60) { // three seconds: everybody is gone or dead
                    this.leave(level, room, r);
                    this.running.remove(room);
                }
                continue;
            }
            r.empty = 0;
            boolean done = this.d.isDone(room);
            boolean finished = switch (room.type) {
                case FIGHT -> !done && this.fight(level, room, r, inside);
                case BOSS -> this.boss(level, room, r, inside, done);
                case BUTTONS -> !done && this.buttons(level, room, r, inside);
                case LAMPS -> !done && this.lamps(level, room, r, inside);
                case PATH -> !done && this.path(level, room, r, inside);
                case ARROWS -> { if (!this.d.beaten) this.arrows(level, room, r); yield false; }
                case SPIKES -> { if (!this.d.beaten) this.spikes(level, room, r, inside); yield false; }
                case FALLING -> { this.falling(level, room, r, inside); yield false; }
                default -> false;
            };
            r.time++;
            if (finished) {
                this.d.done |= 1 << room.index;
                dirty = true;
            }
        }
        return dirty;
    }

    private void enter(ServerLevel level, Room room, List<ServerPlayer> players) {
        String advancement = room.type == RoomType.START ? "root" : room.type == RoomType.SECRET ? "secret" : null;
        if (advancement != null) for (ServerPlayer p : players) award(level, p, advancement);
        if (room.type == RoomType.START && !this.d.beaten) tell(players, Component.translatable("message.dungeons.enter", Component.translatable("dungeon.dungeons." + this.d.kind.id())));
    }

    private void leave(ServerLevel level, Room room, Running r) {
        if (r.started && (!this.d.isDone(room) || room.type == RoomType.BOSS)) {
            this.removeMobs(level, room);
            this.close(level, room, false);
        }
        if (room.type == RoomType.SPIKES) this.setSpikes(level, room, 0, false);
        if (room.type == RoomType.FALLING) for (BlockPos pos : r.falls.keySet()) level.setBlock(pos, this.d.kind.falling(), Block.UPDATE_CLIENTS);
        if (room.type == RoomType.PATH && !this.d.isDone(room)) this.showPath(level, room, r, false);
    }

    static void award(ServerLevel level, ServerPlayer player, String name) {
        AdvancementHolder advancement = level.getServer().getAdvancements().get(Dungeons.id(name));
        if (advancement != null) player.getAdvancements().award(advancement, "done");
    }

    private static void tell(List<ServerPlayer> players, Component text) {
        for (ServerPlayer p : players) p.sendOverlayMessage(text);
    }

    private Vec3 center(Room room) { return new Vec3(room.x + 0.5, this.d.floor, room.z + 0.5); }

    /** The doors of this room. */
    private void close(ServerLevel level, Room room, boolean closed) {
        for (Way way : this.d.ways) {
            if (way.isSecret()) continue;
            if (way.a() == room) DungeonBuilder.bars(level, this.d, way, 8, closed);
            if (way.b() == room) DungeonBuilder.bars(level, this.d, way, 14, closed);
        }
        Fx.sound(level, this.center(room), closed ? SoundEvents.IRON_DOOR_CLOSE : SoundEvents.IRON_DOOR_OPEN, 1.5F, 0.6F);
    }

    private List<Mob> mobs(ServerLevel level, Room room) {
        return level.getEntitiesOfClass(Mob.class, this.d.box(room, 3.0), m -> m.isAlive() && (m.entityTags().contains(MOB_TAG)));
    }

    private void removeMobs(ServerLevel level, Room room) {
        for (Mob mob : level.getEntitiesOfClass(Mob.class, this.d.box(room, 12.0), m -> m.entityTags().contains(MOB_TAG))) mob.discard();
    }

    private Mob spawn(ServerLevel level, EntityType<?> type, Vec3 at, LivingEntity target) {
        Entity e = type.spawn(level, BlockPos.containing(at), EntitySpawnReason.TRIGGERED);
        if (!(e instanceof Mob mob)) return null;
        mob.addTag(MOB_TAG);
        mob.setPersistenceRequired();
        if (target != null) mob.setTarget(target);
        Vec3 c = mob.getBoundingBox().getCenter();
        level.sendParticles(ParticleTypes.POOF, c.x, c.y, c.z, 15, 0.3, 0.5, 0.3, 0.05);
        level.sendParticles(Fx.dust(this.d.kind.color, 1.6F), c.x, c.y, c.z, 20, 0.4, 0.7, 0.4, 0.0);
        return mob;
    }

    /** The chest of a room that was won. */
    private boolean win(ServerLevel level, Room room, List<ServerPlayer> players) {
        BlockPos pos = new BlockPos(room.x, this.d.floor, room.z);
        DungeonBuilder.chest(level, pos, (room.type == RoomType.FIGHT ? "fight_" : "") + this.d.kind.id(), room.key);
        Vec3 c = this.center(room).add(0.0, 0.7, 0.0);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, c.x, c.y, c.z, 40, 0.4, 0.5, 0.4, 0.3);
        Fx.sound(level, c, SoundEvents.PLAYER_LEVELUP, 1.0F, 1.2F);
        tell(players, Component.translatable(room.key ? "message.dungeons.won_key" : "message.dungeons.won"));
        return true;
    }

    // ------------------------------------------------------------------ fight rooms

    private boolean fight(ServerLevel level, Room room, Running r, List<ServerPlayer> players) {
        if (!r.started) {
            boolean deep = false; // not in the door, or he would be locked out
            for (ServerPlayer p : players) deep |= Math.abs(p.getX() - room.x - 0.5) < 6.0 && Math.abs(p.getZ() - room.z - 0.5) < 6.0;
            if (!deep) return false;
            r.started = true;
            r.pause = 20;
            this.removeMobs(level, room);
            this.close(level, room, true);
            tell(players, Component.translatable("message.dungeons.fight"));
            return false;
        }
        if (r.pause > 0) {
            if (--r.pause == 0) this.wave(level, room, r.wave++, players);
            return false;
        }
        if (r.time % 5 != 0) return false;
        List<Mob> left = this.mobs(level, room);
        if (!left.isEmpty()) {
            if (r.time % 40 == 0) for (Mob m : left) if (m.getTarget() == null) m.setTarget(players.get(level.getRandom().nextInt(players.size())));
            return false;
        }
        if (r.wave < WAVES) {
            r.pause = 25;
            tell(players, Component.translatable(r.wave == WAVES - 1 ? "message.dungeons.last_wave" : "message.dungeons.wave", r.wave + 1, WAVES));
            return false;
        }
        this.close(level, room, false);
        return this.win(level, room, players);
    }

    private static final int WAVES = 5;
    private static final int[] WAVE_SIZE = {3, 4, 5, 6, 5};

    private void wave(ServerLevel level, Room room, int wave, List<ServerPlayer> players) {
        var random = level.getRandom();
        int count = Math.max(1, (int) Math.round((WAVE_SIZE[wave] + (players.size() - 1) * 2) * Config.MOBS.get()));
        List<EntityType<?>> types = this.d.kind.mobs();
        int first = random.nextInt(types.size()); // one after the other, so there are always all three
        for (int i = 0; i < count; i++) {
            Mob mob = this.spawn(level, types.get((first + i) % types.size()), this.freePlace(level, room, players), players.get(random.nextInt(players.size())));
            if (wave == WAVES - 1 && i == 0 && mob instanceof RoomMob champion) champion.makeChampion();
        }
        Fx.sound(level, this.center(room), SoundEvents.WITHER_SPAWN, 0.5F, wave == WAVES - 1 ? 1.0F : 1.6F);
    }

    /** A place on the floor that isn't right next to a player. */
    private Vec3 freePlace(ServerLevel level, Room room, List<ServerPlayer> players) {
        Vec3 at = this.center(room);
        for (int tries = 0; tries < 30; tries++) {
            int half = room.half() - 1;
            at = new Vec3(room.x + 0.5 + level.getRandom().nextInt(half * 2 + 1) - half, this.d.floor, room.z + 0.5 + level.getRandom().nextInt(half * 2 + 1) - half);
            if (!level.getBlockState(BlockPos.containing(at)).isAir()) continue;
            boolean free = true;
            for (ServerPlayer p : players) free &= p.position().distanceTo(at) > 4.0;
            if (free) break;
        }
        return at;
    }

    static void spawnMimic(ServerLevel level, BlockPos pos) {
        Mimic mimic = new Mimic(Dungeons.MIMIC.get(), level);
        mimic.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 180.0F, 0.0F); // a chest that nobody has turned looks north
        level.addFreshEntity(mimic);
    }

    // ------------------------------------------------------------------ traps

    private void arrows(ServerLevel level, Room room, Running r) {
        if (r.time % 9 != 0) return;
        for (int i = 0; i < 3; i++) {
            int lane = (level.getRandom().nextInt(7) - 3) * 2;
            if (lane == 0) lane = level.getRandom().nextBoolean() ? 2 : -2; // the doors are there
            boolean alongX = level.getRandom().nextBoolean();
            int side = level.getRandom().nextBoolean() ? 1 : -1;
            Vec3 way = alongX ? new Vec3(-side, 0.0, 0.0) : new Vec3(0.0, 0.0, -side);
            Vec3 from = new Vec3(room.x + 0.5 + (alongX ? side * 7.2 : lane), this.d.floor + 1.4, room.z + 0.5 + (alongX ? lane : side * 7.2));
            Arrow arrow = new Arrow(level, from.x, from.y, from.z, new ItemStack(Items.ARROW), null);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            arrow.setBaseDamage(3.0 * Config.DAMAGE.get());
            arrow.shoot(way.x, way.y + 0.03, way.z, 1.5F, 0.5F);
            level.addFreshEntity(arrow);
            level.sendParticles(ParticleTypes.SMOKE, from.x, from.y, from.z, 4, 0.05, 0.05, 0.05, 0.02);
            if (i == 0) Fx.sound(level, from, SoundEvents.DISPENSER_LAUNCH, 0.8F, 1.1F);
        }
        if (r.time % 90 == 0) for (Arrow old : level.getEntitiesOfClass(Arrow.class, this.d.box(room, 1.0), a -> a.tickCount > 60)) old.discard();
    }

    /** The floor has fields of 3 x 3 blocks. The spikes come out of every second one, then out of the others. */
    static boolean isSpike(int dx, int dz, int phase) {
        return (Math.floorDiv(dx + 7, 3) + Math.floorDiv(dz + 7, 3) + phase & 1) == 0;
    }

    private static final int SPIKE_TIME = 46;

    private void spikes(ServerLevel level, Room room, Running r, List<ServerPlayer> players) {
        int t = r.time % SPIKE_TIME, phase = r.time / SPIKE_TIME;
        if (t == 0) r.hit.clear(); // only once each time, because armor doesn't help
        if (t < 18 && t % 6 == 0) { // look out!
            for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
                if (isSpike(dx, dz, phase) && level.getRandom().nextInt(3) == 0) level.sendParticles(Fx.dust(0xFF4030, 1.2F), room.x + dx + 0.5, this.d.floor + 0.1, room.z + dz + 0.5, 1, 0.2, 0.0, 0.2, 0.0);
            }
            if (t == 0) Fx.sound(level, this.center(room), SoundEvents.TRIPWIRE_CLICK_ON, 1.0F, 0.6F);
        } else if (t == 18) {
            this.setSpikes(level, room, phase, true);
            Fx.sound(level, this.center(room), SoundEvents.POINTED_DRIPSTONE_LAND, 1.5F, 0.8F);
        } else if (t == 36) {
            this.setSpikes(level, room, phase, false);
        }
        if (t >= 18 && t < 36) {
            for (ServerPlayer p : players) {
                int dx = p.getBlockX() - room.x, dz = p.getBlockZ() - room.z;
                if (p.getY() < this.d.floor + 0.9 && Math.abs(dx) <= 7 && Math.abs(dz) <= 7 && isSpike(dx, dz, phase) && r.hit.add(p.getUUID())) p.hurtServer(level, level.damageSources().stalagmite(), Config.damage(7.0));
            }
        }
    }

    private void setSpikes(ServerLevel level, Room room, int phase, boolean up) {
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
            BlockPos pos = new BlockPos(room.x + dx, this.d.floor, room.z + dz);
            BlockState there = level.getBlockState(pos);
            if (up) {
                if (there.isAir() && isSpike(dx, dz, phase)) level.setBlock(pos, Blocks.POINTED_DRIPSTONE.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            } else if (there.is(Blocks.POINTED_DRIPSTONE)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    private void falling(ServerLevel level, Room room, Running r, List<ServerPlayer> players) {
        for (ServerPlayer p : players) {
            if (!p.onGround() || this.d.beaten) continue;
            BlockPos below = new BlockPos(p.getBlockX(), this.d.floor - 1, p.getBlockZ());
            if (Math.abs(p.getY() - this.d.floor) > 0.1 || r.falls.containsKey(below) || !level.getBlockState(below).is(this.d.kind.falling().getBlock())) continue;
            r.falls.put(below, r.time);
            level.sendParticles(ParticleTypes.CLOUD, below.getX() + 0.5, below.getY() + 1.05, below.getZ() + 0.5, 4, 0.3, 0.0, 0.3, 0.01);
            Fx.sound(level, p.position(), SoundEvents.GRAVEL_BREAK, 1.0F, 0.7F);
        }
        r.falls.entrySet().removeIf(fall -> {
            int age = r.time - fall.getValue();
            if (age == 11) level.destroyBlock(fall.getKey(), false);
            if (age < 100) return false;
            level.setBlock(fall.getKey(), this.d.kind.falling(), Block.UPDATE_CLIENTS);
            return true;
        });
    }

    // ------------------------------------------------------------------ puzzle 1: press the pillars in the right order

    private boolean buttons(ServerLevel level, Room room, Running r, List<ServerPlayer> players) {
        if (r.order.length == 0) {
            r.order = newOrder(level);
            r.show = 40;
        }
        if (r.time % 100 == 5) tell(players, Component.translatable("message.dungeons.buttons"));
        // show > 0: wait. Below that, one pillar after the other lights up
        r.show--;
        int t = -r.show;
        if (r.show <= 0 && t < r.order.length * 14) {
            r.ready = false;
            if (t == 0) for (int i = 0; i < 4; i++) this.lamp(level, room, i, false);
            if (t % 14 == 0) this.lamp(level, room, r.order[t / 14], true);
            if (t % 14 == 10) this.lamp(level, room, r.order[t / 14], false);
        } else if (r.show <= 0) {
            r.ready = true;
            if (r.show < -400) { // nobody does anything: show it again
                r.show = 1;
                r.pressed = 0;
            }
        }
        if (r.pressed >= r.order.length) {
            for (int i = 0; i < 4; i++) this.lamp(level, room, i, true);
            return this.win(level, room, players);
        }
        return false;
    }

    private static int[] newOrder(ServerLevel level) {
        int[] order = new int[5];
        for (int i = 0; i < 5; i++) order[i] = level.getRandom().nextInt(4);
        return order;
    }

    private void lamp(ServerLevel level, Room room, int i, boolean lit) {
        BlockPos pos = new BlockPos(room.x + BUTTON_X[i], this.d.floor + 2, room.z + BUTTON_Z[i]);
        level.setBlock(pos, Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, lit), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        if (lit) {
            Fx.sound(level, Vec3.atCenterOf(pos), SoundEvents.NOTE_BLOCK_PLING.value(), 1.5F, BUTTON_PITCH[i]);
            level.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    // ------------------------------------------------------------------ puzzle 2: all nine lamps have to be on

    private BlockPos floorLamp(Room room, int i) { return new BlockPos(room.x + (i % 3 - 1) * 3, this.d.floor - 1, room.z + (i / 3 - 1) * 3); }

    private boolean lamps(ServerLevel level, Room room, Running r, List<ServerPlayer> players) {
        if (!r.ready) { // all on, and then some clicks: so there is always a way back
            r.ready = true;
            for (int i = 0; i < 9; i++) level.setBlock(this.floorLamp(room, i), Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, true), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            List<Integer> all = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8));
            for (int i = 0; i < 4; i++) this.switchLamps(level, room, all.remove(level.getRandom().nextInt(all.size())));
        }
        if (r.time % 100 == 5) tell(players, Component.translatable("message.dungeons.lamps"));
        for (int i = 0; i < 9; i++) {
            BlockState s = level.getBlockState(this.floorLamp(room, i));
            if (!s.is(Blocks.REDSTONE_LAMP) || !s.getValue(RedstoneLampBlock.LIT)) return false;
        }
        return this.win(level, room, players);
    }

    private void switchLamps(ServerLevel level, Room room, int i) {
        for (int k = 0; k < 9; k++) {
            if (Math.abs(k % 3 - i % 3) + Math.abs(k / 3 - i / 3) > 1) continue;
            BlockPos pos = this.floorLamp(room, k);
            BlockState s = level.getBlockState(pos);
            if (s.is(Blocks.REDSTONE_LAMP)) level.setBlock(pos, s.setValue(RedstoneLampBlock.LIT, !s.getValue(RedstoneLampBlock.LIT)), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    // ------------------------------------------------------------------ puzzle 3: the safe way over the floor

    private boolean path(ServerLevel level, Room room, Running r, List<ServerPlayer> players) {
        if (r.path.isEmpty()) this.findPath(level, r);
        int t = r.time % 180;
        if (t == 5) {
            this.showPath(level, room, r, true);
            Fx.sound(level, this.center(room), SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 1.0F);
            tell(players, Component.translatable("message.dungeons.path"));
        }
        if (t == 45) this.showPath(level, room, r, false);
        for (ServerPlayer p : players) {
            int dx = p.getBlockX() - room.x, dz = p.getBlockZ() - room.z;
            if (Math.abs(dx) > 4 || Math.abs(dz) > 4 || !p.onGround() || p.getY() > this.d.floor + 0.6) continue;
            int at = -1;
            for (int i = 0; i < r.path.size(); i++) if (r.path.get(i)[0] == dx && r.path.get(i)[1] == dz) at = i;
            if (at >= 0 && at <= r.step + 1) {
                r.step = Math.max(r.step, at);
                if (at == r.path.size() - 1) return this.win(level, room, players);
                continue;
            }
            // wrong: back to the edge
            p.hurtServer(level, level.damageSources().magic(), Config.damage(5.0));
            boolean x = Math.abs(dx) >= Math.abs(dz);
            Vec3 edge = new Vec3(room.x + 0.5 + (x ? dx < 0 ? -6 : 6 : dx), this.d.floor, room.z + 0.5 + (x ? dz : dz < 0 ? -6 : 6));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 0.5, p.getZ(), 25, 0.3, 0.5, 0.3, 0.3);
            Fx.sound(level, p.position(), SoundEvents.LIGHTNING_BOLT_IMPACT, 0.7F, 1.6F);
            p.teleportTo(edge.x, edge.y, edge.z);
            r.step = 0;
        }
        return false;
    }

    /** From the edge of the floor to the middle, never next to an older part of the way. */
    private void findPath(ServerLevel level, Running r) {
        var random = level.getRandom();
        while (true) {
            r.path.clear();
            int x = random.nextInt(9) - 4, z = -4;
            r.path.add(new int[] {x, z});
            for (int i = 0; i < 30 && (x != 0 || z != 0); i++) {
                int way = random.nextInt(4), nx = x + (way == 0 ? 1 : way == 1 ? -1 : 0), nz = z + (way == 2 ? 1 : way == 3 ? -1 : 0);
                if (Math.abs(nx) > 4 || Math.abs(nz) > 4) continue;
                int next = 0;
                for (int[] p : r.path) if (Math.abs(p[0] - nx) + Math.abs(p[1] - nz) <= 1) next++;
                if (next > 1) continue;
                r.path.add(new int[] {x = nx, z = nz});
            }
            if (x == 0 && z == 0 && r.path.size() >= 9) break;
        }
        int turn = random.nextInt(4); // it can start on every side
        for (int i = 0; i < r.path.size(); i++) {
            int[] p = r.path.get(i);
            for (int k = 0; k < turn; k++) p = new int[] {-p[1], p[0]};
            r.path.set(i, p);
        }
    }

    private void showPath(ServerLevel level, Room room, Running r, boolean show) {
        for (int[] p : r.path) {
            if (p[0] == 0 && p[1] == 0) continue;
            level.setBlock(new BlockPos(room.x + p[0], this.d.floor - 1, room.z + p[1]), show ? DungeonKind.state("lime_concrete") : this.d.kind.falling(), Block.UPDATE_CLIENTS);
        }
    }

    // ------------------------------------------------------------------ the boss

    private boolean boss(ServerLevel level, Room room, Running r, List<ServerPlayer> players, boolean done) {
        if (done && !r.started) {
            this.exit(level, room, players, r.time);
            return false;
        }
        if (!r.started) {
            boolean deep = false;
            for (ServerPlayer p : players) deep |= p.getZ() > room.z - 11.0;
            if (deep) this.startBoss(level, room, r, players);
            return false;
        }
        if (r.time % 5 != 0) return false;
        for (Mob mob : this.mobs(level, room)) if (mob instanceof DungeonBoss) return false;
        // he is dead
        r.started = false;
        this.removeMobs(level, room);
        this.close(level, room, false);
        this.d.beaten = true;
        BlockPos pos = new BlockPos(room.x, this.d.floor, room.z + 6);
        DungeonBuilder.chest(level, pos, "boss", false);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) level.setBlock(new BlockPos(room.x + dx, this.d.floor - 1, room.z + 12 + dz), this.d.kind.light(), Block.UPDATE_CLIENTS);
        Fx.sound(level, this.center(room), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.5F, 1.0F);
        tell(players, Component.translatable("message.dungeons.beaten"));
        for (ServerPlayer p : players) award(level, p, this.d.kind.id());
        return true;
    }

    private void startBoss(ServerLevel level, Room room, Running r, List<ServerPlayer> players) {
        r.started = true;
        this.removeMobs(level, room);
        this.close(level, room, true);
        Mob mob = this.spawn(level, this.d.kind.boss(), this.center(room).add(0.0, 0.0, 8.0), players.get(0));
        if (mob instanceof DungeonBoss boss) boss.begin(this.center(room), players.size());
        Fx.sound(level, this.center(room), SoundEvents.WITHER_SPAWN, 1.2F, 0.7F);
    }

    /** The bright field at the end of the boss room brings you up again. */
    private void exit(ServerLevel level, Room room, List<ServerPlayer> players, int time) {
        Vec3 pad = this.center(room).add(0.0, 0.0, 12.0);
        if (time % 2 == 0) {
            double a = time * 0.25;
            for (int i = 0; i < 3; i++) {
                double b = a + i * Math.PI * 2.0 / 3.0;
                level.sendParticles(ParticleTypes.END_ROD, pad.x + Math.cos(b) * 1.2, pad.y + (time % 40) * 0.08, pad.z + Math.sin(b) * 1.2, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        for (ServerPlayer p : players) {
            if (Math.abs(p.getX() - pad.x) > 1.5 || Math.abs(p.getZ() - pad.z) > 1.5 || p.getY() > pad.y + 1.0) continue;
            BlockPos up = DungeonBuilder.exit(this.d);
            p.teleportTo(up.getX() + 0.5, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, up.getX(), up.getZ()), up.getZ() + 0.5);
            Fx.sound(level, p.position(), SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
        }
    }

    // ------------------------------------------------------------------ right-click

    /** True = this click was for the dungeon. */
    boolean onClick(ServerLevel level, ServerPlayer player, BlockPos pos) {
        if (this.d.keys < 3 && DungeonBuilder.isDoor(this.d, pos)) {
            ItemStack hand = player.getMainHandItem();
            if (!hand.is(Dungeons.KEY_PIECE.get())) {
                player.sendOverlayMessage(Component.translatable("message.dungeons.door", this.d.keys, 3));
                return true;
            }
            hand.shrink(1);
            this.d.keys++;
            Vec3 c = Vec3.atCenterOf(pos);
            Fx.sound(level, c, SoundEvents.END_PORTAL_FRAME_FILL, 1.5F, 0.6F + this.d.keys * 0.2F);
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, c.x, c.y, c.z - 0.6, 20, 0.5, 0.5, 0.1, 0.1);
            player.sendOverlayMessage(Component.translatable(this.d.keys < 3 ? "message.dungeons.door" : "message.dungeons.door_open", this.d.keys, 3));
            if (this.d.keys >= 3) {
                DungeonBuilder.door(level, this.d, false);
                Fx.sound(level, c, SoundEvents.IRON_DOOR_OPEN, 2.0F, 0.5F);
                level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 5, 1.0, 1.0, 0.3, 0.0);
            }
            return true;
        }
        for (Map.Entry<Room, Running> entry : this.running.entrySet()) {
            Room room = entry.getKey();
            Running r = entry.getValue();
            int dx = pos.getX() - room.x, dz = pos.getZ() - room.z, dy = pos.getY() - this.d.floor;
            if (Math.abs(dx) > room.half() || Math.abs(dz) > room.half()) continue;
            if (room.type == RoomType.BOSS && this.d.isDone(room) && !r.started && dx == 0 && dz == 0 && dy == -1) return this.again(level, player, room, r);
            if (this.d.isDone(room)) continue;
            if (room.type == RoomType.LAMPS && dy == -1) {
                for (int i = 0; i < 9; i++) {
                    if (!this.floorLamp(room, i).equals(pos)) continue;
                    this.switchLamps(level, room, i);
                    Fx.sound(level, Vec3.atCenterOf(pos), SoundEvents.LEVER_CLICK, 1.0F, 1.2F);
                    return true;
                }
            }
            if (room.type == RoomType.BUTTONS && dy >= 0 && dy <= 2) {
                for (int i = 0; i < 4; i++) {
                    if (dx != BUTTON_X[i] || dz != BUTTON_Z[i]) continue;
                    this.press(level, player, room, r, i);
                    return true;
                }
            }
        }
        return false;
    }

    private void press(ServerLevel level, ServerPlayer player, Room room, Running r, int i) {
        if (!r.ready || r.pressed >= r.order.length) return; // look first
        for (int k = 0; k < 4; k++) if (k != i) this.lamp(level, room, k, false);
        this.lamp(level, room, i, true);
        if (r.order[r.pressed] == i) {
            r.pressed++;
            r.show = Math.max(r.show, -r.order.length * 14 - 1); // he is doing something, don't show it again now
            return;
        }
        // wrong: it hurts, two mobs come, and there is a new order
        r.pressed = 0;
        r.order = newOrder(level);
        r.show = 50;
        r.ready = false;
        for (int k = 0; k < 4; k++) this.lamp(level, room, k, false);
        r.started = true;
        player.hurtServer(level, level.damageSources().magic(), Config.damage(4.0));
        Fx.sound(level, player.position(), SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0F, 1.2F);
        player.sendOverlayMessage(Component.translatable("message.dungeons.wrong"));
        if (this.mobs(level, room).size() < 6) for (int k = 0; k < 2; k++) this.spawn(level, this.d.kind.mobs().get(level.getRandom().nextInt(3)), this.freePlace(level, room, List.of(player)), player);
    }

    /** Three key pieces call the boss again. */
    private boolean again(ServerLevel level, ServerPlayer player, Room room, Running r) {
        ItemStack hand = player.getMainHandItem();
        if (!hand.is(Dungeons.KEY_PIECE.get()) || hand.getCount() < 3) {
            player.sendOverlayMessage(Component.translatable("message.dungeons.again"));
            return true;
        }
        hand.shrink(3);
        List<ServerPlayer> inside = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (this.isInside(p, room)) inside.add(p);
        this.startBoss(level, room, r, inside.isEmpty() ? List.of(player) : inside);
        return true;
    }
}
