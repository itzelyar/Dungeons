package com.dungeons.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A mob with poses. The server says which pose, and every client moves the arms from the old one to the new one. */
public abstract class DungeonMob extends Monster {
    public static final int NONE = 0, RAISE = 1, SLAM = 2, SWING_BACK = 3, SWING = 4, THROW_BACK = 5, THROW = 6, CAST = 7, SPIN = 8, CHARGE = 9, STUNNED = 10, BREATH = 11, CROUCH = 12, FLY = 13, BLOCK = 14;
    private static final EntityDataAccessor<Integer> DATA_POSE = SynchedEntityData.defineId(DungeonMob.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_KIND = SynchedEntityData.defineId(DungeonMob.class, EntityDataSerializers.INT);

    private int poseFrom, poseTo, poseStart;

    protected DungeonMob(EntityType<? extends DungeonMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_POSE, NONE);
        builder.define(DATA_KIND, 0);
    }

    public int getMobPose() { return this.entityData.get(DATA_POSE); }

    protected void setMobPose(int pose) { if (this.getMobPose() != pose) this.entityData.set(DATA_POSE, pose); }

    /** Something that changes the look: the dungeon of a guard, or a golem that is hot. */
    public int getLook() { return this.entityData.get(DATA_KIND); }

    protected void setLook(int look) { if (this.getLook() != look) this.entityData.set(DATA_KIND, look); }

    public int getPoseFrom() { return this.poseFrom; }

    public float getPoseTime(float partialTick) { return this.tickCount - this.poseStart + partialTick; }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.getMobPose() != this.poseTo) {
            this.poseFrom = this.poseTo;
            this.poseTo = this.getMobPose();
            this.poseStart = this.tickCount;
        }
    }

    protected void turnTo(Vec3 place, float speed) {
        Vec3 way = place.subtract(this.position());
        if (way.horizontalDistanceSqr() < 0.01) return;
        this.setYRot(this.getYRot() + Mth.clamp(Mth.wrapDegrees(Fx.yaw(way) - this.getYRot()), -speed, speed));
        this.yHeadRot = this.getYRot();
        this.yBodyRot = this.getYRot();
    }

    /** The way he looks, without up and down. */
    protected Vec3 front() {
        double yaw = Math.toRadians(this.getYRot());
        return new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
    }
}
