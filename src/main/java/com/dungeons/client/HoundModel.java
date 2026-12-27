package com.dungeons.client;

import com.dungeons.Dungeons;
import com.dungeons.entity.DungeonMob;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The Ice Hound, on four legs. */
public class HoundModel extends EntityModel<MobState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Dungeons.id("ice_hound"), "main");
    private final ModelPart upper, head, jaw, tail, frontRight, frontLeft, backRight, backLeft;

    public HoundModel(ModelPart root) {
        super(root);
        this.upper = root.getChild("upper");
        this.head = this.upper.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = this.upper.getChild("tail");
        this.frontRight = this.upper.getChild("front_right");
        this.frontLeft = this.upper.getChild("front_left");
        this.backRight = this.upper.getChild("back_right");
        this.backLeft = this.upper.getChild("back_left");
    }

    @Override
    public void setupAnim(MobState s) {
        super.setupAnim(s);
        float walk = Mth.cos(s.walkAnimationPos * 0.6F) * 1.1F * s.walkAnimationSpeed, t = Mth.clamp(s.poseTime / 5.0F, 0.0F, 1.0F);
        this.frontRight.xRot = this.backLeft.xRot = walk;
        this.frontLeft.xRot = this.backRight.xRot = -walk;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
        this.head.yRot = Mth.clamp(s.yRot, -50.0F, 50.0F) * Mth.DEG_TO_RAD;
        this.jaw.xRot = 0.12F + Mth.sin(s.ageInTicks * 0.3F) * 0.06F;
        this.tail.yRot = Mth.sin(s.ageInTicks * 0.2F) * 0.3F;
        if (s.pose == DungeonMob.CROUCH) {
            this.upper.y += 3.0F * t;
            this.upper.xRot = 0.15F * t;
            this.frontRight.xRot = this.frontLeft.xRot = -0.9F * t;
            this.backRight.xRot = this.backLeft.xRot = 0.6F * t;
        } else if (s.pose == DungeonMob.FLY) {
            this.upper.xRot = -0.3F * t;
            this.jaw.xRot = 0.8F * t;
            this.frontRight.xRot = this.frontLeft.xRot = -1.2F * t;
            this.backRight.xRot = this.backLeft.xRot = 1.1F * t;
        }
    }
}
