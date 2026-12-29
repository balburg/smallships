package com.talhanation.smallships.client.model;

import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.hull.Fittings;
import com.talhanation.smallships.client.model.hull.HullBuilder;
import com.talhanation.smallships.client.model.hull.HullBuilder.Band;
import com.talhanation.smallships.client.model.hull.HullBuilder.Edge;
import com.talhanation.smallships.client.model.hull.HullBuilder.Frame;
import com.talhanation.smallships.client.model.hull.HullBuilder.GunPort;
import com.talhanation.smallships.client.model.hull.HullMaterial;
import com.talhanation.smallships.client.model.hull.ShipFrame;
import com.talhanation.smallships.world.entity.ship.GalleyEntity;
import com.talhanation.smallships.world.entity.ship.abilities.Paddleable;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Galley: small and light, six oars a side on an outrigger, one lateen sail and an
 * awning over the stern. All measures are blocks in the {@link ShipFrame}.
 */
public class GalleyModel extends TimberShipModel<GalleyEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, GalleyEntity.ID + "_model"), "main");

    private static final int OARS_PER_SIDE = 6;
    /** half the width of the frame the oars rest on */
    private static final float OUTRIGGER = 1.8F;
    private static final float KEEL = -0.45F;
    private static final float DECK = 0.55F;
    private static final Frame[] FRAMES = {
            new Frame(-5.4F, 0.4F, 0.7F, 1.75F), new Frame(-4.5F, 0.85F, 1.05F, 1.35F), new Frame(-3.0F, 1.15F, 1.25F, 1.1F),
            new Frame(-1.0F, 1.25F, 1.35F, 1.0F), new Frame(1.0F, 1.25F, 1.35F, 1.0F), new Frame(3.0F, 0.95F, 1.15F, 1.05F),
            new Frame(4.4F, 0.5F, 0.75F, 1.2F, 0.1F), new Frame(5.4F, 0.08F, 0.2F, 1.45F, 0.3F)};

    private final ModelPart[] portOars = new ModelPart[OARS_PER_SIDE];
    private final ModelPart[] starboardOars = new ModelPart[OARS_PER_SIDE];

    public GalleyModel(ModelPart root) {
        super(root);
        for (int i = 0; i < OARS_PER_SIDE; i++) {
            this.portOars[i] = root.getChild("oar_port_" + i);
            this.starboardOars[i] = root.getChild("oar_starboard_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        return build(ship -> {
            buildHull(ship.group("hull"));
            buildPlatform(ship.group("platform"));
            buildStern(ship.group("stern"));
            buildRigging(ship.group("rigging"));
            for (int i = 0; i < OARS_PER_SIDE; i++) {
                buildOar(ship.group("oar_port_" + i, benchX(i) + 0.1F, 1.2F, -OUTRIGGER), benchX(i), -1);
                buildOar(ship.group("oar_starboard_" + i, benchX(i) + 0.1F, 1.2F, OUTRIGGER), benchX(i), 1);
            }
            ship.group("rudder", -5.3F, 0.0F, 0.0F).box(HullMaterial.DARK, -5.9F, -0.5F, -0.08F, -5.3F, 1.35F, 0.08F);
            ship.group("sheets").rope(-3.4F, 4.3F, 0.3F, -4.0F, 2.0F, 1.15F);
            buildCargo(ship);
        });
    }

    private static float benchX(int bench) {
        return -3.1F + bench;
    }

    private static void buildHull(HullBuilder hull) {
        hull.planking(FRAMES, KEEL, 4, 0.0F, new GunPort[0], new float[]{0.45F, 1.0F}, new Band(3, HullMaterial.BLUE));
        hull.deck(HullMaterial.DECK, HullBuilder.outline(FRAMES, KEEL, DECK, -5.0F, -4.5F, -3.0F, -1.0F, 1.0F, 3.0F, 4.4F, 5.3F), DECK, 0.1F);
        hull.beam(HullMaterial.DARK, 5.4F, -0.5F, 0.0F, 5.85F, 1.7F, 0.0F, 0.24F, 0.3F);
        hull.box(HullMaterial.DARK, -5.2F, -0.62F, -0.11F, 5.4F, -0.42F, 0.11F);
        // the spur with its gilded head
        hull.beam(HullMaterial.DARK, 5.4F, 1.2F, 0.0F, 7.7F, 1.65F, 0.0F, 0.22F, 0.26F);
        hull.box(HullMaterial.GOLD, 7.55F, 1.5F, -0.16F, 7.95F, 1.85F, 0.16F);
        hull.beams(HullMaterial.MAST, 4.7F, 1.15F, 0.6F, 6.6F, 1.4F, 0.1F, 0.1F, 0.18F);
        // the frame that carries the oars, and the benches
        hull.boxes(HullMaterial.DARK, -3.5F, 0.95F, OUTRIGGER - 0.09F, 2.6F, 1.15F, OUTRIGGER + 0.09F);
        for (int i = 0; i < 7; i++) {
            hull.boxes(HullMaterial.DARK, -3.56F + i, 0.88F, 1.15F, -3.44F + i, 0.99F, OUTRIGGER);
        }
        for (int i = 0; i < OARS_PER_SIDE; i++) {
            float x = benchX(i);
            hull.boxes(HullMaterial.MAST, x - 0.15F, 0.86F, 0.25F, x + 0.15F, 0.94F, 1.2F);
            hull.boxes(HullMaterial.DARK, x - 0.12F, DECK, 0.67F, x + 0.12F, 0.86F, 0.83F);
        }
    }

    private static void buildOar(HullBuilder oar, float bench, int side) {
        oar.beam(HullMaterial.PLANK, bench + 0.5F, 1.55F, 0.6F * side, bench + 0.1F, 1.2F, OUTRIGGER * side, 0.08F, 0.08F);
        oar.beam(HullMaterial.PLANK, bench + 0.1F, 1.2F, OUTRIGGER * side, bench - 0.55F, -0.12F, 4.2F * side, 0.08F, 0.08F);
        oar.beam(HullMaterial.PLANK, bench - 0.43F, 0.15F, 3.65F * side, bench - 0.58F, -0.17F, 4.35F * side, 0.22F, 0.06F);
    }

    private static void buildPlatform(HullBuilder platform) {
        Edge[] deck = {new Edge(2.7F, 1.35F), new Edge(3.8F, 1.1F), new Edge(4.8F, 0.7F)};
        Edge[] breastwork = {new Edge(3.95F, 1.05F), new Edge(4.8F, 0.7F)};
        platform.deck(HullMaterial.DECK, deck, 1.3F, 0.0F);
        platform.box(HullMaterial.DARK, 2.64F, 1.15F, -1.4F, 2.78F, 1.35F, 1.4F);
        platform.walls(HullMaterial.DARK, deck, 1.18F, 1.36F, 0.0F, 0.14F);
        platform.boxes(HullMaterial.DARK, 2.72F, 0.9F, 1.13F, 2.86F, 1.2F, 1.27F);
        platform.walls(HullMaterial.BLUE, breastwork, 1.36F, 1.9F, 0.0F, 0.1F);
        platform.walls(HullMaterial.DARK, breastwork, 1.85F, 1.98F, 0.0F, 0.15F);
        platform.box(HullMaterial.BLUE, 4.74F, 1.36F, -0.7F, 4.86F, 1.98F, 0.7F);
        platform.ladder(2, 2.6F, 1.3F, 2.2F, DECK, -0.3F, 0.3F);
    }

    private static void buildStern(HullBuilder stern) {
        Edge[] deck = {new Edge(-5.7F, 0.95F), new Edge(-4.9F, 1.15F), new Edge(-3.8F, 1.25F)};
        stern.deck(HullMaterial.DECK, deck, 1.4F, 0.0F);
        stern.walls(HullMaterial.DARK, deck, 1.2F, 1.46F, 0.0F, 0.15F);
        stern.walls(HullMaterial.BLUE, deck, 1.46F, 1.95F, 0.0F, 0.1F);
        stern.walls(HullMaterial.GOLD, deck, 1.92F, 2.04F, 0.0F, 0.15F);
        stern.box(HullMaterial.BLUE, -5.77F, 1.3F, -0.97F, -5.65F, 2.2F, 0.97F);
        stern.box(HullMaterial.GOLD, -5.8F, 2.15F, -1.02F, -5.62F, 2.28F, 1.02F);
        stern.ladder(2, -3.75F, 1.4F, -3.45F, 0.7F, -0.25F, 0.25F);

        // the awning: striped cloth on gilded poles
        final int facets = 6;
        for (int i = 0; i < facets; i++) {
            float from = Mth.PI * (0.12F + 0.76F * i / facets);
            float to = Mth.PI * (0.12F + 0.76F * (i + 1) / facets);
            stern.sheet(HullMaterial.AWNING, -5.75F, -3.7F, 2.75F + 0.95F * Mth.sin(from), 1.32F * Mth.cos(from), 2.75F + 0.95F * Mth.sin(to), 1.32F * Mth.cos(to), 0.05F);
        }
        stern.boxes(HullMaterial.GOLD, -5.75F, 1.95F, 1.15F, -5.65F, 3.15F, 1.25F);
        stern.boxes(HullMaterial.GOLD, -3.8F, 1.95F, 1.15F, -3.7F, 3.15F, 1.25F);
        // the lantern stands behind the awning, on a post from the stern
        Fittings.lantern(stern, -6.05F, 3.9F, 0.0F, 1.85F);
        stern.box(HullMaterial.DARK, -6.1F, 2.05F, -0.05F, -5.7F, 2.15F, 0.05F);
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.mast(0.0F, DECK, 8.4F, 0.32F);
        rigging.beam(HullMaterial.MAST, 3.6F, 3.0F, 0.22F, -3.6F, 10.2F, 0.22F, 0.2F, 0.22F);
        rigging.rope(0.0F, 8.3F, 0.0F, 4.7F, 2.0F, 0.0F);
        rigging.rope(0.0F, 8.3F, 0.0F, -5.7F, 2.2F, 0.0F);
        for (int side = -1; side <= 1; side += 2) {
            rigging.rope(0.0F, 8.0F, 0.0F, -0.7F, 1.1F, OUTRIGGER * side);
            rigging.rope(0.0F, 8.0F, 0.0F, 0.0F, 1.1F, OUTRIGGER * side);
        }
        Fittings.flagPole(rigging, 0.0F, 8.3F, 9.95F);
    }

    /** Small loads between the benches; the hold of a galley is hardly one. */
    private static void buildCargo(HullBuilder ship) {
        for (int i = 0; i < 4; i++) {
            HullBuilder group = ship.group("cargo_" + i);
            float x = -2.9F + i * 1.5F;
            group.box(HullMaterial.MAST, x, DECK, -0.22F, x + 0.6F, 0.9F, 0.22F);
            group.box(HullMaterial.DARK, x - 0.03F, 0.88F, -0.25F, x + 0.63F, 1.0F, 0.25F);
        }
    }

    @Override
    public void setupAnim(GalleyEntity galley, float partialTicks, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(galley, partialTicks, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        WarGalleyModel.row(this.portOars, galley.getRowingTime(Paddleable.PaddleSide.LEFT.ordinal(), partialTicks), -1.0F);
        WarGalleyModel.row(this.starboardOars, galley.getRowingTime(Paddleable.PaddleSide.RIGHT.ordinal(), partialTicks), 1.0F);
    }
}
