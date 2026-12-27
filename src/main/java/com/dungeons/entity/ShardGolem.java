package com.dungeons.entity;

import com.dungeons.Dungeons;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Frozen Halls. Smashes the floor. When he breaks, three small ones come out of him. */
public class ShardGolem extends RoomMob {
    private static final int SMASH = 1;
    private boolean small;

    public ShardGolem(EntityType<? extends ShardGolem> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return attributes(62.0, 8.0, 0.23); }

    private void makeSmall() {
        this.small = true;
        this.power = 0.5F;
        this.setBase(Attributes.SCALE, 0.55);
        this.setBase(Attributes.MAX_HEALTH, 16.0);
        this.setBase(Attributes.MOVEMENT_SPEED, 0.33);
        this.setHealth(16.0F);
        this.xpReward = 5;
    }

    @Override
    protected int pauseTicks() { return this.small ? 12 : 20; }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) { return distance < 3.0 * this.getScale() + 0.4 ? SMASH : 0; }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        Vec3 at = this.position().add(this.front().scale(1.6 * this.getScale()));
        double radius = 2.4 * this.getScale();
        if (this.time == 0) this.setMobPose(RAISE);
        if (this.time < 6) this.turnTo(target.position(), 14.0F);
        if (this.time < 14 && this.time >= 6 && this.time % 4 == 2) Fx.ring(level, at, radius, Fx.dust(0xFF2A1A, 1.3F), 18);
        if (this.time == 14) this.setMobPose(SLAM);
        if (this.time == 17) {
            for (LivingEntity e : Fx.foes(level, at, radius, 1.6)) if (this.hit(level, e, 14.0)) Fx.push(e, Fx.flat(e.position().subtract(this.position())), this.small ? 0.4 : 1.0, 0.45);
            level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 0.2, at.z, 25, radius * 0.4, 0.1, radius * 0.4, 0.1);
            Fx.sound(level, at, SoundEvents.GLASS_BREAK, 1.0F, this.small ? 1.3F : 0.6F);
        }
        return this.time >= 28;
    }

    @Override
    public void die(DamageSource source) {
        boolean first = !this.dead;
        super.die(source);
        if (!first || this.small || !(this.level() instanceof ServerLevel level)) return;
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 3; i++) {
            Vec3 at = around(level, this, angle + i * Math.PI * 2.0 / 3.0, 1.3);
            RoomMob mob = call(level, Dungeons.SHARD_GOLEM.get(), at == null ? this.position() : at, this.getTarget());
            if (mob instanceof ShardGolem golem) golem.makeSmall();
        }
        level.sendParticles(Fx.dust(0x9FE4FF, 2.0F), getX(), getY() + 1.0, getZ(), 40, 0.6, 0.8, 0.6, 0.0);
        Fx.sound(level, this.position(), SoundEvents.GLASS_BREAK, 1.5F, 0.5F);
    }

    @Override
    protected boolean canBeRaised() { return false; }
}
