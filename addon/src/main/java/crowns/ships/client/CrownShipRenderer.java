package crowns.ships.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.talhanation.smallships.client.renderer.entity.ShipRenderer;
import com.talhanation.smallships.world.entity.ship.ModBoatTypes;
import crowns.ships.CrownsShips;
import crowns.ships.client.model.CrownShipModel;
import crowns.ships.client.model.hull.ShipFrame;
import crowns.ships.entity.CrownShip;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/** Draws the ships of this addon, all measured in the {@link ShipFrame}. */
public abstract class CrownShipRenderer<T extends CrownShip> extends ShipRenderer<T> {
    /** How bright the lanterns make their own ship, away from the lamps themselves. */
    private static final int LANTERN_LIGHT = 10;
    private static final Set<String> WOODS = Set.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped");

    CrownShipRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    /** Other mods can add woods to the game, those ships look like oak. */
    @Override
    protected ResourceLocation getTextureLocation(Boat.Type type) {
        String wood = ModBoatTypes.getWoodName(type);
        return new ResourceLocation(CrownsShips.MOD_ID, "textures/entity/timber/" + (WOODS.contains(wood) ? wood : "oak") + ".png");
    }

    /** The light is taken in the middle of a ship, which is far from the lanterns on a long one. */
    @Override
    public int getBlockLightLevel(@NotNull T ship, @NotNull BlockPos pos) {
        int level = super.getBlockLightLevel(ship, pos);
        return ship.areLanternsLit() ? Math.max(level, LANTERN_LIGHT) : level;
    }

    @Override
    public void render(@NotNull T ship, float yaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light) {
        CrownShipModel<T> model = (CrownShipModel<T>) this.boatResources.get(ship.getVariant()).getSecond();
        model.setLit(ship.areLanternsLit());
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.translate(0.0D, ShipFrame.RENDER_LIFT, 0.0D);
        // takes the pose off the stack again
        super.render(ship, yaw, partialTicks, poseStack, buffers, light);
        model.renderBurningLamps(buffers, this.getTextureLocation(ship));
    }
}
