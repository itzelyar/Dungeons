package com.dungeons.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Lava Forge. Runs through you and leaves fire behind him. When he dies he explodes, so step back! */
public class LivingFlame extends RoomMob {
    private static final int DASH = 1, BURN_TICKS = 80;
    private Vec3 way = Vec3.ZERO;
    private final Set<UUID> hit = new HashSet<>();

    private record Fire(Vec3 at, int until) {}

    private final List<Fire> fires = new ArrayList<>();

    public LivingFlame(EntityType<? extends LivingFlame> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return attributes(34.0, 2.0, 0.3); }

    @Override
    protected int pauseTicks() { return 30; }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) { return distance < 10.0 && isOpen(level, this.position().add(0.0, 0.8, 0.0), target.position().add(0.0, 0.8, 0.0)) ? DASH : 0; }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.fires.removeIf(f -> this.tickCount > f.until);
        if (this.tickCount % 4 == 0) for (Fire f : this.fires) level.sendParticles(ParticleTypes.FLAME, f.at.x, f.at.y + 0.2, f.at.z, 3, 0.35, 0.15, 0.35, 0.01);
        if (this.tickCount % 10 != 0) return;
        Set<UUID> burnt = new HashSet<>();
        for (Fire f : this.fires) {
            for (LivingEntity e : Fx.foes(level, f.at, 0.6, 1.0)) {
                if (!burnt.add(e.getUUID())) continue;
                this.hit(level, e, 4.0);
                e.igniteForSeconds(3.0F);
            }
        }
    }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        if (this.time == 0) {
            this.hit.clear();
            this.setMobPose(CROUCH);
            Fx.sound(level, this.position(), SoundEvents.FIRECHARGE_USE, 1.0F, 1.3F);
        }
        if (this.time < 13) {
            this.turnTo(target.position(), 20.0F);
            this.way = this.front();
            if (this.time % 4 == 0) for (double d = 1.0; d < 9.0; d += 0.7) level.sendParticles(Fx.dust(0xFF2A1A, 1.0F), getX() + this.way.x * d, getY() + 0.1, getZ() + this.way.z * d, 1, 0.1, 0.0, 0.1, 0.0);
            return false;
        }
        if (this.time < 25) {
            this.setMobPose(CHARGE);
            this.setDeltaMovement(this.way.x * 0.95, Math.min(0.0, this.getDeltaMovement().y), this.way.z * 0.95);
            this.fires.add(new Fire(this.position(), this.tickCount + BURN_TICKS));
            for (LivingEntity e : Fx.foes(level, this.position(), 1.4 * this.getScale(), 2.0)) {
                if (!this.hit.add(e.getUUID()) || !this.hit(level, e, 10.0)) continue;
                e.igniteForSeconds(5.0F);
                Fx.push(e, this.way, 0.5, 0.35);
            }
        }
        return this.time >= 30 || this.time > 15 && this.horizontalCollision;
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (!(this.level() instanceof ServerLevel level)) return;
        double radius = 3.2 * this.getScale();
        if (this.deathTime % 4 == 1 && this.deathTime < 16) Fx.ring(level, this.position(), radius, Fx.dust(0xFF2A1A, 1.5F), 32);
        if (this.deathTime == 1) Fx.sound(level, this.position(), SoundEvents.CREEPER_PRIMED, 1.0F, 1.2F);
        if (this.deathTime != 17) return;
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.6, getZ(), 4, 1.0, 0.4, 1.0, 0.0);
        level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.6, getZ(), 50, 0.8, 0.5, 0.8, 0.12);
        Fx.sound(level, this.position(), SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 1.1F);
        for (LivingEntity e : Fx.foes(level, this.position(), radius, 2.5)) {
            if (!this.hit(level, e, 12.0)) continue;
            e.igniteForSeconds(4.0F);
            Fx.push(e, Fx.flat(e.position().subtract(this.position())), 0.9, 0.45);
        }
    }

    @Override
    public boolean isOnFire() { return false; }
}
