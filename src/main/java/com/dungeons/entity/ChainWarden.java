package com.dungeons.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Lava Forge. Throws a hook on a chain, pulls you to him, and hits very hard. Stand behind a pillar. */
public class ChainWarden extends RoomMob {
    private static final int HIT = 1, HOOK = 2;
    private int nextHook = 30;
    private Vec3 way = Vec3.ZERO;
    private LivingEntity caught;

    public ChainWarden(EntityType<? extends ChainWarden> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return attributes(72.0, 12.0, 0.23); }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) {
        if (distance < 3.0) return HIT;
        return this.tickCount > this.nextHook && distance < 13.0 && isOpen(level, this.getEyePosition(), target.getEyePosition()) ? HOOK : 0;
    }

    private Vec3 hand() { return this.position().add(0.0, 1.4 * this.getScale(), 0.0); }

    private void chain(ServerLevel level, Vec3 to) {
        Vec3 from = this.hand(), line = to.subtract(from);
        int n = (int) (line.length() * 4.0);
        for (int i = 1; i <= n; i++) {
            Vec3 at = from.add(line.scale((double) i / n));
            level.sendParticles(Fx.dust(i % 2 == 0 ? 0x9A9AA6 : 0x4A4A55, 0.8F), at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        if (this.attack == HIT) return this.melee(level, target, 12, 3.4, 14.0);
        if (this.time == 0) {
            this.caught = null;
            this.nextHook = this.tickCount + 100;
            this.setMobPose(THROW_BACK);
            Fx.sound(level, this.position(), SoundEvents.CHAIN_PLACE, 1.5F, 0.6F);
        }
        if (this.time < 13) this.way = target.getBoundingBox().getCenter().subtract(this.hand()).normalize();
        if (this.time < 18) {
            this.turnTo(this.position().add(this.way), 20.0F);
            if (this.time % 3 == 0) for (double d = 1.0; d < 13.0; d += 0.7) {
                Vec3 at = this.hand().add(this.way.scale(d));
                if (Fx.isSolid(level, at)) break;
                level.sendParticles(Fx.dust(0xFF2A1A, 0.8F), at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
            return false;
        }
        if (this.time == 18) {
            this.setMobPose(THROW);
            Fx.sound(level, this.position(), SoundEvents.TRIDENT_THROW.value(), 1.5F, 0.6F);
            Vec3 end = this.hand();
            for (double d = 0.5; d < 13.5 && this.caught == null; d += 0.5) {
                Vec3 at = this.hand().add(this.way.scale(d));
                if (Fx.isSolid(level, at)) break;
                end = at;
                for (LivingEntity e : Fx.foes(level, at, 0.5, 2.0)) if (e.getBoundingBox().inflate(0.3).contains(at)) this.caught = e;
            }
            this.chain(level, end);
            if (this.caught != null) {
                this.hit(level, this.caught, 6.0);
                Fx.sound(level, end, SoundEvents.TRIDENT_HIT, 1.5F, 0.7F);
            }
        }
        if (this.caught == null || !Fx.isFoe(this.caught)) return this.time >= 34;
        if (this.time < 34) { // come here!
            Vec3 pull = this.position().subtract(this.caught.position());
            this.turnTo(this.caught.position(), 20.0F);
            if (pull.horizontalDistance() > 2.0) Fx.push(this.caught, Fx.flat(pull), Math.min(1.1, 0.35 + pull.horizontalDistance() * 0.1), 0.12);
            if (this.time % 2 == 0) this.chain(level, this.caught.getBoundingBox().getCenter());
        }
        if (this.time == 28) this.setMobPose(RAISE);
        if (this.time == 38) this.setMobPose(SLAM);
        if (this.time == 40) {
            this.swing(level, 3.4, 15.0, 0.9);
            Vec3 at = this.position().add(this.front().scale(2.0));
            level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.3, at.z, 12, 0.6, 0.1, 0.6, 0.0);
            Fx.sound(level, at, SoundEvents.ANVIL_LAND, 1.0F, 0.6F);
        }
        return this.time >= 54;
    }

    @Override
    protected void onStop() { this.caught = null; }
}
