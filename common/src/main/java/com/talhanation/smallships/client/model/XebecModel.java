package com.talhanation.smallships.client.model;

import com.talhanation.smallships.SmallShipsMod;
import com.talhanation.smallships.client.model.hull.HullBuilder;
import com.talhanation.smallships.client.model.hull.HullBuilder.Edge;
import com.talhanation.smallships.client.model.hull.HullBuilder.GunPort;
import com.talhanation.smallships.client.model.hull.HullBuilder.Section;
import com.talhanation.smallships.client.model.hull.HullMaterial;
import com.talhanation.smallships.client.model.hull.ShipFrame;
import com.talhanation.smallships.world.entity.ship.Ship;
import com.talhanation.smallships.world.entity.ship.XebecEntity;
import com.talhanation.smallships.world.entity.ship.sail.SailDamage;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * Xebec: a low, sharp corsair with a long beak, a quarterdeck that runs out
 * over the stern and three lateen sails. All measures are blocks in the
 * {@link ShipFrame}.
 */
public class XebecModel extends ShipModel<XebecEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(SmallShipsMod.MOD_ID, XebecEntity.ID + "_model"), "main");

    private final ModelPart root;
    private final ModelPart rudder;
    private final ModelPart sheets;
    private final ModelPart[] cargo = new ModelPart[4];

    public XebecModel(ModelPart root) {
        this.root = root;
        this.rudder = root.getChild("rudder");
        this.sheets = root.getChild("sheets");
        for (int i = 0; i < this.cargo.length; i++) this.cargo[i] = root.getChild("cargo_" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        HullBuilder ship = new HullBuilder(mesh.getRoot());

        buildHull(ship.group("hull"));
        buildQuarterdeck(ship.group("quarterdeck"));
        buildBow(ship.group("bow"));
        buildRigging(ship.group("rigging"));

        HullBuilder rudder = ship.group("rudder", -5.5F, 0.0F, 0.0F);
        rudder.box(HullMaterial.DARK, -5.95F, -0.6F, -0.09F, -5.5F, 1.75F, 0.09F);

        // the ropes at the lower corners, only there while the sails are set
        HullBuilder sheets = ship.group("sheets");
        sheets.rope(-3.3F, 4.4F, 0.35F, -3.9F, 3.15F, 0.9F);
        sheets.rope(2.2F, 4.0F, 0.35F, 1.0F, 1.4F, 1.5F);
        sheets.rope(-6.9F, 5.2F, 0.3F, -7.55F, 3.2F, 0.3F);

        for (int i = 0; i < 4; i++) {
            float x = i < 2 ? -0.95F : 0.55F;
            CarrackModel.chest(ship.group("cargo_" + i), x, 0.85F, i % 2 == 0 ? -0.85F : 0.05F);
        }
        return LayerDefinition.create(mesh, HullMaterial.TEXTURE_SIZE, HullMaterial.TEXTURE_HEIGHT);
    }

    private static void buildHull(HullBuilder hull) {
        Section[] sections = {
                new Section(-5.4F, 0.7F, 1.15F, 2.0F), new Section(-4.4F, 1.15F, 1.5F, 1.75F),
                new Section(-2.8F, 1.45F, 1.7F, 1.5F), new Section(-1.0F, 1.55F, 1.8F, 1.4F),
                new Section(1.0F, 1.5F, 1.75F, 1.4F), new Section(2.8F, 1.2F, 1.5F, 1.5F),
                new Section(4.2F, 0.75F, 1.1F, 1.7F), new Section(5.4F, 0.3F, 0.6F, 1.95F),
                new Section(6.0F, 0.08F, 0.22F, 2.15F)};
        // one for each cannon of the entity, cut down through the rail
        GunPort[] ports = {new GunPort(-1.7F, 1.14F, 2.0F), new GunPort(-0.195F, 1.14F, 2.0F), new GunPort(1.3F, 1.14F, 2.0F)};
        hull.strakes(sections, -0.5F, ports, 0.45F, 0.72F, 0.99F);

        Edge[] bottom = new Edge[sections.length];
        Edge[] deck = new Edge[sections.length];
        for (int i = 0; i < sections.length; i++) {
            bottom[i] = new Edge(sections[i].x(), sections[i].low());
            deck[i] = new Edge(sections[i].x(), (sections[i].low() + sections[i].top()) / 2.0F);
        }
        hull.deck(HullMaterial.DARK, bottom, -0.35F, 0.1F);
        hull.deck(HullMaterial.DECK, deck, 0.85F, 0.06F);

        // painted band under the rail
        for (int i = 0; i < sections.length - 1; i++) {
            Section a = sections[i];
            Section b = sections[i + 1];
            hull.siding(HullMaterial.PAINT, a.x(), a.rail() - 0.18F, a.top() + 0.04F, b.x(), b.rail() - 0.18F, b.top() + 0.04F, 0.16F, 0.22F, ports);
        }

        // keel, stem and the narrow transom
        hull.box(HullMaterial.DARK, -5.2F, -0.68F, -0.12F, 5.9F, -0.46F, 0.12F);
        hull.beam(HullMaterial.DARK, 5.95F, -0.55F, 0.0F, 6.35F, 2.3F, 0.0F, 0.26F, 0.34F);
        for (int row = 0; row < 3; row++) {
            float half = 0.75F + 0.35F * (row + 0.5F) / 3.0F;
            hull.box(HullMaterial.PLANK, -5.5F, -0.5F + row * 0.82F, -half, -5.34F, -0.5F + (row + 1) * 0.82F, half);
        }

        // hatch
        hull.box(HullMaterial.DARK, 1.9F, 0.85F, -0.5F, 2.7F, 0.97F, 0.5F);
        for (int i = 0; i < 3; i++) {
            hull.box(HullMaterial.MAST, 2.0F + i * 0.25F, 0.95F, -0.42F, 2.13F + i * 0.25F, 1.02F, 0.42F);
        }
    }

    private static void buildQuarterdeck(HullBuilder stern) {
        Edge[] deck = {new Edge(-7.6F, 0.95F), new Edge(-6.6F, 1.25F), new Edge(-5.4F, 1.5F), new Edge(-4.0F, 1.65F), new Edge(-3.0F, 1.72F)};
        Edge[] sides = {new Edge(-6.6F, 1.25F), new Edge(-5.4F, 1.5F), new Edge(-4.0F, 1.65F), new Edge(-3.0F, 1.72F)};
        stern.deck(HullMaterial.DECK, deck, 2.35F, 0.0F);
        stern.walls(HullMaterial.DARK, deck, 2.18F, 2.4F, 0.0F, 0.16F);
        stern.walls(HullMaterial.PLANK, sides, 1.7F, 2.2F, 0.0F, 0.12F);
        stern.railing(deck, 2.35F, 0.85F);
        for (int i = -1; i <= 1; i++) {
            stern.beam(HullMaterial.DARK, -5.5F, 1.2F, i * 0.8F, -7.3F, 2.2F, i * 0.8F, 0.13F, 0.18F);
        }
        stern.box(HullMaterial.PAINT, -7.68F, 2.3F, -0.98F, -7.54F, 3.25F, 0.98F);
        stern.box(HullMaterial.GOLD, -7.72F, 3.1F, -1.03F, -7.5F, 3.27F, 1.03F);

        // front wall with the doorway behind the steps
        stern.boxes(HullMaterial.PLANK, -3.07F, 0.85F, 0.6F, -2.94F, 2.3F, 1.65F);
        stern.box(HullMaterial.DARK, -3.1F, 2.15F, -1.7F, -2.9F, 2.4F, 1.7F);
        stern.ladder(4, -2.85F, 2.3F, -1.8F, 0.85F, -0.5F, 0.5F);

        stern.beam(HullMaterial.DARK, -7.6F, 3.2F, 0.0F, -7.9F, 3.9F, 0.0F, 0.09F, 0.09F);
        CarrackModel.lantern(stern, -7.9F, 3.9F, 0.0F, 0.42F);
    }

    private static void buildBow(HullBuilder bow) {
        Edge[] deck = {new Edge(3.5F, 1.3F), new Edge(4.4F, 1.05F), new Edge(5.4F, 0.6F), new Edge(5.9F, 0.3F)};
        bow.deck(HullMaterial.DECK, deck, 1.62F, 0.05F);
        bow.box(HullMaterial.DARK, 3.44F, 1.45F, -1.25F, 3.54F, 1.64F, 1.25F);
        bow.ladder(2, 3.4F, 1.6F, 2.9F, 0.9F, -0.4F, 0.4F);

        // the long beak
        bow.beams(HullMaterial.DARK, 4.9F, 2.0F, 0.75F, 8.9F, 2.75F, 0.14F, 0.12F, 0.2F);
        bow.beams(HullMaterial.MAST, 5.4F, 1.55F, 0.5F, 8.7F, 2.55F, 0.12F, 0.12F, 0.16F);
        for (int i = 0; i < 6; i++) {
            float half = 0.62F - 0.46F * i / 6.0F;
            bow.box(HullMaterial.DECK, 5.7F + i * 0.5F, 2.1F + i * 0.1F, -half, 5.82F + i * 0.5F, 2.2F + i * 0.1F, half);
        }
        bow.box(HullMaterial.GOLD, 8.75F, 2.55F, -0.17F, 9.1F, 2.95F, 0.17F);
    }

    private static void buildRigging(HullBuilder rigging) {
        rigging.mast(0.4F, 0.85F, 10.0F, 0.34F);
        rigging.mast(-4.3F, 2.35F, 7.7F, 0.24F);
        // the fore mast leans over the bow
        rigging.beam(HullMaterial.MAST, 3.9F, 1.6F, 0.0F, 5.0F, 8.0F, 0.0F, 0.28F, 0.28F);
        // the long yards of the lateen sails
        rigging.beam(HullMaterial.MAST, 8.2F, 3.6F, 0.25F, 2.9F, 9.8F, 0.25F, 0.2F, 0.22F);
        rigging.beam(HullMaterial.MAST, 3.0F, 3.4F, 0.25F, -3.1F, 11.8F, 0.25F, 0.2F, 0.22F);
        rigging.beam(HullMaterial.MAST, -2.6F, 4.2F, 0.22F, -6.6F, 9.0F, 0.22F, 0.2F, 0.22F);

        rigging.rope(5.0F, 7.9F, 0.0F, 8.9F, 2.8F, 0.0F);
        rigging.rope(0.4F, 9.9F, 0.0F, 4.9F, 7.4F, 0.0F);
        rigging.rope(0.4F, 9.9F, 0.0F, -4.3F, 7.6F, 0.0F);
        for (int side = -1; side <= 1; side += 2) {
            rigging.rope(0.4F, 9.6F, 0.0F, -0.9F, 1.4F, 1.75F * side);
            rigging.rope(0.4F, 9.6F, 0.0F, -0.25F, 1.4F, 1.75F * side);
            rigging.rope(0.4F, 9.6F, 0.0F, 0.4F, 1.4F, 1.75F * side);
            rigging.rope(4.9F, 7.6F, 0.0F, 3.0F, 1.55F, 1.3F * side);
            rigging.rope(4.9F, 7.6F, 0.0F, 3.6F, 1.55F, 1.3F * side);
            rigging.rope(-4.3F, 7.4F, 0.0F, -4.7F, 2.4F, 1.6F * side);
        }

        // flag poles, the flags themselves are the mast banner
        rigging.box(HullMaterial.DARK, 0.35F, 9.9F, -0.05F, 0.45F, 11.55F, 0.05F);
        rigging.box(HullMaterial.DARK, 4.95F, 7.9F, -0.05F, 5.05F, 9.55F, 0.05F);
        rigging.box(HullMaterial.DARK, -4.35F, 7.6F, -0.05F, -4.25F, 9.15F, 0.05F);
    }

    @Override
    public void setupAnim(XebecEntity xebec, float partialTicks, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.rudder.yRot = -xebec.getRotSpeed() * 0.25F;
        this.sheets.visible = xebec.getData(Ship.SAIL_STATE) >= 4 && SailDamage.getState(xebec) != SailDamage.State.DESTROYED;

        byte fill = xebec.getInvFillState();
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
