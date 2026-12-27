package com.dungeons.entity;

import com.dungeons.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Small helpers for particles, sounds and hits. */
public final class Fx {
    private Fx() {}

    public static DustParticleOptions dust(int color, float size) { return new DustParticleOptions(color, size); }

    public static void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, volume, pitch);
    }

    public static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0.0, v.z);
        return f.lengthSqr() < 1.0E-4 ? Vec3.ZERO : f.normalize();
    }

    public static float yaw(Vec3 way) { return (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F; }

    public static double flatDistance(Vec3 a, Vec3 b) { return Math.hypot(a.x - b.x, a.z - b.z); }

    public static void ring(ServerLevel level, Vec3 c, double radius, ParticleOptions type, int count) {
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2.0 * i / count;
            level.sendParticles(type, c.x + Math.cos(a) * radius, c.y + 0.15, c.z + Math.sin(a) * radius, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /** Bosses, guards and mimics hit players. */
    public static boolean isFoe(LivingEntity e) { return e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator(); }

    public static List<LivingEntity> foes(ServerLevel level, Vec3 c, double radius, double height) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radius + 1.0, height, radius + 1.0), e -> isFoe(e) && flatDistance(e.position(), c) <= radius + e.getBbWidth() * 0.5);
    }

    public static boolean hit(ServerLevel level, LivingEntity e, DamageSource source, double damage) { return e.hurtServer(level, source, Config.damage(damage)); }

    public static void push(LivingEntity e, Vec3 way, double strength, double up) {
        e.setDeltaMovement(way.x * strength, up, way.z * strength);
        e.hurtMarked = true;
    }

    public static boolean isSolid(ServerLevel level, Vec3 at) {
        BlockPos pos = BlockPos.containing(at);
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
}
