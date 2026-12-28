package com.talhanation.smallships.world.item;

import com.talhanation.smallships.world.entity.ship.CarrackEntity;
import com.talhanation.smallships.world.entity.ship.Ship;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class CarrackItem extends ShipItem {
    public CarrackItem(Boat.Type type, Properties properties) {
        super(type, properties);
    }

    @Override
    protected @NotNull Ship getShip(@NotNull Level level, double x, double y, double z) {
        return CarrackEntity.summon(level, x, y, z);
    }
}
