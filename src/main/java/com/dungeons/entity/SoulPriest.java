package com.dungeons.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;

/** Crypt. Brings dead mobs back to life, and sends souls that fly after you. Hit him while he does it, then it doesn't work. */
public class SoulPriest extends RoomMob {
    private static final int SOULS = 1, RAISE_DEAD = 2;

    private record Fallen(EntityType<?> type, Vec3 at) {}

    private final Deque<Fallen> fallen = new ArrayDeque<>();
    private int called;

    public SoulPriest(EntityType<? extends SoulPriest> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return attributes(46.0, 2.0, 0.27); }

    void remember(RoomMob mob) { if (this.called + this.fallen.size() < 4) this.fallen.add(new Fallen(mob.getType(), mob.position())); }

    @Override
    protected void walk(ServerLevel level, LivingEntity target, double distance) { this.keepAway(target, distance, 5.0, 10.0); }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) { return this.fallen.isEmpty() ? SOULS : RAISE_DEAD; }

    @Override
    protected int pauseTicks() { return 40; }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        this.turnTo(target.position(), 12.0F);
        if (this.attack == SOULS) {
            if (this.time == 0) {
                this.setMobPose(CAST);
                Fx.sound(level, this.position(), SoundEvents.EVOKER_PREPARE_ATTACK, 0.8F, 1.3F);
            }
            if (this.time >= 16 && this.time % 8 == 0) {
                Vec3 from = this.position().add(0.0, 2.3, 0.0);
                Vec3 way = target.getBoundingBox().getCenter().subtract(from).normalize().yRot((this.time / 8 - 3) * 0.7F);
                Shot.shoot(level, this, Shot.SOUL, from, way, 0.4F, 7.0 * this.power);
                Fx.sound(level, from, SoundEvents.SOUL_ESCAPE.value(), 2.0F, 0.8F);
            }
            return this.time >= 36;
        }
        Fallen f = this.fallen.peek();
        if (f == null) return true;
        if (this.time == 0) {
            this.setMobPose(RAISE);
            Fx.sound(level, this.position(), SoundEvents.EVOKER_PREPARE_SUMMON, 1.2F, 0.8F);
        }
        if (this.time % 3 == 0) {
            Fx.ring(level, f.at, 1.2, ParticleTypes.SOUL_FIRE_FLAME, 12);
            level.sendParticles(ParticleTypes.SOUL, f.at.x, f.at.y + 0.3, f.at.z, 3, 0.4, 0.2, 0.4, 0.04);
            level.sendParticles(Fx.dust(0x40E0D0, 1.2F), getX(), getY() + 2.6, getZ(), 4, 0.3, 0.2, 0.3, 0.0);
        }
        if (this.time < 45) return false;
        this.fallen.poll();
        this.called++;
        RoomMob mob = call(level, f.type, f.at, target);
        if (mob != null) {
            mob.raised = true;
            mob.setHealth(mob.getMaxHealth() * 0.6F);
            level.sendParticles(ParticleTypes.SOUL, f.at.x, f.at.y + 1.0, f.at.z, 30, 0.4, 0.8, 0.4, 0.08);
            Fx.sound(level, f.at, SoundEvents.TOTEM_USE, 0.5F, 1.4F);
        }
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.attack == RAISE_DEAD && source.getEntity() != null) {
            this.stopAttack();
            this.wait = 50;
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 2.4, getZ(), 12, 0.3, 0.2, 0.3, 0.03);
            Fx.sound(level, this.position(), SoundEvents.FIRE_EXTINGUISH, 1.0F, 1.0F);
        }
        return hurt;
    }

    @Override
    protected boolean canBeRaised() { return false; }
}
