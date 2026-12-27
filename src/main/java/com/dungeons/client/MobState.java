package com.dungeons.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class MobState extends LivingEntityRenderState {
    public int poseFrom, pose, look;
    /** Ticks since the pose has changed. */
    public float poseTime;
}
