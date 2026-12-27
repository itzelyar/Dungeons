package com.dungeons.entity;

import com.dungeons.Dungeons;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Frost Giant in the Frozen Halls. Slow, but he hits very hard.
 *  1 SMASH    both fists on the ground: a wave runs over the floor, jump over it
 *  2 ICE      throws a big piece of ice
 *  3 BREATH   freezes everybody in front of him
 *  4 JUMP     jumps on you, get out of the red circle
 *  5 ICICLES  (angry) ice falls from the ceiling
 */
public class FrostGiant extends DungeonBoss {
    private static final int SMASH = 1, ICE = 2, FROST = 3, JUMP = 4, ICICLES = 5;
    private Vec3 from, to;

    public FrostGiant(EntityType<? extends FrostGiant> type, Level level) { super(type, level, BossEvent.BossBarColor.BLUE); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 400.0).add(Attributes.ARMOR, 6.0).add(Attributes.ATTACK_DAMAGE, 14.0).add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.5).add(Attributes.SCALE, 1.75);
    }

    @Override
    protected Item weapon() { return Dungeons.FROST_HAMMER.get(); }

    @Override
    protected double reach() { return 5.0; }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) {
        if (this.angry && this.random.nextInt(4) == 0) return ICICLES;
        return distance < 6.0 ? this.pick(SMASH, FROST, SMASH, JUMP) : this.pick(ICE, JUMP, ICE);
    }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        switch (this.attack) {
            case SMASH -> {
                int t = this.time % 34;
                if (t == 0) {
                    this.setMobPose(RAISE);
                    Fx.sound(level, this.position(), SoundEvents.RAVAGER_AMBIENT, 2.0F, 0.5F);
                }
                if (t < 14) this.turnTo(target.position(), 7.0F);
                if (t == 17) this.setMobPose(SLAM);
                if (t == 20) {
                    Vec3 at = this.floor(this.position().add(this.front().scale(2.6)));
                    this.hitCircle(level, at, 3.0, 15.0, 1.0);
                    this.wave(level, at, 13.0, 10.0, ParticleTypes.SNOWFLAKE);
                    level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 4, 1.2, 0.2, 1.2, 0.0);
                    Fx.sound(level, at, SoundEvents.GENERIC_EXPLODE.value(), 1.5F, 0.6F);
                    Fx.sound(level, at, SoundEvents.GLASS_BREAK, 1.5F, 0.5F);
                }
                return this.time >= (this.angry ? 67 : 33);
            }
            case ICE -> {
                this.turnTo(target.position(), 9.0F);
                int t = this.time % 26;
                if (t == 0) this.setMobPose(THROW_BACK);
                if (t == 15) {
                    this.setMobPose(THROW);
                    Vec3 hand = this.position().add(0.0, 4.4, 0.0).add(this.front().scale(1.2));
                    Vec3 way = target.position().add(target.getDeltaMovement().multiply(6.0, 0.0, 6.0)).subtract(hand);
                    double far = Math.max(1.0, way.horizontalDistance()), speed = 1.1, ticks = far / speed; // it falls, so throw it a bit higher
                    Vec3 v = new Vec3(way.x / ticks, way.y / ticks + 0.025 * ticks, way.z / ticks);
                    Shot.shoot(level, this, Shot.ICE, hand, v, (float) v.length(), 12.0);
                    Fx.sound(level, hand, SoundEvents.WITCH_THROW, 2.0F, 0.4F);
                }
                return this.time >= (this.angry ? 77 : 51);
            }
            case FROST -> {
                if (this.time == 0) {
                    this.setMobPose(BREATH);
                    Fx.sound(level, this.position(), SoundEvents.PLAYER_HURT_FREEZE, 2.0F, 0.4F);
                }
                this.turnTo(target.position(), this.time < 16 ? 9.0F : 2.6F);
                if (this.time < 18) return false;
                Vec3 mouth = this.position().add(0.0, 3.6, 0.0).add(this.front().scale(1.2));
                for (int i = 0; i < 9; i++) {
                    Vec3 way = this.front().yRot((this.random.nextFloat() - 0.5F) * 0.9F).add(0.0, -0.32, 0.0);
                    level.sendParticles(ParticleTypes.SNOWFLAKE, mouth.x, mouth.y, mouth.z, 0, way.x, way.y, way.z, 0.75);
                    if (i < 4) {
                        double d = 1.0 + this.random.nextDouble() * 8.0;
                        level.sendParticles(Fx.dust(0xBFEFFF, 1.8F), mouth.x + way.x * d, mouth.y + way.y * d, mouth.z + way.z * d, 1, 0.3, 0.3, 0.3, 0.0);
                    }
                }
                if (this.time % 8 == 0) {
                    for (LivingEntity e : Fx.foes(level, this.position(), 9.0, 4.0)) {
                        if (Fx.flat(e.position().subtract(this.position())).dot(this.front()) < 0.82) continue;
                        Fx.hit(level, e, this.damageSources().mobAttack(this), 6.0);
                        e.setTicksFrozen(Math.min(300, e.getTicksFrozen() + 80));
                        e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 2));
                    }
                }
                return this.time >= 66;
            }
            case JUMP -> {
                if (this.time == 0) this.setMobPose(CROUCH);
                if (this.time < 14) {
                    this.turnTo(target.position(), 12.0F);
                    return false;
                }
                if (this.time == 14) {
                    this.from = this.position();
                    this.to = this.inRoom(target.position());
                    this.setMobPose(FLY);
                    this.mark(level, this.to, 4.0, 22, () -> { });
                    Fx.sound(level, this.position(), SoundEvents.ENDER_DRAGON_FLAP, 2.0F, 0.5F);
                }
                double u = Math.min(1.0, (this.time - 14) / 22.0);
                if (u < 1.0) { // through the air
                    Vec3 at = this.from.add(this.to.subtract(this.from).scale(u)).add(0.0, Math.sin(Math.PI * u) * 5.0, 0.0);
                    this.setDeltaMovement(Vec3.ZERO);
                    this.setPos(at.x, at.y, at.z);
                    this.resetFallDistance();
                    return false;
                }
                if (this.time == 36) {
                    this.setPos(this.to.x, this.to.y, this.to.z);
                    this.setMobPose(SLAM);
                    this.hitCircle(level, this.to, 4.2, 16.0, 1.2);
                    if (this.angry) this.wave(level, this.to, 12.0, 9.0, ParticleTypes.SNOWFLAKE);
                    level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.3, getZ(), 6, 2.0, 0.2, 2.0, 0.0);
                    Fx.sound(level, this.position(), SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.5F);
                }
                return this.time >= 58;
            }
            default -> { // ICICLES
                if (this.time == 0) {
                    this.setMobPose(CAST);
                    Fx.sound(level, this.position(), SoundEvents.RAVAGER_ROAR, 2.0F, 0.5F);
                }
                if (this.time > 8 && this.time % 4 == 0 && this.time < 70) {
                    boolean aimed = this.time % 12 == 0;
                    Vec3 at = this.inRoom(aimed ? target.position() : this.home.add((this.random.nextDouble() - 0.5) * 26.0, 0.0, (this.random.nextDouble() - 0.5) * 26.0));
                    this.mark(level, at, 1.6, 24, () -> this.icicle(level, at));
                    this.later(14, () -> level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 9.0, at.z, 20, 0.3, 2.0, 0.3, 0.0));
                }
                return this.time >= 80;
            }
        }
    }

    private void icicle(ServerLevel level, Vec3 at) {
        for (int i = 0; i < 9; i++) level.sendParticles(Fx.dust(0xBFEFFF, 2.0F), at.x, at.y + i * 0.6, at.z, 3, 0.15, 0.2, 0.15, 0.0);
        level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 0.3, at.z, 25, 0.7, 0.3, 0.7, 0.1);
        Fx.sound(level, at, SoundEvents.GLASS_BREAK, 1.0F, 0.9F);
        this.hitCircle(level, at, 1.8, 10.0, 0.4);
    }
}
