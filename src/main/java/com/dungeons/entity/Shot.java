package com.dungeons.entity;

import com.dungeons.Config;
import com.dungeons.Dungeons;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** What the bosses throw (and players with their weapons): a bone, a big piece of ice, a ball of fire. And from the fight rooms: a bomb, a soul that flies after you, and a small piece of ice. */
public class Shot extends ThrowableProjectile {
    public static final int BONE = 0, ICE = 1, FIRE = 2, BOMB = 3, SOUL = 4, SHARD = 5;
    private static final int BOMB_TICKS = 26;
    private static final EntityDataAccessor<Integer> DATA_KIND = SynchedEntityData.defineId(Shot.class, EntityDataSerializers.INT);
    private double damage = 5.0;
    /** A bomb that lies on the floor: this many ticks until it explodes. */
    private int fuse = -1;

    public Shot(EntityType<? extends Shot> type, Level level) {
        super(type, level);
    }

    public static void shoot(ServerLevel level, LivingEntity owner, int kind, Vec3 from, Vec3 way, float speed, double damage) {
        Shot shot = new Shot(Dungeons.SHOT.get(), level);
        shot.setOwner(owner);
        shot.entityData.set(DATA_KIND, kind);
        shot.damage = damage;
        shot.setPos(from.x, from.y, from.z);
        shot.shoot(way.x, way.y, way.z, speed, 0.0F);
        level.addFreshEntity(shot);
    }

    public int getKind() { return this.entityData.get(DATA_KIND); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(DATA_KIND, BONE); }

    @Override
    protected double getDefaultGravity() { return this.getKind() == ICE || this.getKind() == BOMB ? 0.05 : this.getKind() == BONE ? 0.008 : 0.0; }

