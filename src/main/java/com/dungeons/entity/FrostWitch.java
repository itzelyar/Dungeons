package com.dungeons.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Frozen Halls. Freezes the floor below you so that you can't walk, and then shoots ice. Come near and she is somewhere else. */
public class FrostWitch extends RoomMob {
    private static final int SHARDS = 1, PRISON = 2;
    private int nextBlink, last;
    private Vec3 place = Vec3.ZERO;

    public FrostWitch(EntityType<? extends FrostWitch> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return attributes(40.0, 2.0, 0.27); }

    @Override
    protected void walk(ServerLevel level, LivingEntity target, double distance) {
        if (distance < 3.4 && this.tickCount > this.nextBlink) {
            Vec3 at = around(level, target, this.random.nextDouble() * Math.PI * 2.0, 8.0);
            if (at != null && Fx.flatDistance(at, target.position()) > 4.0) {
                this.nextBlink = this.tickCount + 90;
                this.blink(level, at);
                level.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 1.0, getZ(), 25, 0.4, 0.8, 0.4, 0.05);
                Fx.sound(level, this.position(), SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.0F, 1.2F);
                return;
            }
        }
        this.keepAway(target, distance, 5.0, 10.0);
    }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) { return this.last = this.last == PRISON ? SHARDS : PRISON; }

    @Override
    protected int pauseTicks() { return this.last == PRISON ? 2 : 34; }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        this.turnTo(target.position(), 14.0F);
        if (this.attack == SHARDS) {
            if (this.time == 0) this.setMobPose(THROW_BACK);
            if (this.time >= 9 && (this.time - 9) % 7 == 0) {
                this.setMobPose(THROW);
                Vec3 from = this.position().add(0.0, 1.7, 0.0);
                Vec3 way = target.getBoundingBox().getCenter().subtract(from).normalize();
                for (int i = -1; i <= 1; i++) Shot.shoot(level, this, Shot.SHARD, from, way.yRot(i * 0.16F), 1.2F, 6.0 * this.power);
                Fx.sound(level, from, SoundEvents.GLASS_BREAK, 0.6F, 1.7F);
            }
            return this.time >= 27;
        }
        if (this.time == 0) {
            this.setMobPose(CAST);
            Fx.sound(level, this.position(), SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.2F);
        }
        if (this.time <= 8) this.place = new Vec3(target.getX(), this.getY(), target.getZ());
        if (this.time < 26 && this.time % 4 == 0) {
            Fx.ring(level, this.place, 1.9, Fx.dust(0x40B0FF, 1.6F), 22);
            Fx.ring(level, this.place, 1.0, ParticleTypes.SNOWFLAKE, 10);
        }
        if (this.time == 26) {
            for (int i = 0; i < 6; i++) Fx.ring(level, this.place.add(0.0, i * 0.35, 0.0), 1.7 - i * 0.12, Fx.dust(0xBFEFFF, 2.0F), 16);
            Fx.sound(level, this.place, SoundEvents.PLAYER_HURT_FREEZE, 1.5F, 0.7F);
            for (LivingEntity e : Fx.foes(level, this.place, 1.9, 2.0)) {
                if (!this.hit(level, e, 6.0)) continue;
                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 45, 6));
                e.setTicksFrozen(Math.min(300, e.getTicksFrozen() + 100));
            }
        }
        return this.time >= 30;
    }
}
