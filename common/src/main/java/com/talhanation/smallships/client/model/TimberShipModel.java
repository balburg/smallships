package com.talhanation.smallships.client.model;

import com.talhanation.smallships.client.model.hull.HullBuilder;
import com.talhanation.smallships.client.model.hull.HullMaterial;
import com.talhanation.smallships.world.entity.ship.ContainerShip;
import com.talhanation.smallships.world.entity.ship.Ship;
import com.talhanation.smallships.world.entity.ship.sail.SailDamage;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * What all hulls built with the {@link HullBuilder} have in common: a rudder
 * that turns, ropes that are only there while the sails are set, four loads that
 * appear as the hold fills up.
 *
 * A model builds the groups {@code rudder}, {@code sheets} and
 * {@code cargo_0} to {@code cargo_3}; the hull itself goes into groups of any name.
 */
public abstract class TimberShipModel<T extends ContainerShip> extends ShipModel<T> {
    private static final int[] CARGO_STAGES = {15, 30, 60, 90};

    private final ModelPart root;
    private final ModelPart rudder;
    private final ModelPart sheets;
    private final ModelPart[] cargo = new ModelPart[CARGO_STAGES.length];

    protected TimberShipModel(ModelPart root) {
        this.root = root;
        this.rudder = root.getChild("rudder");
        this.sheets = root.getChild("sheets");
        for (int i = 0; i < this.cargo.length; i++) this.cargo[i] = root.getChild("cargo_" + i);
    }

    protected static LayerDefinition build(Consumer<HullBuilder> plan) {
        MeshDefinition mesh = new MeshDefinition();
        plan.accept(new HullBuilder(mesh.getRoot()));
        return LayerDefinition.create(mesh, HullMaterial.TEXTURE_SIZE, HullMaterial.TEXTURE_HEIGHT);
    }

    @Override
    public void setupAnim(T ship, float partialTicks, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.rudder.yRot = -ship.getRotSpeed() * 0.25F;
        this.sheets.visible = ship.getData(Ship.SAIL_STATE) >= 4 && SailDamage.getState(ship) != SailDamage.State.DESTROYED;
        byte fill = ship.getInvFillState();
        for (int i = 0; i < this.cargo.length; i++) this.cargo[i].visible = fill >= CARGO_STAGES[i];
    }

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }
}
