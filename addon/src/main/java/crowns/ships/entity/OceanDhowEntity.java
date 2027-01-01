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

/** Ocean dhow: the monsoon trader of the Indian Ocean under two lateen sails. */
public class OceanDhowEntity extends CrownShip implements Bannerable, Sailable, Cannonable {
    public static final String ID = "ocean_dhow";

    /** A box has a square footprint, so the hull is a row of them. The steps lead from deck to deck. */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-1.4F, 0.0F, 0.0F, 3.4F, 1.66F),//waist aft
            ShipPartEntity.Definition.hull(0.8F, 0.0F, 0.0F, 3.2F, 1.66F),//waist
            ShipPartEntity.Definition.hull(2.6F, 0.0F, 0.0F, 2.2F, 1.66F),//waist forward
            ShipPartEntity.Definition.hull(3.8F, 0.6F, 0.0F, 1.5F, 1.91F),//foredeck
            ShipPartEntity.Definition.hull(4.9F, 1.2F, 0.0F, 0.9F, 1.4F),//bow
            ShipPartEntity.Definition.hull(5.9F, 2.0F, 0.0F, 0.8F, 1.2F),//stem
            ShipPartEntity.Definition.hull(-4.1F, 0.0F, 0.4F, 2.4F, 2.66F),//poop, starboard
            ShipPartEntity.Definition.hull(-4.1F, 0.0F, -0.4F, 2.4F, 2.66F),//poop, port
            ShipPartEntity.Definition.hull(-2.65F, 1.66F, 0.0F, 0.6F, 0.5F),//step to the poop
            ShipPartEntity.Definition.hull(2.75F, 1.66F, 0.0F, 0.6F, 0.45F),//step to the foredeck
            ShipPartEntity.Definition.mast(1.55F, 0.0F, 0.4F, 10.2F),//main mast
            ShipPartEntity.Definition.mast(-2.25F, 0.0F, 0.34F, 8.8F)//mizzen mast
    );

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float DECK = 0.31F;
    private static final float POOP = 1.31F;
    private static final float FOREDECK = 1.16F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -4.6F, POOP, 0.0F),
            ShipSeat.passenger(1, -3.6F, POOP, 1.0F),
            ShipSeat.cannon(2, -1.75F, DECK, 1.111F, 0),
            ShipSeat.cannon(3, -1.75F, DECK, -1.111F, 1),
            ShipSeat.gunner(4, -1.55F, DECK, 0.5F, 0),
            ShipSeat.gunner(5, -1.55F, DECK, -0.5F, 1),
            ShipSeat.gunner(6, 0.65F, DECK, 0.5F, 2),
            ShipSeat.gunner(7, 0.65F, DECK, -0.5F, 3),
            ShipSeat.cannon(8, 0.85F, DECK, 1.069F, 2),
            ShipSeat.cannon(9, 0.85F, DECK, -1.069F, 3),
            ShipSeat.passenger(10, 3.7F, FOREDECK, 0.5F),
            ShipSeat.passenger(11, 3.7F, FOREDECK, -0.5F)
    );

    /**
     * x is positive towards the stern, y upwards and z outwards, on either side.
     * The slots alternate: even ones to starboard, odd ones to port.
     */
    private static final List<CannonPosition> CANNONS = List.of(
            new CannonPosition(1.346D, 1.82D, 0.855D, true),
            new CannonPosition(1.346D, 1.82D, 0.855D, false),
            new CannonPosition(-0.654D, 1.82D, 0.822D, true),
            new CannonPosition(-0.654D, 1.82D, 0.822D, false)
    );

    /** The lanterns. On a long deck the last one is only light, thrown forward. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-5.75D, 4.56D, 0.0D));

    public OceanDhowEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level, CrownsConfig.OCEAN_DHOW);
    }

    public static OceanDhowEntity summon(Level level, double x, double y, double z) {
        return at(new OceanDhowEntity(ModEntities.OCEAN_DHOW.get(), level), x, y, z);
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
        return new UpgradeCosts(3, 2, 3);
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 4.4F, 0.5F, -4.9F, 1.0F);
    }

    @Override
    public CannonPosition getCannonPosition(int index) {
        return CANNONS.get(index);
    }

    @Override
    public byte getMaxCannonPerSide() {
        return 2;
    }

    @Override
    public double getCannonAimY() {
        return 3.0D;
    }

    @Override
    public float getCannonHeightOffset() {
        return 1.29F;
    }

    /** Two lateen sails. */
    @Override
    public float getHeadWindMultiplier() {
        return 0.60F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.25F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 1.05F;
    }

    @Override
    public boolean isEffectedByCargoPenalty() {
        return false;
    }
}
