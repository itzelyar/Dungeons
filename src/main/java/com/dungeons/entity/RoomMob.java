package com.dungeons.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The mobs of the fight rooms. Every one of them has his own ability.
 * They all work the same way: walk, choose an attack, show what will happen, do it, and wait a moment.
 */
public abstract class RoomMob extends DungeonMob {
    /** 0 = none, the rest is different for every mob. */
    protected int attack, time;
    protected int wait = 15 + this.random.nextInt(25);
    /** Champions hit harder. */
    protected float power = 1.0F;
    /** Somebody that a Soul Priest has brought back. That only works once. */
    boolean raised;

    protected RoomMob(EntityType<? extends RoomMob> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    protected static AttributeSupplier.Builder attributes(double health, double armor, double speed) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.ARMOR, armor).add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.STEP_HEIGHT, 1.0).add(Attributes.SCALE, 1.0);
    }

    protected void setBase(net.minecraft.core.Holder<Attribute> attribute, double value) {
        AttributeInstance a = this.getAttribute(attribute);
        if (a != null) a.setBaseValue(value);
    }

    /** The big one of the last wave. */
    public void makeChampion() {
        this.power = 1.35F;
        this.setBase(Attributes.SCALE, 1.4);
        this.setBase(Attributes.MAX_HEALTH, this.getAttributeBaseValue(Attributes.MAX_HEALTH) * 2.5);
        this.setHealth(this.getMaxHealth());
        this.xpReward = 60;
    }

    @Override
    protected void registerGoals() { this.goalSelector.addGoal(0, new FloatGoal(this)); }

    /** Which attack is next? 0 = none yet. */
    protected abstract int choose(ServerLevel level, LivingEntity target, double distance);

    /** One tick of the attack. time = 0, 1, 2... True = it is over. */
    protected abstract boolean attack(ServerLevel level, LivingEntity target, double distance);

    protected int pauseTicks() { return 22; }

    /** The attack is over, also when it was broken off. */
    protected void onStop() { }

    protected void walk(ServerLevel level, LivingEntity target, double distance) {
        if (distance > 1.8 && this.tickCount % 5 == 0) this.getNavigation().moveTo(target, 1.0);
    }

    /** For those who don't like it when you are near. */
    protected void keepAway(LivingEntity target, double distance, double near, double far) {
        if (this.tickCount % 8 != 0) return;
        if (distance > far) {
            this.getNavigation().moveTo(target, 1.0);
        } else if (distance < near) {
            Vec3 away = Fx.flat(this.position().subtract(target.position()));
            for (int i = 0; i < 7; i++) { // straight away, or more and more to the side when there is a wall
                Vec3 at = this.position().add(away.yRot((float) Math.toRadians((i % 2 == 0 ? 1 : -1) * (i + 1) / 2 * 35.0)).scale(4.0));
                if (this.level() instanceof ServerLevel level && isFree(level, at) && this.getNavigation().moveTo(at.x, at.y, at.z, 1.25)) return;
            }
        } else {
            this.getNavigation().stop();
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = this.getTarget();
        if (target == null || !Fx.isFoe(target)) {
            target = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 24.0, e -> e instanceof LivingEntity l && Fx.isFoe(l));
            this.setTarget(target);
        }
        if (target == null) {
            this.stopAttack();
            this.getNavigation().stop();
            return;
        }
        double distance = Fx.flatDistance(this.position(), target.position());
        if (this.attack != 0) {
            if (this.attack(level, target, distance)) this.stopAttack();
            else this.time++;
            return;
        }
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.walk(level, target, distance);
        if (this.wait > 0) {
            this.wait--;
            return;
        }
        this.attack = this.choose(level, target, distance);
        this.time = 0;
        if (this.attack != 0) this.getNavigation().stop();
    }

    protected void stopAttack() {
        if (this.attack == 0) return;
        this.attack = 0;
        this.wait = this.pauseTicks() + this.random.nextInt(10);
        this.setMobPose(NONE);
        this.onStop();
    }

    // ------------------------------------------------------------------ helpers

    protected boolean hit(ServerLevel level, LivingEntity e, double damage) { return Fx.hit(level, e, this.damageSources().mobAttack(this), damage * this.power); }

    /** Hits everybody in front of him. */
    protected boolean swing(ServerLevel level, double radius, double damage, double push) {
        boolean any = false;
        Vec3 front = this.front();
        for (LivingEntity e : Fx.foes(level, this.position(), radius * this.getScale(), 2.0)) {
            Vec3 way = Fx.flat(e.position().subtract(this.position()));
            if (way.dot(front) < 0.1 || !this.hit(level, e, damage)) continue;
            Fx.push(e, way, push, 0.3);
            any = true;
        }
        return any;
    }

    /** The simple attack that most of them have: lift the arm, hit. */
    protected boolean melee(ServerLevel level, LivingEntity target, int windup, double radius, double damage) {
        if (this.time == 0) this.setMobPose(SWING_BACK);
        if (this.time < windup) this.turnTo(target.position(), 14.0F);
        if (this.time == windup) {
            this.setMobPose(SWING);
            Fx.sound(level, this.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.0F);
        }
        if (this.time == windup + 2) this.meleeHit(level, this.swing(level, radius, damage, 0.4), target);
        return this.time >= windup + 9;
    }

    protected void meleeHit(ServerLevel level, boolean hit, LivingEntity target) { }

    static boolean isFree(ServerLevel level, Vec3 at) {
        return !Fx.isSolid(level, at.add(0.0, 0.1, 0.0)) && !Fx.isSolid(level, at.add(0.0, 1.1, 0.0)) && Fx.isSolid(level, at.add(0.0, -0.5, 0.0));
    }

    /** Is there a wall or a pillar between these places? */
    static boolean isOpen(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 way = to.subtract(from);
        int steps = (int) (way.length() * 3.0) + 1;
        for (int i = 1; i < steps; i++) if (Fx.isSolid(level, from.add(way.scale((double) i / steps)))) return false;
        return true;
    }

    /** A free place around somebody that can be reached in a straight line, so nobody ends up behind a wall. */
    static Vec3 around(ServerLevel level, LivingEntity who, double angle, double far) {
        Vec3 from = who.position().add(0.0, 0.6, 0.0);
        for (int i = 0; i < 12; i++) {
            double a = angle + (i % 2 == 0 ? 1 : -1) * (i + 1) / 2 * Math.PI / 6.0;
            for (double d = far; d > 0.9; d -= 0.8) {
                Vec3 at = who.position().add(Math.cos(a) * d, 0.0, Math.sin(a) * d);
                if (isFree(level, at) && isOpen(level, from, at.add(0.0, 0.6, 0.0))) return at;
            }
        }
        return null;
    }

    protected void blink(ServerLevel level, Vec3 to) {
        level.sendParticles(ParticleTypes.POOF, getX(), getY() + 1.0, getZ(), 15, 0.3, 0.6, 0.3, 0.03);
        this.getNavigation().stop();
        this.teleportTo(to.x, to.y, to.z);
        level.sendParticles(ParticleTypes.POOF, getX(), getY() + 1.0, getZ(), 15, 0.3, 0.6, 0.3, 0.03);
    }

    /** A new mob for the same fight. */
    static RoomMob call(ServerLevel level, EntityType<?> type, Vec3 at, LivingEntity target) {
        if (!(type.spawn(level, BlockPos.containing(at), net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED) instanceof RoomMob mob)) return null;
        mob.snapTo(at.x, at.y, at.z, 0.0F, 0.0F);
        mob.addTag("dungeons_room");
        mob.setPersistenceRequired();
        mob.setTarget(target);
        return mob;
    }

    protected boolean canBeRaised() { return !this.raised; }

    @Override
    public void die(DamageSource source) {
        boolean first = !this.dead;
        super.die(source);
        this.onStop();
        if (!first || !(this.level() instanceof ServerLevel level) || !this.canBeRaised()) return;
        for (SoulPriest priest : level.getEntitiesOfClass(SoulPriest.class, this.getBoundingBox().inflate(16.0, 4.0, 16.0), p -> p != this && p.isAlive())) priest.remember(this);
    }
}
