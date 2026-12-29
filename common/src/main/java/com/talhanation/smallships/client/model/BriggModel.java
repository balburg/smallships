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
import com.talhanation.smallships.world.entity.ship.BriggEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Brigg: a flush deck behind a painted band with gun ports, two masts with square
 * sails, a gaff sail and a jib. All measures are blocks in the {@link ShipFrame}.
 */
public class BriggModel extends TimberShipModel<BriggEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, BriggEntity.ID + "_model"), "main");

    private static final float KEEL = -0.6F;
    private static final float DECK = 1.0F;
    private static final Frame[] FRAMES = {
            new Frame(-5.4F, 1.0F, 1.55F, 2.6F), new Frame(-4.4F, 1.5F, 1.85F, 2.4F), new Frame(-2.8F, 1.85F, 2.05F, 2.2F),
            new Frame(-0.8F, 2.0F, 2.15F, 2.1F), new Frame(1.2F, 1.95F, 2.1F, 2.1F), new Frame(3.0F, 1.55F, 1.85F, 2.25F),
            new Frame(4.5F, 0.85F, 1.35F, 2.5F, 0.15F), new Frame(5.4F, 0.12F, 0.35F, 2.8F, 0.5F)};
    /** one for each cannon of the entity */
    private static final GunPort[] PORTS = {new GunPort(-2.1F, 1.3F, 1.74F), new GunPort(0.0F, 1.26F, 1.7F), new GunPort(2.1F, 1.28F, 1.72F)};

    public BriggModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        return build(ship -> {
            buildHull(ship.group("hull"));
            buildStern(ship.group("stern"));
            buildRigging(ship.group("rigging"));
            ship.group("rudder", -5.56F, 0.0F, 0.0F).box(HullMaterial.DARK, -6.0F, -0.7F, -0.1F, -5.56F, 1.6F, 0.1F);
            HullBuilder sheets = ship.group("sheets");
            for (float x : new float[]{-1.5F, 2.7F}) {
                for (int side = -1; side <= 1; side += 2) {
                    sheets.rope(x + 0.4F, 4.2F, 2.85F * side, x - 1.3F, 2.2F, 2.05F * side);
                }
            }
            buildCargo(ship);
        });
    }

    private static void buildHull(HullBuilder hull) {
        hull.planking(FRAMES, KEEL, 6, 0.0F, PORTS, new float[]{0.5F, 1.0F}, new Band(4, HullMaterial.OCHRE));
        for (GunPort port : PORTS) {
            Fittings.portLid(hull, port.x(), port.head() + 0.12F, HullBuilder.halfAt(FRAMES, KEEL, port.x(), port.head()));
        }
        hull.deck(HullMaterial.DECK, HullBuilder.outline(FRAMES, KEEL, DECK, -5.3F, -4.4F, -2.8F, -0.8F, 1.2F, 3.0F, 4.5F, 5.5F), DECK, 0.1F);
        hull.beam(HullMaterial.DARK, 5.45F, -0.7F, 0.0F, 6.1F, 3.1F, 0.0F, 0.26F, 0.34F);
        hull.box(HullMaterial.DARK, -5.3F, -0.8F, -0.13F, 5.45F, -0.57F, 0.13F);
        // the head: a knee with a gilded figure
        hull.beam(HullMaterial.DARK, 5.9F, 1.9F, 0.0F, 7.4F, 3.0F, 0.0F, 0.18F, 0.34F);
        hull.beams(HullMaterial.MAST, 5.6F, 2.6F, 0.45F, 7.4F, 3.15F, 0.1F, 0.1F, 0.14F);
        hull.box(HullMaterial.GOLD, 7.2F, 2.95F, -0.16F, 7.55F, 3.55F, 0.16F);
        hull.box(HullMaterial.GOLD, 7.25F, 3.5F, -0.13F, 7.5F, 3.8F, 0.13F);
        Fittings.hatch(hull, -0.55F, 0.75F, 0.6F, DECK);
        Fittings.hatch(hull, 3.3F, 4.1F, 0.45F, DECK);
        Fittings.anchors(hull, 4.35F, 1.1F, 1.42F);
    }

    private static void buildStern(HullBuilder stern) {
        for (int row = 0; row < 4; row++) {
            float half = 1.05F + 0.5F * (row + 0.5F) / 4.0F;
            stern.box(row == 3 ? HullMaterial.OCHRE : HullMaterial.PLANK, -5.56F, -0.6F + row * 0.8F, -half, -5.38F, 0.2F + row * 0.8F, half);
        }
        for (float z : new float[]{-0.95F, -0.32F, 0.32F, 0.95F}) Fittings.window(stern, -5.56F, 1.75F, z, 0.18F, 0.55F);
        stern.box(HullMaterial.GOLD, -5.62F, 2.5F, -1.62F, -5.34F, 2.66F, 1.62F);

        // the quarterdeck is one step higher
        Edge[] deck = {new Edge(-5.4F, 1.5F), new Edge(-4.4F, 1.8F), new Edge(-3.3F, 1.95F)};
        stern.deck(HullMaterial.DECK, deck, 1.75F, 0.0F);
        stern.railing(null, deck, 2.4F, 0.6F);
        stern.crossRailing(null, -5.42F, 1.5F, 2.6F, 0.45F);
        stern.box(HullMaterial.PLANK, -3.38F, DECK, -1.9F, -3.26F, 1.72F, 1.9F);
        stern.ladder(2, -3.2F, 1.75F, -2.75F, DECK, -0.45F, 0.45F);

        // steering wheel
        final float height = 2.75F;
        stern.box(HullMaterial.DARK, -4.55F, 1.75F, -0.08F, -4.4F, height, 0.08F);
        for (int i = 0; i < 8; i++) {
            float from = Mth.PI * i / 4.0F;
            float to = Mth.PI * (i + 1) / 4.0F;
            stern.beam(HullMaterial.MAST, -4.35F, height + 0.42F * Mth.sin(from), 0.42F * Mth.cos(from), -4.35F, height + 0.42F * Mth.sin(to), 0.42F * Mth.cos(to), 0.08F, 0.08F);
            if (i < 4) {
                stern.beam(HullMaterial.DARK, -4.35F, height - 0.55F * Mth.sin(from), -0.55F * Mth.cos(from), -4.35F, height + 0.55F * Mth.sin(from), 0.55F * Mth.cos(from), 0.05F, 0.05F);
            }
        }
        Fittings.lantern(stern, -5.5F, 3.5F, 1.1F, 0.85F);
        Fittings.lantern(stern, -5.5F, 3.5F, -1.1F, 0.85F);
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.mast(-1.5F, DECK, 12.6F, 0.4F);
        rigging.mast(2.7F, DECK, 12.0F, 0.38F);
        for (float x : new float[]{-1.5F, 2.7F}) {
            Fittings.yard(rigging, x, 8.1F, 2.7F);
            Fittings.yard(rigging, x, x < 0.0F ? 11.6F : 11.0F, 1.9F);
            rigging.box(HullMaterial.DARK, x - 0.35F, 8.25F, -0.5F, x + 0.35F, 8.35F, 0.5F);
        }
        // boom and gaff of the aftersail, bowsprit
        rigging.beam(HullMaterial.MAST, -1.7F, 3.2F, 0.0F, -6.4F, 3.5F, 0.0F, 0.18F, 0.18F);
        rigging.beam(HullMaterial.MAST, -1.7F, 7.2F, 0.0F, -5.2F, 9.0F, 0.0F, 0.16F, 0.16F);
        rigging.beam(HullMaterial.MAST, 5.5F, 2.8F, 0.0F, 9.6F, 4.5F, 0.0F, 0.24F, 0.24F);
        rigging.rope(9.5F, 4.5F, 0.0F, 2.7F, 10.2F, 0.0F);
        rigging.rope(9.5F, 4.5F, 0.0F, 2.7F, 11.9F, 0.0F);
        rigging.rope(2.7F, 11.8F, 0.0F, -1.5F, 12.4F, 0.0F);
        rigging.rope(5.9F, 3.1F, 0.0F, 2.7F, 8.2F, 0.0F);
        rigging.shrouds(-1.6F, 8.3F, 2.15F, 2.15F, 1.2F);
        rigging.shrouds(2.6F, 8.3F, 1.9F, 2.25F, 1.2F);
        Fittings.flagPole(rigging, -1.5F, 12.5F, 14.15F);
        Fittings.flagPole(rigging, 2.7F, 11.9F, 13.55F);
    }

    private static void buildCargo(HullBuilder ship) {
        Fittings.barrel(ship.group("cargo_0"), -0.85F, DECK, 0.5F);
        HullBuilder second = ship.group("cargo_1");
        Fittings.bale(second, -0.3F, 1.17F, -0.45F, 0.7F, 0.5F, 0.9F);
        HullBuilder third = ship.group("cargo_2");
        Fittings.barrel(third, 1.15F, DECK, -0.35F);
        Fittings.barrel(third, 1.15F, DECK, 0.35F);
        Fittings.chest(ship.group("cargo_3"), 3.1F, DECK, -1.45F);
    }
}
