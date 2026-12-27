package com.dungeons.client;

import com.dungeons.Dungeons;
import com.dungeons.entity.DungeonMob;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The model of the bosses and of all mobs with two arms and two legs. They have the same parts, only the shapes are different. */
public class MobModel extends EntityModel<MobState> {
    public enum Kind {
        GUARD(1.0F), BONE_KING(0.9F), FROST_GIANT(0.6F), FORGE_GOLEM(0.6F),
        GRAVE_CRAWLER(1.0F), SOUL_PRIEST(0.5F), SHADE(0.8F), FROST_WITCH(0.6F), SHARD_GOLEM(0.7F), ASH_BOMBER(1.1F), CHAIN_WARDEN(0.7F), LIVING_FLAME(0.9F);

        final ModelLayerLocation layer = new ModelLayerLocation(Dungeons.id(this.name().toLowerCase(java.util.Locale.ROOT)), "main");
        /** How far the arms and legs swing. */
        final float swing;

        Kind(float swing) { this.swing = swing; }
    }

    private final Kind kind;
    private final ModelPart upper, head, rightArm, leftArm, rightLeg, leftLeg, weapon;

    public MobModel(ModelPart root, Kind kind) {
        super(root);
        this.kind = kind;
        this.upper = root.getChild("upper");
        this.head = this.upper.getChild("head");
        this.rightArm = this.upper.getChild("right_arm");
        this.leftArm = this.upper.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.weapon = this.rightArm.hasChild("weapon") ? this.rightArm.getChild("weapon") : null;
    }

    /** right arm x y z, left arm x y z, body x y, head x, weapon x, down */
    private float[] pose(int pose, MobState s) {
        boolean armed = this.weapon != null;
        return switch (pose) {
            case DungeonMob.RAISE -> new float[] {-2.8F, 0.0F, 0.2F, -2.8F, 0.0F, -0.2F, -0.2F, 0.0F, -0.1F, 0.5F, 0.0F};
            case DungeonMob.SLAM -> new float[] {-0.75F, -0.15F, 0.0F, -0.75F, 0.15F, 0.0F, 0.65F, 0.0F, -0.3F, 0.9F, 2.0F};
            case DungeonMob.SWING_BACK -> new float[] {-1.7F, 1.0F, 0.3F, armed ? -1.2F : -2.4F, armed ? 0.7F : -0.4F, armed ? 0.0F : -0.3F, -0.1F, armed ? 0.7F : -0.6F, 0.0F, 0.6F, 0.0F};
            case DungeonMob.SWING -> new float[] {armed ? -1.3F : -0.2F, armed ? -0.9F : 0.0F, 0.0F, armed ? -0.8F : -1.5F, armed ? 0.2F : 0.35F, 0.0F, 0.3F, armed ? -0.8F : 0.7F, -0.1F, 1.3F, 1.0F};
            case DungeonMob.THROW_BACK -> new float[] {-2.7F, 0.3F, 0.3F, -0.9F, 0.0F, -0.2F, -0.2F, 0.5F, 0.1F, 0.0F, 0.0F};
            case DungeonMob.THROW -> new float[] {-1.2F, -0.35F, 0.0F, 0.4F, 0.0F, -0.2F, 0.35F, -0.6F, -0.1F, 0.8F, 1.0F};
            case DungeonMob.CAST -> new float[] {-2.1F, 0.0F, 0.9F, -2.1F, 0.0F, -0.9F, -0.15F, 0.0F, -0.25F, 0.3F, 0.0F};
            case DungeonMob.SPIN -> new float[] {-1.5F, 0.6F, 0.0F, -1.3F, -0.8F, 0.0F, 0.1F, 0.0F, 0.0F, 1.3F, 0.0F};
            case DungeonMob.CHARGE -> new float[] {-1.6F, 0.35F, 0.0F, -1.6F, -0.35F, 0.0F, 0.6F, 0.0F, -0.4F, 0.4F, 1.0F};
            case DungeonMob.STUNNED -> new float[] {-0.5F, 0.0F, 0.25F, -0.5F, 0.0F, -0.25F, 0.55F, Mth.sin(s.ageInTicks * 0.25F) * 0.2F, 0.5F, 0.0F, 3.0F};
            case DungeonMob.BREATH -> new float[] {0.5F, 0.0F, 0.6F, 0.5F, 0.0F, -0.6F, 0.25F, 0.0F, -0.15F, 0.0F, 0.0F};
            case DungeonMob.CROUCH -> new float[] {0.6F, 0.0F, 0.4F, 0.6F, 0.0F, -0.4F, 0.5F, 0.0F, -0.4F, 0.2F, 3.0F};
            case DungeonMob.FLY -> new float[] {-2.9F, 0.0F, 0.35F, -2.9F, 0.0F, -0.35F, -0.25F, 0.0F, 0.2F, 0.2F, 0.0F};
            case DungeonMob.BLOCK -> new float[] {-0.6F, 0.2F, 0.15F, -1.5F, 1.3F, 0.0F, 0.1F, -0.15F, 0.0F, -0.2F, 0.0F};
            default -> {
                float walk = Mth.cos(s.walkAnimationPos * 0.6662F) * 0.9F * s.walkAnimationSpeed * this.kind.swing, breathe = Mth.sin(s.ageInTicks * 0.07F) * 0.04F;
                yield switch (this.kind) {
                    case GUARD -> new float[] {-0.3F + walk * 0.6F, 0.0F, 0.1F, -0.7F, 0.7F, 0.0F, 0.05F, 0.0F, 0.0F, 0.0F, 0.0F};
                    case BONE_KING -> new float[] {-1.0F + breathe, 0.15F, 0.1F, -walk, 0.0F, -0.08F - breathe, 0.05F, 0.0F, 0.0F, 0.0F, 0.0F};
                    case SOUL_PRIEST -> new float[] {-0.9F + breathe, -0.2F, 0.0F, -0.9F - breathe, 0.2F, 0.0F, 0.1F, 0.0F, 0.0F, 0.0F, breathe * 25.0F};
                    case GRAVE_CRAWLER -> new float[] {-0.9F + walk, 0.0F, 0.1F, -0.9F - walk, 0.0F, -0.1F, 0.45F, 0.0F, -0.1F, 0.0F, 0.0F};
                    default -> new float[] {walk, 0.0F, 0.08F + breathe, -walk, 0.0F, -0.08F - breathe, 0.08F, 0.0F, 0.0F, 0.0F, 0.0F};
                };
            }
        };
    }

