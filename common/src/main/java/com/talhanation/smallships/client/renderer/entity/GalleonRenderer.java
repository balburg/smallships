package com.talhanation.smallships.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.GalleonModel;
import com.talhanation.smallships.client.model.hull.ShipFrame;
import com.talhanation.smallships.world.entity.ship.GalleonEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import org.jetbrains.annotations.NotNull;

public class GalleonRenderer extends ShipRenderer<GalleonEntity> {
    public GalleonRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected GalleonModel createBoatModel(EntityRendererProvider.Context context, Boat.Type type) {
        return new GalleonModel(context.bakeLayer(GalleonModel.LAYER_LOCATION));
    }

    @Override
    protected ResourceLocation getTextureLocation(Boat.Type type) {
        return new ResourceLocation(SmallShipsMod.MOD_ID, "textures/entity/ship/timber/" + ShipRenderer.getNameFromType(type) + ".png");
    }

    @Override
    protected float getCannonHeightOffset() {
        return 1.29F;
    }

    @Override
    public void render(@NotNull GalleonEntity galleonEntity, float entityYaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource multiBufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        poseStack.translate(0.0D, ShipFrame.RENDER_LIFT, 0.0D);
        super.render(galleonEntity, entityYaw, partialTicks, poseStack, multiBufferSource, packedLight);
    }
}
