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

/** Royal brig: two square rigged masts and a broadside of three. */
public class RoyalBrigEntity extends CrownShip implements Bannerable, Sailable, Cannonable {
    public static final String ID = "royal_brig";

    /** A box has a square footprint, so the hull is a row of them. The steps lead from deck to deck. */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-1.8F, 0.0F, 0.0F, 3.9F, 1.81F),//deck aft
            ShipPartEntity.Definition.hull(0.6F, 0.0F, 0.0F, 4.0F, 1.81F),//deck
            ShipPartEntity.Definition.hull(2.6F, 0.0F, 0.0F, 3.4F, 1.81F),//deck forward
            ShipPartEntity.Definition.hull(4.2F, 0.0F, 0.0F, 2.2F, 1.81F),//bow
            ShipPartEntity.Definition.hull(5.5F, 0.4F, 0.0F, 0.9F, 3.2F),//stem
            ShipPartEntity.Definition.hull(-4.35F, 0.0F, 0.7F, 2.1F, 2.56F),//quarterdeck, starboard
            ShipPartEntity.Definition.hull(-4.35F, 0.0F, -0.7F, 2.1F, 2.56F),//quarterdeck, port
            ShipPartEntity.Definition.hull(-3.05F, 1.81F, 0.0F, 0.6F, 0.4F),//step to the quarterdeck
            ShipPartEntity.Definition.mast(2.7F, 0.0F, 0.38F, 12.8F),//fore mast
            ShipPartEntity.Definition.mast(-1.5F, 0.0F, 0.4F, 13.4F)//main mast
    );

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float DECK = 0.46F;
    private static final float QUARTERDECK = 1.21F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -4.95F, QUARTERDECK, 0.0F),
            ShipSeat.passenger(1, -3.8F, QUARTERDECK, -1.1F),
            ShipSeat.cannon(2, -2.1F, DECK, 1.235F, 0),
            ShipSeat.cannon(3, -2.1F, DECK, -1.235F, 1),
            ShipSeat.gunner(4, -2.1F, DECK, 0.55F, 0),
            ShipSeat.gunner(5, -2.1F, DECK, -0.55F, 1),
            ShipSeat.passenger(6, -3.8F, QUARTERDECK, 1.1F),
            ShipSeat.cannon(7, 0.0F, DECK, 1.287F, 2),
            ShipSeat.passenger(8, 1.15F, DECK, 0.0F),
            ShipSeat.cannon(9, 0.0F, DECK, -1.287F, 3),
            ShipSeat.gunner(13, 0.0F, DECK, 0.5F, 2),
            ShipSeat.passenger(11, 3.7F, DECK, 0.0F),
            ShipSeat.gunner(14, 0.0F, DECK, -0.5F, 3),
            ShipSeat.cannon(10, 2.1F, DECK, 1.117F, 4),
            ShipSeat.cannon(12, 2.1F, DECK, -1.117F, 5),
            ShipSeat.gunner(15, 2.1F, DECK, 0.5F, 4),
            ShipSeat.gunner(16, 2.1F, DECK, -0.5F, 5)
    );

    /**
     * x is positive towards the stern, y upwards and z outwards, on either side.
     * The slots alternate: even ones to starboard, odd ones to port.
     */
    private static final List<CannonPosition> CANNONS = List.of(
            new CannonPosition(1.615D, 1.935D, 0.95D, true),
            new CannonPosition(1.615D, 1.935D, 0.95D, false),
            new CannonPosition(0.0D, 1.935D, 0.99D, true),
            new CannonPosition(0.0D, 1.935D, 0.99D, false),
            new CannonPosition(-1.615D, 1.935D, 0.859D, true),
            new CannonPosition(-1.615D, 1.935D, 0.859D, false)
    );

    /** The lanterns. On a long deck the last one is only light, thrown forward. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-5.5D, 4.51D, 0.0D));

    public RoyalBrigEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level, CrownsConfig.ROYAL_BRIG);
    }

    public static RoyalBrigEntity summon(Level level, double x, double y, double z) {
        return at(new RoyalBrigEntity(ModEntities.ROYAL_BRIG.get(), level), x, y, z);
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
        return new UpgradeCosts(12, 4, 8);
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 5.4F, 0.6F, -5.2F, 1.3F);
    }

    @Override
    public CannonPosition getCannonPosition(int index) {
        return CANNONS.get(index);
    }

    @Override
    public byte getMaxCannonPerSide() {
        return 3;
    }

    @Override
    public double getCannonAimY() {
        return 3.5D;
    }

    @Override
    public float getCannonHeightOffset() {
        return 1.29F;
    }

    /** Square sails on both masts. */
    @Override
    public float getHeadWindMultiplier() {
        return 0.25F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.25F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 1.45F;
    }
}
