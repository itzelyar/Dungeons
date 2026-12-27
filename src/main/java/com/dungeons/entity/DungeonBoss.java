package com.dungeons.entity;

import com.dungeons.Config;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * What all three bosses do the same way: the health bar, walking to a player, and one attack after the other.
 * Every attack first shows what will happen (red marks on the floor, or he lifts his arms), so you can always get away.
 * Below half health he is angry: faster, and with an attack more.
 */
public abstract class DungeonBoss extends DungeonMob {
    private final ServerBossEvent bar;
    /** The middle of his room. */
    protected Vec3 home;
    /** 0 = none, the rest is different for every boss. */
    protected int attack, time;
    private int pause = 50, last;
    protected boolean angry;
    /** Things that go on by themselves, like marks on the floor. */
    private final List<Later> later = new ArrayList<>();

    private static final class Later {
        int ticks;
        final Runnable what;

        Later(int ticks, Runnable what) {
            this.ticks = ticks;
            this.what = what;
        }
    }

    protected DungeonBoss(EntityType<? extends DungeonBoss> type, Level level, BossEvent.BossBarColor color) {
        super(type, level);
        this.bar = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), color, BossEvent.BossBarOverlay.NOTCHED_10);
        this.xpReward = 300;
        this.setPersistenceRequired();
    }

    /** Called when the fight starts. More players: more health. */
    public void begin(Vec3 home, int players) {
        this.home = home;
        AttributeInstance max = this.getAttribute(Attributes.MAX_HEALTH);
        if (max != null) max.setBaseValue(max.getBaseValue() * Config.BOSS_HEALTH.get() * (1.0 + Config.BOSS_HEALTH_PER_PLAYER.get() * (players - 1)));
        this.setHealth(this.getMaxHealth());
        this.setMobPose(CAST);
    }

    protected abstract Item weapon();

    /** Which attack is next? */
    protected abstract int choose(ServerLevel level, LivingEntity target, double distance);

    /** One tick of the attack. time = 0, 1, 2... True = it is over. */
    protected abstract boolean attack(ServerLevel level, LivingEntity target, double distance);

    /** Ticks between two attacks. */
    protected int pauseTicks() { return this.angry ? 14 : 26; }

    protected double walkSpeed() { return this.angry ? 1.25 : 1.0; }

    protected double reach() { return 3.0; }

    protected void later(int ticks, Runnable what) { this.later.add(new Later(ticks, what)); }

    /** The attack before this one, so that he doesn't do the same thing all the time. */
    protected int pick(int... attacks) {
        for (int i = 0; i < 6; i++) {
            int a = attacks[this.random.nextInt(attacks.length)];
            if (a != this.last) return a;
        }
        return attacks[0];
    }

    // ------------------------------------------------------------------ every tick

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) this.home = this.position();
        this.updateBar(level);
        double wide = this.getBbWidth() * 0.5 + 0.5; // nobody can stand inside of him
        for (LivingEntity e : Fx.foes(level, this.position(), wide - 0.3, 2.0)) {
            if (Math.abs(e.getY() - this.getY()) > 2.0) continue;
            Vec3 way = Fx.flat(e.position().subtract(this.position()));
            Fx.push(e, way == Vec3.ZERO ? this.front() : way, 0.35, e.getDeltaMovement().y);
        }
        for (Later l : List.copyOf(this.later)) {
            if (--l.ticks > 0) continue;
            this.later.remove(l);
            l.what.run();
        }
        LivingEntity target = this.getTarget();
        if (target == null || !Fx.isFoe(target) || target.distanceTo(this) > 45.0F || this.tickCount % 100 == 0) {
            target = this.findTarget(level);
            this.setTarget(target);
        }
        if (target == null) {
            this.stopAttack();
            this.getNavigation().stop();
            return;
        }
        if (!this.angry && this.getHealth() < this.getMaxHealth() * 0.5F) {
            this.angry = true;
            this.getAngry(level);
        }
        double distance = Fx.flatDistance(this.position(), target.position());
        if (this.attack != 0) {
            if (this.attack(level, target, distance)) this.stopAttack();
            else this.time++;
            return;
        }
        if (this.pause > 0) {
            if (--this.pause == 0) this.setMobPose(NONE);
            if (this.getMobPose() != NONE && this.pause < this.pauseTicks() - 6 && this.last != 0) this.setMobPose(NONE);
        } else {
            this.attack = this.choose(level, target, distance);
            this.last = this.attack;
            this.time = 0;
            this.getNavigation().stop();
            return;
        }
        if (this.last == 0) { // the fight has just begun: he looks at you
            this.turnTo(target.position(), 10.0F);
            return;
        }
        if (distance > this.reach() * 0.7) {
            if (this.tickCount % 5 == 0) this.getNavigation().moveTo(target, this.walkSpeed());
        } else {
            this.getNavigation().stop();
        }
        this.turnTo(target.position(), 12.0F);
    }

    private void stopAttack() {
        if (this.attack == 0) return;
        this.attack = 0;
        this.pause = this.pauseTicks();
        this.setMobPose(NONE);
    }

    protected void getAngry(ServerLevel level) {
        Vec3 c = this.getBoundingBox().getCenter();
        Fx.sound(level, c, SoundEvents.RAVAGER_ROAR, 2.0F, 0.7F);
        level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 4, 0.8, 0.8, 0.8, 0.0);
        for (LivingEntity e : Fx.foes(level, this.position(), 5.0, 4.0)) Fx.push(e, Fx.flat(e.position().subtract(this.position())), 1.1, 0.5);
    }

    private LivingEntity findTarget(ServerLevel level) {
        ServerPlayer best = null;
        for (ServerPlayer p : level.players()) {
            if (Fx.isFoe(p) && p.distanceTo(this) < 40.0F && Math.abs(p.getY() - this.home.y) < 14.0 && (best == null || p.distanceTo(this) < best.distanceTo(this))) best = p;
        }
        return best;
    }

    private void updateBar(ServerLevel level) {
        this.bar.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 10 != 0) return;
        for (ServerPlayer p : level.players()) {
            if (p.distanceTo(this) < 40.0F && Math.abs(p.getY() - this.getY()) < 20.0) this.bar.addPlayer(p);
            else this.bar.removePlayer(p);
        }
    }

    // ------------------------------------------------------------------ marks and hits

    /** A red circle on the floor. After so many ticks, what is said happens there. */
    protected void mark(ServerLevel level, Vec3 at, double radius, int ticks, Runnable then) {
        for (int t = 0; t < ticks; t += 5) {
            this.later(t + 1, () -> {
                Fx.ring(level, at, radius, Fx.dust(0xFF2A1A, 1.5F), (int) (8 + radius * 8));
                Fx.ring(level, at, radius * 0.5, Fx.dust(0xFF7A2A, 1.0F), (int) (4 + radius * 4));
            });
        }
        this.later(ticks, then);
    }

    /** Hits everybody in front of him. wide: 1 = only straight ahead, -1 = all around. */
    protected void sweep(ServerLevel level, double radius, double wide, double damage, double push) {
        Vec3 front = this.front();
        for (LivingEntity e : Fx.foes(level, this.position(), radius, 3.0)) {
            Vec3 way = Fx.flat(e.position().subtract(this.position()));
            if (way.dot(front) < wide) continue;
            if (Fx.hit(level, e, this.damageSources().mobAttack(this), damage)) Fx.push(e, way, push, 0.35);
        }
    }

    protected void hitCircle(ServerLevel level, Vec3 at, double radius, double damage, double push) {
        for (LivingEntity e : Fx.foes(level, at, radius, 2.5)) {
            if (Fx.hit(level, e, this.damageSources().mobAttack(this), damage)) Fx.push(e, Fx.flat(e.position().subtract(at)), push, 0.45);
        }
    }

    /** A wave that runs over the floor in all directions. Jump over it! */
    protected void wave(ServerLevel level, Vec3 at, double reach, double damage, net.minecraft.core.particles.ParticleOptions look) {
        java.util.Set<java.util.UUID> hit = new java.util.HashSet<>();
        int ticks = (int) (reach / 0.6);
        for (int t = 1; t <= ticks; t++) {
            double radius = t * 0.6;
            this.later(t, () -> {
                Fx.ring(level, at, radius, look, (int) (6 + radius * 5));
                for (LivingEntity e : Fx.foes(level, at, radius + 0.6, 3.0)) {
                    if (Fx.flatDistance(e.position(), at) < radius - 0.9 || e.getY() > at.y + 0.35 || !hit.add(e.getUUID())) continue;
                    if (Fx.hit(level, e, this.damageSources().mobAttack(this), damage)) Fx.push(e, Fx.flat(e.position().subtract(at)), 0.7, 0.5);
                }
            });
        }
    }

    /** The place on the floor of his room below somebody. */
    protected Vec3 floor(Vec3 at) { return new Vec3(at.x, this.home.y, at.z); }

    /** Is this inside of his room? */
    protected Vec3 inRoom(Vec3 at) { return new Vec3(Mth.clamp(at.x, this.home.x - 14.0, this.home.x + 14.0), this.home.y, Mth.clamp(at.z, this.home.z - 14.0, this.home.z + 14.0)); }

    // ------------------------------------------------------------------ being hurt

    /** How much of the damage he takes. */
    protected float weakness() { return 1.0F; }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof net.minecraft.world.entity.monster.Monster || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)) return false;
        return super.hurtServer(level, source, Math.min(60.0F, amount * this.weakness())); // no weapon in the world kills him with a few hits
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        ItemEntity drop = new ItemEntity(level, getX(), getY() + 1.0, getZ(), new ItemStack(this.weapon()));
        drop.setUnlimitedLifetime();
        level.addFreshEntity(drop);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bar.removeAllPlayers();
        if (this.level() instanceof ServerLevel level) {
            Vec3 c = this.getBoundingBox().getCenter();
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 2, 0.5, 0.5, 0.5, 0.0);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, c.x, c.y, c.z, 120, 0.8, 1.2, 0.8, 0.5);
            Fx.sound(level, c, SoundEvents.ENDER_DRAGON_DEATH, 0.7F, 1.4F);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bar.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bar.removeAllPlayers();
    }

    @Override
    public boolean removeWhenFarAway(double distance) { return false; }

    @Override
    public boolean isPushable() { return false; }
}
