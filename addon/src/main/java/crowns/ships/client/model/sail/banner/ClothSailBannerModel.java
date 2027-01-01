package crowns.ships.client.model.sail.banner;

import com.talhanation.smallships.client.model.sail.banner.SailBannerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import crowns.ships.client.model.hull.ShipFrame;
import crowns.ships.client.model.sail.ClothSail;
import crowns.ships.client.model.sail.ClothSailModel;
import com.talhanation.smallships.world.entity.ship.Ship;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.util.List;

/**
 * Banner on one or more {@link ClothSail}s, one surface for either side of each cloth.
 *
 * The strips are not modeled into place like those of the other sail banners.
 * They are small tiles that are laid onto the surface of the sail before every
 * draw, so the banner follows the belly and the reefing of the sail by itself.
 */
public class ClothSailBannerModel extends SailBannerModel {
    private static final int COLUMNS = 4;
    private static final int ROWS = 8;
    private static final float TILE = BANNER_WIDTH / COLUMNS;
    /** clear of the canvas: its thickness, and the arc a curved sail makes over a flat tile */
    private static final float LIFT = 0.11F;
    /** the tiles overlap a little, or the sky shines through the joints on a curved sail */
    private static final float OVERLAP = 1.03F;

    private final ClothSail[] sails;
    private boolean onCloth;

    public ClothSailBannerModel(ClothSail... sails) {
        super(createBodyLayer(sails.length * 2));
        this.sails = sails;
    }

    private static LayerDefinition createBodyLayer(int surfaces) {
        MeshDefinition mesh = new MeshDefinition();
        for (int side = 0; side < surfaces; side++) {
            PartDefinition surface = mesh.getRoot().addOrReplaceChild("side_" + side, CubeListBuilder.create(), PartPose.ZERO);
            for (int i = 0; i < ROWS * COLUMNS; i++) {
                surface.addOrReplaceChild("segment_" + i,
                        CubeListBuilder.create().texOffs(0, 0).addBox(-TILE / 2.0F, -TILE / 2.0F, 0.0F, TILE, TILE, 0.0F), PartPose.ZERO);
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(@NotNull Ship ship, @NotNull ItemStack bannerStack, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight) {
        float set = ClothSailModel.getSet(ship);
        this.onCloth = set > 0.0F;
        if (!this.onCloth) return;
        for (int i = 0; i < this.sails.length; i++) {
            this.lay(this.sails[i], set, i * 2, 1.0F);
            this.lay(this.sails[i], set, i * 2 + 1, -1.0F);
        }
        // Small Ships draws this right after the flag at the mast, in the same render type, so both would be sorted as one
        // batch. Asking for another type in between ends that batch: the flag is drawn the same with open and shut sails
        bufferSource.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        super.render(ship, bannerStack, poseStack, bufferSource, packedLight);
    }

    private void lay(ClothSail sail, float set, int group, float side) {
        List<ModelPart> tiles = this.getSegmentParts(group);
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                ModelPart tile = tiles.get(row * COLUMNS + column);
                // the far side is seen from behind the cloth, so it runs the other way
                int place = side > 0.0F ? column : COLUMNS - 1 - column;
                Vector3f left = onSail(sail, set, (float) place / COLUMNS, (row + 0.5F) / ROWS);
                Vector3f right = onSail(sail, set, (float) (place + 1) / COLUMNS, (row + 0.5F) / ROWS);
                Vector3f top = onSail(sail, set, (place + 0.5F) / COLUMNS, (float) row / ROWS);
                Vector3f bottom = onSail(sail, set, (place + 0.5F) / COLUMNS, (float) (row + 1) / ROWS);
                tile.visible = left != null && right != null && top != null && bottom != null;
                // the framework walks invisible parts as well, so they are shrunk away
                tile.xScale = 0.0F;
                tile.yScale = 0.0F;
                if (!tile.visible) continue;

                Vector3f across = ShipFrame.toModel(right).sub(ShipFrame.toModel(left)).mul(side);
                Vector3f down = ShipFrame.toModel(bottom).sub(ShipFrame.toModel(top));
                tile.xScale = across.length() / TILE * OVERLAP;
                tile.yScale = down.length() / TILE * OVERLAP;
                down.normalize();
                Vector3f out = new Vector3f(across.normalize()).cross(down).normalize();
                Vector3f angles = ShipFrame.angles(new Vector3f(down).cross(out), down, out);
                Vector3f center = ShipFrame.toModel(top).add(ShipFrame.toModel(bottom)).mul(0.5F)
                        .add(out.mul(LIFT * ShipFrame.UNITS));
                tile.setPos(center.x, center.y, center.z);
                tile.setRotation(angles.x, angles.y, angles.z);
            }
        }
    }

    private static Vector3f onSail(ClothSail sail, float set, float across, float down) {
        Vector2f place = sail.bannerPoint(set, across, down);
        return place == null ? null : sail.point(set, place.x, place.y);
    }

    @Override
    protected boolean isGroupVisible(@NotNull Ship ship, int groupIndex) {
        return this.onCloth;
    }

    @Override
    protected boolean isSegmentVisible(@NotNull Ship ship, int groupIndex, int segmentIndex) {
        return this.getSegmentParts(groupIndex).get(segmentIndex).visible;
    }
}
