package com.talhanation.smallships.client.model;

import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.hull.Fittings;
import com.talhanation.smallships.client.model.hull.HullBuilder;
import com.talhanation.smallships.client.model.hull.HullBuilder.Edge;
import com.talhanation.smallships.client.model.hull.HullBuilder.GunPort;
import com.talhanation.smallships.client.model.hull.HullMaterial;
import com.talhanation.smallships.client.model.hull.ShipFrame;
import com.talhanation.smallships.world.entity.ship.HulkEntity;
import com.talhanation.smallships.world.entity.ship.Ship;
import com.talhanation.smallships.world.entity.ship.sail.SailDamage;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * Hulk: clinker planks that sweep up at both ends instead of meeting a stem, a
 * crenellated castle fore and aft and an open hold between them. All measures
 * are blocks in the {@link ShipFrame}.
 */
public class HulkModel extends ShipModel<HulkEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, HulkEntity.ID + "_model"), "main");

    private final ModelPart root;
    private final ModelPart rudder;
    private final ModelPart sheets;
    private final ModelPart[] cargo = new ModelPart[4];

    public HulkModel(ModelPart root) {
        this.root = root;
        this.rudder = root.getChild("rudder");
        this.sheets = root.getChild("sheets");
        for (int i = 0; i < this.cargo.length; i++) this.cargo[i] = root.getChild("cargo_" + i);
    }

    /** One frame of the hull; unlike on the other ships the keel rises with it. */
    private record Frame(float x, float low, float top, float rail, float keel) {
        float y(float share) {
            return this.keel + (this.rail - this.keel) * share;
        }

        /** Rounded below, nearly upright above. */
        float half(float share) {
            return this.low * (0.72F + 0.28F * Math.min(1.0F, share * 2.2F)) + (this.top - this.low) * share;
        }
    }

    private static final int STRAKES = 6;

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        HullBuilder ship = new HullBuilder(mesh.getRoot());

        buildHull(ship.group("hull"));
        buildSternCastle(ship.group("stern_castle"));
        buildForecastle(ship.group("forecastle"));
        buildRigging(ship.group("rigging"));

        HullBuilder rudder = ship.group("rudder", -6.2F, 0.0F, 0.0F);
        rudder.beam(HullMaterial.DARK, -6.25F, -0.55F, 0.0F, -6.4F, 3.2F, 0.0F, 0.2F, 0.45F);

        // the ropes that hold the lower corners, only there while the sails are set
        HullBuilder sheets = ship.group("sheets");
        for (int side = -1; side <= 1; side += 2) {
            sheets.rope(0.0F, 4.5F, 3.75F * side, -2.2F, 3.0F, 2.4F * side);
        }
        sheets.rope(-7.2F, 5.5F, 0.3F, -6.95F, 4.3F, 0.3F);

        buildCargo(ship);
        return LayerDefinition.create(mesh, HullMaterial.TEXTURE_SIZE, HullMaterial.TEXTURE_HEIGHT);
    }

    private static void buildHull(HullBuilder hull) {
        Frame[] frames = {
                new Frame(-6.0F, 1.15F, 1.45F, 3.1F, 1.0F), new Frame(-5.0F, 1.75F, 2.0F, 2.7F, 0.4F),
                new Frame(-3.6F, 2.25F, 2.4F, 2.35F, 0.0F), new Frame(-1.8F, 2.5F, 2.55F, 2.1F, -0.4F),
                new Frame(0.0F, 2.6F, 2.6F, 2.05F, -0.55F), new Frame(1.8F, 2.5F, 2.55F, 2.1F, -0.4F),
                new Frame(3.6F, 2.15F, 2.35F, 2.4F, 0.0F), new Frame(5.0F, 1.35F, 1.8F, 2.85F, 0.65F),
                new Frame(6.2F, 0.4F, 0.85F, 3.4F, 1.7F)};
        // one for each cannon of the entity, between the two upper wales
        GunPort[] ports = {new GunPort(-1.755F, 1.42F, 1.9F), new GunPort(-0.155F, 1.36F, 1.87F)};
        for (int i = 0; i < frames.length - 1; i++) {
            Frame a = frames[i];
            Frame b = frames[i + 1];
            float height = Math.max(a.rail() - a.keel(), b.rail() - b.keel()) / STRAKES + 0.06F;
            for (int strake = 0; strake < STRAKES; strake++) {
                float share = (strake + 0.5F) / STRAKES;
                // every second plank stands proud of its neighbours
                float lap = 0.05F * (strake % 2);
                hull.siding(HullMaterial.PLANK, a.x(), a.y(share), a.half(share) + lap, b.x(), b.y(share), b.half(share) + lap, 0.15F, height, ports);
            }
            for (int wale = 1; wale <= 3; wale++) {
                float share = wale / 3.0F;
                hull.beams(HullMaterial.DARK, a.x(), a.y(share), a.half(share) + 0.1F, b.x(), b.y(share), b.half(share) + 0.1F, 0.15F, 0.17F);
            }
            // the bottom, in three widths because no timber is as wide as the hull
            float half = Math.min(a.low(), b.low()) * 0.8F + 0.15F;
            for (int plank = -1; plank <= 1; plank++) {
                float z = plank * half * 2.0F / 3.0F;
                hull.beam(HullMaterial.DARK, a.x(), a.keel() - 0.02F, z, b.x(), b.keel() - 0.02F, z, half * 2.0F / 3.0F + 0.02F, 0.16F);
            }
        }

        for (GunPort port : ports) hull.portFrame(port, 2.57F, 2.6F, 2.1F);

        Edge[] deck = {new Edge(-5.0F, 1.88F), new Edge(-3.6F, 2.33F), new Edge(-1.8F, 2.52F), new Edge(0.0F, 2.6F), new Edge(1.8F, 2.52F), new Edge(3.6F, 2.25F), new Edge(5.0F, 1.58F)};
        hull.deck(HullMaterial.DECK, deck, 1.15F, 0.08F);

        // both ends are closed with flat boards
        for (int row = 0; row < 3; row++) {
            hull.box(HullMaterial.PLANK, -6.12F, 1.0F + row * 0.7F, -1.2F, -5.94F, 1.7F + row * 0.7F, 1.2F);
        }
        hull.box(HullMaterial.PLANK, 6.12F, 1.8F, -0.75F, 6.3F, 2.6F, 0.75F);
        hull.box(HullMaterial.PLANK, 6.12F, 2.6F, -0.75F, 6.3F, 3.4F, 0.75F);
        // and framed, so that no plank ends in the open
        hull.box(HullMaterial.DARK, 6.06F, 1.58F, -0.9F, 6.34F, 1.84F, 0.9F);
        hull.boxes(HullMaterial.DARK, 6.06F, 1.6F, 0.7F, 6.34F, 3.42F, 0.98F);
        hull.box(HullMaterial.DARK, -6.16F, 0.84F, -1.45F, -5.9F, 1.08F, 1.45F);
        hull.boxes(HullMaterial.DARK, -6.16F, 0.86F, 1.18F, -5.9F, 3.12F, 1.52F);
        hull.beam(HullMaterial.DARK, -5.0F, -0.4F, 0.0F, -6.1F, -0.35F, 0.0F, 0.2F, 0.3F);

        // the deck beams come through the planking, as on the town seals
        for (float x : new float[]{-2.7F, -0.9F, 0.9F, 2.7F}) {
            hull.boxes(HullMaterial.DARK, x - 0.12F, 1.35F, 2.48F, x + 0.12F, 1.6F, 2.76F);
        }
        hull.box(HullMaterial.DARK, 0.9F, 1.15F, -1.15F, 2.3F, 1.28F, 1.15F);
        for (int i = 0; i < 4; i++) {
            hull.box(HullMaterial.MAST, 1.0F + i * 0.33F, 1.25F, -1.05F, 1.17F + i * 0.33F, 1.31F, 1.05F);
        }
        hull.boxes(HullMaterial.IRON, 4.35F, 1.6F, 2.2F, 4.45F, 2.9F, 2.3F);
        hull.boxes(HullMaterial.IRON, 4.0F, 1.55F, 2.19F, 4.8F, 1.67F, 2.31F);
    }

    private static void buildSternCastle(HullBuilder castle) {
        Edge[] deck = {new Edge(-7.0F, 1.75F), new Edge(-5.6F, 2.0F), new Edge(-4.0F, 2.25F), new Edge(-2.9F, 2.35F)};
        castle.deck(HullMaterial.DECK, deck, 3.45F, 0.0F);
        castle.walls(HullMaterial.DARK, deck, 3.25F, 3.52F, 0.0F, 0.17F);
        battlement(castle, deck, 3.45F);
        breastwork(castle, -7.0F, 1.75F, 3.45F);

        float[][] posts = {{-5.4F, 1.95F}, {-4.1F, 2.28F}, {-3.0F, 2.28F}};
        for (float[] post : posts) {
            castle.boxes(HullMaterial.DARK, post[0] - 0.08F, 2.3F, post[1] - 0.08F, post[0] + 0.08F, 3.4F, post[1] + 0.08F);
        }
        for (int i = -1; i <= 1; i++) {
            castle.beam(HullMaterial.DARK, -6.0F, 2.4F, i * 1.0F, -6.85F, 3.3F, i * 1.4F, 0.16F, 0.2F);
        }

        // a lantern behind the breastwork
        Fittings.lantern(castle, -7.25F, 5.7F, 0.0F, 2.1F);
        castle.box(HullMaterial.DARK, -7.3F, 3.65F, -0.05F, -7.0F, 3.75F, 0.05F);

        // painted shields of a free city
        float[][] shields = {{-6.2F, 2.02F}, {-5.1F, 2.18F}, {-4.0F, 2.36F}};
        for (float[] shield : shields) {
            castle.boxes(HullMaterial.AWNING, shield[0] - 0.22F, 3.55F, shield[1] - 0.03F, shield[0] + 0.22F, 4.15F, shield[1] + 0.03F);
        }

        // front wall with the way below, and the steps up
        castle.boxes(HullMaterial.PLANK, -2.95F, 1.15F, 1.0F, -2.82F, 3.3F, 2.3F);
        castle.box(HullMaterial.DARK, -2.98F, 3.2F, -2.35F, -2.8F, 3.5F, 2.35F);
        castle.ladder(7, -2.75F, 3.45F, -1.35F, 1.15F, -0.95F, -0.3F);
    }

    private static void buildForecastle(HullBuilder castle) {
        Edge[] deck = {new Edge(4.0F, 1.95F), new Edge(5.2F, 1.65F), new Edge(6.6F, 1.15F)};
        castle.deck(HullMaterial.DECK, deck, 3.75F, 0.0F);
        castle.walls(HullMaterial.DARK, deck, 3.55F, 3.82F, 0.0F, 0.17F);
        castle.box(HullMaterial.DARK, 3.95F, 3.55F, -1.98F, 4.07F, 3.8F, 1.98F);
        battlement(castle, deck, 3.75F);
        breastwork(castle, 6.62F, 1.15F, 3.75F);
        castle.boxes(HullMaterial.DARK, 4.05F, 2.3F, 1.77F, 4.21F, 3.6F, 1.93F);
        castle.boxes(HullMaterial.DARK, 5.3F, 2.8F, 1.42F, 5.46F, 3.6F, 1.58F);
        castle.beams(HullMaterial.DARK, 6.0F, 2.9F, 0.6F, 6.55F, 3.6F, 0.9F, 0.14F, 0.18F);
        castle.ladder(8, 3.95F, 3.75F, 2.4F, 1.15F, 0.4F, 1.05F);
    }

    /** Boards, a rail and merlons along both sides of a castle. */
    private static void battlement(HullBuilder castle, Edge[] outline, float y) {
        castle.walls(HullMaterial.PLANK, outline, y, y + 0.75F, 0.0F, 0.12F);
        castle.walls(HullMaterial.DARK, outline, y + 0.72F, y + 0.86F, 0.0F, 0.17F);
        for (int i = 0; i < outline.length - 1; i++) {
            Edge a = outline[i];
            Edge b = outline[i + 1];
            int merlons = Math.max(1, Math.round((b.x() - a.x()) / 0.85F));
            for (int merlon = 0; merlon < merlons; merlon++) {
                float from = (merlon + 0.18F) / merlons;
                float to = (merlon + 0.72F) / merlons;
                castle.beams(HullMaterial.PLANK,
                        a.x() + (b.x() - a.x()) * from, y + 1.08F, a.half() + (b.half() - a.half()) * from,
                        a.x() + (b.x() - a.x()) * to, y + 1.08F, a.half() + (b.half() - a.half()) * to, 0.12F, 0.46F);
            }
        }
    }

    /** The same across the end of a castle. */
    private static void breastwork(HullBuilder castle, float x, float half, float y) {
        castle.box(HullMaterial.PLANK, x - 0.07F, y, -half, x + 0.07F, y + 0.75F, half);
        castle.box(HullMaterial.DARK, x - 0.09F, y + 0.72F, -half, x + 0.09F, y + 0.86F, half);
        int merlons = Math.round(half * 2.0F / 0.8F);
        float width = half * 2.0F / merlons;
        for (int merlon = 0; merlon < merlons; merlon++) {
            float z = -half + (merlon + 0.23F) * width;
            castle.box(HullMaterial.PLANK, x - 0.06F, y + 0.85F, z, x + 0.06F, y + 1.31F, z + width * 0.54F);
        }
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.mast(-0.4F, 1.15F, 11.6F, 0.46F);
        rigging.crowsNest(-0.4F, 11.2F);
        rigging.mast(-5.2F, 3.45F, 8.6F, 0.24F);

        // yards and bowsprit
        rigging.box(HullMaterial.MAST, -0.3F, 10.3F, -3.95F, -0.1F, 10.5F, 3.95F);
        rigging.beam(HullMaterial.MAST, -3.7F, 4.9F, 0.2F, -7.0F, 8.9F, 0.2F, 0.2F, 0.22F);
        rigging.beam(HullMaterial.MAST, 6.3F, 3.5F, 0.0F, 8.7F, 5.0F, 0.0F, 0.22F, 0.22F);

        rigging.rope(8.6F, 5.0F, 0.0F, -0.4F, 11.3F, 0.0F);
        rigging.rope(-5.2F, 8.5F, 0.0F, -0.4F, 11.3F, 0.0F);
        rigging.shrouds(-0.5F, 10.9F, 2.6F, 2.1F, 1.7F);

        // flag poles, the flags themselves are the mast banner
        rigging.box(HullMaterial.DARK, -0.45F, 11.5F, -0.05F, -0.35F, 13.85F, 0.05F);
        rigging.box(HullMaterial.DARK, -5.25F, 8.5F, -0.05F, -5.15F, 10.05F, 0.05F);
    }

    /** Four loads around the hatch that appear one after the other as the hold fills up. */
    private static void buildCargo(HullBuilder ship) {
        HullBuilder first = ship.group("cargo_0");
        barrel(first, 1.25F, 1.31F, -0.75F);
        barrel(first, 1.9F, 1.31F, -0.75F);

        HullBuilder second = ship.group("cargo_1");
        bale(second, 1.6F, 1.31F, 0.2F, 2.2F, 1.81F, 1.0F);
        bale(second, 0.95F, 1.31F, 0.35F, 1.5F, 1.73F, 1.0F);

        HullBuilder third = ship.group("cargo_2");
        barrel(third, 1.25F, 1.31F, -0.1F);
        barrel(third, 3.2F, 1.15F, -1.3F);
        barrel(third, 3.2F, 1.15F, -0.65F);

        HullBuilder fourth = ship.group("cargo_3");
        CarrackModel.chest(fourth, 4.3F, 1.15F, -0.9F);
        CarrackModel.chest(fourth, 4.3F, 1.15F, 0.1F);
    }

    private static void barrel(HullBuilder group, float x, float y, float z) {
        group.box(HullMaterial.MAST, x - 0.27F, y, z - 0.27F, x + 0.27F, y + 0.75F, z + 0.27F);
        group.box(HullMaterial.IRON, x - 0.3F, y + 0.12F, z - 0.3F, x + 0.3F, y + 0.19F, z + 0.3F);
        group.box(HullMaterial.IRON, x - 0.3F, y + 0.55F, z - 0.3F, x + 0.3F, y + 0.62F, z + 0.3F);
    }

    /** A bale of cloth with a rope around it. */
    private static void bale(HullBuilder group, float x0, float y0, float z0, float x1, float y1, float z1) {
        float middle = (x0 + x1) / 2.0F;
        group.box(HullMaterial.DECK, x0, y0, z0, x1, y1, z1);
        group.box(HullMaterial.ROPE, middle - 0.05F, y0, z0 - 0.02F, middle + 0.05F, y1 + 0.03F, z1 + 0.02F);
    }

    @Override
    public void setupAnim(HulkEntity hulk, float partialTicks, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.rudder.yRot = -hulk.getRotSpeed() * 0.25F;
        this.sheets.visible = hulk.getData(Ship.SAIL_STATE) >= 4 && SailDamage.getState(hulk) != SailDamage.State.DESTROYED;

        byte fill = hulk.getInvFillState();
        this.cargo[0].visible = fill >= 15;
        this.cargo[1].visible = fill >= 30;
        this.cargo[2].visible = fill >= 60;
        this.cargo[3].visible = fill >= 90;
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }
}
