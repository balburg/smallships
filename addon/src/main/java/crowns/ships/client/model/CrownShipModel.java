package crowns.ships.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.talhanation.smallships.client.model.ShipModel;
import crowns.ships.client.model.hull.HullBuilder;
import crowns.ships.entity.CrownShip;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** A hull whose lamps can burn. */
public abstract class CrownShipModel<T extends CrownShip> extends ShipModel<T> {
    private boolean lit;
    /** where the hull was drawn last: the renderer of Small Ships has put its pose away before the lamps are drawn */
    @Nullable private PoseStack hullPose;

    @Nullable
    private ModelPart lamps() {
        return this.root().hasChild(HullBuilder.LAMPS) ? this.root().getChild(HullBuilder.LAMPS) : null;
    }

    public void setLit(boolean lit) {
        this.lit = lit;
        this.hullPose = null;
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha) {
        ModelPart lamps = this.lamps();
        if (lamps != null) lamps.visible = !this.lit;
        super.renderToBuffer(poseStack, consumer, light, overlay, red, green, blue, alpha);
        if (!this.lit) return;
        this.hullPose = new PoseStack();
        this.hullPose.last().pose().set(poseStack.last().pose());
        this.hullPose.last().normal().set(poseStack.last().normal());
    }

    /** The panes of a burning lantern: as bright as they get, and a glow of the flame on top. */
    public void renderBurningLamps(MultiBufferSource buffers, ResourceLocation texture) {
        ModelPart lamps = this.lamps();
        if (lamps == null || this.hullPose == null) return;
        lamps.visible = true;
        lamps.render(this.hullPose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        lamps.render(this.hullPose, buffers.getBuffer(RenderType.eyes(texture)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.6F, 0.42F, 0.12F, 1.0F);
        this.hullPose = null;
    }
}
