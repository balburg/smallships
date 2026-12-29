package com.talhanation.smallships.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.hull.Fittings;
import com.talhanation.smallships.client.model.hull.HullBuilder;
import com.talhanation.smallships.client.model.hull.HullMaterial;
import com.talhanation.smallships.client.model.hull.ShipFrame;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import com.talhanation.smallships.client.model.DrakkarModel;
import com.talhanation.smallships.world.entity.ship.DrakkarEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.vehicle.Boat;
import org.jetbrains.annotations.NotNull;

public class DrakkarRenderer extends ShipRenderer<DrakkarEntity> {
    public DrakkarRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected DrakkarModel createBoatModel(EntityRendererProvider.Context context, Boat.Type type) {
        return new DrakkarModel(context.bakeLayer(DrakkarModel.LAYER_LOCATION));
    }

    @Override
    protected float getCannonHeightOffset(){
        return 0.25F;
    }

    /** What the hull is lifted by, less than the timber built ships the lantern comes from. */
    private static final float LIFT = 3.1F;

    /** The hull is left as it is: the lantern at the stern is a small model of its own. */
    private final ModelPart lantern = createLantern().bakeRoot();

    private static LayerDefinition createLantern() {
        MeshDefinition mesh = new MeshDefinition();
        HullBuilder builder = new HullBuilder(mesh.getRoot());
        Fittings.lantern(builder.group("lantern"), -3.05F, 2.9F, 0.0F, 1.9F);
        return LayerDefinition.create(mesh, HullMaterial.TEXTURE_SIZE, HullMaterial.TEXTURE_HEIGHT);
    }

    @Override
    protected void renderDetails(DrakkarEntity drakkarEntity, PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight) {
        ResourceLocation texture = new ResourceLocation(SmallShipsMod.MOD_ID, "textures/entity/ship/timber/" + ShipRenderer.getNameFromType(drakkarEntity.getVariant()) + ".png");
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entityCutoutNoCull(texture));
        poseStack.pushPose();
        poseStack.translate(0.0F, (LIFT - ShipFrame.RENDER_LIFT) / 1.3F, 0.0F);
        this.lantern.getChild("lantern").render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        ModelPart lamps = this.lantern.getChild(HullBuilder.LAMPS);
        if (drakkarEntity.areLanternsLit()) renderBurning(lamps, poseStack, multiBufferSource, texture);
        else lamps.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public void render(@NotNull DrakkarEntity drakkarEntity, float entityYaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource multiBufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        poseStack.translate(0.0D, LIFT, 0.0D);
        super.render(drakkarEntity, entityYaw, partialTicks, poseStack, multiBufferSource, packedLight);
    }
}
