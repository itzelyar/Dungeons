package com.dungeons.client;

import com.dungeons.Dungeons;
import com.dungeons.entity.DungeonMob;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/** Draws guards, mimics and bosses. The eyes and the fire inside also glow in the dark. */
public class DungeonMobRenderer<T extends DungeonMob> extends MobRenderer<T, MobState, EntityModel<MobState>> {
    private final Identifier[] textures, glow;

    /** One texture for each look. */
    public DungeonMobRenderer(EntityRendererProvider.Context context, EntityModel<MobState> model, float shadow, String... textures) {
        super(context, model, shadow);
        this.textures = new Identifier[textures.length];
        this.glow = new Identifier[textures.length];
        for (int i = 0; i < textures.length; i++) {
            this.textures[i] = Dungeons.id("textures/entity/" + textures[i] + ".png");
            this.glow[i] = Dungeons.id("textures/entity/" + textures[i] + "_glow.png");
        }
        this.addLayer(new GlowLayer<>(this, this));
    }

    @Override
    public MobState createRenderState() { return new MobState(); }

    @Override
    public void extractRenderState(T mob, MobState state, float partialTick) {
        super.extractRenderState(mob, state, partialTick);
        state.poseFrom = mob.getPoseFrom();
        state.pose = mob.getMobPose();
        state.poseTime = mob.getPoseTime(partialTick);
        state.look = mob.getLook();
    }

    private int look(MobState state) { return Mth.clamp(state.look, 0, this.textures.length - 1); }

    @Override
    public Identifier getTextureLocation(MobState state) { return this.textures[this.look(state)]; }

    private static final class GlowLayer<T extends DungeonMob> extends RenderLayer<MobState, EntityModel<MobState>> {
        private final DungeonMobRenderer<T> renderer;

        private GlowLayer(RenderLayerParent<MobState, EntityModel<MobState>> parent, DungeonMobRenderer<T> renderer) {
            super(parent);
            this.renderer = renderer;
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, MobState state, float yRot, float xRot) {
            if (state.isInvisible) return;
            collector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.eyes(this.renderer.glow[this.renderer.look(state)]),
                    LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        }
    }
}
