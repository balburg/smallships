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

/** Lateen caravel: the Portuguese explorer, handy close to the wind. */
public class LateenCaravelEntity extends CrownShip implements Bannerable, Sailable, Cannonable {
    public static final String ID = "lateen_caravel";

    /** A box has a square footprint, so the hull is a row of them. The steps lead from deck to deck. */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-1.0F, 0.0F, 0.0F, 3.4F, 1.71F),//waist aft
            ShipPartEntity.Definition.hull(0.9F, 0.0F, 0.0F, 3.4F, 1.71F),//waist
            ShipPartEntity.Definition.hull(2.6F, 0.0F, 0.0F, 2.7F, 1.71F),//waist forward
            ShipPartEntity.Definition.hull(4.1F, 0.0F, 0.0F, 1.7F, 2.66F),//foredeck
            ShipPartEntity.Definition.hull(5.0F, 1.0F, 0.0F, 0.9F, 2.0F),//bow
            ShipPartEntity.Definition.hull(-3.7F, 0.0F, 0.0F, 2.8F, 3.66F),//cabin
            ShipPartEntity.Definition.hull(-3.3F, 3.3F, 0.85F, 2.0F, 0.36F),//quarterdeck, starboard
            ShipPartEntity.Definition.hull(-3.3F, 3.3F, -0.85F, 2.0F, 0.36F),//quarterdeck, port
            ShipPartEntity.Definition.hull(-4.75F, 2.4F, 0.35F, 1.9F, 1.26F),//stern, starboard
            ShipPartEntity.Definition.hull(-4.75F, 2.4F, -0.35F, 1.9F, 1.26F),//stern, port
            ShipPartEntity.Definition.hull(-1.25F, 1.71F, -0.7F, 0.6F, 0.5F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-1.6F, 1.71F, -0.7F, 0.6F, 1.0F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-1.95F, 1.71F, -0.7F, 0.6F, 1.5F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(2.95F, 1.71F, 0.0F, 0.6F, 0.5F),//step to the foredeck
            ShipPartEntity.Definition.mast(2.2F, 0.0F, 0.36F, 11.4F),//main mast
            ShipPartEntity.Definition.mast(-3.2F, 0.0F, 0.28F, 9.2F)//mizzen mast
    );

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float DECK = 0.36F;
    private static final float QUARTERDECK = 2.31F;
    private static final float FOREDECK = 1.31F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -4.7F, QUARTERDECK, 0.0F),
            ShipSeat.passenger(1, -4.0F, QUARTERDECK, -1.0F),
            ShipSeat.gunner(2, -1.0F, DECK, 0.6F, 0),
            ShipSeat.gunner(3, -1.0F, DECK, -0.6F, 1),
            ShipSeat.passenger(4, -0.1F, DECK, 1.2F),
            ShipSeat.passenger(5, -0.1F, DECK, -1.2F),
            ShipSeat.gunner(6, 1.0F, DECK, 0.45F, 2),
            ShipSeat.gunner(7, 1.0F, DECK, -0.45F, 3),
            ShipSeat.passenger(8, 3.9F, FOREDECK, 0.45F),
            ShipSeat.passenger(9, 3.9F, FOREDECK, -0.45F)
    );

    /**
     * x is positive towards the stern, y upwards and z outwards, on either side.
     * The slots alternate: even ones to starboard, odd ones to port.
     */
    private static final List<CannonPosition> CANNONS = List.of(
            new CannonPosition(1.308D, 1.858D, 0.814D, true),
            new CannonPosition(1.308D, 1.858D, 0.814D, false),
            new CannonPosition(-0.769D, 1.858D, 0.791D, true),
            new CannonPosition(-0.769D, 1.858D, 0.791D, false)
    );

    /** The lanterns. On a long deck the last one is only light, thrown forward. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-5.9D, 5.46D, 0.0D));

    public LateenCaravelEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level, CrownsConfig.LATEEN_CARAVEL);
    }

    public static LateenCaravelEntity summon(Level level, double x, double y, double z) {
        return at(new LateenCaravelEntity(ModEntities.LATEEN_CARAVEL.get(), level), x, y, z);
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
        return new UpgradeCosts(5, 2, 4);
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 5.0F, 0.5F, -4.7F, 1.1F);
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

    /** Lateen sails, made to work back against the trade winds. */
    @Override
    public float getHeadWindMultiplier() {
        return 1.05F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.20F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 0.80F;
    }
}
