package com.talhanation.smallships.client.model;

import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.hull.Fittings;
import com.talhanation.smallships.client.model.hull.HullBuilder;
import com.talhanation.smallships.client.model.hull.HullBuilder.Edge;
import com.talhanation.smallships.client.model.hull.HullBuilder.Frame;
import com.talhanation.smallships.client.model.hull.HullBuilder.GunPort;
import com.talhanation.smallships.client.model.hull.HullMaterial;
import com.talhanation.smallships.client.model.hull.ShipFrame;
import com.talhanation.smallships.world.entity.ship.CogEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Cog: a straight raked stem and sternpost, overlapping planks, wooden castles on
 * posts and one square sail. All measures are blocks in the {@link ShipFrame}.
 */
public class CogModel extends TimberShipModel<CogEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, CogEntity.ID + "_model"), "main");

    private static final float KEEL = -0.55F;
    private static final float DECK = 1.05F;
    private static final Frame[] FRAMES = {
            new Frame(-3.9F, 0.12F, 0.45F, 2.75F, -1.0F), new Frame(-3.2F, 0.95F, 1.45F, 2.4F, -0.55F), new Frame(-2.0F, 1.55F, 1.95F, 2.05F, -0.2F),
            new Frame(-0.5F, 1.8F, 2.1F, 1.85F), new Frame(1.0F, 1.75F, 2.05F, 1.85F), new Frame(2.3F, 1.35F, 1.75F, 2.05F, 0.25F),
            new Frame(3.2F, 0.75F, 1.2F, 2.4F, 0.7F), new Frame(3.9F, 0.1F, 0.22F, 2.85F, 1.2F)};
    /** one for each cannon of the entity */
    private static final GunPort[] PORTS = {new GunPort(-1.3F, 1.36F, 1.8F), new GunPort(1.1F, 1.36F, 1.8F)};

    public CogModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return build(ship -> {
            buildHull(ship.group("hull"));
            buildSternCastle(ship.group("stern_castle"));
            buildForecastle(ship.group("forecastle"));
            buildRigging(ship.group("rigging"));

            HullBuilder rudder = ship.group("rudder", -4.4F, 0.0F, 0.0F);
            rudder.beam(HullMaterial.MAST, -4.2F, -0.6F, 0.0F, -5.32F, 3.0F, 0.0F, 0.16F, 0.42F);
            rudder.beam(HullMaterial.MAST, -5.25F, 3.1F, 0.0F, -4.0F, 3.3F, 0.0F, 0.1F, 0.1F);

            HullBuilder sheets = ship.group("sheets");
            for (int side = -1; side <= 1; side += 2) {
                sheets.rope(0.3F, 4.3F, 3.0F * side, -1.9F, 1.9F, 1.95F * side);
            }
            buildCargo(ship);
        });
    }

    private static void buildHull(HullBuilder hull) {
        hull.planking(FRAMES, KEEL, 6, 0.06F, PORTS, new float[]{0.45F, 0.97F});
        hull.deck(HullMaterial.DECK, HullBuilder.outline(FRAMES, KEEL, DECK, -3.9F, -3.0F, -2.0F, -0.5F, 1.0F, 2.3F, 3.3F, 4.2F), DECK, 0.1F);
        hull.beam(HullMaterial.DARK, 3.95F, -0.65F, 0.0F, 5.35F, 3.3F, 0.0F, 0.26F, 0.3F);
        hull.beam(HullMaterial.DARK, -3.95F, -0.65F, 0.0F, -5.1F, 3.2F, 0.0F, 0.24F, 0.28F);
        hull.box(HullMaterial.DARK, -3.95F, -0.75F, -0.13F, 3.95F, -0.52F, 0.13F);
        // the deck beams come through the planking
        for (float x : new float[]{-2.4F, -0.1F, 2.3F}) {
            float z = HullBuilder.halfAt(FRAMES, KEEL, x, 1.0F) + 0.1F;
            hull.boxes(HullMaterial.DARK, x - 0.1F, 0.92F, z - 0.13F, x + 0.1F, 1.14F, z + 0.13F);
        }
        Fittings.hatch(hull, 0.55F, 1.65F, 0.6F, DECK);
        Fittings.anchors(hull, 3.55F, 1.3F, 1.32F);
    }

    private static void buildSternCastle(HullBuilder castle) {
        Edge[] deck = {new Edge(-5.6F, 1.5F), new Edge(-4.2F, 1.8F), new Edge(-2.5F, 2.0F)};
        castle.deck(HullMaterial.DECK, deck, 3.35F, 0.0F);
        castle.walls(HullMaterial.DARK, deck, 3.15F, 3.42F, 0.0F, 0.17F);
        castle.box(HullMaterial.DARK, -2.58F, 3.15F, -2.0F, -2.42F, 3.42F, 2.0F);
        castle.box(HullMaterial.DARK, -5.68F, 3.15F, -1.5F, -5.52F, 3.42F, 1.5F);
        Fittings.battlement(castle, deck, 3.35F);
        Fittings.breastwork(castle, -5.6F, 1.5F, 3.35F);
        castle.box(HullMaterial.PLANK, -2.56F, 3.35F, -2.0F, -2.44F, 4.07F, -0.4F);
        castle.box(HullMaterial.DARK, -2.59F, 4.03F, -2.0F, -2.41F, 4.17F, -0.4F);
        castle.boxes(HullMaterial.DARK, -2.69F, DECK, 1.81F, -2.51F, 3.3F, 1.99F);
        castle.boxes(HullMaterial.DARK, -3.79F, DECK, 1.46F, -3.61F, 3.3F, 1.64F);
        castle.beams(HullMaterial.DARK, -4.3F, 2.3F, 0.75F, -5.4F, 3.25F, 1.25F, 0.14F, 0.18F);
        castle.beams(HullMaterial.DARK, -2.6F, 2.5F, 1.9F, -3.3F, 3.2F, 1.85F, 0.12F, 0.14F);
        castle.ladder(7, -2.4F, 3.35F, -1.1F, DECK, 0.25F, 0.9F);
        Fittings.lantern(castle, -5.85F, 5.0F, 0.0F, 1.5F);
        castle.box(HullMaterial.DARK, -5.9F, 3.45F, -0.05F, -5.6F, 3.55F, 0.05F);
    }

    private static void buildForecastle(HullBuilder castle) {
        Edge[] deck = {new Edge(3.7F, 1.45F), new Edge(4.7F, 1.15F), new Edge(5.7F, 0.85F)};
        castle.deck(HullMaterial.DECK, deck, 3.35F, 0.0F);
        castle.walls(HullMaterial.DARK, deck, 3.15F, 3.42F, 0.0F, 0.17F);
        castle.box(HullMaterial.DARK, 3.62F, 3.15F, -1.45F, 3.78F, 3.42F, 1.45F);
        Fittings.battlement(castle, deck, 3.35F);
        Fittings.breastwork(castle, 5.7F, 0.85F, 3.35F);
        castle.boxes(HullMaterial.DARK, 3.7F, 2.3F, 1.12F, 3.86F, 3.3F, 1.28F);
        castle.beams(HullMaterial.DARK, 4.5F, 2.6F, 0.4F, 5.4F, 3.25F, 0.75F, 0.12F, 0.16F);
        castle.ladder(7, 3.6F, 3.35F, 2.2F, DECK, -0.95F, -0.35F);
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.mast(-0.1F, DECK, 10.3F, 0.42F);
        rigging.crowsNest(-0.1F, 9.9F);
        Fittings.yard(rigging, -0.1F, 9.2F, 2.9F);
        rigging.shrouds(-0.2F, 9.6F, 2.1F, 1.9F, 1.4F);
        rigging.rope(5.4F, 3.4F, 0.0F, -0.1F, 10.0F, 0.0F);
        rigging.rope(-5.6F, 4.1F, 0.0F, -0.1F, 10.0F, 0.0F);
        Fittings.flagPole(rigging, -0.1F, 10.2F, 12.15F);
    }

    private static void buildCargo(HullBuilder ship) {
        HullBuilder first = ship.group("cargo_0");
        Fittings.barrel(first, 2.3F, DECK, 0.65F);
        Fittings.barrel(first, 2.3F, DECK, 1.25F);
        HullBuilder second = ship.group("cargo_1");
        Fittings.bale(second, -2.35F, DECK, -1.2F, 0.6F, 0.5F, 0.7F);
        Fittings.bale(second, -2.3F, 1.55F, -1.1F, 0.5F, 0.4F, 0.5F);
        HullBuilder third = ship.group("cargo_2");
        Fittings.barrel(third, 1.95F, DECK, -1.25F);
        Fittings.bale(third, 0.8F, 1.22F, -0.4F, 0.6F, 0.5F, 0.8F);
        Fittings.chest(ship.group("cargo_3"), -3.4F, DECK, -0.4F);
    }
}
