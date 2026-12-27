package com.dungeons.item;

import com.dungeons.entity.Fx;
import com.dungeons.entity.Shot;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.List;
import java.util.function.Consumer;

/** The weapons of the three bosses. Each one does something when you hit, and something else when you right-click. */
public class BossWeapon extends Item {
    public enum Kind {
        /** Hits everybody around you. Right-click: throws seven bones. */
        SCYTHE(10.0F, 1.4F, 60, 0xE8E0C0),
        /** Slows down who you hit. Right-click: smashes the ground and freezes everybody around you. */
        HAMMER(14.0F, 0.9F, 140, 0x9FE4FF),
        /** Very fast. Right-click: a wave of fire. */
        GAUNTLET(8.0F, 2.4F, 80, 0xFF8A30);

        final float damage, speed;
        final int cooldown, color;

        Kind(float damage, float speed, int cooldown, int color) {
            this.damage = damage;
            this.speed = speed;
            this.cooldown = cooldown;
            this.color = color;
        }
    }

    private final Kind kind;

    public BossWeapon(Kind kind, Item.Properties properties) {
        // a player without a weapon has 1 damage and 4 attack speed, and netherite adds 4 damage
        super(properties.sword(ToolMaterial.NETHERITE, kind.damage - 1.0F - 4.0F, kind.speed - 4.0F));
        this.kind = kind;
    }

    // ------------------------------------------------------------------ hitting

    private static boolean busy; // the hits of the scythe on the others must not start the same thing again

    public static void registerEvents() {
        LivingHurtEvent.BUS.addListener((Consumer<LivingHurtEvent>) BossWeapon::onHurt);
    }

    private static void onHurt(LivingHurtEvent event) {
        if (busy || !(event.getSource().getEntity() instanceof ServerPlayer player) || event.getSource().getDirectEntity() != player) return;
        if (!(player.getMainHandItem().getItem() instanceof BossWeapon weapon)) return;
        LivingEntity victim = event.getEntity();
        ServerLevel level = player.level();
        Vec3 c = victim.getBoundingBox().getCenter();
        switch (weapon.kind) {
            case SCYTHE -> {
                busy = true;
                try {
                    for (LivingEntity e : foes(level, player, player.position(), 4.0)) {
                        if (e != victim) e.hurtServer(level, level.damageSources().playerAttack(player), event.getAmount() * 0.7F);
                    }
                } finally {
                    busy = false;
                }
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * i / 4.0;
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + Math.cos(a) * 2.4, player.getY() + 1.0, player.getZ() + Math.sin(a) * 2.4, 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
            case HAMMER -> {
                victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 3));
                level.sendParticles(ParticleTypes.SNOWFLAKE, c.x, c.y, c.z, 15, 0.3, 0.5, 0.3, 0.05);
            }
            case GAUNTLET -> {
                victim.igniteForSeconds(3.0F);
                level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 10, 0.3, 0.4, 0.3, 0.04);
            }
        }
    }

    private static List<LivingEntity> foes(ServerLevel level, Player player, Vec3 at, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius, 3.0, radius), e -> e != player && e.isAlive() && !(e instanceof ArmorStand) && !e.isAlliedTo(player)
                && (!(e instanceof Player other) || player.canHarmPlayer(other) && !other.isCreative() && !other.isSpectator()) && Fx.flatDistance(e.position(), at) <= radius + e.getBbWidth() * 0.5);
    }

    // ------------------------------------------------------------------ right-click

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
        if (player instanceof ServerPlayer p) {
            ServerLevel world = p.level();
            switch (this.kind) {
                case SCYTHE -> this.bones(world, p);
                case HAMMER -> this.smash(world, p);
                case GAUNTLET -> this.fire(world, p);
            }
            stack.hurtAndBreak(2, p, hand.asEquipmentSlot());
        }
        player.getCooldowns().addCooldown(stack, player.isCreative() ? 10 : this.kind.cooldown);
        return InteractionResult.SUCCESS;
    }

    private void bones(ServerLevel level, ServerPlayer player) {
        Vec3 from = player.getEyePosition().subtract(0.0, 0.4, 0.0);
        for (int i = -3; i <= 3; i++) Shot.shoot(level, player, Shot.BONE, from, player.getLookAngle().yRot((float) Math.toRadians(i * 9.0)), 1.6F, 9.0);
        Fx.sound(level, from, SoundEvents.WITCH_THROW, 1.2F, 0.7F);
        Fx.sound(level, from, SoundEvents.SKELETON_HURT, 1.0F, 0.7F);
    }

    private void smash(ServerLevel level, ServerPlayer player) {
        Vec3 at = player.position();
        for (LivingEntity e : foes(level, player, at, 6.0)) {
            e.invulnerableTime = 0;
            e.hurtServer(level, level.damageSources().playerAttack(player), 12.0F);
            e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 9));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 2));
            e.setTicksFrozen(Math.max(e.getTicksFrozen(), 220));
        }
        for (double r = 1.0; r <= 6.0; r += 1.0) Fx.ring(level, at, r, ParticleTypes.SNOWFLAKE, (int) (8 + r * 7));
        Fx.ring(level, at, 6.0, Fx.dust(0x9FE4FF, 2.0F), 50);
        Fx.sound(level, at, SoundEvents.GLASS_BREAK, 1.5F, 0.6F);
        Fx.sound(level, at, SoundEvents.ANVIL_LAND, 0.7F, 0.6F);
    }

    /** The wave runs over the floor in front of you and gets wider. */
    private void fire(ServerLevel level, ServerPlayer player) {
        Vec3 look = Fx.flat(player.getLookAngle()), from = player.position();
        for (int i = 1; i <= 9; i++) {
            Vec3 at = from.add(look.scale(i));
            double wide = 0.8 + i * 0.22;
            level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.5, at.z, 14, wide * 0.6, 0.4, wide * 0.6, 0.03);
            level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.3, at.z, 2, wide * 0.5, 0.1, wide * 0.5, 0.0);
            for (LivingEntity e : foes(level, player, at, wide)) {
                if (e.hurtServer(level, level.damageSources().playerAttack(player), 13.0F)) Fx.push(e, look, 1.0, 0.4);
                e.igniteForSeconds(6.0F);
            }
        }
        Fx.sound(level, from, SoundEvents.FIRECHARGE_USE, 1.5F, 0.7F);
        Fx.sound(level, from, SoundEvents.BLAZE_SHOOT, 1.0F, 0.6F);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        String name = "tooltip.dungeons." + this.kind.name().toLowerCase(java.util.Locale.ROOT);
        tooltip.accept(Component.translatable(name + ".hit").withStyle(s -> s.withColor(this.kind.color)));
        tooltip.accept(Component.translatable(name + ".use").withStyle(s -> s.withColor(this.kind.color)));
    }
}
