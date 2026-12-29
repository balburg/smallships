package com.talhanation.smallships.client.model;

import com.talhanation.smallships.client.model.hull.HullBuilder;
import com.talhanation.smallships.world.entity.ship.Ship;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;

public abstract class ShipModel<T extends Ship> extends HierarchicalModel<T> {
    /** @return the part that shines at night, null if this ship carries no lamps. */
    @Nullable
    public ModelPart lamps() {
        return this.root().hasChild(HullBuilder.LAMPS) ? this.root().getChild(HullBuilder.LAMPS) : null;
    }
}
