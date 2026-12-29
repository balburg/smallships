package com.talhanation.smallships.client.model;

import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.hull.Fittings;
import com.talhanation.smallships.client.model.hull.HullBuilder;
import com.talhanation.smallships.client.model.hull.HullBuilder.Edge;
import com.talhanation.smallships.client.model.hull.HullBuilder.Frame;
import com.talhanation.smallships.client.model.hull.HullBuilder.GunPort;
import com.talhanation.smallships.client.model.hull.HullMaterial;
import com.talhanation.smallships.client.model.hull.ShipFrame;
import com.talhanation.smallships.world.entity.ship.CaravelEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Caravel: a slender hull with a strong sheer, one raised deck over the cabin and
 * two tall lateen sails. All measures are blocks in the {@link ShipFrame}.
 */
public class CaravelModel extends TimberShipModel<CaravelEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, CaravelEntity.ID + "_model"), "main");

    private static final float KEEL = -0.55F;
    private static final float DECK = 0.9F;
    private static final float QUARTERDECK = 2.85F;
    private static final Frame[] FRAMES = {
            new Frame(-4.9F, 0.75F, 1.3F, 2.35F), new Frame(-4.0F, 1.2F, 1.65F, 2.1F), new Frame(-2.6F, 1.5F, 1.85F, 1.8F),
            new Frame(-1.0F, 1.65F, 1.95F, 1.6F), new Frame(0.8F, 1.6F, 1.9F, 1.6F), new Frame(2.4F, 1.25F, 1.65F, 1.8F, 0.1F),
            new Frame(3.8F, 0.7F, 1.15F, 2.15F, 0.4F), new Frame(4.7F, 0.1F, 0.25F, 2.65F, 0.9F)};
    /** one for each cannon of the entity */
    private static final GunPort[] PORTS = {new GunPort(-1.7F, 1.17F, 1.58F), new GunPort(1.0F, 1.13F, 1.52F)};

    public CaravelModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return build(ship -> {
            buildHull(ship.group("hull"));
            buildQuarterdeck(ship.group("quarterdeck"));
            buildRigging(ship.group("rigging"));
            ship.group("rudder", -5.02F, 0.0F, 0.0F).box(HullMaterial.DARK, -5.4F, -0.65F, -0.1F, -5.02F, 2.0F, 0.1F);
            ship.group("sheets").rope(-1.9F, 4.2F, 0.4F, -3.0F, 3.6F, 1.7F);
            buildCargo(ship);
        });
    }

    private static void buildHull(HullBuilder hull) {
        hull.planking(FRAMES, KEEL, 5, 0.0F, PORTS, new float[]{0.42F, 0.62F, 1.0F});
        hull.deck(HullMaterial.DECK, HullBuilder.outline(FRAMES, KEEL, DECK, -4.7F, -4.0F, -2.6F, -1.0F, 0.8F, 2.4F, 3.8F, 4.6F), DECK, 0.1F);
        hull.beam(HullMaterial.DARK, 4.72F, -0.65F, 0.0F, 5.75F, 3.1F, 0.0F, 0.26F, 0.32F);
        hull.box(HullMaterial.DARK, -4.8F, -0.75F, -0.13F, 4.75F, -0.52F, 0.13F);
        // transom
        for (int row = 0; row < 4; row++) {
            float half = 0.8F + 0.5F * (row + 0.5F) / 4.0F;
            hull.box(HullMaterial.PLANK, -5.02F, -0.55F + row * 0.74F, -half, -4.86F, 0.19F + row * 0.74F, half);
        }
        // upright timbers on the planking
        for (float x : new float[]{-3.4F, -0.4F, 2.2F}) {
            hull.beams(HullMaterial.DARK, x, 0.0F, HullBuilder.halfAt(FRAMES, KEEL, x, 0.0F) + 0.12F, x, 1.5F, HullBuilder.halfAt(FRAMES, KEEL, x, 1.5F) + 0.12F, 0.14F, 0.14F);
        }
        // small foredeck
        Edge[] foredeck = {new Edge(3.3F, 1.3F), new Edge(4.3F, 0.9F), new Edge(5.1F, 0.35F)};
        hull.deck(HullMaterial.DECK, foredeck, 1.85F, 0.0F);
        hull.walls(HullMaterial.DARK, foredeck, 2.35F, 2.5F, 0.08F, 0.14F);
        hull.ladder(3, 3.25F, 1.85F, 2.7F, DECK, -0.35F, 0.35F);
        Fittings.hatch(hull, -0.7F, 0.35F, 0.55F, DECK);
        Fittings.anchors(hull, 3.55F, 1.0F, 1.22F);
    }

    private static void buildQuarterdeck(HullBuilder stern) {
        Edge[] deck = {new Edge(-5.7F, 1.3F), new Edge(-4.6F, 1.6F), new Edge(-3.2F, 1.82F), new Edge(-2.3F, 1.9F)};
        stern.deck(HullMaterial.DECK, deck, QUARTERDECK, 0.0F);
        stern.walls(HullMaterial.PLANK, deck, 1.75F, QUARTERDECK, 0.0F, 0.13F);
        stern.walls(HullMaterial.DARK, deck, 2.72F, 2.92F, 0.04F, 0.17F);
        stern.railing(deck, QUARTERDECK, 0.85F);
        stern.box(HullMaterial.PLANK, -5.78F, 2.0F, -1.3F, -5.64F, 2.85F, 1.3F);
        stern.box(HullMaterial.PLANK, -5.78F, 2.85F, -1.3F, -5.64F, 3.7F, 1.3F);
        stern.box(HullMaterial.DARK, -5.82F, 2.75F, -1.36F, -5.6F, 2.92F, 1.36F);
        stern.box(HullMaterial.GOLD, -5.82F, 3.62F, -1.36F, -5.6F, 3.78F, 1.36F);
        Fittings.window(stern, -5.8F, 2.1F, -0.65F, 0.2F, 0.55F);
        Fittings.window(stern, -5.8F, 2.1F, 0.65F, 0.2F, 0.55F);
        for (int i = -1; i <= 1; i++) {
            stern.beam(HullMaterial.DARK, -4.95F, 1.2F, i * 0.9F, -5.7F, 2.05F, i * 0.9F, 0.13F, 0.16F);
        }
        stern.boxes(HullMaterial.PLANK, -2.38F, DECK, 0.45F, -2.25F, 2.75F, 1.85F);
        stern.box(HullMaterial.DARK, -2.42F, 2.6F, -1.9F, -2.2F, 2.92F, 1.9F);
        stern.ladder(6, -2.2F, QUARTERDECK, -1.15F, DECK, -1.0F, -0.4F);
        Fittings.lantern(stern, -5.9F, 4.45F, 0.0F, 0.8F);
        stern.box(HullMaterial.DARK, -5.95F, 3.64F, -0.05F, -5.7F, 3.74F, 0.05F);
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.mast(2.2F, DECK, 10.6F, 0.36F);
        rigging.mast(-3.2F, QUARTERDECK, 8.4F, 0.26F);
        rigging.beam(HullMaterial.MAST, 5.6F, 3.4F, 0.25F, -1.6F, 12.0F, 0.25F, 0.2F, 0.22F);
        rigging.beam(HullMaterial.MAST, -1.5F, 4.5F, 0.22F, -6.2F, 9.8F, 0.22F, 0.2F, 0.22F);
        rigging.rope(2.2F, 10.4F, 0.0F, 5.7F, 3.0F, 0.0F);
        rigging.rope(2.2F, 10.4F, 0.0F, -3.2F, 8.3F, 0.0F);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 3; i++) rigging.rope(2.2F, 10.0F, 0.0F, 2.0F - 0.6F * i, 1.7F, 1.75F * side);
            for (int i = 0; i < 2; i++) rigging.rope(-3.2F, 8.1F, 0.0F, -3.4F - 0.5F * i, 3.6F, 1.75F * side);
        }
        Fittings.flagPole(rigging, 2.2F, 10.5F, 12.25F);
        Fittings.flagPole(rigging, -3.2F, 8.3F, 9.85F);
    }

    private static void buildCargo(HullBuilder ship) {
        HullBuilder first = ship.group("cargo_0");
        Fittings.barrel(first, 2.75F, DECK, 0.75F);
        HullBuilder second = ship.group("cargo_1");
        Fittings.bale(second, -0.5F, 1.07F, -0.45F, 0.6F, 0.5F, 0.8F);
        HullBuilder third = ship.group("cargo_2");
        Fittings.barrel(third, 2.75F, DECK, -0.75F);
        Fittings.bale(third, -0.45F, 1.57F, -0.35F, 0.5F, 0.4F, 0.6F);
        Fittings.chest(ship.group("cargo_3"), -3.6F, DECK, -0.4F);
    }
}
