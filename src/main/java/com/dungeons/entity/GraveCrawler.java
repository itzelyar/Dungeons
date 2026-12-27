package com.dungeons.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Crypt. Digs himself into the floor, comes to you below the ground, and jumps out under your feet. */
public class GraveCrawler extends RoomMob {
    private static final int CLAW = 1, DIG = 2;
    private int nextDig = 40;
    private Vec3 place;

    public GraveCrawler(EntityType<? extends GraveCrawler> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return attributes(44.0, 4.0, 0.29); }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) {
        if (this.tickCount > this.nextDig && target.onGround()) return DIG;
        return distance < 2.6 ? CLAW : 0;
    }

    private boolean isBelow() { return this.attack == DIG && this.time >= 14 && this.time < 60; }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        if (this.attack == CLAW) return this.melee(level, target, 8, 2.9, 9.0);
        if (this.time == 0) {
            this.setMobPose(RAISE);
            Fx.sound(level, this.position(), SoundEvents.ROOTED_DIRT_BREAK, 1.5F, 0.6F);
        }
        if (this.time == 7) this.setMobPose(SLAM);
        BlockPos below = BlockPos.containing(getX(), getY() - 0.5, getZ());
        if (this.time < 60 && this.time % 2 == 0) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(below)), getX(), getY() + 0.15, getZ(), 10, 0.35, 0.1, 0.35, 0.05);
        if (this.time == 14) this.setInvisible(true);
        if (this.time >= 14 && this.time < 46) { // he follows you
            Vec3 way = target.position().subtract(this.position());
            double far = way.horizontalDistance(), speed = Math.min(0.42, far * 0.4);
            way = Fx.flat(way);
            this.setDeltaMovement(way.x * speed, this.getDeltaMovement().y, way.z * speed);
            if (this.time % 6 == 0) Fx.sound(level, this.position(), SoundEvents.ROOTED_DIRT_BREAK, 1.0F, 0.8F);
        }
        if (this.time == 46) this.place = this.position();
        if (this.time >= 46 && this.time < 60) { // now you have to go away
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            if (this.time % 4 == 2) Fx.ring(level, this.place, 1.9, Fx.dust(0xFF2A1A, 1.5F), 20);
        }
        if (this.time == 60) {
            this.setInvisible(false);
            this.setMobPose(FLY);
            this.setDeltaMovement(0.0, 0.5, 0.0);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(below)), getX(), getY() + 0.5, getZ(), 60, 0.7, 0.6, 0.7, 0.15);
            Fx.sound(level, this.position(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 0.7F, 1.4F);
            for (LivingEntity e : Fx.foes(level, this.position(), 2.0 * this.getScale(), 2.0)) if (this.hit(level, e, 12.0)) Fx.push(e, Fx.flat(e.position().subtract(this.position())), 0.3, 0.8);
        }
        return this.time >= 78;
    }

    @Override
    protected void onStop() {
        this.setInvisible(false);
        this.nextDig = this.tickCount + 110;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isBelow() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        return super.hurtServer(level, source, amount);
    }
}