    @Override
    public void tick() {
        if (this.fuse >= 0 && this.level() instanceof ServerLevel level) {
            this.lieOnFloor(level);
            return;
        }
        super.tick();
        if (this.getKind() == SOUL && this.level() instanceof ServerLevel level) this.follow(level);
        if (this.level().isClientSide()) {
            double x = getX(), y = getY() + 0.25, z = getZ();
            switch (this.getKind()) {
                case ICE -> { for (int i = 0; i < 2; i++) this.level().addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0.0, 0.0, 0.0); }
                case FIRE -> { for (int i = 0; i < 2; i++) this.level().addParticle(ParticleTypes.FLAME, x + this.random.nextGaussian() * 0.1, y + this.random.nextGaussian() * 0.1, z + this.random.nextGaussian() * 0.1, 0.0, 0.01, 0.0); }
                case BOMB -> this.level().addParticle(ParticleTypes.SMOKE, x, y + 0.4, z, 0.0, 0.03, 0.0);
                case SOUL -> { for (int i = 0; i < 2; i++) this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, x + this.random.nextGaussian() * 0.1, y + this.random.nextGaussian() * 0.1, z + this.random.nextGaussian() * 0.1, 0.0, 0.01, 0.0); }
                case SHARD -> this.level().addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0.0, 0.0, 0.0);
                default -> { if (this.tickCount % 2 == 0) this.level().addParticle(Fx.dust(0xE8E0C0, 0.7F), x, y, z, 0.0, 0.0, 0.0); }
            }
        } else if (this.tickCount > 100) {
            this.discard();
        }
    }

    /** Souls turn to the nearest player, but slowly: run to the side. */
    private void follow(ServerLevel level) {
        if (level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 24.0, e -> e instanceof LivingEntity l && Fx.isFoe(l)) instanceof Player p) {
            Vec3 way = p.getBoundingBox().getCenter().subtract(this.position()).normalize(), now = this.getDeltaMovement().normalize();
            this.setDeltaMovement(now.add(way.scale(0.13)).normalize().scale(0.42));
            this.needsSync = true;
        }
    }

    private void lieOnFloor(ServerLevel level) {
        this.setDeltaMovement(Vec3.ZERO);
        if (this.fuse % 6 == 0) {
            Fx.ring(level, this.position(), 3.0, Fx.dust(0xFF2A1A, 1.4F), 28);
            Fx.sound(level, this.position(), SoundEvents.LEVER_CLICK, 1.0F, 0.8F + (BOMB_TICKS - this.fuse) * 0.04F);
        }
        if (this.fuse-- > 0) return;
        Vec3 c = this.position().add(0.0, 0.3, 0.0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(3.5), e -> e.isAlive() && !this.isMine(e))) {
            if (e.distanceToSqr(c) > 3.2 * 3.2 + 1.0) continue;
            this.hurt(level, e, this.damage);
            Fx.push(e, Fx.flat(e.position().subtract(c)), 0.8, 0.5);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 5, 1.2, 0.4, 1.2, 0.0);
        level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 40, 0.8, 0.4, 0.8, 0.1);
        Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 1.5F, 1.0F);
        this.discard();
    }

    private boolean isMine(Entity e) {
        if (e == this.getOwner()) return true;
        if (this.getOwner() instanceof Player player) return e.isAlliedTo(player) || e instanceof Player other && !player.canHarmPlayer(other);
        return !(e instanceof LivingEntity living && Fx.isFoe(living));
    }

    @Override
    protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !this.isMine(e); }

    private void hurt(ServerLevel level, LivingEntity e, double damage) {
        Entity owner = this.getOwner();
        e.invulnerableTime = 0;
        e.hurtServer(level, level.damageSources().thrown(this, owner), owner instanceof Player ? (float) damage : Config.damage(damage));
        if (this.getKind() == ICE) e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
        if (this.getKind() == SHARD) e.setTicksFrozen(Math.min(300, e.getTicksFrozen() + 50));
        if (this.getKind() == SOUL) e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60));
        if (this.getKind() == FIRE || this.getKind() == BOMB) e.igniteForSeconds(4.0F);
    }

    @Override
    protected void onHit(HitResult result) {
        if (!(this.level() instanceof ServerLevel level) || this.isRemoved()) return;
        if (this.getKind() == BOMB) {
            this.fuse = BOMB_TICKS;
            Vec3 at = result.getLocation();
            this.setPos(at.x, at.y, at.z);
            this.setNoGravity(true);
            this.setDeltaMovement(Vec3.ZERO);
            this.needsSync = true;
            return;
        }
        LivingEntity direct = result instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity e ? e : null;
        if (direct != null) this.hurt(level, direct, this.damage);
        Vec3 c = this.position().add(0.0, 0.25, 0.0);
        double radius = this.getKind() == ICE ? 3.0 : this.getKind() == FIRE ? 1.8 : 0.0;
        if (radius > 0.0) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radius), e -> e != direct && e.isAlive() && !this.isMine(e))) this.hurt(level, e, this.damage * 0.6);
        }
        switch (this.getKind()) {
            case ICE -> {
                level.sendParticles(ParticleTypes.SNOWFLAKE, c.x, c.y, c.z, 50, 1.0, 0.5, 1.0, 0.1);
                level.sendParticles(Fx.dust(0x9FE4FF, 2.0F), c.x, c.y, c.z, 30, 1.0, 0.5, 1.0, 0.0);
                Fx.sound(level, c, SoundEvents.GLASS_BREAK, 1.5F, 0.6F);
            }
            case FIRE -> {
                level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 1, 0.0, 0.0, 0.0, 0.0);
                level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 25, 0.4, 0.4, 0.4, 0.08);
                Fx.sound(level, c, SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 1.4F);
            }
            case SHARD -> {
                level.sendParticles(ParticleTypes.SNOWFLAKE, c.x, c.y, c.z, 8, 0.15, 0.15, 0.15, 0.05);
                Fx.sound(level, c, SoundEvents.GLASS_BREAK, 0.4F, 1.8F);
            }
            case SOUL -> {
                level.sendParticles(ParticleTypes.SOUL, c.x, c.y, c.z, 12, 0.2, 0.2, 0.2, 0.05);
                Fx.sound(level, c, SoundEvents.SOUL_ESCAPE.value(), 2.0F, 1.2F);
            }
            default -> {
                level.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 6, 0.1, 0.1, 0.1, 0.2);
                Fx.sound(level, c, SoundEvents.SKELETON_HURT, 0.7F, 1.3F);
            }
        }
        this.discard();
    }
}
