package com.dungeons.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Crypt. Gets invisible and comes out behind your back. Arrows don't hit him. */
public class Shade extends RoomMob {
    private static final int CUT = 1, STEP = 2;
    private int nextStep, dodged = -100;

    public Shade(EntityType<? extends Shade> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return attributes(36.0, 2.0, 0.33); }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) {
        if (this.tickCount > this.nextStep) return STEP;
        return distance < 2.6 ? CUT : 0;
    }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        if (this.attack == CUT) return this.melee(level, target, 7, 2.9, 8.0);
        if (this.time == 0) {
            this.nextStep = this.tickCount + 110;
            this.setMobPose(CAST);
            Fx.sound(level, this.position(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.0F, 0.7F);
        }
        if (this.time < 28 && this.time % 2 == 0) level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0, getZ(), this.time < 10 ? 6 : 1, 0.25, 0.5, 0.25, 0.01);
        if (this.time == 10) this.setInvisible(true);
        if (this.time == 28) {
            double yaw = Math.toRadians(target.getYRot()) - Math.PI / 2.0; // behind him
            Vec3 at = around(level, target, yaw, 1.9);
            if (at != null) this.blink(level, at);
            this.turnTo(target.position(), 180.0F);
            this.setInvisible(false);
            this.setMobPose(SWING_BACK);
            Fx.sound(level, this.position(), SoundEvents.ENDERMAN_TELEPORT, 0.8F, 0.6F);
        }
        if (this.time > 28 && this.time < 39) this.turnTo(target.position(), 7.0F);
        if (this.time == 40) {
            this.setMobPose(SWING);
            Fx.sound(level, this.position(), SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.7F);
        }
        if (this.time == 42 && this.swing(level, 3.2, 13.0, 0.4)) target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 24));
        return this.time >= 54;
    }

    @Override
    protected void onStop() { this.setInvisible(false); }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof Projectile) {
            if (this.tickCount - this.dodged > 10) {
                this.dodged = this.tickCount;
                Vec3 at = around(level, this, this.random.nextDouble() * Math.PI * 2.0, 3.0);
                if (at != null) this.blink(level, at);
                Fx.sound(level, this.position(), SoundEvents.ENDERMAN_TELEPORT, 0.6F, 1.5F);
            }
            return false;
        }
        return super.hurtServer(level, source, amount);
    }
}
