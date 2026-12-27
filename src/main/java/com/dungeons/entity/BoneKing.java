package com.dungeons.entity;

import com.dungeons.Dungeons;
import com.dungeons.world.DungeonKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Bone King in the Crypt.
 *  1 SWEEP    a big swing with his scythe, twice when he is angry
 *  2 BONES    throws bones
 *  3 SPIKES   bones break out of the floor in a line, step to the side
 *  4 CALL     calls skeletons
 *  5 SPIN     (angry) spins through the room with his scythe
 */
public class BoneKing extends DungeonBoss {
    private static final int SWEEP = 1, BONES = 2, SPIKES = 3, CALL = 4, SPINNING = 5;
    private int called = -1000;

    public BoneKing(EntityType<? extends BoneKing> type, Level level) { super(type, level, BossEvent.BossBarColor.WHITE); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 320.0).add(Attributes.ARMOR, 8.0).add(Attributes.ATTACK_DAMAGE, 12.0).add(Attributes.MOVEMENT_SPEED, 0.29)
                .add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.0).add(Attributes.SCALE, 1.6);
    }

    @Override
    protected Item weapon() { return Dungeons.BONE_SCYTHE.get(); }

    @Override
    protected double reach() { return 4.5; }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) {
        if (this.tickCount - this.called > 400 && this.servants(level) < 3) return CALL;
        if (this.angry && this.random.nextInt(4) == 0) return SPINNING;
        return distance < 5.0 ? this.pick(SWEEP, SWEEP, SPIKES) : this.pick(BONES, SPIKES, BONES);
    }

    private int servants(ServerLevel level) {
        return level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(30.0, 8.0, 30.0), m -> m.isAlive() && m != this && m.entityTags().contains("dungeons_room")).size();
    }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        switch (this.attack) {
            case SWEEP -> {
                int t = this.time % 30;
                if (t == 0) {
                    this.setMobPose(SWING_BACK);
                    Fx.sound(level, this.position(), SoundEvents.SKELETON_AMBIENT, 1.5F, 0.5F);
                }
                if (t < 12) {
                    this.turnTo(target.position(), 9.0F);
                    if (distance > 3.0) this.setDeltaMovement(this.front().scale(0.22).add(0.0, this.getDeltaMovement().y, 0.0));
                }
                if (t == 15) {
                    this.setMobPose(SWING);
                    Fx.sound(level, this.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.5F);
                }
                if (t == 17) {
                    this.sweep(level, 5.0, -0.1, 13.0, 0.9);
                    for (int i = -4; i <= 4; i++) {
                        double a = Math.toRadians(this.getYRot() + 90.0 + i * 18.0);
                        level.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + Math.cos(a) * 3.5, getY() + 1.3, getZ() + Math.sin(a) * 3.5, 1, 0.0, 0.0, 0.0, 0.0);
                    }
                }
                return this.time >= (this.angry ? 59 : 29);
            }
            case BONES -> {
                this.turnTo(target.position(), 14.0F);
                int t = this.time % 16;
                if (t == 0) this.setMobPose(THROW_BACK);
                if (t == 9) {
                    this.setMobPose(THROW);
                    Vec3 from = this.position().add(0.0, 2.6, 0.0).add(this.front());
                    Vec3 way = target.getBoundingBox().getCenter().subtract(from).normalize();
                    int side = this.angry ? 3 : 2;
                    for (int i = -side; i <= side; i++) Shot.shoot(level, this, Shot.BONE, from, way.yRot((float) Math.toRadians(i * 11.0)), 1.15F, 8.0);
                    Fx.sound(level, from, SoundEvents.WITCH_THROW, 1.5F, 0.6F);
                }
                return this.time >= (this.angry ? 47 : 31);
            }
            case SPIKES -> {
                if (this.time == 0) this.setMobPose(RAISE);
                if (this.time < 14) this.turnTo(target.position(), 12.0F);
                if (this.time == 14) {
                    int lines = this.angry ? 3 : 1;
                    for (int l = 0; l < lines; l++) {
                        Vec3 way = this.front().yRot((float) Math.toRadians((l - (lines - 1) / 2.0) * 28.0)), from = this.position();
                        for (int i = 1; i <= 9; i++) {
                            Vec3 at = this.floor(from.add(way.scale(0.8 + i * 1.7)));
                            if (Fx.isSolid(level, at.add(0.0, 0.5, 0.0))) break;
                            this.mark(level, at, 0.9, 12 + i * 2, () -> this.spike(level, at));
                        }
                    }
                }
                if (this.time == 22) {
                    this.setMobPose(SLAM);
                    Fx.sound(level, this.position(), SoundEvents.ANVIL_LAND, 1.0F, 0.5F);
                }
                return this.time >= 42;
            }
            case CALL -> {
                if (this.time == 0) {
                    this.called = this.tickCount;
                    this.setMobPose(CAST);
                    Fx.sound(level, this.position(), SoundEvents.EVOKER_PREPARE_SUMMON, 2.0F, 0.6F);
                }
                if (this.time % 8 == 4 && this.time < (this.angry ? 40 : 32)) {
                    double a = this.random.nextDouble() * Math.PI * 2.0;
                    Vec3 at = this.inRoom(this.position().add(Math.cos(a) * 5.0, 0.0, Math.sin(a) * 5.0));
                    if (!Fx.isSolid(level, at.add(0.0, 0.5, 0.0))) {
                        boolean guard = this.angry && this.time == 4;
                        Mob mob = guard ? Dungeons.GUARD.get().spawn(level, BlockPos.containing(at), EntitySpawnReason.MOB_SUMMONED) : EntityTypes.SKELETON.spawn(level, BlockPos.containing(at), EntitySpawnReason.MOB_SUMMONED);
                        if (mob != null) {
                            mob.addTag("dungeons_room");
                            mob.setTarget(target);
                            level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.5, at.z, 20, 0.3, 0.7, 0.3, 0.03);
                        }
                    }
                }
                return this.time >= 45;
            }
            default -> { // SPINNING
                if (this.time == 0) {
                    this.setMobPose(SWING_BACK);
                    Fx.sound(level, this.position(), SoundEvents.WITHER_SKELETON_AMBIENT, 2.0F, 0.5F);
                }
                if (this.time < 18) {
                    this.turnTo(target.position(), 12.0F);
                    return false;
                }
                if (this.time == 18) this.setMobPose(SPIN);
                Vec3 way = Fx.flat(target.position().subtract(this.position()));
                this.setDeltaMovement(way.x * 0.27, this.getDeltaMovement().y, way.z * 0.27);
                if (this.time % 7 == 0) {
                    this.sweep(level, 4.4, -2.0, 9.0, 0.8);
                    Fx.sound(level, this.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.7F);
                    Fx.ring(level, this.position().add(0.0, 1.2, 0.0), 4.0, Fx.dust(DungeonKind.CRYPT.color, 1.4F), 24);
                }
                return this.time >= 90;
            }
        }
    }

    private void spike(ServerLevel level, Vec3 at) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, DungeonKind.state("bone_block")), at.x, at.y + 0.6, at.z, 25, 0.3, 0.7, 0.3, 0.1);
        level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.3, at.z, 4, 0.3, 0.3, 0.3, 0.03);
        Fx.sound(level, at, SoundEvents.EVOKER_FANGS_ATTACK, 0.8F, 0.8F);
        this.hitCircle(level, at, 1.2, 10.0, 0.3);
    }
}
