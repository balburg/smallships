package com.talhanation.smallships.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.RowboatModel;
import com.talhanation.smallships.client.model.build.ShipFrame;
import com.talhanation.smallships.world.entity.ship.RowboatEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import org.jetbrains.annotations.NotNull;

public class RowboatRenderer extends ShipRenderer<RowboatEntity> {
    public RowboatRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected RowboatModel createBoatModel(EntityRendererProvider.Context context, Boat.Type type) {
        return new RowboatModel(context.bakeLayer(RowboatModel.LAYER_LOCATION));
    }

    @Override
    protected ResourceLocation getTextureLocation(Boat.Type type) {
        return new ResourceLocation(SmallShipsMod.MOD_ID, "textures/entity/ship/timber/" + ShipRenderer.getNameFromType(type) + ".png");
    }

    @Override
    public void render(@NotNull RowboatEntity rowboatEntity, float entityYaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource multiBufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        poseStack.translate(0.0D, ShipFrame.RENDER_LIFT, 0.0D);
        super.render(rowboatEntity, entityYaw, partialTicks, poseStack, multiBufferSource, packedLight);
    }
}
