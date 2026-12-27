package com.dungeons.client;

import com.dungeons.Dungeons;
import com.dungeons.entity.DungeonMob;
import com.dungeons.entity.Mimic;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** A chest, until it is awake. */
public class MimicModel extends EntityModel<MobState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Dungeons.id("mimic"), "main");
    private final ModelPart upper, lid, teeth, lidTeeth, tongue;

    public MimicModel(ModelPart root) {
        super(root);
        this.upper = root.getChild("upper");
        this.lid = this.upper.getChild("lid");
        this.teeth = this.upper.getChild("teeth");
        this.lidTeeth = this.lid.getChild("lid_teeth");
        this.tongue = this.teeth.getChild("tongue");
    }

    @Override
    public void setupAnim(MobState s) {
        super.setupAnim(s);
        boolean awake = s.look == Mimic.AWAKE;
        this.teeth.visible = this.lidTeeth.visible = awake;
        if (!awake) return;
        float to = open(s.pose, s), from = open(s.poseFrom, s);
        this.lid.xRot = Mth.lerp(Mth.clamp(s.poseTime / 3.0F, 0.0F, 1.0F), from, to);
        this.tongue.xRot = 0.35F + Mth.sin(s.ageInTicks * 0.5F) * 0.15F;
        this.tongue.yRot = Mth.sin(s.ageInTicks * 0.3F) * 0.3F;
        this.upper.zRot = Mth.sin(s.ageInTicks * 0.6F) * 0.06F;
        if (s.pose == DungeonMob.RAISE) this.upper.xRot = -0.25F;
    }

    private static float open(int pose, MobState s) {
        return pose == DungeonMob.RAISE ? -1.2F : pose == DungeonMob.SWING ? -0.15F : -0.65F + Mth.sin(s.ageInTicks * 0.45F) * 0.15F;
    }
}
