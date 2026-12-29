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
import com.talhanation.smallships.world.entity.ship.GalleonEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Galleon: two rows of cannons behind port lids, a long gilded beak and a high
 * narrow stern with a gallery, windows and three lanterns. The measures are blocks
 * in the {@link ShipFrame} before {@link #LENGTH}, {@link #HEIGHT} and
 * {@link #WIDTH} bring the plan to its full size.
 */
public class GalleonModel extends TimberShipModel<GalleonEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, GalleonEntity.ID + "_model"), "main");

    /** The ship was planned smaller; the plan is stretched by these. */
    private static final float LENGTH = 1.2F;
    private static final float HEIGHT = 1.1F;
    private static final float WIDTH = 1.1F;

    private static final float KEEL = -0.8F;
    private static final float GUN_DECK = 0.45F;
    private static final float DECK = 1.85F;
    private static final float QUARTERDECK = 3.85F;
    private static final float POOP = 5.5F;
    private static final float FORECASTLE = 3.75F;
    private static final Frame[] FRAMES = {
            new Frame(-6.6F, 1.2F, 1.65F, 3.7F), new Frame(-5.6F, 1.9F, 1.95F, 3.4F), new Frame(-4.0F, 2.4F, 2.2F, 3.0F),
            new Frame(-2.0F, 2.7F, 2.35F, 2.75F), new Frame(0.0F, 2.75F, 2.4F, 2.65F), new Frame(2.0F, 2.65F, 2.3F, 2.7F),
            new Frame(4.0F, 2.2F, 2.05F, 3.0F), new Frame(5.5F, 1.4F, 1.5F, 3.35F, 0.1F), new Frame(6.6F, 0.5F, 0.85F, 3.7F, 0.3F),
            new Frame(7.1F, 0.1F, 0.3F, 3.9F, 0.5F)};
    /** one for each cannon of the entity: five a side below, three on the upper deck */
    private static final GunPort[] LOWER_PORTS = {
            new GunPort(-4.1F, 0.7F, 1.15F), new GunPort(-2.4F, 0.7F, 1.15F), new GunPort(-0.7F, 0.7F, 1.15F), new GunPort(1.0F, 0.7F, 1.15F), new GunPort(2.7F, 0.7F, 1.15F)};
    private static final GunPort[] UPPER_PORTS = {
            new GunPort(-1.25F, 2.1F, 2.5F), new GunPort(0.3F, 2.1F, 2.5F), new GunPort(1.85F, 2.1F, 2.5F)};

    public GalleonModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return build(plan -> {
            HullBuilder ship = plan.scaled(LENGTH, HEIGHT, WIDTH);
            buildHull(ship.group("hull"));
            buildBeak(ship.group("beak"));
            buildSterncastle(ship.group("stern_castle"));
            buildSternFace(ship.group("stern"));
            buildForecastle(ship.group("forecastle"));
            buildRigging(ship.group("rigging"));
            ship.group("rudder", -6.65F, 0.0F, 0.0F).box(HullMaterial.DARK, -7.1F, -0.9F, -0.11F, -6.65F, 2.4F, 0.11F);
            HullBuilder sheets = ship.group("sheets");
            for (int side = -1; side <= 1; side += 2) {
                sheets.rope(0.4F, 4.6F, 3.75F * side, -1.5F, 2.75F, 2.35F * side);
                sheets.rope(5.1F, 5.1F, 2.95F * side, 3.5F, 4.5F, 2.0F * side);
            }
            buildCargo(ship);
        });
    }

    private static void buildHull(HullBuilder hull) {
        GunPort[] ports = new GunPort[LOWER_PORTS.length + UPPER_PORTS.length];
        System.arraycopy(LOWER_PORTS, 0, ports, 0, LOWER_PORTS.length);
        System.arraycopy(UPPER_PORTS, 0, ports, LOWER_PORTS.length, UPPER_PORTS.length);
        hull.planking(FRAMES, KEEL, 7, 0.0F, ports, new float[]{0.36F, 0.62F, 1.0F}, new Band(5, HullMaterial.PAINT));
        for (GunPort port : LOWER_PORTS) {
            Fittings.portLid(hull, port.x(), 1.3F, HullBuilder.halfAt(FRAMES, KEEL, port.x(), 1.3F));
        }
        float[] stations = {-6.5F, -5.6F, -4.0F, -2.0F, 0.0F, 2.0F, 4.0F, 5.5F, 6.6F, 7.1F};
        hull.deck(HullMaterial.DARK, HullBuilder.outline(FRAMES, KEEL, GUN_DECK, stations), GUN_DECK, 0.1F);
        hull.deck(HullMaterial.DECK, HullBuilder.outline(FRAMES, KEEL, DECK, stations), DECK, 0.1F);
        hull.beam(HullMaterial.DARK, 7.15F, -0.85F, 0.0F, 7.7F, 3.9F, 0.0F, 0.3F, 0.4F);
        hull.box(HullMaterial.DARK, -6.5F, -0.98F, -0.15F, 7.1F, -0.75F, 0.15F);
        for (int row = 0; row < 6; row++) {
            float half = 1.25F + 0.4F * (row + 0.5F) / 6.0F;
            hull.box(HullMaterial.PLANK, -6.74F, -0.8F + row * 0.76F, -half, -6.56F, -0.04F + row * 0.76F, half);
        }
        Fittings.hatch(hull, -0.6F, 0.8F, 0.65F, DECK);
        Fittings.anchors(hull, 5.6F, 1.5F, 1.62F);
    }

    private static void buildBeak(HullBuilder beak) {
        beak.beams(HullMaterial.DARK, 6.4F, 3.2F, 1.0F, 10.0F, 3.55F, 0.15F, 0.13F, 0.22F);
        beak.beams(HullMaterial.MAST, 6.8F, 2.2F, 0.6F, 9.9F, 3.2F, 0.13F, 0.13F, 0.2F);
        beak.beams(HullMaterial.GOLD, 6.4F, 3.7F, 1.05F, 9.9F, 3.95F, 0.17F, 0.1F, 0.12F);
        for (int i = 0; i < 7; i++) {
            float half = 0.8F - 0.6F * i / 7.0F;
            beak.box(HullMaterial.DECK, 7.2F + i * 0.4F, 3.18F + i * 0.04F, -half, 7.32F + i * 0.4F, 3.28F + i * 0.04F, half);
        }
        beak.box(HullMaterial.GOLD, 9.85F, 3.2F, -0.2F, 10.25F, 4.05F, 0.2F);
        beak.box(HullMaterial.GOLD, 10.1F, 3.75F, -0.13F, 10.45F, 4.1F, 0.13F);
    }

    private static void buildSterncastle(HullBuilder castle) {
        Edge[] deck = {new Edge(-7.3F, 1.55F), new Edge(-6.0F, 1.75F), new Edge(-4.4F, 2.0F), new Edge(-2.6F, 2.15F)};
        Edge[] rail = {deck[1], deck[2], deck[3]};
        castle.deck(HullMaterial.DECK, deck, QUARTERDECK, 0.0F);
        castle.walls(HullMaterial.PLANK, deck, 2.8F, QUARTERDECK, 0.0F, 0.14F);
        castle.walls(HullMaterial.DARK, deck, 3.75F, 3.93F, 0.05F, 0.18F);
        castle.walls(HullMaterial.GOLD, deck, 3.25F, 3.45F, 0.08F, 0.06F);
        castle.railing(rail, QUARTERDECK, 0.85F);
        castle.boxes(HullMaterial.PLANK, -2.68F, DECK, 0.5F, -2.54F, 3.75F, 2.15F);
        castle.box(HullMaterial.DARK, -2.72F, 3.6F, -2.2F, -2.5F, 3.93F, 2.2F);
        castle.ladder(6, -2.5F, QUARTERDECK, -1.6F, DECK, 1.0F, 1.65F);
        castle.ladder(6, -2.5F, QUARTERDECK, -1.6F, DECK, -1.65F, -1.0F);
        castle.crossRailing(null, -2.62F, 0.9F, QUARTERDECK, 0.85F);

        Edge[] poop = {new Edge(-7.7F, 1.3F), new Edge(-6.4F, 1.5F), new Edge(-5.0F, 1.68F)};
        castle.deck(HullMaterial.DECK, poop, POOP, 0.0F);
        castle.walls(HullMaterial.PAINT, poop, 4.6F, POOP, 0.0F, 0.13F);
        castle.walls(HullMaterial.PLANK, poop, 3.9F, 4.65F, 0.0F, 0.13F);
        castle.walls(HullMaterial.GOLD, poop, 5.4F, 5.58F, 0.04F, 0.18F);
        castle.railing(poop, POOP, 0.8F);
        castle.boxes(HullMaterial.PLANK, -5.06F, QUARTERDECK, 0.4F, -4.94F, 5.4F, 1.65F);
        castle.box(HullMaterial.DARK, -5.1F, 5.3F, -1.7F, -4.9F, 5.58F, 1.7F);
        castle.ladder(5, -4.9F, POOP, -4.0F, QUARTERDECK, 0.75F, 1.35F);
    }

    private static void buildSternFace(HullBuilder stern) {
        for (int row = 0; row < 2; row++) {
            stern.box(HullMaterial.PLANK, -7.45F, 2.7F + row * 1.15F, -1.6F, -7.3F, 3.85F + row * 1.15F, 1.6F);
            stern.box(HullMaterial.PAINT, -7.8F, 3.85F + row * 1.225F, -1.34F, -7.64F, 5.075F + row * 1.225F, 1.34F);
        }
        stern.box(HullMaterial.GOLD, -7.86F, 6.2F, -1.4F, -7.6F, 6.36F, 1.4F);
        stern.box(HullMaterial.GOLD, -7.86F, 5.42F, -1.4F, -7.6F, 5.6F, 1.4F);
        stern.box(HullMaterial.GOLD, -7.9F, 5.7F, -0.42F, -7.8F, 6.15F, 0.42F);
        for (int i = -1; i <= 1; i++) {
            Fittings.window(stern, -7.82F, 4.4F, i * 0.85F, 0.22F, 0.75F);
            Fittings.window(stern, -7.47F, 2.85F, i * 0.85F, 0.22F, 0.6F);
        }
        // the gallery
        stern.box(HullMaterial.DARK, -8.2F, 3.7F, -1.55F, -7.4F, 3.85F, 1.55F);
        stern.crossRailing(null, -8.15F, 1.5F, 3.85F, 0.6F);
        stern.boxes(HullMaterial.DARK, -8.2F, 4.32F, 1.42F, -7.7F, 4.45F, 1.58F);
        stern.beams(HullMaterial.DARK, -7.3F, 2.9F, 1.2F, -8.1F, 3.7F, 1.4F, 0.13F, 0.18F);
        stern.beams(HullMaterial.DARK, -6.7F, 1.9F, 1.1F, -7.4F, 2.75F, 1.3F, 0.14F, 0.2F);
        Fittings.lantern(stern, -7.95F, 7.0F, -1.0F, 0.7F);
        Fittings.lantern(stern, -7.95F, 7.45F, 0.0F, 1.15F);
        Fittings.lantern(stern, -7.95F, 7.0F, 1.0F, 0.7F);
    }

    private static void buildForecastle(HullBuilder castle) {
        Edge[] deck = {new Edge(3.4F, 2.05F), new Edge(4.6F, 1.8F), new Edge(5.8F, 1.35F), new Edge(6.7F, 0.9F)};
        castle.deck(HullMaterial.DECK, deck, FORECASTLE, 0.0F);
        castle.walls(HullMaterial.PLANK, deck, 2.9F, FORECASTLE, 0.0F, 0.14F);
        castle.walls(HullMaterial.DARK, deck, 3.65F, 3.83F, 0.05F, 0.18F);
        castle.railing(deck, FORECASTLE, 0.8F);
        castle.box(HullMaterial.DARK, 3.34F, 3.5F, -2.05F, 3.5F, 3.83F, 2.05F);
        castle.boxes(HullMaterial.PLANK, 3.36F, DECK, 1.2F, 3.48F, 3.6F, 2.05F);
        castle.ladder(6, 3.3F, FORECASTLE, 2.4F, DECK, -0.35F, 0.35F);
        castle.crossRailing(HullMaterial.PAINT, 6.7F, 0.9F, FORECASTLE, 0.8F);
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.mast(0.0F, DECK, 13.6F, 0.48F);
        rigging.crowsNest(0.0F, 9.4F);
        rigging.mast(4.7F, FORECASTLE, 12.0F, 0.38F);
        rigging.crowsNest(4.7F, 8.9F);
        rigging.mast(-5.4F, POOP, 11.3F, 0.28F);
        Fittings.yard(rigging, 0.0F, 9.0F, 3.6F);
        Fittings.yard(rigging, 0.0F, 13.0F, 2.3F);
        Fittings.yard(rigging, 4.7F, 8.5F, 2.8F);
        Fittings.yard(rigging, 4.7F, 11.5F, 1.8F);
        rigging.beam(HullMaterial.MAST, -3.2F, 6.6F, 0.22F, -7.6F, 12.2F, 0.22F, 0.2F, 0.22F);
        rigging.beam(HullMaterial.MAST, 6.6F, 4.2F, 0.0F, 11.4F, 6.6F, 0.0F, 0.26F, 0.26F);
        rigging.rope(11.3F, 6.6F, 0.0F, 4.7F, 11.8F, 0.0F);
        rigging.rope(6.6F, 4.6F, 0.0F, 0.0F, 9.6F, 0.0F);
        rigging.rope(4.7F, 11.8F, 0.0F, 0.0F, 13.4F, 0.0F);
        rigging.rope(-5.4F, 11.1F, 0.0F, 0.0F, 9.6F, 0.0F);
        rigging.shrouds(-0.1F, 9.3F, 2.4F, 2.7F, 1.8F);
        rigging.shrouds(4.6F, 8.8F, 1.8F, 4.5F, 1.0F);
        Fittings.flagPole(rigging, 0.0F, 13.5F, 15.15F);
        Fittings.flagPole(rigging, 4.7F, 11.9F, 13.45F);
        Fittings.flagPole(rigging, -5.4F, 11.2F, 12.65F);
    }

    private static void buildCargo(HullBuilder ship) {
        HullBuilder first = ship.group("cargo_0");
        Fittings.barrel(first, 2.75F, DECK, 1.45F);
        Fittings.barrel(first, 2.75F, DECK, 0.85F);
        HullBuilder second = ship.group("cargo_1");
        Fittings.bale(second, -0.4F, 2.02F, -0.5F, 0.6F, 0.5F, 0.9F);
        Fittings.bale(second, 0.25F, 2.02F, -0.45F, 0.45F, 0.42F, 0.8F);
        HullBuilder third = ship.group("cargo_2");
        Fittings.barrel(third, 2.75F, DECK, -1.45F);
        Fittings.barrel(third, 2.75F, DECK, -0.85F);
        HullBuilder fourth = ship.group("cargo_3");
        Fittings.chest(fourth, -4.6F, QUARTERDECK, -0.95F);
        Fittings.chest(fourth, -3.8F, DECK, -0.4F);
    }
}
