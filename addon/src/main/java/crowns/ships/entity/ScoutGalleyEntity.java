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

/** Scout galley: six oars a side and one lateen sail, to look and to carry news. */
public class ScoutGalleyEntity extends CrownShip implements Bannerable, Sailable, Paddleable, Cannonable {
    public static final String ID = "scout_galley";

    /** A box has a square footprint, so the hull is a row of them. The steps lead from deck to deck. */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-2.2F, 0.0F, 0.0F, 2.7F, 1.75F),//rowing deck aft
            ShipPartEntity.Definition.hull(0.0F, 0.0F, 0.0F, 2.7F, 1.75F),//rowing deck
            ShipPartEntity.Definition.hull(1.8F, 0.0F, 0.0F, 2.4F, 1.75F),//rowing deck forward
            ShipPartEntity.Definition.hull(-4.6F, 0.0F, 0.0F, 2.2F, 2.21F),//stern deck
            ShipPartEntity.Definition.hull(3.6F, 0.0F, 0.0F, 1.9F, 2.11F),//platform
            ShipPartEntity.Definition.hull(4.8F, 0.0F, 0.0F, 1.1F, 2.4F),//bow
            ShipPartEntity.Definition.hull(6.2F, 1.7F, 0.0F, 0.7F, 0.6F),//spur
            ShipPartEntity.Definition.hull(7.3F, 1.85F, 0.0F, 0.8F, 0.75F),//head of the spur
            ShipPartEntity.Definition.mast(0.0F, 0.0F, 0.32F, 9.2F)//mast
    );

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float BENCH = 0.38F;
    private static final float STERN = 0.86F;
    private static final float PLATFORM = 0.76F;
    private static final float DECK = 0.01F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -4.6F, STERN, 0.0F),
            ShipSeat.passenger(1, -2.1F, BENCH, 0.75F),
            ShipSeat.passenger(2, -2.1F, BENCH, -0.75F),
            ShipSeat.passenger(3, -1.1F, BENCH, 0.75F),
            ShipSeat.passenger(4, -1.1F, BENCH, -0.75F),
            ShipSeat.passenger(5, -0.1F, BENCH, 0.75F),
            ShipSeat.passenger(6, -0.1F, BENCH, -0.75F),
            ShipSeat.gunner(7, 4.1F, PLATFORM, 0.4F, 0),
            ShipSeat.gunner(8, 4.1F, PLATFORM, -0.4F, 1),
            ShipSeat.cannon(9, 3.3F, PLATFORM, 0.75F, 0),
            ShipSeat.cannon(10, 3.3F, PLATFORM, -0.75F, 1),
            ShipSeat.passenger(11, 1.4F, BENCH, 0.0F)
    );

    /**
     * x is positive towards the stern, y upwards and z outwards, on either side.
     * The slots alternate: even ones to starboard, odd ones to port.
     */
    private static final List<CannonPosition> CANNONS = List.of(
            new CannonPosition(-2.538D, 2.166D, 0.577D, true),
            new CannonPosition(-2.538D, 2.166D, 0.577D, false)
    );

    /** The lanterns. On a long deck the last one is only light, thrown forward. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-6.05D, 4.91D, 0.0D));

    public ScoutGalleyEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level, CrownsConfig.SCOUT_GALLEY);
    }

    public static ScoutGalleyEntity summon(Level level, double x, double y, double z) {
        return at(new ScoutGalleyEntity(ModEntities.SCOUT_GALLEY.get(), level), x, y, z);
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
        return new UpgradeCosts(5, 1, 4);
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 5.0F, 0.4F, -4.9F, 0.8F);
    }

    @Override
    public CannonPosition getCannonPosition(int index) {
        return CANNONS.get(index);
    }

    @Override
    public byte getMaxCannonPerSide() {
        return 1;
    }

    @Override
    public double getCannonAimY() {
        return 3.0D;
    }

    @Override
    public float getCannonHeightOffset() {
        return 1.29F;
    }

    /** One lateen sail. */
    @Override
    public float getHeadWindMultiplier() {
        return 0.70F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.35F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 1.00F;
    }

    /** The part of its speed the crew can row, whatever the wind does. */
    @Override
    public float getOarFactor() {
        return 0.85F;
    }

    /** The spur is made for it. */
    @Override
    public float getRamSelfDamageFactor() {
        return 0.0F;
    }
}
