package com.talhanation.smallships.client.model;

import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.hull.HullBuilder;
import com.talhanation.smallships.client.model.hull.HullBuilder.Edge;
import com.talhanation.smallships.client.model.hull.HullBuilder.GunPort;
import com.talhanation.smallships.client.model.hull.HullBuilder.Section;
import com.talhanation.smallships.client.model.hull.HullMaterial;
import com.talhanation.smallships.client.model.hull.ShipFrame;
import com.talhanation.smallships.world.entity.ship.CarrackEntity;
import com.talhanation.smallships.world.entity.ship.Ship;
import com.talhanation.smallships.world.entity.ship.sail.SailDamage;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * Carrack: a round belly between a two storied stern castle and a three
 * cornered forecastle. All measures are blocks in the {@link ShipFrame}.
 */
public class CarrackModel extends ShipModel<CarrackEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, CarrackEntity.ID + "_model"), "main");

    private final ModelPart root;
    private final ModelPart rudder;
    private final ModelPart sheets;
    private final ModelPart[] cargo = new ModelPart[4];

    public CarrackModel(ModelPart root) {
        this.root = root;
        this.rudder = root.getChild("rudder");
        this.sheets = root.getChild("sheets");
        for (int i = 0; i < this.cargo.length; i++) this.cargo[i] = root.getChild("cargo_" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        HullBuilder ship = new HullBuilder(mesh.getRoot());

        buildHull(ship.group("hull"));
        buildSternCastle(ship.group("stern_castle"));
        buildForecastle(ship.group("forecastle"));
        buildRigging(ship.group("rigging"));

        HullBuilder rudder = ship.group("rudder", -5.7F, 0.0F, 0.0F);
        rudder.box(HullMaterial.DARK, -6.15F, -0.7F, -0.1F, -5.7F, 2.0F, 0.1F);

        // the ropes that hold the lower corners, only there while the sails are set
        HullBuilder sheets = ship.group("sheets");
        for (int side = -1; side <= 1; side += 2) {
            sheets.rope(0.6F, 4.2F, 3.45F * side, -1.4F, 1.9F, 2.2F * side);
            sheets.rope(5.4F, 5.1F, 2.15F * side, 3.4F, 3.7F, 1.95F * side);
        }
        sheets.rope(-7.1F, 6.6F, 0.3F, -6.7F, 5.5F, 0.0F);

        buildCargo(ship);
        return LayerDefinition.create(mesh, HullMaterial.TEXTURE_SIZE, HullMaterial.TEXTURE_HEIGHT);
    }

    private static void buildHull(HullBuilder hull) {
        Section[] sections = {
                new Section(-5.6F, 1.0F, 1.55F, 2.35F), new Section(-4.6F, 1.7F, 1.95F, 2.2F),
                new Section(-3.2F, 2.1F, 2.15F, 2.0F), new Section(-1.6F, 2.3F, 2.2F, 1.85F),
                new Section(0.0F, 2.35F, 2.2F, 1.8F), new Section(1.6F, 2.3F, 2.15F, 1.85F),
                new Section(3.2F, 1.95F, 1.95F, 2.0F), new Section(4.5F, 1.3F, 1.55F, 2.25F),
                new Section(5.6F, 0.55F, 0.95F, 2.6F), new Section(6.3F, 0.12F, 0.3F, 2.9F)};
        // one for each cannon of the entity, the rail runs just above them
        GunPort[] ports = {new GunPort(-1.25F, 1.28F, 1.7F), new GunPort(0.0F, 1.28F, 1.7F), new GunPort(1.25F, 1.28F, 1.7F), new GunPort(2.5F, 1.28F, 1.7F)};
        hull.strakes(sections, -0.55F, ports, 0.36F, 0.58F, 1.04F);

        Edge[] bottom = new Edge[sections.length];
        Edge[] deck = new Edge[sections.length];
        for (int i = 0; i < sections.length; i++) {
            bottom[i] = new Edge(sections[i].x(), sections[i].low());
            deck[i] = new Edge(sections[i].x(), sections[i].low() * 0.55F + sections[i].top() * 0.45F);
        }
        hull.deck(HullMaterial.DARK, bottom, -0.4F, 0.1F);
        hull.deck(HullMaterial.DECK, deck, 1.0F, 0.08F);

        // stem, keel and the flat transom
        hull.beam(HullMaterial.DARK, 6.35F, -0.5F, 0.0F, 6.75F, 3.1F, 0.0F, 0.3F, 0.4F);
        hull.box(HullMaterial.DARK, -5.4F, -0.75F, -0.14F, 6.2F, -0.5F, 0.14F);
        for (int row = 0; row < 4; row++) {
            float half = 1.0F + 0.55F * (row + 0.5F) / 4.0F;
            hull.box(HullMaterial.PLANK, -5.7F, -0.55F + row * 0.73F, -half, -5.52F, -0.55F + (row + 1) * 0.73F, half);
        }

        // skids on the belly, the mark of the type, clear of the gun ports
        for (float x : new float[]{-3.9F, -2.4F, -0.62F, 0.62F, 1.87F}) {
            float low = 2.42F * (1.0F - x * x / 56.25F * 0.8F);
            float high = 2.34F * (1.0F - x * x / 64.0F * 0.75F);
            hull.beams(HullMaterial.DARK, x, 0.1F, low, x, 1.8F, high, 0.16F, 0.16F);
        }

        // hatch amidships
        hull.box(HullMaterial.DARK, 1.3F, 1.0F, -0.7F, 2.6F, 1.12F, 0.7F);
        for (int i = 0; i < 4; i++) {
            hull.box(HullMaterial.MAST, 1.4F + i * 0.3F, 1.1F, -0.6F, 1.55F + i * 0.3F, 1.17F, 0.6F);
        }

        // anchors
        hull.boxes(HullMaterial.IRON, 4.95F, 1.2F, 1.4F, 5.05F, 2.6F, 1.5F);
        hull.boxes(HullMaterial.IRON, 4.6F, 1.15F, 1.39F, 5.4F, 1.27F, 1.51F);
    }

    private static void buildSternCastle(HullBuilder castle) {
        Edge[] halfDeck = {new Edge(-6.4F, 1.6F), new Edge(-5.6F, 1.75F), new Edge(-4.4F, 2.0F), new Edge(-3.0F, 2.12F), new Edge(-1.7F, 2.2F)};
        castle.deck(HullMaterial.DECK, halfDeck, 3.0F, 0.0F);
        castle.walls(HullMaterial.PLANK, halfDeck, 2.05F, 3.0F, 0.0F, 0.14F);
        castle.walls(HullMaterial.DARK, halfDeck, 2.95F, 3.12F, 0.06F, 0.14F);
        castle.railing(halfDeck, 3.0F, 0.95F);

        // front wall with two doorways, and the steps up to the half deck
        castle.boxes(HullMaterial.PLANK, -1.78F, 1.0F, 1.3F, -1.64F, 3.0F, 2.15F);
        castle.box(HullMaterial.PLANK, -1.78F, 1.0F, -0.45F, -1.64F, 3.0F, 0.45F);
        castle.box(HullMaterial.DARK, -1.8F, 2.75F, -2.15F, -1.62F, 3.02F, 2.15F);
        castle.ladder(6, -1.55F, 2.95F, -0.35F, 0.98F, 0.55F, 1.2F);
        castle.box(HullMaterial.DARK, -1.75F, 3.0F, -2.2F, -1.63F, 3.95F, -2.05F);
        castle.box(HullMaterial.DARK, -1.75F, 3.82F, -2.2F, -1.63F, 3.95F, 0.5F);
        for (int i = 0; i < 5; i++) {
            float z = -1.9F + i * 0.55F;
            castle.box(HullMaterial.DARK, -1.74F, 3.0F, z - 0.05F, -1.64F, 3.9F, z + 0.05F);
        }

        // poop deck over the cabin
        Edge[] poop = {new Edge(-6.75F, 1.35F), new Edge(-5.6F, 1.6F), new Edge(-4.3F, 1.8F)};
        castle.deck(HullMaterial.DECK, poop, 4.75F, 0.0F);
        castle.walls(HullMaterial.PLANK, poop, 3.9F, 4.75F, 0.0F, 0.14F);
        castle.walls(HullMaterial.DARK, poop, 4.7F, 4.85F, 0.05F, 0.14F);
        castle.railing(poop, 4.75F, 0.85F);
        for (int row = 0; row < 3; row++) {
            castle.box(HullMaterial.PLANK, -6.8F, 3.0F + row * 0.82F, -1.4F, -6.66F, 3.82F + row * 0.82F, 1.4F);
        }
        castle.box(HullMaterial.DARK, -6.84F, 4.7F, -1.45F, -6.62F, 4.85F, 1.45F);
        castle.box(HullMaterial.DARK, -6.84F, 5.4F, -1.45F, -6.62F, 5.55F, 1.45F);
        castle.box(HullMaterial.PLANK, -6.5F, 2.05F, -1.6F, -6.36F, 3.05F, 1.6F);
        castle.box(HullMaterial.DARK, -6.6F, 2.9F, -1.65F, -6.3F, 3.08F, 1.65F);
        for (int i = -1; i <= 1; i++) {
            castle.beam(HullMaterial.DARK, -5.6F, 1.7F, 1.3F * i, -6.5F, 2.95F, 1.45F * i, 0.16F, 0.2F);
            // cabin windows
            castle.box(HullMaterial.DARK, -6.87F, 3.55F, 0.95F * i - 0.26F, -6.8F, 4.3F, 0.95F * i + 0.26F);
            castle.box(HullMaterial.LIGHT, -6.9F, 3.62F, 0.95F * i - 0.18F, -6.82F, 4.22F, 0.95F * i + 0.18F);
        }
        castle.boxes(HullMaterial.PLANK, -4.36F, 3.0F, 0.55F, -4.24F, 4.75F, 1.75F);
        castle.box(HullMaterial.DARK, -4.4F, 4.6F, -1.8F, -4.2F, 4.78F, 1.8F);
        castle.ladder(6, -4.15F, 4.7F, -3.05F, 2.98F, -1.65F, -1.05F);

        // stern lantern
        castle.box(HullMaterial.DARK, -7.0F, 5.55F, -0.06F, -6.88F, 6.0F, 0.06F);
        castle.box(HullMaterial.DARK, -7.0F, 5.5F, -0.06F, -6.7F, 5.6F, 0.06F);
        lantern(castle, -6.92F, 6.0F, 0.0F, 0.45F);
    }

    private static void buildForecastle(HullBuilder castle) {
        Edge[] deck = {new Edge(3.3F, 1.95F), new Edge(4.6F, 1.6F), new Edge(5.8F, 1.1F), new Edge(7.0F, 0.55F), new Edge(7.6F, 0.22F)};
        castle.deck(HullMaterial.DECK, deck, 3.55F, 0.0F);
        castle.deck(HullMaterial.DARK, deck, 2.85F, 0.1F);
        castle.walls(HullMaterial.PLANK, deck, 2.75F, 3.55F, 0.0F, 0.14F);
        castle.walls(HullMaterial.DARK, deck, 3.5F, 3.68F, 0.06F, 0.14F);
        castle.railing(deck, 3.55F, 0.95F);
        castle.box(HullMaterial.DARK, 3.26F, 3.5F, -2.0F, 3.38F, 3.68F, 2.0F);
        for (int side = -1; side <= 1; side += 2) {
            castle.box(HullMaterial.PLANK, 7.55F, 2.75F, side * 0.13F - 0.13F, 7.7F, 4.5F, side * 0.13F + 0.13F);
        }
        castle.boxes(HullMaterial.DARK, 3.26F, 1.0F, 1.85F, 3.46F, 3.55F, 2.05F);
        castle.beams(HullMaterial.DARK, 5.7F, 2.3F, 0.7F, 6.9F, 2.85F, 0.5F, 0.14F, 0.2F);
        castle.ladder(8, 3.3F, 3.5F, 1.95F, 0.98F, -1.5F, -0.85F);
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.mast(0.2F, 1.0F, 11.2F, 0.42F);
        rigging.mast(0.2F, 11.0F, 13.6F, 0.22F);
        rigging.crowsNest(0.2F, 10.9F);
        rigging.mast(4.9F, 3.5F, 10.2F, 0.32F);
        rigging.mast(-4.9F, 4.7F, 9.8F, 0.26F);

        // yards
        rigging.box(HullMaterial.MAST, 0.3F, 10.0F, -3.65F, 0.5F, 10.2F, 3.65F);
        rigging.box(HullMaterial.MAST, 5.0F, 9.1F, -2.35F, 5.2F, 9.3F, 2.35F);
        rigging.beam(HullMaterial.MAST, -3.0F, 5.9F, 0.2F, -6.9F, 10.6F, 0.2F, 0.2F, 0.22F);
        rigging.beam(HullMaterial.MAST, 6.6F, 3.7F, 0.0F, 10.0F, 5.7F, 0.0F, 0.24F, 0.24F);

        rigging.rope(9.9F, 5.7F, 0.0F, 4.9F, 10.1F, 0.0F);
        rigging.rope(6.4F, 4.4F, 0.0F, 0.2F, 11.2F, 0.0F);
        rigging.rope(4.9F, 10.1F, 0.0F, 0.2F, 12.6F, 0.0F);
        rigging.rope(-4.9F, 9.7F, 0.0F, 0.2F, 11.2F, 0.0F);
        rigging.shrouds(0.1F, 10.7F, 2.3F, 1.85F, 1.7F);
        rigging.shrouds(4.8F, 9.6F, 1.7F, 3.7F, 0.9F);

        // flag poles, the flags themselves are the mast banner
        rigging.box(HullMaterial.DARK, 0.15F, 12.4F, -0.05F, 0.25F, 14.05F, 0.05F);
        rigging.box(HullMaterial.DARK, 4.85F, 10.0F, -0.05F, 4.95F, 11.65F, 0.05F);
        rigging.box(HullMaterial.DARK, -4.95F, 9.6F, -0.05F, -4.85F, 11.25F, 0.05F);
    }

    /** Four loads that appear on deck one after the other as the hold fills up. */
    private static void buildCargo(HullBuilder ship) {
        chest(ship.group("cargo_0"), -1.1F, 1.0F, -0.95F);
        chest(ship.group("cargo_1"), -1.1F, 1.0F, 0.0F);

        HullBuilder barrels = ship.group("cargo_2");
        for (int i = 0; i < 2; i++) {
            float x = 1.55F + i * 0.75F;
            barrels.box(HullMaterial.MAST, x - 0.26F, 1.17F, -0.26F, x + 0.26F, 1.87F, 0.26F);
            barrels.box(HullMaterial.IRON, x - 0.28F, 1.3F, -0.28F, x + 0.28F, 1.36F, 0.28F);
            barrels.box(HullMaterial.IRON, x - 0.28F, 1.68F, -0.28F, x + 0.28F, 1.74F, 0.28F);
        }

        HullBuilder upper = ship.group("cargo_3");
        chest(upper, -3.9F, 3.0F, 0.6F);
        chest(upper, -3.9F, 3.0F, -0.25F);
    }

    static void chest(HullBuilder group, float x, float y, float z) {
        group.box(HullMaterial.MAST, x, y, z, x + 0.5F, y + 0.45F, z + 0.8F);
        group.box(HullMaterial.DARK, x - 0.04F, y + 0.42F, z - 0.03F, x + 0.54F, y + 0.6F, z + 0.83F);
        group.box(HullMaterial.GOLD, x + 0.52F, y + 0.3F, z + 0.33F, x + 0.58F, y + 0.5F, z + 0.47F);
    }

    static void lantern(HullBuilder group, float x, float y, float z, float height) {
        float half = height * 0.42F;
        group.box(HullMaterial.LIGHT, x - half, y, z - half, x + half, y + height, z + half);
        group.box(HullMaterial.GOLD, x - half - 0.05F, y + height - 0.03F, z - half - 0.05F, x + half + 0.05F, y + height + 0.1F, z + half + 0.05F);
        group.box(HullMaterial.GOLD, x - half - 0.05F, y - 0.05F, z - half - 0.05F, x + half + 0.05F, y + 0.03F, z + half + 0.05F);
    }

    @Override
    public void setupAnim(CarrackEntity carrack, float partialTicks, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.rudder.yRot = -carrack.getRotSpeed() * 0.25F;
        this.sheets.visible = carrack.getData(Ship.SAIL_STATE) >= 4 && SailDamage.getState(carrack) != SailDamage.State.DESTROYED;

        byte fill = carrack.getInvFillState();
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
