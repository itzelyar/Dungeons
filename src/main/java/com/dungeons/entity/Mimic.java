package com.dungeons.entity;

import com.dungeons.Dungeons;
import com.dungeons.world.DungeonLoot;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** It looks like a chest. Click on it, or hit it, and it bites. */
public class Mimic extends DungeonMob {
    public static final int CHEST = 0, AWAKE = 1;
    private int wait = 15, bite;

    public Mimic(EntityType<? extends Mimic> type, Level level) {
        super(type, level);
        this.xpReward = 25;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60.0).add(Attributes.ARMOR, 8.0).add(Attributes.ATTACK_DAMAGE, 11.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.STEP_HEIGHT, 1.0);
    }

    public boolean isAwake() { return this.getLook() == AWAKE; }

    private void wake(LivingEntity who) {
        if (this.isAwake() || !(this.level() instanceof ServerLevel level)) return;
        this.setLook(AWAKE);
        this.setTarget(who);
        this.setMobPose(RAISE);
        Fx.sound(level, this.position(), SoundEvents.CHEST_OPEN, 1.2F, 0.6F);
        Fx.sound(level, this.position(), SoundEvents.RAVAGER_ROAR, 0.8F, 1.6F);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 1.2, getZ(), 5, 0.3, 0.2, 0.3, 0.0);
        if (Fx.isFoe(who) && who.distanceTo(this) < 5.0F) Fx.hit(level, who, this.damageSources().mobAttack(this), 6.0);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isAwake()) return super.mobInteract(player, hand);
        this.wake(player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity who) this.wake(who);
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!this.isAwake()) {
            this.setYRot(180.0F);
            this.yBodyRot = this.yHeadRot = 180.0F;
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || !Fx.isFoe(target)) {
            target = level.getNearestPlayer(this, 24.0);
            if (target != null && !Fx.isFoe(target)) target = null;
            this.setTarget(target);
        }
        if (target == null) {
            if (this.tickCount % 100 == 0) { // nobody is here: a chest again
                this.setLook(CHEST);
                this.setMobPose(NONE);
                this.setHealth(this.getMaxHealth());
            }
            return;
        }
        this.turnTo(target.position(), 20.0F);
        if (this.bite > 0) this.bite--;
        this.setMobPose(this.bite > 6 ? SWING : this.onGround() ? NONE : RAISE);
        if (--this.wait <= 0 && this.onGround()) { // it jumps at you
            Vec3 way = Fx.flat(target.position().subtract(this.position()));
            double far = Math.min(6.0, this.distanceTo(target));
            this.setDeltaMovement(way.x * (0.25 + far * 0.13), 0.38, way.z * (0.25 + far * 0.13));
            this.wait = 16;
            Fx.sound(level, this.position(), SoundEvents.CHEST_CLOSE, 0.8F, 1.3F);
        }
        if (this.bite <= 0 && this.distanceTo(target) < 1.9) {
            this.bite = 14;
            Fx.sound(level, this.position(), SoundEvents.EVOKER_FANGS_ATTACK, 1.0F, 1.2F);
            if (Fx.hit(level, target, this.damageSources().mobAttack(this), this.getAttributeValue(Attributes.ATTACK_DAMAGE))) Fx.push(target, this.front(), 0.4, 0.25);
        }
    }

    @Override
    public boolean isPushable() { return this.isAwake(); }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        DungeonLoot.drop(level, "treasure", this.position()); // what was in the chest
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Awake", this.getLook());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.setLook(in.getIntOr("Awake", 0));
    }
}
