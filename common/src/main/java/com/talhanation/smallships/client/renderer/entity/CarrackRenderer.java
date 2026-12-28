package com.talhanation.smallships.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.CarrackModel;
import com.talhanation.smallships.client.model.build.ShipFrame;
import com.talhanation.smallships.world.entity.ship.CarrackEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import org.jetbrains.annotations.NotNull;

public class CarrackRenderer extends ShipRenderer<CarrackEntity> {
    public CarrackRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected CarrackModel createBoatModel(EntityRendererProvider.Context context, Boat.Type type) {
        return new CarrackModel(context.bakeLayer(CarrackModel.LAYER_LOCATION));
    }

    @Override
    protected ResourceLocation getTextureLocation(Boat.Type type) {
        return new ResourceLocation(SmallShipsMod.MOD_ID, "textures/entity/ship/timber/" + ShipRenderer.getNameFromType(type) + ".png");
    }

    @Override
    protected float getCannonHeightOffset() {
        return 1.26F;
    }

    @Override
    public void render(@NotNull CarrackEntity carrackEntity, float entityYaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource multiBufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        poseStack.translate(0.0D, ShipFrame.RENDER_LIFT, 0.0D);
        super.render(carrackEntity, entityYaw, partialTicks, poseStack, multiBufferSource, packedLight);
    }
}
