package crowns.ships.client.model.sail.banner;

import com.talhanation.smallships.client.model.sail.banner.MastBannerModel;
import crowns.ships.client.model.hull.ShipFrame;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.joml.Vector3f;

/** The same flag at every masthead: the first one large, the others smaller. */
public class PoleFlagsModel extends MastBannerModel {
    private static final int STRIPS = 8;
    private static final float SMALL_FLAG = 0.65F;

    /** @param mastheads the middle of the hoist of every flag in the {@link ShipFrame} */
    public PoleFlagsModel(Vector3f... mastheads) {
        super(createBodyLayer(mastheads));
    }

    private static LayerDefinition createBodyLayer(Vector3f[] mastheads) {
        MeshDefinition mesh = new MeshDefinition();
        for (int i = 0; i < mastheads.length; i++) {
            Vector3f pivot = ShipFrame.toModel(mastheads[i]);
            PartDefinition pole = mesh.getRoot().addOrReplaceChild("flag_" + i, CubeListBuilder.create(), PartPose.offset(pivot.x, pivot.y, pivot.z));
            PartDefinition strip = pole.addOrReplaceChild("cloth", CubeListBuilder.create(),
                    PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.0F, 0.0F, (float) -Math.PI / 2.0F));
            for (int j = 0; j < STRIPS; j++) {
                float height = BANNER_HEIGHT / STRIPS;
                strip = strip.addOrReplaceChild("segment_" + j,
                        CubeListBuilder.create().texOffs(0, 0).addBox(-BANNER_WIDTH / 2.0F, 0.0F, 0.0F, BANNER_WIDTH, height, 0.0F),
                        PartPose.offset(0.0F, j == 0 ? 0.0F : height, 0.0F));
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** A banner on its side with its top at the pole, seen from its front: unmirrored it would read backwards. */
    @Override
    protected boolean isGroupMirrored(int groupIndex) {
        return true;
    }

    @Override
    public void setupAnim(float windOffset, float bannerWaveAngle) {
        super.setupAnim(windOffset, bannerWaveAngle);
        for (int i = 1; i < this.getGroupCount(); i++) {
            ModelPart flag = this.getGroupPart(i);
            flag.xScale *= SMALL_FLAG;
            flag.yScale *= SMALL_FLAG;
            flag.zScale *= SMALL_FLAG;
        }
    }
}
