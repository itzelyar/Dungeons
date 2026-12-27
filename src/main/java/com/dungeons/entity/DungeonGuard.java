package com.dungeons.entity;

import com.dungeons.world.DungeonKind;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** A knight with a shield. From the front you can only hurt him while he swings his sword. From behind always. */
public class DungeonGuard extends DungeonMob {
    private static final int BACK = 14, SWUNG = 18, OPEN = 34;
    private int attack = -1, wait;

    public DungeonGuard(EntityType<? extends DungeonGuard> type, Level level) {
        super(type, level);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36.0).add(Attributes.ARMOR, 10.0).add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.STEP_HEIGHT, 1.0);
    }

    public void setKind(DungeonKind kind) { this.setLook(kind.ordinal()); }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            this.attack = -1;
            this.setMobPose(NONE);
            return;
        }
        if (this.wait > 0) this.wait--;
        double distance = this.distanceTo(target);
        if (this.attack < 0) {
            this.setMobPose(distance < 9.0 ? BLOCK : NONE);
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (distance > 2.0 && this.tickCount % 5 == 0) this.getNavigation().moveTo(target, distance < 9.0 ? 0.95 : 1.2);
            if (distance < 9.0) this.turnTo(target.position(), 14.0F);
            if (distance < 2.7 && this.wait <= 0) this.attack = 0;
            return;
        }
        this.getNavigation().stop();
        this.attack++;
        if (this.attack < BACK) {
            this.setMobPose(SWING_BACK);
            this.turnTo(target.position(), 9.0F);
        } else if (this.attack == BACK) {
            this.setMobPose(SWING);
            Fx.sound(level, this.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
        } else if (this.attack == SWUNG - 2) {
            Vec3 front = this.front();
            for (LivingEntity e : Fx.foes(level, this.position(), 3.0, 2.0)) {
                if (Fx.flat(e.position().subtract(this.position())).dot(front) < 0.2) continue;
                if (Fx.hit(level, e, this.damageSources().mobAttack(this), this.getAttributeValue(Attributes.ATTACK_DAMAGE))) Fx.push(e, front, 0.5, 0.3);
            }
        } else if (this.attack > OPEN) {
            this.attack = -1;
            this.wait = 12;
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Vec3 from = source.getSourcePosition();
        boolean behind = from == null || Fx.flat(from.subtract(this.position())).dot(this.front()) < 0.1;
        if (this.getMobPose() == BLOCK && !behind && !source.is(DamageTypeTags.BYPASSES_SHIELD)) {
            Vec3 c = this.getEyePosition().add(this.front().scale(0.6));
            level.sendParticles(ParticleTypes.CRIT, c.x, c.y - 0.4, c.z, 8, 0.2, 0.3, 0.2, 0.2);
            Fx.sound(level, c, SoundEvents.SHIELD_BLOCK.value(), 1.0F, 0.9F);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Dungeon", this.getLook());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.setLook(in.getIntOr("Dungeon", 0));
    }
}
