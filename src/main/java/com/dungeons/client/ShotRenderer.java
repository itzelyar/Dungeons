package com.dungeons.client;

import com.dungeons.Dungeons;
import com.dungeons.entity.Shot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

/** Everything that flies turns in the air. */
public class ShotRenderer extends EntityRenderer<Shot, ShotRenderer.State> {
    static final ModelLayerLocation[] LAYERS = {layer("shot_bone"), layer("shot_ice"), layer("shot_fire"), layer("shot_bomb"), layer("shot_soul"), layer("shot_shard")};
    private static final Identifier[] TEXTURES = {texture("shot_bone"), texture("shot_ice"), texture("shot_fire"), texture("shot_bomb"), texture("shot_soul"), texture("shot_shard")};

    private static ModelLayerLocation layer(String name) { return new ModelLayerLocation(Dungeons.id(name), "main"); }

    private static Identifier texture(String name) { return Dungeons.id("textures/entity/" + name + ".png"); }

    public static class State extends EntityRenderState {
        int kind;
    }

    private static final class ShotModel extends EntityModel<State> {
        private ShotModel(ModelPart root) { super(root); }
    }

    private final ShotModel[] models = new ShotModel[LAYERS.length];

    public ShotRenderer(EntityRendererProvider.Context context) {
        super(context);
        for (int i = 0; i < LAYERS.length; i++) this.models[i] = new ShotModel(context.bakeLayer(LAYERS[i]));
        this.shadowRadius = 0.25F;
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(Shot shot, State state, float partialTick) {
        super.extractRenderState(shot, state, partialTick);
        state.kind = Math.clamp(shot.getKind(), 0, LAYERS.length - 1);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.25F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.ageInTicks * (state.kind == Shot.BONE ? 40.0F : 14.0F)));
        poseStack.mulPose(Axis.XP.rotationDegrees(state.ageInTicks * (state.kind == Shot.BONE ? 0.0F : 11.0F)));
        ShotModel model = this.models[state.kind];
        boolean fire = state.kind == Shot.FIRE || state.kind == Shot.SOUL;
        collector.submitModel(model, state, poseStack, RenderTypes.entityCutout(TEXTURES[state.kind]), fire ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
