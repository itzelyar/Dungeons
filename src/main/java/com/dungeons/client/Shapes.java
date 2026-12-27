package com.dungeons.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shapes of all mobs. The textures have two pixels for every pixel here. */
final class Shapes {
    private Shapes() {}

    /** guard */
    public static LayerDefinition guard() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                .texOffs(64, 28).addBox(-5.0F, -12.0F, -3.0F, 10.0F, 7.0F, 6.0F)
                .texOffs(14, 56).addBox(-4.0F, -1.0F, -2.5F, 8.0F, 2.0F, 5.0F)
                .texOffs(0, 56).addBox(-3.0F, 1.0F, -2.6F, 6.0F, 7.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(60, 56).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 4.0F, 1.0F)
                .texOffs(20, 44).addBox(-1.0F, -11.0F, -3.0F, 2.0F, 3.0F, 8.0F), PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition right_arm = upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(40, 44).addBox(-4.0F, -4.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(88, 44).addBox(-3.5F, 6.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offset(-5.0F, -10.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 28).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(64, 44).addBox(-2.0F, -4.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(108, 44).addBox(-1.5F, 6.0F, -2.5F, 5.0F, 4.0F, 5.0F)
                .texOffs(0, 0).addBox(2.0F, 1.0F, -8.0F, 2.0F, 12.0F, 16.0F), PartPose.offset(5.0F, -10.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 28).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(96, 28).addBox(-2.5F, 5.0F, -2.5F, 5.0F, 7.0F, 5.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(48, 28).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F)
                .texOffs(0, 44).addBox(-2.5F, 5.0F, -2.5F, 5.0F, 7.0F, 5.0F), PartPose.offset(2.0F, 12.0F, 0.0F));
        right_arm.addOrReplaceChild("weapon", CubeListBuilder.create()
                .texOffs(40, 56).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 6.0F)
                .texOffs(54, 56).addBox(-1.0F, -3.0F, -4.0F, 2.0F, 6.0F, 1.0F)
                .texOffs(36, 0).addBox(-0.5F, -1.5F, -19.0F, 1.0F, 3.0F, 15.0F), PartPose.offset(-1.0F, 9.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** bone_king */
    public static LayerDefinition bone_king() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(120, 0).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 14.0F, 2.0F)
                .texOffs(6, 68).addBox(-4.5F, -13.0F, -2.5F, 9.0F, 1.0F, 5.0F)
                .texOffs(34, 68).addBox(-4.1F, -10.4F, -2.5F, 8.0F, 1.0F, 5.0F)
                .texOffs(60, 68).addBox(-3.7F, -7.8F, -2.5F, 7.0F, 1.0F, 5.0F)
                .texOffs(84, 68).addBox(-3.3F, -5.2F, -2.5F, 6.0F, 1.0F, 5.0F)
                .texOffs(88, 60).addBox(-4.0F, -1.0F, -2.0F, 8.0F, 3.0F, 4.0F)
                .texOffs(0, 50).addBox(-4.0F, 2.0F, -2.5F, 8.0F, 9.0F, 1.0F)
                .texOffs(66, 35).addBox(-4.0F, 2.0F, 1.5F, 8.0F, 10.0F, 1.0F)
                .texOffs(70, 0).addBox(-6.0F, -14.0F, 2.6F, 12.0F, 24.0F, 1.0F)
                .texOffs(18, 50).addBox(-7.0F, -15.0F, -3.0F, 14.0F, 3.0F, 7.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 7.0F, 8.0F)
                .texOffs(0, 60).addBox(-3.0F, -2.0F, -4.0F, 6.0F, 2.0F, 6.0F)
                .texOffs(84, 35).addBox(-4.5F, -10.0F, -4.5F, 9.0F, 2.0F, 9.0F)
                .texOffs(22, 75).addBox(-4.5F, -13.0F, -4.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(26, 75).addBox(3.5F, -13.0F, -4.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(106, 68).addBox(-0.5F, -15.0F, -4.5F, 1.0F, 5.0F, 1.0F)
                .texOffs(30, 75).addBox(-4.5F, -13.0F, 3.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(34, 75).addBox(3.5F, -13.0F, 3.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(14, 75).addBox(-4.5F, -14.0F, -0.5F, 1.0F, 4.0F, 1.0F)
                .texOffs(18, 75).addBox(3.5F, -14.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offset(0.0F, -14.0F, 0.0F));
        PartDefinition right_arm = upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, -2.0F, -1.5F, 3.0F, 14.0F, 3.0F)
                .texOffs(60, 50).addBox(-4.0F, -4.0F, -3.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(24, 60).addBox(-2.5F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offset(-6.0F, -12.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.0F, -2.0F, -1.5F, 3.0F, 14.0F, 3.0F)
                .texOffs(84, 50).addBox(-2.0F, -4.0F, -3.0F, 6.0F, 4.0F, 6.0F)
                .texOffs(40, 60).addBox(-1.5F, 5.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offset(6.0F, -12.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 35).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F)
                .texOffs(56, 60).addBox(-2.0F, 4.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(110, 68).addBox(-1.5F, 8.0F, -3.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(-2.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(44, 35).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F)
                .texOffs(72, 60).addBox(-2.0F, 4.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(0, 75).addBox(-1.5F, 8.0F, -3.0F, 3.0F, 2.0F, 4.0F), PartPose.offset(2.0F, 14.0F, 0.0F));
        PartDefinition weapon = right_arm.addOrReplaceChild("weapon", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -0.5F, -22.0F, 1.0F, 1.0F, 34.0F)
                .texOffs(112, 60).addBox(-1.0F, -1.5F, -24.0F, 2.0F, 3.0F, 4.0F), PartPose.offset(-0.5F, 11.0F, 0.0F));
        PartDefinition blade1 = weapon.addOrReplaceChild("blade1", CubeListBuilder.create()
                .texOffs(56, 35).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 9.0F, 4.0F), PartPose.offset(0.0F, 1.0F, -22.5F));
        PartDefinition blade2 = blade1.addOrReplaceChild("blade2", CubeListBuilder.create()
                .texOffs(108, 50).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 9.0F, -2.0F, 0.4F, 0.0F, 0.0F));
        blade2.addOrReplaceChild("blade3", CubeListBuilder.create()
                .texOffs(0, 68).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.45F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** frost_giant */
    public static LayerDefinition frost_giant() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -18.0F, -5.0F, 16.0F, 12.0F, 11.0F)
                .texOffs(32, 42).addBox(-6.0F, -6.0F, -4.0F, 12.0F, 7.0F, 8.0F)
                .texOffs(0, 72).addBox(-6.5F, -1.0F, -4.5F, 13.0F, 3.0F, 9.0F)
                .texOffs(84, 84).addBox(-4.0F, 2.0F, -5.0F, 8.0F, 6.0F, 1.0F)
                .texOffs(66, 84).addBox(-4.0F, -15.0F, -6.0F, 8.0F, 7.0F, 1.0F)
                .texOffs(0, 84).addBox(-6.0F, -20.0F, 4.0F, 3.0F, 7.0F, 3.0F)
                .texOffs(44, 72).addBox(-1.0F, -22.0F, 4.0F, 3.0F, 9.0F, 3.0F)
                .texOffs(12, 84).addBox(4.0F, -20.0F, 4.0F, 3.0F, 7.0F, 3.0F)
                .texOffs(24, 84).addBox(-4.0F, -14.0F, 4.0F, 3.0F, 6.0F, 3.0F)
                .texOffs(36, 84).addBox(2.0F, -14.0F, 4.0F, 3.0F, 6.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-4.0F, -7.0F, -8.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(48, 84).addBox(-3.0F, -1.0F, -9.0F, 6.0F, 6.0F, 3.0F), PartPose.offset(0.0F, -18.0F, 0.0F));
        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-6.0F, -3.0F, -3.5F, 7.0F, 12.0F, 7.0F)
                .texOffs(56, 23).addBox(-6.5F, 9.0F, -4.0F, 8.0F, 9.0F, 8.0F)
                .texOffs(72, 42).addBox(-7.0F, 18.0F, -4.5F, 9.0F, 5.0F, 9.0F)
                .texOffs(56, 72).addBox(-7.0F, -5.0F, -4.0F, 8.0F, 4.0F, 8.0F), PartPose.offset(-11.0F, -16.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-1.0F, -3.0F, -3.5F, 7.0F, 12.0F, 7.0F)
                .texOffs(88, 23).addBox(-1.5F, 9.0F, -4.0F, 8.0F, 9.0F, 8.0F)
                .texOffs(0, 58).addBox(-2.0F, 18.0F, -4.5F, 9.0F, 5.0F, 9.0F)
                .texOffs(88, 72).addBox(-1.0F, -5.0F, -4.0F, 8.0F, 4.0F, 8.0F), PartPose.offset(11.0F, -16.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 12.0F, 7.0F)
                .texOffs(36, 58).addBox(-4.0F, 8.0F, -4.5F, 8.0F, 4.0F, 9.0F), PartPose.offset(-4.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(28, 23).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 12.0F, 7.0F)
                .texOffs(70, 58).addBox(-4.0F, 8.0F, -4.5F, 8.0F, 4.0F, 9.0F), PartPose.offset(4.0F, 12.0F, 0.0F));
        PartDefinition horn_r = head.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(102, 84).addBox(-5.0F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-4.0F, -5.0F, -4.0F, 0.0F, 0.0F, -0.5F));
        horn_r.addOrReplaceChild("horn_r2", CubeListBuilder.create()
                .texOffs(16, 94).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F));
        PartDefinition horn_l = head.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(0, 94).addBox(0.0F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(4.0F, -5.0F, -4.0F, 0.0F, 0.0F, 0.5F));
        horn_l.addOrReplaceChild("horn_l2", CubeListBuilder.create()
                .texOffs(32, 94).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** forge_golem */
    public static LayerDefinition forge_golem() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-9.0F, -14.0F, -6.0F, 18.0F, 12.0F, 12.0F)
                .texOffs(48, 44).addBox(-7.0F, -2.0F, -5.0F, 14.0F, 4.0F, 10.0F)
                .texOffs(32, 60).addBox(-10.0F, -15.0F, -5.0F, 20.0F, 3.0F, 10.0F)
                .texOffs(30, 74).addBox(-7.0F, -23.0F, 2.0F, 4.0F, 8.0F, 4.0F)
                .texOffs(46, 74).addBox(3.0F, -21.0F, 2.0F, 4.0F, 6.0F, 4.0F)
                .texOffs(88, 74).addBox(-6.0F, -24.0F, 3.0F, 2.0F, 1.0F, 2.0F)
                .texOffs(96, 74).addBox(4.0F, -22.0F, 3.0F, 2.0F, 1.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(84, 24).addBox(-4.0F, -7.0F, -7.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(62, 74).addBox(-5.0F, -2.0F, -8.0F, 10.0F, 4.0F, 3.0F), PartPose.offset(0.0F, -14.0F, 0.0F));
        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(36, 24).addBox(-6.0F, -3.0F, -3.0F, 6.0F, 11.0F, 6.0F)
                .texOffs(96, 44).addBox(-8.0F, -6.0F, -4.0F, 8.0F, 6.0F, 8.0F)
                .texOffs(60, 0).addBox(-7.5F, 8.0F, -4.5F, 9.0F, 11.0F, 9.0F), PartPose.offset(-11.0F, -12.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(60, 24).addBox(0.0F, -3.0F, -3.0F, 6.0F, 11.0F, 6.0F)
                .texOffs(0, 60).addBox(0.0F, -6.0F, -4.0F, 8.0F, 6.0F, 8.0F)
                .texOffs(0, 24).addBox(-1.5F, 8.0F, -4.5F, 9.0F, 11.0F, 9.0F), PartPose.offset(11.0F, -12.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 44).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(92, 60).addBox(-3.5F, 5.0F, -4.0F, 7.0F, 5.0F, 8.0F), PartPose.offset(-4.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(24, 44).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(0, 74).addBox(-3.5F, 5.0F, -4.0F, 7.0F, 5.0F, 8.0F), PartPose.offset(4.0F, 14.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** mimic */
    public static LayerDefinition mimic() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -6.0F, -7.0F, 14.0F, 10.0F, 14.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        PartDefinition lid = upper.addOrReplaceChild("lid", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-7.0F, -5.0F, -14.0F, 14.0F, 5.0F, 14.0F)
                .texOffs(0, 37).addBox(-1.0F, -2.0F, -15.0F, 2.0F, 4.0F, 1.0F), PartPose.offset(0.0F, -6.0F, 7.0F));
        PartDefinition teeth = upper.addOrReplaceChild("teeth", CubeListBuilder.create()
                .texOffs(50, 37).addBox(-6.0F, -2.0F, -7.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(30, 37).addBox(-3.4F, -3.0F, -7.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(54, 37).addBox(-0.8F, -2.0F, -7.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(34, 37).addBox(1.8F, -3.0F, -7.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(58, 37).addBox(4.4F, -2.0F, -7.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(62, 37).addBox(-7.0F, -2.0F, -4.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(66, 37).addBox(6.0F, -2.0F, -4.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(70, 37).addBox(-7.0F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(74, 37).addBox(6.0F, -2.0F, -1.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(78, 37).addBox(-7.0F, -2.0F, 2.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(82, 37).addBox(6.0F, -2.0F, 2.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(0, 24).addBox(-6.0F, -0.1F, -6.0F, 12.0F, 1.0F, 12.0F), PartPose.offset(0.0F, -6.0F, 0.0F));
        lid.addOrReplaceChild("lid_teeth", CubeListBuilder.create()
                .texOffs(38, 37).addBox(-5.0F, 0.0F, -7.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(86, 37).addBox(-2.4F, 0.0F, -7.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(42, 37).addBox(0.2F, 0.0F, -7.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(90, 37).addBox(2.8F, 0.0F, -7.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(46, 37).addBox(5.4F, 0.0F, -7.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(48, 24).addBox(-6.0F, -0.9F, -6.0F, 12.0F, 1.0F, 12.0F)
                .texOffs(6, 37).addBox(-5.0F, -0.5F, -4.0F, 3.0F, 2.0F, 3.0F)
                .texOffs(18, 37).addBox(2.0F, -0.5F, -4.0F, 3.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 0.0F, -7.0F));
        teeth.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(96, 24).addBox(-2.0F, 0.0F, -10.0F, 4.0F, 1.0F, 10.0F), PartPose.offset(0.0F, -1.0F, -2.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** shot_bone */
    public static LayerDefinition shot_bone() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("main", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 8.0F)
                .texOffs(20, 0).addBox(-2.0F, -1.0F, -6.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(28, 0).addBox(0.0F, -1.0F, -6.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(36, 0).addBox(-2.0F, -1.0F, 4.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(44, 0).addBox(0.0F, -1.0F, 4.0F, 2.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 16);
    }

    /** shot_ice */
    public static LayerDefinition shot_ice() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition main = root.addOrReplaceChild("main", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        main.addOrReplaceChild("b", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7F, 0.6F, 0.4F));
        main.addOrReplaceChild("c", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 22.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5F, 0.9F, 1.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** shot_fire */
    public static LayerDefinition shot_fire() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition main = root.addOrReplaceChild("main", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        main.addOrReplaceChild("b", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-3.5F, -3.5F, -3.5F, 7.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.8F, 0.6F, 0.4F));
        return LayerDefinition.create(mesh, 64, 16);
    }

    /** grave_crawler */
    public static LayerDefinition grave_crawler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 11.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, -11.0F, -2.5F, 8.0F, 11.0F, 5.0F)
                .texOffs(0, 18).addBox(-4.5F, -6.0F, -3.0F, 9.0F, 7.0F, 6.0F)
                .texOffs(56, 31).addBox(-0.5F, -10.0F, 2.5F, 1.0F, 2.0F, 2.0F)
                .texOffs(62, 31).addBox(-0.5F, -7.0F, 2.5F, 1.0F, 2.0F, 2.0F)
                .texOffs(68, 31).addBox(-0.5F, -4.0F, 2.5F, 1.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-3.5F, -6.0F, -5.0F, 7.0F, 7.0F, 7.0F)
                .texOffs(0, 31).addBox(-2.5F, 0.0F, -5.5F, 5.0F, 2.0F, 5.0F), PartPose.offset(0.0F, -10.0F, 0.0F));
        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 14.0F, 4.0F)
                .texOffs(70, 18).addBox(-3.5F, 8.0F, -2.5F, 5.0F, 4.0F, 5.0F)
                .texOffs(20, 31).addBox(-3.5F, 12.0F, -2.5F, 1.0F, 5.0F, 2.0F)
                .texOffs(26, 31).addBox(-1.5F, 12.0F, -2.5F, 1.0F, 5.0F, 2.0F)
                .texOffs(32, 31).addBox(0.5F, 12.0F, -2.5F, 1.0F, 5.0F, 2.0F), PartPose.offset(-5.0F, -8.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 14.0F, 4.0F)
                .texOffs(90, 18).addBox(-1.5F, 8.0F, -2.5F, 5.0F, 4.0F, 5.0F)
                .texOffs(38, 31).addBox(2.5F, 12.0F, -2.5F, 1.0F, 5.0F, 2.0F)
                .texOffs(44, 31).addBox(0.5F, 12.0F, -2.5F, 1.0F, 5.0F, 2.0F)
                .texOffs(50, 31).addBox(-1.5F, 12.0F, -2.5F, 1.0F, 5.0F, 2.0F), PartPose.offset(5.0F, -8.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
                .texOffs(30, 18).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offset(-2.5F, 11.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F)
                .texOffs(50, 18).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offset(2.5F, 11.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** soul_priest */
    public static LayerDefinition soul_priest() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -14.0F, -2.5F, 8.0F, 14.0F, 5.0F)
                .texOffs(26, 0).addBox(-5.0F, -2.0F, -3.5F, 10.0F, 12.0F, 7.0F)
                .texOffs(60, 0).addBox(-1.0F, -13.0F, -3.2F, 2.0F, 18.0F, 1.0F)
                .texOffs(0, 34).addBox(-6.0F, -15.0F, -3.0F, 12.0F, 3.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F)
                .texOffs(66, 0).addBox(-4.5F, -9.5F, -3.8F, 9.0F, 10.0F, 9.0F)
                .texOffs(52, 34).addBox(-1.0F, -15.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(60, 34).addBox(-3.0F, -12.0F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offset(0.0F, -14.0F, 0.0F));
        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(28, 19).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F)
                .texOffs(60, 19).addBox(-3.5F, 6.0F, -3.0F, 5.0F, 5.0F, 6.0F)
                .texOffs(36, 34).addBox(-2.0F, 10.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(-5.0F, -12.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(44, 19).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F)
                .texOffs(82, 19).addBox(-1.5F, 6.0F, -3.0F, 5.0F, 5.0F, 6.0F)
                .texOffs(44, 34).addBox(0.0F, 10.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(5.0F, -12.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** shade */
    public static LayerDefinition shade() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 13.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-3.5F, -13.0F, -2.0F, 7.0F, 13.0F, 4.0F)
                .texOffs(0, 0).addBox(-4.5F, -14.0F, 2.0F, 9.0F, 22.0F, 1.0F)
                .texOffs(0, 38).addBox(-4.0F, -2.0F, -2.5F, 8.0F, 8.0F, 5.0F)
                .texOffs(96, 38).addBox(-1.0F, -9.0F, -2.6F, 2.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F)
                .texOffs(20, 0).addBox(-4.5F, -9.0F, -3.5F, 9.0F, 9.0F, 9.0F)
                .texOffs(66, 38).addBox(-2.0F, -11.0F, 2.0F, 4.0F, 3.0F, 5.0F), PartPose.offset(0.0F, -13.0F, 0.0F));
        PartDefinition right_arm = upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-2.0F, -2.0F, -1.5F, 3.0F, 13.0F, 3.0F)
                .texOffs(26, 38).addBox(-3.0F, -3.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offset(-4.5F, -11.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-1.0F, -2.0F, -1.5F, 3.0F, 13.0F, 3.0F)
                .texOffs(46, 38).addBox(-2.0F, -3.0F, -2.5F, 5.0F, 4.0F, 5.0F)
                .texOffs(54, 23).addBox(-0.5F, 10.0F, -12.0F, 1.0F, 2.0F, 12.0F), PartPose.offset(4.5F, -11.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(80, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offset(-2.0F, 13.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(92, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offset(2.0F, 13.0F, 0.0F));
        right_arm.addOrReplaceChild("weapon", CubeListBuilder.create()
                .texOffs(84, 38).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 5.0F)
                .texOffs(28, 23).addBox(-0.5F, -1.5F, -14.0F, 1.0F, 3.0F, 12.0F), PartPose.offset(-0.5F, 11.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** ice_hound */
    public static LayerDefinition ice_hound() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -5.0F, -8.0F, 7.0F, 8.0F, 8.0F)
                .texOffs(30, 0).addBox(-3.0F, -4.0F, 0.0F, 6.0F, 6.0F, 8.0F)
                .texOffs(0, 40).addBox(-4.0F, -6.0F, -7.0F, 8.0F, 3.0F, 5.0F)
                .texOffs(26, 40).addBox(-1.0F, -10.0F, -7.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(34, 28).addBox(-1.0F, -11.0F, -3.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(34, 40).addBox(-1.0F, -10.0F, 1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(42, 40).addBox(-1.0F, -9.0F, 5.0F, 2.0F, 5.0F, 2.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(50, 40).addBox(-1.5F, -1.0F, -9.0F, 3.0F, 3.0F, 4.0F)
                .texOffs(32, 48).addBox(-3.0F, -8.0F, -1.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(38, 48).addBox(2.0F, -8.0F, -1.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(42, 55).addBox(-1.5F, 2.0F, -9.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(46, 55).addBox(0.5F, 2.0F, -9.0F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, -3.0F, -8.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-1.5F, 0.0F, -6.5F, 3.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 2.0F, -2.0F));
        upper.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(12, 28).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 9.0F)
                .texOffs(18, 48).addBox(-1.5F, -0.5F, 7.0F, 3.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 8.0F, 0.5F, 0.0F, 0.0F));
        upper.addOrReplaceChild("front_right", CubeListBuilder.create()
                .texOffs(24, 16).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(44, 48).addBox(-1.5F, 6.0F, -2.5F, 3.0F, 2.0F, 4.0F), PartPose.offset(-2.5F, 2.0F, -6.0F));
        upper.addOrReplaceChild("front_left", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(0, 55).addBox(-1.5F, 6.0F, -2.5F, 3.0F, 2.0F, 4.0F), PartPose.offset(2.5F, 2.0F, -6.0F));
        upper.addOrReplaceChild("back_right", CubeListBuilder.create()
                .texOffs(48, 16).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(14, 55).addBox(-1.5F, 6.0F, -2.5F, 3.0F, 2.0F, 4.0F), PartPose.offset(-2.5F, 2.0F, 6.0F));
        upper.addOrReplaceChild("back_left", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(28, 55).addBox(-1.5F, 6.0F, -2.5F, 3.0F, 2.0F, 4.0F), PartPose.offset(2.5F, 2.0F, 6.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** frost_witch */
    public static LayerDefinition frost_witch() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-3.5F, -12.0F, -2.0F, 7.0F, 12.0F, 4.0F)
                .texOffs(76, 0).addBox(-5.0F, -1.0F, -3.5F, 10.0F, 12.0F, 7.0F)
                .texOffs(54, 39).addBox(-4.0F, -3.0F, -2.5F, 8.0F, 2.0F, 5.0F)
                .texOffs(0, 50).addBox(-1.0F, -10.0F, -2.6F, 2.0F, 2.0F, 1.0F)
                .texOffs(22, 39).addBox(-5.0F, -12.5F, -2.8F, 10.0F, 3.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(22, 23).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F)
                .texOffs(46, 0).addBox(-4.0F, -8.5F, -2.5F, 8.0F, 14.0F, 7.0F)
                .texOffs(102, 39).addBox(-4.0F, -12.0F, -3.8F, 1.0F, 4.0F, 1.0F)
                .texOffs(80, 39).addBox(-2.0F, -14.0F, -3.8F, 1.0F, 6.0F, 1.0F)
                .texOffs(18, 39).addBox(-0.5F, -17.0F, -3.8F, 1.0F, 9.0F, 1.0F)
                .texOffs(84, 39).addBox(1.0F, -14.0F, -3.8F, 1.0F, 6.0F, 1.0F)
                .texOffs(106, 39).addBox(3.0F, -12.0F, -3.8F, 1.0F, 4.0F, 1.0F), PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition right_arm = upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(74, 23).addBox(-2.0F, -2.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                .texOffs(86, 23).addBox(-2.5F, 5.0F, -2.5F, 4.0F, 6.0F, 5.0F)
                .texOffs(110, 39).addBox(-1.5F, 10.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(-4.5F, -10.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(104, 23).addBox(-1.0F, -2.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                .texOffs(0, 39).addBox(-1.5F, 5.0F, -2.5F, 4.0F, 6.0F, 5.0F)
                .texOffs(118, 39).addBox(-0.5F, 10.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(4.5F, -10.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(50, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(62, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offset(2.0F, 12.0F, 0.0F));
        right_arm.addOrReplaceChild("staff", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -0.5F, -12.0F, 1.0F, 1.0F, 22.0F)
                .texOffs(88, 39).addBox(-1.5F, -1.5F, -16.0F, 3.0F, 3.0F, 4.0F), PartPose.offset(-0.5F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** shard_golem */
    public static LayerDefinition shard_golem() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 15.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -12.0F, -4.0F, 12.0F, 11.0F, 8.0F)
                .texOffs(84, 19).addBox(-4.0F, -3.0F, -3.0F, 8.0F, 4.0F, 6.0F)
                .texOffs(56, 33).addBox(-2.0F, -9.0F, -4.6F, 4.0F, 4.0F, 1.0F)
                .texOffs(0, 33).addBox(-5.0F, -17.0F, 1.0F, 3.0F, 6.0F, 3.0F)
                .texOffs(112, 19).addBox(2.0F, -18.0F, 1.0F, 3.0F, 7.0F, 3.0F)
                .texOffs(36, 33).addBox(-1.0F, -15.0F, 1.0F, 3.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(60, 19).addBox(-3.0F, -5.0F, -6.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(48, 33).addBox(-1.0F, -9.0F, -4.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(0.0F, -12.0F, 0.0F));
        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-4.0F, -3.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(40, 0).addBox(-5.0F, 5.0F, -3.5F, 7.0F, 9.0F, 7.0F)
                .texOffs(12, 33).addBox(-6.0F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offset(-8.0F, -10.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-1.0F, -3.0F, -2.5F, 5.0F, 9.0F, 5.0F)
                .texOffs(68, 0).addBox(-2.0F, 5.0F, -3.5F, 7.0F, 9.0F, 7.0F)
                .texOffs(24, 33).addBox(3.0F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offset(8.0F, -10.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(20, 19).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F), PartPose.offset(-3.5F, 15.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(40, 19).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F), PartPose.offset(3.5F, 15.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** ash_bomber */
    public static LayerDefinition ash_bomber() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-3.5F, -9.0F, -2.5F, 7.0F, 9.0F, 5.0F)
                .texOffs(48, 15).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 4.0F, 6.0F)
                .texOffs(58, 0).addBox(-4.0F, -10.0F, 2.5F, 8.0F, 9.0F, 5.0F)
                .texOffs(36, 27).addBox(-3.0F, -12.0F, 3.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(48, 27).addBox(1.0F, -12.0F, 4.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(88, 27).addBox(-2.0F, -13.0F, 4.0F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -7.0F, -4.0F, 9.0F, 7.0F, 8.0F)
                .texOffs(84, 0).addBox(-5.0F, -8.0F, -4.5F, 10.0F, 3.0F, 9.0F)
                .texOffs(60, 27).addBox(-8.0F, -6.0F, -1.0F, 4.0F, 3.0F, 1.0F)
                .texOffs(70, 27).addBox(4.0F, -6.0F, -1.0F, 4.0F, 3.0F, 1.0F)
                .texOffs(80, 27).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 2.0F, 2.0F), PartPose.offset(0.0F, -8.0F, 0.0F));
        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-2.0F, -2.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(76, 15).addBox(-2.5F, 4.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(92, 15).addBox(-2.5F, 7.0F, -2.5F, 4.0F, 4.0F, 4.0F)
                .texOffs(92, 27).addBox(-1.0F, 7.0F, -3.5F, 1.0F, 1.0F, 1.0F), PartPose.offset(-4.5F, -6.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(12, 15).addBox(-1.0F, -2.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(108, 15).addBox(-1.5F, 4.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offset(4.5F, -6.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(24, 15).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                .texOffs(0, 27).addBox(-2.0F, 5.0F, -3.0F, 4.0F, 3.0F, 5.0F), PartPose.offset(-2.0F, 8.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(36, 15).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                .texOffs(18, 27).addBox(-2.0F, 5.0F, -3.0F, 4.0F, 3.0F, 5.0F), PartPose.offset(2.0F, 8.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** chain_warden */
    public static LayerDefinition chain_warden() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 13.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -15.0F, -4.0F, 12.0F, 13.0F, 8.0F)
                .texOffs(0, 37).addBox(-6.5F, -3.0F, -4.5F, 13.0F, 4.0F, 9.0F)
                .texOffs(0, 50).addBox(-5.0F, 1.0F, -4.6F, 10.0F, 8.0F, 1.0F)
                .texOffs(44, 37).addBox(-6.5F, -14.0F, -4.4F, 3.0F, 12.0F, 1.0F)
                .texOffs(52, 37).addBox(3.5F, -14.0F, -4.4F, 3.0F, 12.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-4.0F, -8.0F, -4.5F, 8.0F, 9.0F, 8.0F)
                .texOffs(94, 50).addBox(-6.0F, -9.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(102, 50).addBox(4.0F, -9.0F, -1.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(66, 50).addBox(-7.0F, -12.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(74, 50).addBox(5.0F, -12.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(0.0F, -15.0F, 0.0F));
        PartDefinition right_arm = upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-4.0F, -3.0F, -2.5F, 5.0F, 15.0F, 5.0F)
                .texOffs(40, 21).addBox(-5.5F, -5.0F, -4.0F, 8.0F, 6.0F, 8.0F)
                .texOffs(60, 37).addBox(-4.5F, 6.0F, -3.0F, 6.0F, 4.0F, 6.0F), PartPose.offset(-7.0F, -13.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-1.0F, -3.0F, -2.5F, 5.0F, 15.0F, 5.0F)
                .texOffs(72, 21).addBox(-2.5F, -5.0F, -4.0F, 8.0F, 6.0F, 8.0F)
                .texOffs(84, 37).addBox(-1.5F, 6.0F, -3.0F, 6.0F, 4.0F, 6.0F), PartPose.offset(7.0F, -13.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(-3.0F, 13.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(20, 21).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(3.0F, 13.0F, 0.0F));
        right_arm.addOrReplaceChild("weapon", CubeListBuilder.create()
                .texOffs(22, 50).addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 8.0F)
                .texOffs(40, 50).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 7.0F)
                .texOffs(58, 50).addBox(-1.0F, 1.0F, -13.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(82, 50).addBox(-1.0F, 4.0F, -11.0F, 2.0F, 2.0F, 4.0F), PartPose.offset(-1.5F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    /** living_flame */
    public static LayerDefinition living_flame() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition upper = root.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-3.0F, -11.0F, -1.5F, 6.0F, 11.0F, 3.0F)
                .texOffs(0, 29).addBox(-4.0F, -11.0F, -2.5F, 8.0F, 5.0F, 5.0F)
                .texOffs(0, 56).addBox(-3.5F, -3.0F, -2.0F, 7.0F, 3.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(18, 15).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(26, 29).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 3.0F, 7.0F)
                .texOffs(30, 56).addBox(-3.0F, -11.0F, -2.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(54, 29).addBox(0.0F, -14.0F, -1.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(38, 56).addBox(2.0F, -11.0F, 1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(22, 56).addBox(-1.0F, -12.0F, 2.0F, 2.0F, 5.0F, 2.0F), PartPose.offset(0.0F, -11.0F, 0.0F));
        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -2.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(36, 39).addBox(-2.5F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(0, 48).addBox(-2.5F, 7.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offset(-4.5F, -9.0F, 0.0F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-1.0F, -2.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(16, 48).addBox(-1.5F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(32, 48).addBox(-1.5F, 7.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offset(4.5F, -9.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(0, 39).addBox(-2.0F, 8.0F, -2.5F, 4.0F, 4.0F, 5.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(18, 39).addBox(-2.0F, 8.0F, -2.5F, 4.0F, 4.0F, 5.0F), PartPose.offset(2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** shot_bomb */
    public static LayerDefinition shot_bomb() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("main", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -3.5F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(28, 0).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(36, 0).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 16);
    }

    /** shot_soul */
    public static LayerDefinition shot_soul() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("main", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 16);
    }

    /** shot_shard */
    public static LayerDefinition shot_shard() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition main = root.addOrReplaceChild("main", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 10.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        main.addOrReplaceChild("b", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.78F));
        return LayerDefinition.create(mesh, 64, 16);
    }
}