    @Override
    public void setupAnim(MobState s) {
        super.setupAnim(s);
        boolean fast = s.pose == DungeonMob.SWING || s.pose == DungeonMob.SLAM || s.pose == DungeonMob.THROW;
        float t = Mth.clamp(s.poseTime / (fast ? 3.0F : 8.0F), 0.0F, 1.0F);
        t = fast ? t * t : t * t * (3.0F - 2.0F * t);
        float[] a = this.pose(s.poseFrom, s), b = this.pose(s.pose, s), p = new float[b.length];
        for (int i = 0; i < p.length; i++) p[i] = Mth.lerp(t, a[i], b[i]);
        this.rightArm.setRotation(p[0], p[1], p[2]);
        this.leftArm.setRotation(p[3], p[4], p[5]);
        this.upper.setRotation(p[6], p[7], 0.0F);
        this.head.setRotation(p[8] + s.xRot * Mth.DEG_TO_RAD - p[6] * 0.6F, s.yRot * Mth.DEG_TO_RAD - p[7] * 0.8F, 0.0F);
        if (this.weapon != null) this.weapon.xRot = p[9];
        this.upper.y += p[10];

        float legs = Mth.cos(s.walkAnimationPos * 0.6662F) * 1.2F * s.walkAnimationSpeed * this.kind.swing;
        if (s.pose == DungeonMob.CHARGE) legs = Mth.cos(s.ageInTicks * 0.9F) * 0.9F;
        this.rightLeg.xRot = -legs;
        this.leftLeg.xRot = legs;
        if (s.pose == DungeonMob.FLY) {
            this.rightLeg.xRot = 0.7F;
            this.leftLeg.xRot = 0.4F;
        }
        if (s.pose == DungeonMob.SPIN) this.upper.yRot += s.poseTime * 0.9F;
    }
}
