package crowns.ships.entity;

import com.talhanation.smallships.world.entity.ship.abilities.*;
import com.talhanation.smallships.world.entity.ship.hitbox.ShipPartEntity;
import com.talhanation.smallships.world.entity.ship.seat.ShipSeat;
import crowns.ships.CrownsConfig;
import crowns.ships.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Rowing boat: for harbours, rivers and going ashore. No sail, no guns. */
public class RowboatEntity extends CrownShip implements Paddleable {
    public static final String ID = "rowboat";

    /** A box has a square footprint, so the hull is a row of them. The steps lead from deck to deck. */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-1.35F, 0.0F, 0.0F, 1.2F, 1.18F),//stern
            ShipPartEntity.Definition.hull(-0.3F, 0.0F, 0.0F, 1.5F, 1.18F),//after oars
            ShipPartEntity.Definition.hull(0.8F, 0.0F, 0.0F, 1.3F, 1.18F),//forward oars
            ShipPartEntity.Definition.hull(1.65F, 0.0F, 0.0F, 0.7F, 1.18F)//bow
    );

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float BENCH = -0.17F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -1.45F, BENCH, 0.0F),
            ShipSeat.passenger(1, -0.55F, BENCH, 0.0F),
            ShipSeat.passenger(2, 0.45F, BENCH, 0.0F),
            ShipSeat.passenger(3, 1.25F, BENCH, 0.0F)
    );

    /** The lanterns. On a long deck the last one is only light, thrown forward. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-1.9D, 1.76D, 0.0D));

    public RowboatEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level, CrownsConfig.ROWBOAT);
    }

    public static RowboatEntity summon(Level level, double x, double y, double z) {
        return at(new RowboatEntity(ModEntities.ROWBOAT.get(), level), x, y, z);
    }

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }

    @Override
    public List<ShipSeat> getSeats() {
        return SEATS;
    }

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    protected UpgradeCosts upgradeCosts() {
        return new UpgradeCosts(2, 0, 1);
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 2.2F, 0.75F, -2.3F, 0.5F);
    }

    /** The part of its speed the crew can row, whatever the wind does. */
    @Override
    public float getOarFactor() {
        return 1.0F;
    }

    /** Longer than it is tall, so the length decides how large the dockyard shows it. */
    @Override
    public float getModelHeight() {
        return 3.6F;
    }
}
