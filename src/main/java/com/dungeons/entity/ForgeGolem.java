package com.dungeons.entity;

import com.dungeons.Dungeons;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * The Forge Golem in the Lava Forge. His armor is very thick. When he runs into a wall, he can't move for a moment and takes double damage.
 *  1 PUNCH    left, right, and when he is angry both
 *  2 RUN      runs straight at you: stand in front of a wall or a pillar
 *  3 FIRE     shoots balls of fire
 *  4 HEAT     gets hot: everybody near him burns
 *  5 GEYSERS  fire comes out of the floor
 */
public class ForgeGolem extends DungeonBoss {
    public static final int COLD = 0, HOT = 1;
    private static final int PUNCH = 1, RUN = 2, FIRE = 3, HEAT = 4, GEYSERS = 5;
    private Vec3 way = Vec3.ZERO;
    private int stunned;
    private final Set<UUID> hit = new HashSet<>();

    public ForgeGolem(EntityType<? extends ForgeGolem> type, Level level) { super(type, level, BossEvent.BossBarColor.RED); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 420.0).add(Attributes.ARMOR, 14.0).add(Attributes.ATTACK_DAMAGE, 14.0).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.0).add(Attributes.SCALE, 1.6);
    }

    @Override
    protected Item weapon() { return Dungeons.FORGE_GAUNTLET.get(); }

    @Override
    protected double reach() { return 4.0; }

    @Override
    protected float weakness() { return this.stunned > 0 ? 2.0F : 0.8F; }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) {
        this.hit.clear();
        if (this.angry && this.random.nextInt(4) == 0) return GEYSERS;
        return distance < 5.0 ? this.pick(PUNCH, PUNCH, HEAT, RUN) : this.pick(RUN, FIRE, GEYSERS, RUN);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        if (this.stunned > 0) {
            this.stunned--;
            if (this.tickCount % 4 == 0) level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 3.0, getZ(), 4, 0.5, 0.3, 0.5, 0.02);
        }
        super.customServerAiStep(level);
        if (this.tickCount % 8 == 0) level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 3.7, getZ(), 1, 0.4, 0.1, 0.4, 0.01);
    }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        switch (this.attack) {
            case PUNCH -> {
                int t = this.time % 22, n = this.time / 22;
                boolean both = n == 2;
                if (t == 0) this.setMobPose(both ? RAISE : n == 0 ? THROW_BACK : SWING_BACK);
                if (t < 9) this.turnTo(target.position(), 11.0F);
                if (t == 10) {
                    this.setMobPose(both ? SLAM : n == 0 ? THROW : SWING);
                    this.setDeltaMovement(this.front().scale(0.7));
                }
                if (t == 13) {
                    this.sweep(level, 4.3, 0.35, both ? 17.0 : 13.0, both ? 1.6 : 0.9);
                    Vec3 at = this.position().add(this.front().scale(2.5)).add(0.0, 1.2, 0.0);
                    level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
                    level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 10, 0.4, 0.4, 0.4, 0.0);
                    Fx.sound(level, at, SoundEvents.IRON_GOLEM_ATTACK, 1.5F, 0.6F);
                    if (both) this.wave(level, this.floor(this.position()), 9.0, 8.0, ParticleTypes.FLAME);
                }
                return this.time >= (this.angry ? 65 : 43);
            }
            case RUN -> {
                if (this.stunned > 0) return false;
                if (this.getMobPose() == STUNNED) return true;
                if (this.time == 0) {
                    this.setMobPose(CROUCH);
                    Fx.sound(level, this.position(), SoundEvents.RAVAGER_ROAR, 1.5F, 0.6F);
                }
                if (this.time < 22) {
                    this.turnTo(target.position(), 12.0F);
                    this.way = this.front();
                    if (this.time % 4 == 0) for (double d = 1.5; d < 16.0; d += 0.8) level.sendParticles(Fx.dust(0xFF2A1A, 1.3F), getX() + this.way.x * d, this.home.y + 0.1, getZ() + this.way.z * d, 1, 0.4, 0.0, 0.4, 0.0);
                    return false;
                }
                this.setMobPose(CHARGE);
                this.setYRot(Fx.yaw(this.way));
                this.setDeltaMovement(this.way.x * 0.85, Math.min(0.0, this.getDeltaMovement().y), this.way.z * 0.85);
                level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.3, getZ(), 8, 0.5, 0.2, 0.5, 0.03);
                if (this.time % 4 == 0) Fx.sound(level, this.position(), SoundEvents.IRON_GOLEM_STEP, 2.0F, 0.6F);
                for (LivingEntity e : Fx.foes(level, this.position(), 2.4, 3.0)) {
                    if (this.hit.add(e.getUUID()) && Fx.hit(level, e, this.damageSources().mobAttack(this), 16.0)) Fx.push(e, this.way, 1.6, 0.6);
                }
                if (this.time > 25 && this.horizontalCollision) { // into the wall!
                    this.stunned = 70;
                    this.setMobPose(STUNNED);
                    this.setDeltaMovement(this.way.scale(-0.4).add(0.0, 0.25, 0.0));
                    level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1.5, getZ(), 5, 1.0, 1.0, 1.0, 0.0);
                    Fx.sound(level, this.position(), SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
                    return false;
                }
                return this.time > 60;
            }
            case FIRE -> {
                if (this.time == 0) this.setMobPose(CAST);
                this.turnTo(target.position(), 12.0F);
                int every = this.angry ? 4 : 6;
                if (this.time >= 14 && this.time % every == 0 && this.time < 50) {
                    Vec3 from = this.position().add(0.0, 2.0, 0.0).add(this.front().scale(1.3));
                    Vec3 way = target.getBoundingBox().getCenter().subtract(from).normalize().yRot((this.random.nextFloat() - 0.5F) * 0.25F);
                    Shot.shoot(level, this, Shot.FIRE, from, way, 1.0F, 8.0);
                    Fx.sound(level, from, SoundEvents.BLAZE_SHOOT, 1.0F, 0.7F);
                }
                return this.time >= 58;
            }
            case HEAT -> {
                if (this.time == 0) {
                    this.setMobPose(RAISE);
                    this.setLook(HOT);
                    Fx.sound(level, this.position(), SoundEvents.FIRECHARGE_USE, 2.0F, 0.5F);
                }
                if (this.time < 24) { // you still can run away
                    if (this.time % 4 == 0) Fx.ring(level, this.floor(this.position()), 5.5, Fx.dust(0xFF2A1A, 1.5F), 44);
                    return false;
                }
                this.setMobPose(NONE);
                Vec3 to = Fx.flat(target.position().subtract(this.position()));
                this.turnTo(target.position(), 10.0F);
                this.setDeltaMovement(to.x * 0.17, this.getDeltaMovement().y, to.z * 0.17);
                if (this.time % 3 == 0) {
                    Fx.ring(level, this.position(), 1.5 + this.time % 9 * 0.45, ParticleTypes.FLAME, 22);
                    level.sendParticles(ParticleTypes.LAVA, getX(), getY() + 1.5, getZ(), 3, 0.8, 0.8, 0.8, 0.0);
                }
                if (this.time % 10 == 0) {
                    for (LivingEntity e : Fx.foes(level, this.position(), 5.0, 3.0)) {
                        if (Fx.hit(level, e, this.damageSources().mobAttack(this), 6.0)) e.igniteForSeconds(4.0F);
                    }
                }
                if (this.time < 110) return false;
                this.setLook(COLD);
                return true;
            }
            default -> { // GEYSERS
                if (this.time == 0) this.setMobPose(RAISE);
                if (this.time == 12) {
                    this.setMobPose(SLAM);
                    Fx.sound(level, this.position(), SoundEvents.ANVIL_LAND, 1.5F, 0.5F);
                }
                if (this.time >= 12 && this.time % 5 == 0 && this.time < (this.angry ? 65 : 45)) {
                    Vec3 at = this.inRoom(target.position().add(target.getDeltaMovement().multiply(8.0, 0.0, 8.0)));
                    this.mark(level, at, 1.8, 20, () -> this.geyser(level, at));
                    Vec3 other = this.inRoom(this.home.add((this.random.nextDouble() - 0.5) * 24.0, 0.0, (this.random.nextDouble() - 0.5) * 24.0));
                    this.mark(level, other, 1.8, 20, () -> this.geyser(level, other));
                }
                return this.time >= (this.angry ? 72 : 52);
            }
        }
    }

    private void geyser(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 1.5, at.z, 50, 0.4, 1.4, 0.4, 0.05);
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.3, at.z, 10, 0.4, 0.2, 0.4, 0.0);
        Fx.sound(level, at, SoundEvents.FIRECHARGE_USE, 1.0F, 0.7F);
        for (LivingEntity e : Fx.foes(level, at, 2.0, 4.0)) {
            if (Fx.hit(level, e, this.damageSources().mobAttack(this), 9.0)) {
                e.igniteForSeconds(4.0F);
                Fx.push(e, Vec3.ZERO, 0.0, 0.75);
            }
        }
    }
}
