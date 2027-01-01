package crowns.ships.client.model.sail;

import com.talhanation.smallships.client.model.sail.SailModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.talhanation.smallships.world.entity.ship.Ship;
import org.jetbrains.annotations.NotNull;

/** The rig of a ship whose sails are {@link ClothSail} surfaces. */
public class ClothSailModel extends SailModel {
    /** The sail state of a fully set sail. */
    private static final float FULL_STATE = 4.0F;

    private final ClothSail[] sails;
    private float set;

    public ClothSailModel(ClothSail... sails) {
        this.sails = sails;
    }

    /** @return how far the sails of this ship are set, 0 to 1. */
    public static float getSet(Ship ship) {
        return Math.min(1.0F, ship.getData(Ship.SAIL_STATE) / FULL_STATE);
    }

    @Override
    public void setupAnim(@NotNull Ship ship, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.set = getSet(ship);
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        for (ClothSail sail : this.sails) {
            sail.render(this.set, poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }
}
