package com.dungeons.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Lava Forge. Runs away from you and throws bombs. They lie on the floor for a moment before they explode. */
public class AshBomber extends RoomMob {
    private static final int BOMBS = 1;

    public AshBomber(EntityType<? extends AshBomber> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() { return attributes(38.0, 4.0, 0.32); }

    @Override
    protected int pauseTicks() { return 36; }

    @Override
    protected void walk(ServerLevel level, LivingEntity target, double distance) { this.keepAway(target, distance, 5.5, 10.0); }

    @Override
    protected int choose(ServerLevel level, LivingEntity target, double distance) { return BOMBS; }

    @Override
    protected boolean attack(ServerLevel level, LivingEntity target, double distance) {
        this.turnTo(target.position(), 16.0F);
        int t = this.time % 13;
        if (t == 0) this.setMobPose(THROW_BACK);
        if (t == 8) {
            this.setMobPose(THROW);
            Vec3 from = this.position().add(0.0, 1.9, 0.0);
            // the first one flies to you, the others next to you
            double side = this.time < 13 ? 0.0 : 2.4;
            Vec3 to = target.position().add((this.random.nextDouble() - 0.5) * 2.0 * side, 0.2, (this.random.nextDouble() - 0.5) * 2.0 * side);
            Vec3 way = to.subtract(from);
            double ticks = Math.max(8.0, way.horizontalDistance() / 0.65);
            Vec3 v = new Vec3(way.x / ticks, way.y / ticks + 0.025 * ticks, way.z / ticks);
            Shot.shoot(level, this, Shot.BOMB, from, v, (float) v.length(), 14.0 * this.power);
            Fx.sound(level, from, SoundEvents.TNT_PRIMED, 1.0F, 1.2F);
        }
        return this.time >= 38;
    }
}
