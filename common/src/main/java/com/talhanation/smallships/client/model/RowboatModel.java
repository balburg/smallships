package com.talhanation.smallships.client.model;

import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.build.HullBuilder;
import com.talhanation.smallships.client.model.build.HullBuilder.Edge;
import com.talhanation.smallships.client.model.build.HullBuilder.Section;
import com.talhanation.smallships.client.model.build.HullMaterial;
import com.talhanation.smallships.client.model.build.ShipFrame;
import com.talhanation.smallships.world.entity.ship.RowboatEntity;
import com.talhanation.smallships.world.entity.ship.abilities.Paddleable;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * Rowing boat: an open boat with four benches and two pairs of oars. All
 * measures are blocks in the {@link ShipFrame}.
 */
public class RowboatModel extends ShipModel<RowboatEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, RowboatEntity.ID + "_model"), "main");

    private static final int OARS_PER_SIDE = 2;

    private final ModelPart root;
    private final ModelPart cargo;
    private final ModelPart[] portOars = new ModelPart[OARS_PER_SIDE];
    private final ModelPart[] starboardOars = new ModelPart[OARS_PER_SIDE];

    public RowboatModel(ModelPart root) {
        this.root = root;
        this.cargo = root.getChild("cargo");
        for (int i = 0; i < OARS_PER_SIDE; i++) {
            this.portOars[i] = root.getChild("oar_port_" + i);
            this.starboardOars[i] = root.getChild("oar_starboard_" + i);
        }
    }

    /** where the two pairs of oars rest on the gunwale */
    private static float rowlockX(int pair) {
        return pair == 0 ? -0.35F : 0.65F;
    }

    private static float rowlockZ(int pair) {
        return pair == 0 ? 0.86F : 0.8F;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        HullBuilder ship = new HullBuilder(mesh.getRoot());

        buildHull(ship.group("hull"));
        for (int i = 0; i < OARS_PER_SIDE; i++) {
            buildOar(ship, "oar_port_" + i, i, -1);
            buildOar(ship, "oar_starboard_" + i, i, 1);
        }
        CarrackModel.chest(ship.group("cargo"), -1.15F, 0.17F, -0.4F);
        return LayerDefinition.create(mesh, HullMaterial.TEXTURE_SIZE, HullMaterial.TEXTURE_SIZE);
    }

    private static void buildHull(HullBuilder hull) {
        Section[] sections = {
                new Section(-1.9F, 0.42F, 0.62F, 0.72F), new Section(-1.2F, 0.58F, 0.8F, 0.6F),
                new Section(-0.3F, 0.66F, 0.88F, 0.54F), new Section(0.6F, 0.6F, 0.82F, 0.56F),
                new Section(1.4F, 0.36F, 0.56F, 0.66F), new Section(2.05F, 0.06F, 0.12F, 0.84F)};
        final int strakes = 3;
        final float keel = -0.2F;
        Edge[] floor = new Edge[sections.length];
        for (int i = 0; i < sections.length; i++) floor[i] = new Edge(sections[i].x(), sections[i].low() + 0.04F);
        for (int i = 0; i < sections.length - 1; i++) {
            Section a = sections[i];
            Section b = sections[i + 1];
            for (int strake = 0; strake < strakes; strake++) {
                float share = (strake + 0.5F) / strakes;
                float lap = 0.03F * (strake % 2);
                hull.beams(HullMaterial.PLANK,
                        a.x(), keel + (a.rail() - keel) * share, a.low() + (a.top() - a.low()) * share + lap,
                        b.x(), keel + (b.rail() - keel) * share, b.low() + (b.top() - b.low()) * share + lap, 0.09F, 0.33F);
            }
            hull.beams(HullMaterial.DARK, a.x(), a.rail(), a.top() + 0.03F, b.x(), b.rail(), b.top() + 0.03F, 0.13F, 0.1F);
        }
        hull.deck(HullMaterial.DECK, floor, 0.17F, 0.0F);

        // transom, stem and keel
        for (int row = 0; row < strakes; row++) {
            hull.box(HullMaterial.PLANK, -1.96F, -0.2F + row * 0.31F, -0.47F - row * 0.06F, -1.86F, 0.11F + row * 0.31F, 0.47F + row * 0.06F);
        }
        hull.box(HullMaterial.DARK, -1.99F, 0.68F, -0.64F, -1.84F, 0.78F, 0.64F);
        hull.beam(HullMaterial.DARK, 2.02F, -0.25F, 0.0F, 2.16F, 0.95F, 0.0F, 0.13F, 0.16F);
        hull.box(HullMaterial.DARK, -1.8F, -0.3F, -0.06F, 1.95F, -0.17F, 0.06F);

        // benches
        float[][] benches = {{-1.5F, 0.62F}, {-0.55F, 0.76F}, {0.45F, 0.72F}, {1.3F, 0.45F}};
        for (float[] bench : benches) {
            hull.box(HullMaterial.DECK, bench[0] - 0.15F, 0.3F, -bench[1], bench[0] + 0.15F, 0.37F, bench[1]);
        }
        for (int pair = 0; pair < OARS_PER_SIDE; pair++) {
            float x = rowlockX(pair);
            float z = rowlockZ(pair);
            hull.boxes(HullMaterial.IRON, x - 0.09F, 0.56F, z - 0.05F, x - 0.03F, 0.72F, z + 0.05F);
            hull.boxes(HullMaterial.IRON, x + 0.03F, 0.56F, z - 0.05F, x + 0.09F, 0.72F, z + 0.05F);
        }

        // a coil of rope, and a small lantern on the transom
        hull.box(HullMaterial.ROPE, 0.78F, 0.17F, -0.2F, 1.08F, 0.27F, 0.2F);
        hull.box(HullMaterial.ROPE, 0.84F, 0.26F, -0.13F, 1.02F, 0.33F, 0.13F);
        CarrackModel.lantern(hull, -1.9F, 0.8F, 0.0F, 0.24F);
    }

    private static void buildOar(HullBuilder ship, String name, int pair, int side) {
        float x = rowlockX(pair);
        HullBuilder oar = ship.group(name, x - 0.41F, 0.62F, rowlockZ(pair) * side);
        oar.beam(HullMaterial.MAST, x - 0.35F, 0.82F, 0.18F * side, x - 0.55F, -0.1F, 2.55F * side, 0.06F, 0.06F);
        oar.beam(HullMaterial.PLANK, x - 0.51F, 0.1F, 2.03F * side, x - 0.58F, -0.13F, 2.65F * side, 0.2F, 0.05F);
    }

    @Override
    public void setupAnim(RowboatEntity rowboat, float partialTicks, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.cargo.visible = rowboat.getInvFillState() > 0;
        WarGalleyModel.row(this.portOars, rowboat.getRowingTime(Paddleable.PaddleSide.LEFT.ordinal(), partialTicks), -1.0F);
        WarGalleyModel.row(this.starboardOars, rowboat.getRowingTime(Paddleable.PaddleSide.RIGHT.ordinal(), partialTicks), 1.0F);
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }
}
