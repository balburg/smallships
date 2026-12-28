package com.talhanation.smallships.client.model;

import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.build.HullBuilder;
import com.talhanation.smallships.client.model.build.HullBuilder.Edge;
import com.talhanation.smallships.client.model.build.HullBuilder.Section;
import com.talhanation.smallships.client.model.build.HullMaterial;
import com.talhanation.smallships.client.model.build.ShipFrame;
import com.talhanation.smallships.world.entity.ship.Ship;
import com.talhanation.smallships.world.entity.ship.WarGalleyEntity;
import com.talhanation.smallships.world.entity.ship.abilities.Paddleable;
import com.talhanation.smallships.world.entity.ship.sail.SailDamage;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

/**
 * War galley: a low, long hull with nine oars a side on an outrigger, a
 * fighting platform behind the gilded spur and the captains' tent at the stern.
 * All measures are blocks in the {@link ShipFrame}.
 */
public class WarGalleyModel extends ShipModel<WarGalleyEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, WarGalleyEntity.ID + "_model"), "main");

    private static final int OARS_PER_SIDE = 9;
    /** half the width of the outrigger the oars rest on */
    private static final float OUTRIGGER = 2.25F;

    private final ModelPart root;
    private final ModelPart rudder;
    private final ModelPart sheets;
    private final ModelPart[] cargo = new ModelPart[4];
    private final ModelPart[] portOars = new ModelPart[OARS_PER_SIDE];
    private final ModelPart[] starboardOars = new ModelPart[OARS_PER_SIDE];

    public WarGalleyModel(ModelPart root) {
        this.root = root;
        this.rudder = root.getChild("rudder");
        this.sheets = root.getChild("sheets");
        for (int i = 0; i < this.cargo.length; i++) this.cargo[i] = root.getChild("cargo_" + i);
        for (int i = 0; i < OARS_PER_SIDE; i++) {
            this.portOars[i] = root.getChild("oar_port_" + i);
            this.starboardOars[i] = root.getChild("oar_starboard_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        HullBuilder ship = new HullBuilder(mesh.getRoot());

        buildHull(ship.group("hull"));
        buildRowingDeck(ship.group("rowing_deck"));
        buildPlatform(ship.group("platform"));
        buildStern(ship.group("stern"));
        buildRigging(ship.group("rigging"));
        for (int i = 0; i < OARS_PER_SIDE; i++) {
            buildOar(ship, "oar_port_" + i, benchX(i), -1);
            buildOar(ship, "oar_starboard_" + i, benchX(i), 1);
        }

        HullBuilder rudder = ship.group("rudder", -7.0F, 0.0F, 0.0F);
        rudder.box(HullMaterial.DARK, -7.55F, -0.5F, -0.09F, -7.0F, 1.5F, 0.09F);

        // the rope at the lower corner, only there while the sails are set
        ship.group("sheets").rope(-4.1F, 4.1F, 0.4F, -5.0F, 2.5F, 0.6F);

        buildCargo(ship);
        return LayerDefinition.create(mesh, HullMaterial.TEXTURE_SIZE, HullMaterial.TEXTURE_SIZE);
    }

    private static float benchX(int bench) {
        return -4.35F + bench * 0.9F;
    }

    private static void buildHull(HullBuilder hull) {
        Section[] sections = {
                new Section(-6.8F, 0.45F, 0.75F, 1.75F), new Section(-5.8F, 0.95F, 1.2F, 1.35F),
                new Section(-4.4F, 1.35F, 1.45F, 1.1F), new Section(-2.6F, 1.5F, 1.55F, 1.0F),
                new Section(0.0F, 1.55F, 1.6F, 1.0F), new Section(2.6F, 1.45F, 1.5F, 1.0F),
                new Section(4.4F, 1.1F, 1.3F, 1.05F), new Section(5.8F, 0.6F, 0.95F, 1.2F),
                new Section(6.9F, 0.15F, 0.4F, 1.4F)};
        hull.strakes(sections, -0.45F, 0.45F, 0.97F);

        Edge[] bottom = new Edge[sections.length];
        Edge[] deck = new Edge[sections.length];
        for (int i = 0; i < sections.length; i++) {
            bottom[i] = new Edge(sections[i].x(), sections[i].low());
            deck[i] = new Edge(sections[i].x(), (sections[i].low() + sections[i].top()) / 2.0F);
        }
        hull.deck(HullMaterial.DARK, bottom, -0.3F, 0.1F);
        hull.deck(HullMaterial.DECK, deck, 0.55F, 0.06F);
        hull.box(HullMaterial.DARK, -6.6F, -0.62F, -0.12F, 6.8F, -0.42F, 0.12F);
        hull.beam(HullMaterial.DARK, 6.75F, -0.55F, 0.0F, 7.05F, 1.5F, 0.0F, 0.34F, 0.34F);

        // the spur with its gilded head
        hull.beam(HullMaterial.DARK, 6.6F, 1.25F, 0.0F, 9.6F, 1.75F, 0.0F, 0.3F, 0.34F);
        hull.beam(HullMaterial.MAST, 6.6F, 0.85F, 0.0F, 8.4F, 1.45F, 0.0F, 0.2F, 0.24F);
        hull.box(HullMaterial.GOLD, 9.45F, 1.6F, -0.2F, 9.85F, 1.95F, 0.2F);
        hull.beams(HullMaterial.MAST, 6.0F, 1.1F, 0.75F, 8.0F, 1.4F, 0.12F, 0.14F, 0.24F);
    }

    private static void buildRowingDeck(HullBuilder deck) {
        // the frame that carries the oars
        deck.boxes(HullMaterial.PAINT, -4.9F, 0.98F, OUTRIGGER - 0.12F, 4.1F, 1.24F, OUTRIGGER + 0.12F);
        deck.boxes(HullMaterial.DARK, -5.0F, 0.9F, 1.3F, -4.8F, 1.2F, OUTRIGGER + 0.15F);
        deck.boxes(HullMaterial.DARK, 4.0F, 0.9F, 1.2F, 4.2F, 1.2F, OUTRIGGER + 0.15F);
        deck.boxes(HullMaterial.DARK, -4.9F, 1.62F, OUTRIGGER - 0.05F, 4.1F, 1.72F, OUTRIGGER + 0.05F);
        for (int i = 0; i < 10; i++) {
            deck.boxes(HullMaterial.DARK, -4.45F + i * 0.9F - 0.04F, 1.2F, OUTRIGGER - 0.04F, -4.45F + i * 0.9F + 0.04F, 1.65F, OUTRIGGER + 0.04F);
            deck.boxes(HullMaterial.DARK, -4.0F + i * 0.89F - 0.07F, 0.9F, 1.4F, -4.0F + i * 0.89F + 0.07F, 1.02F, OUTRIGGER);
        }

        // gangway between the benches
        deck.box(HullMaterial.MAST, -4.7F, 0.55F, -0.32F, 3.9F, 1.12F, 0.32F);
        deck.box(HullMaterial.DARK, -4.75F, 1.1F, -0.38F, 3.95F, 1.18F, 0.38F);
        for (int i = 0; i < OARS_PER_SIDE; i++) {
            deck.boxes(HullMaterial.DECK, benchX(i) - 0.16F, 0.55F, 0.36F, benchX(i) + 0.16F, 0.92F, 1.45F);
        }
    }

    private static void buildOar(HullBuilder ship, String name, float bench, int side) {
        HullBuilder oar = ship.group(name, bench + 0.1F, 1.3F, OUTRIGGER * side);
        oar.beam(HullMaterial.PLANK, bench + 0.55F, 1.62F, 0.75F * side, bench + 0.1F, 1.3F, OUTRIGGER * side, 0.09F, 0.09F);
        oar.beam(HullMaterial.PLANK, bench + 0.1F, 1.3F, OUTRIGGER * side, bench - 0.62F, -0.12F, 5.0F * side, 0.09F, 0.09F);
        oar.beam(HullMaterial.PLANK, bench - 0.49F, 0.2F, 4.3F * side, bench - 0.65F, -0.18F, 5.15F * side, 0.24F, 0.07F);
    }

    private static void buildPlatform(HullBuilder platform) {
        Edge[] deck = {new Edge(4.0F, 1.75F), new Edge(5.6F, 1.65F), new Edge(6.7F, 1.0F)};
        platform.deck(HullMaterial.DECK, deck, 1.95F, 0.0F);
        platform.box(HullMaterial.DARK, 3.96F, 1.8F, -1.8F, 4.08F, 2.0F, 1.8F);
        platform.walls(HullMaterial.DARK, deck, 1.78F, 2.02F, 0.0F, 0.14F);
        platform.boxes(HullMaterial.DARK, 4.0F, 0.9F, 1.6F, 4.16F, 1.9F, 1.76F);
        platform.boxes(HullMaterial.DARK, 5.5F, 1.1F, 1.22F, 5.66F, 1.9F, 1.38F);
        // breastwork
        platform.beams(HullMaterial.PAINT, 5.6F, 2.4F, 1.62F, 6.7F, 2.4F, 0.97F, 0.1F, 0.8F);
        platform.beams(HullMaterial.DARK, 5.6F, 2.84F, 1.62F, 6.7F, 2.84F, 0.97F, 0.16F, 0.12F);
        platform.box(HullMaterial.PAINT, 6.64F, 2.0F, -1.0F, 6.76F, 2.9F, 1.0F);
        platform.box(HullMaterial.DARK, 6.62F, 2.78F, -1.05F, 6.78F, 2.92F, 1.05F);
        // floor under the second pair of guns, and the steps between them
        platform.boxes(HullMaterial.MAST, 3.1F, 1.0F, 0.4F, 3.85F, 1.14F, 2.1F);
        for (int i = 0; i < 3; i++) {
            platform.box(HullMaterial.DARK, 3.75F - i * 0.2F, 1.72F - i * 0.2F, -0.3F, 3.95F - i * 0.2F, 1.8F - i * 0.2F, 0.3F);
        }
    }

    private static void buildStern(HullBuilder stern) {
        Edge[] deck = {new Edge(-7.3F, 1.25F), new Edge(-6.2F, 1.45F), new Edge(-4.95F, 1.5F)};
        stern.deck(HullMaterial.DECK, deck, 1.75F, 0.0F);
        stern.walls(HullMaterial.DARK, deck, 1.55F, 1.81F, 0.0F, 0.16F);
        stern.walls(HullMaterial.PAINT, deck, 1.79F, 2.41F, 0.0F, 0.1F);
        stern.walls(HullMaterial.GOLD, deck, 2.4F, 2.52F, 0.0F, 0.16F);
        stern.box(HullMaterial.PAINT, -7.36F, 1.55F, -1.27F, -7.24F, 2.5F, 1.27F);
        stern.box(HullMaterial.GOLD, -7.42F, 2.4F, -1.32F, -7.2F, 2.54F, 1.32F);
        stern.beam(HullMaterial.PLANK, -6.8F, 0.4F, 0.0F, -7.3F, 1.7F, 0.0F, 0.9F, 0.3F);
        for (int i = 0; i < 3; i++) {
            stern.box(HullMaterial.DARK, -4.95F + i * 0.2F, 1.5F - i * 0.2F, -0.3F, -4.7F + i * 0.2F, 1.6F - i * 0.2F, 0.3F);
        }

        // the captains' tent: cloth over gilded hoops
        final int facets = 8;
        final float[] hoops = {-7.33F, -6.15F, -4.97F};
        for (float x : hoops) {
            stern.boxes(HullMaterial.GOLD, x - 0.06F, 2.4F, 1.36F, x + 0.06F, 3.0F, 1.48F);
        }
        for (int i = 0; i < facets; i++) {
            float z0 = 1.42F * Mth.cos(Mth.PI * i / facets);
            float z1 = 1.42F * Mth.cos(Mth.PI * (i + 1) / facets);
            float y0 = 2.9F + 1.35F * Mth.sin(Mth.PI * i / facets);
            float y1 = 2.9F + 1.35F * Mth.sin(Mth.PI * (i + 1) / facets);
            stern.sheet(HullMaterial.AWNING, -7.35F, -4.95F, y0, z0, y1, z1, 0.05F);
            for (float x : hoops) {
                stern.beam(HullMaterial.GOLD, x, y0 + 0.03F, z0, x, y1 + 0.03F, z1, 0.14F, 0.12F);
            }
        }

        // three lanterns, the sign of a flagship
        for (int i = -1; i <= 1; i++) {
            float y = i == 0 ? 4.6F : 3.9F;
            stern.beam(HullMaterial.DARK, -7.35F, 2.5F, i * 0.8F, -7.75F, y, i * 0.8F, 0.09F, 0.09F);
            CarrackModel.lantern(stern, -7.78F, y, i * 0.8F, 0.4F);
        }
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.mast(0.2F, 1.1F, 9.0F, 0.36F);
        rigging.mast(4.35F, 1.9F, 7.4F, 0.28F);
        // the long yards of the lateen sails
        rigging.beam(HullMaterial.MAST, 3.3F, 3.6F, 0.25F, -3.9F, 11.2F, 0.25F, 0.2F, 0.22F);
        rigging.beam(HullMaterial.MAST, 7.0F, 3.7F, 0.25F, 2.6F, 8.9F, 0.25F, 0.2F, 0.22F);

        rigging.rope(0.2F, 8.9F, 0.0F, 4.2F, 1.95F, 0.0F);
        rigging.rope(4.35F, 7.3F, 0.0F, 9.4F, 1.8F, 0.0F);
        rigging.rope(0.2F, 8.9F, 0.0F, -4.9F, 2.4F, 0.0F);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = -1; i <= 1; i++) {
                rigging.rope(0.2F, 8.6F, 0.0F, 0.1F + i * 0.96F, 1.2F, OUTRIGGER * side);
            }
            rigging.rope(4.35F, 7.1F, 0.0F, 4.3F, 1.95F, 1.7F * side);
        }

        // flag poles, the flags themselves are the mast banner
        rigging.box(HullMaterial.DARK, 0.15F, 8.9F, -0.05F, 0.25F, 10.55F, 0.05F);
        rigging.box(HullMaterial.DARK, 4.3F, 7.3F, -0.05F, 4.4F, 8.95F, 0.05F);
    }

    /** Four loads under the platform and on the gangway that appear as the hold fills up. */
    private static void buildCargo(HullBuilder ship) {
        for (int i = 0; i < 4; i++) {
            HullBuilder group = ship.group("cargo_" + i);
            float x = -3.9F + i * 1.8F - (i > 1 ? 0.3F : 0.0F);
            group.box(HullMaterial.MAST, x, 1.18F, -0.25F, x + 0.7F, 1.5F, 0.25F);
            group.box(HullMaterial.DARK, x - 0.03F, 1.48F, -0.28F, x + 0.73F, 1.62F, 0.28F);
            group.box(HullMaterial.GOLD, x + 0.28F, 1.38F, 0.26F, x + 0.42F, 1.54F, 0.31F);
        }
    }

    @Override
    public void setupAnim(WarGalleyEntity galley, float partialTicks, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.rudder.yRot = -galley.getRotSpeed() * 0.25F;
        this.sheets.visible = galley.getData(Ship.SAIL_STATE) >= 4 && SailDamage.getState(galley) != SailDamage.State.DESTROYED;

        byte fill = galley.getInvFillState();
        this.cargo[0].visible = fill >= 15;
        this.cargo[1].visible = fill >= 30;
        this.cargo[2].visible = fill >= 60;
        this.cargo[3].visible = fill >= 90;

        row(this.portOars, galley.getRowingTime(Paddleable.PaddleSide.LEFT.ordinal(), partialTicks), -1.0F);
        row(this.starboardOars, galley.getRowingTime(Paddleable.PaddleSide.RIGHT.ordinal(), partialTicks), 1.0F);
    }

    /**
     * One bank of oars, all in the same stroke. The oars are modeled with the
     * blade in the water, so a bank that does not row simply lies still there.
     *
     * @param side 1 to starboard, -1 to port
     */
    private static void row(ModelPart[] oars, float rowingTime, float side) {
        float lift = 0.16F * (1.0F - Mth.cos(rowingTime));
        float sweep = 0.30F * Mth.sin(rowingTime);
        for (ModelPart oar : oars) {
            oar.xRot = lift * side;
            oar.yRot = sweep * side;
        }
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }
}
