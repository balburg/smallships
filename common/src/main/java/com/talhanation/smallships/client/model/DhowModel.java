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
import com.talhanation.smallships.world.entity.ship.DhowEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Dhow: a long raked stem, a painted transom and two masts that lean forward under
 * settee sails. All measures are blocks in the {@link ShipFrame}.
 */
public class DhowModel extends TimberShipModel<DhowEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, DhowEntity.ID + "_model"), "main");

    private static final float KEEL = -0.55F;
    private static final float DECK = 0.85F;
    private static final float POOP = 1.85F;
    private static final Frame[] FRAMES = {
            new Frame(-4.9F, 0.7F, 1.3F, 2.35F, -0.35F), new Frame(-3.9F, 1.2F, 1.7F, 2.0F, -0.15F), new Frame(-2.3F, 1.55F, 1.95F, 1.7F),
            new Frame(-0.6F, 1.65F, 2.0F, 1.55F), new Frame(1.0F, 1.5F, 1.9F, 1.55F, 0.1F), new Frame(2.3F, 1.05F, 1.6F, 1.75F, 0.6F),
            new Frame(3.2F, 0.5F, 1.0F, 2.1F, 1.5F), new Frame(3.8F, 0.06F, 0.18F, 2.6F, 2.6F)};
    /** one for each cannon of the entity */
    private static final GunPort[] PORTS = {new GunPort(-1.75F, 1.13F, 1.52F), new GunPort(0.85F, 1.08F, 1.46F)};

    public DhowModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return build(ship -> {
            buildHull(ship.group("hull"));
            buildPoop(ship.group("poop"));
            buildRigging(ship.group("rigging"));
            HullBuilder rudder = ship.group("rudder", -5.35F, 0.0F, 0.0F);
            rudder.beam(HullMaterial.DARK, -5.1F, -0.6F, 0.0F, -5.68F, 2.2F, 0.0F, 0.16F, 0.4F);
            rudder.beam(HullMaterial.MAST, -5.65F, 2.55F, 0.0F, -4.2F, 2.95F, 0.0F, 0.1F, 0.1F);
            HullBuilder sheets = ship.group("sheets");
            sheets.rope(-1.4F, 3.9F, 0.24F, -2.6F, 2.8F, 1.75F);
            buildCargo(ship);
        });
    }

    private static void buildHull(HullBuilder hull) {
        hull.planking(FRAMES, KEEL, 5, 0.0F, PORTS, new float[]{1.0F}, new Band(4, HullMaterial.BLUE), new Band(3, HullMaterial.PALE));
        hull.deck(HullMaterial.DECK, HullBuilder.outline(FRAMES, KEEL, DECK, -4.8F, -3.9F, -2.3F, -0.6F, 1.0F, 2.6F, 4.0F, 4.9F), DECK, 0.1F);
        hull.beam(HullMaterial.DARK, 3.7F, -0.65F, 0.0F, 6.7F, 3.05F, 0.0F, 0.24F, 0.34F);
        hull.box(HullMaterial.GOLD, 6.5F, 2.9F, -0.14F, 6.95F, 3.25F, 0.14F);
        hull.box(HullMaterial.DARK, -4.8F, -0.75F, -0.12F, 3.8F, -0.52F, 0.12F);
        // painted transom
        for (int row = 0; row < 4; row++) {
            float half = 0.75F + 0.55F * (row + 0.5F) / 4.0F;
            HullMaterial material = row < 2 ? HullMaterial.PLANK : row == 2 ? HullMaterial.PALE : HullMaterial.BLUE;
            hull.box(material, -5.12F - row * 0.09F, -0.55F + row * 0.73F, -half, -4.9F - row * 0.09F, 0.18F + row * 0.73F, half);
        }
        hull.box(HullMaterial.GOLD, -5.5F, 2.3F, -1.42F, -5.15F, 2.48F, 1.42F);
        // small foredeck
        Edge[] foredeck = {new Edge(3.0F, 1.35F), new Edge(4.2F, 0.8F), new Edge(5.2F, 0.3F)};
        hull.deck(HullMaterial.DECK, foredeck, 1.7F, 0.0F);
        hull.ladder(2, 2.95F, 1.7F, 2.5F, DECK, -0.3F, 0.3F);
        Fittings.hatch(hull, -0.95F, 0.1F, 0.55F, DECK);
        Fittings.anchors(hull, 3.0F, 0.95F, 1.42F);
    }

    private static void buildPoop(HullBuilder poop) {
        Edge[] deck = {new Edge(-5.3F, 1.35F), new Edge(-4.2F, 1.68F), new Edge(-2.9F, 1.88F)};
        Edge[] rail = {new Edge(-5.3F, 1.23F), new Edge(-4.2F, 1.56F), new Edge(-2.9F, 1.76F)};
        poop.deck(HullMaterial.DECK, deck, POOP, 0.0F);
        poop.railing(HullMaterial.BLUE, rail, 2.2F, 0.7F);
        poop.crossRailing(HullMaterial.BLUE, -5.4F, 1.35F, 2.45F, 0.5F);
        poop.boxes(HullMaterial.PLANK, -2.97F, DECK, 0.45F, -2.84F, 1.8F, 1.85F);
        poop.box(HullMaterial.DARK, -3.0F, 1.7F, -1.88F, -2.8F, 1.92F, 1.88F);
        poop.ladder(3, -2.8F, POOP, -2.3F, DECK, -0.4F, 0.4F);

        // striped awning on four poles
        final int facets = 6;
        for (int i = 0; i < facets; i++) {
            float z0 = 1.65F - 3.3F * i / facets;
            float z1 = 1.65F - 3.3F * (i + 1) / facets;
            poop.sheet(HullMaterial.AWNING, -5.5F, -3.0F, 4.35F - 0.144F * z0 * z0, z0, 4.35F - 0.144F * z1 * z1, z1, 0.05F);
        }
        poop.boxes(HullMaterial.MAST, -5.45F, 2.0F, 1.4F, -5.35F, 4.05F, 1.5F);
        poop.boxes(HullMaterial.MAST, -3.15F, 2.0F, 1.4F, -3.05F, 4.05F, 1.5F);
        Fittings.lantern(poop, -5.75F, 3.55F, 0.0F, 0.7F);
        poop.box(HullMaterial.DARK, -5.8F, 2.82F, -0.05F, -5.4F, 2.92F, 0.05F);
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.rakedMast(1.35F, DECK, 9.4F, 0.36F, 1.0F);
        rigging.rakedMast(-2.4F, DECK, 8.0F, 0.3F, 0.7F);
        rigging.beam(HullMaterial.MAST, 5.9F, 4.3F, 0.24F, -1.0F, 11.4F, 0.24F, 0.2F, 0.2F);
        rigging.beam(HullMaterial.MAST, 0.2F, 4.9F, 0.22F, -5.2F, 10.2F, 0.22F, 0.2F, 0.2F);
        rigging.rope(2.35F, 9.3F, 0.0F, 6.7F, 3.1F, 0.0F);
        rigging.rope(2.35F, 9.3F, 0.0F, -1.7F, 7.9F, 0.0F);
        for (int side = -1; side <= 1; side += 2) {
            rigging.rope(2.3F, 9.0F, 0.0F, 0.4F, 1.65F, 1.88F * side);
            rigging.rope(2.3F, 9.0F, 0.0F, 1.0F, 1.65F, 1.88F * side);
            rigging.rope(-1.75F, 7.7F, 0.0F, -3.2F, 2.8F, 1.7F * side);
            rigging.rope(-1.75F, 7.7F, 0.0F, -2.6F, 1.8F, 1.88F * side);
        }
        Fittings.flagPole(rigging, 2.4F, 9.2F, 10.95F);
        Fittings.flagPole(rigging, -1.7F, 7.8F, 9.45F);
    }

    private static void buildCargo(HullBuilder ship) {
        HullBuilder first = ship.group("cargo_0");
        Fittings.barrel(first, 2.0F, DECK, 0.75F);
        Fittings.barrel(first, 2.0F, DECK, -0.85F);
        HullBuilder second = ship.group("cargo_1");
        Fittings.bale(second, -0.75F, 1.02F, -0.45F, 0.6F, 0.5F, 0.8F);
        HullBuilder third = ship.group("cargo_2");
        Fittings.bale(third, -0.7F, 1.52F, -0.35F, 0.5F, 0.4F, 0.6F);
        Fittings.bale(third, -0.55F, DECK, 0.75F, 0.5F, 0.4F, 0.6F);
        Fittings.chest(ship.group("cargo_3"), -4.9F, POOP, -1.05F);
    }
}
