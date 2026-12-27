package com.dungeons.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Frozen Halls. Very fast. Runs around you, jumps at you, and freezes you with his teeth. More hounds: more damage. */
public class IceHound extends RoomMob {
    private static final int BITE = 1, LEAP = 2;
    private final int side = this.random.nextBoolean() ? 1 : -1;
    private boolean hasHit;

    public IceHound(EntityType<? extends IceHound> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return attributes(30.0, 2.0, 0.36); }

    @Override
    protected int pauseTicks() { return 26; }

    @Override
    protected void walk(ServerLevel level, LivingEntity target, double distance) {
        if (this.tickCount % 5 != 0) return;
        if (this.wait > 0 && distance < 9.0) { // around you
            Vec3 from = Fx.flat(this.position().subtract(target.position()));
            Vec3 at = target.position().add(from.yRot(this.side * 0.8F).scale(4.8));
            if (isFree(level, at) && this.getNavigation().moveTo(at.x, at.y, at.z, 1.15)) return;
        }
        this.getNavigation().moveTo(target, 1.1);
    }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) {
        this.hasHit = false;
        return distance < 2.2 ? BITE : distance < 8.0 && this.onGround() ? LEAP : 0;
    }

    private void bite(ServerLevel level, LivingEntity e) {
        int pack = level.getEntitiesOfClass(IceHound.class, this.getBoundingBox().inflate(10.0, 3.0, 10.0), h -> h != this && h.isAlive()).size();
        if (!this.hit(level, e, 7.0 + Math.min(3, pack) * 1.5)) return;
        e.setTicksFrozen(Math.min(300, e.getTicksFrozen() + 110));
        level.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY() + 1.0, e.getZ(), 15, 0.3, 0.5, 0.3, 0.05);
        Fx.sound(level, this.position(), SoundEvents.EVOKER_FANGS_ATTACK, 0.8F, 1.5F);
    }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        if (this.time == 0) {
            this.setMobPose(CROUCH);
            Fx.sound(level, this.position(), SoundEvents.RAVAGER_AMBIENT, 0.6F, 1.8F);
        }
        int jump = this.attack == LEAP ? 11 : 5;
        if (this.time < jump) this.turnTo(target.position(), 20.0F);
        if (this.time == jump) {
            this.setMobPose(FLY);
            Vec3 way = Fx.flat(target.position().subtract(this.position()));
            double speed = this.attack == LEAP ? 0.3 + distance * 0.12 : 0.3;
            this.setDeltaMovement(way.x * speed, this.attack == LEAP ? 0.4 : 0.15, way.z * speed);
        }
        if (this.time > jump && !this.hasHit) {
            for (LivingEntity e : Fx.foes(level, this.position(), 1.5 * this.getScale(), 1.8)) {
                this.hasHit = true;
                this.bite(level, e);
            }
        }
        return this.time > jump + 5 && this.onGround() || this.time > jump + 30;
    }
}
