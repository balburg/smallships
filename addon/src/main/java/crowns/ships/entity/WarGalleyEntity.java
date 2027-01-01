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

/** War galley: the line of battle at Lepanto, a light shell with eighteen oars and a spur. */
public class WarGalleyEntity extends CrownShip implements Bannerable, Sailable, Paddleable, Cannonable {
    public static final String ID = "war_galley";

    /** A box has a square footprint, so the hull is a row of them. The steps lead from deck to deck. */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-3.3F, 0.0F, 0.0F, 3.1F, 1.73F),//rowing deck aft
            ShipPartEntity.Definition.hull(0.0F, 0.0F, 0.0F, 3.2F, 1.73F),//rowing deck amidships
            ShipPartEntity.Definition.hull(2.4F, 0.0F, 0.0F, 3.0F, 1.73F),//rowing deck forward
            ShipPartEntity.Definition.hull(-5.9F, 0.0F, 0.0F, 2.8F, 2.56F),//stern deck
            ShipPartEntity.Definition.hull(4.9F, 0.0F, 0.4F, 1.9F, 2.76F),//fighting platform, starboard
            ShipPartEntity.Definition.hull(4.9F, 0.0F, -0.4F, 1.9F, 2.76F),//fighting platform, port
            ShipPartEntity.Definition.hull(6.1F, 0.0F, 0.0F, 1.5F, 2.76F),//bow
            ShipPartEntity.Definition.hull(7.4F, 1.8F, 0.0F, 0.7F, 0.7F),//spur
            ShipPartEntity.Definition.hull(8.3F, 1.9F, 0.0F, 0.7F, 0.7F),//spur
            ShipPartEntity.Definition.hull(9.3F, 2.0F, 0.0F, 0.7F, 0.7F),//head of the spur
            ShipPartEntity.Definition.hull(-4.2F, 1.73F, 0.0F, 0.6F, 0.45F),//step to the stern deck
            ShipPartEntity.Definition.hull(3.6F, 1.73F, 0.0F, 0.6F, 0.55F),//step to the platform
            ShipPartEntity.Definition.mast(0.2F, 0.0F, 0.36F, 9.8F),//main mast
            ShipPartEntity.Definition.mast(4.35F, 0.0F, 0.3F, 8.2F)//fore mast
    );

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float BENCH = 0.38F;
    private static final float GANGWAY = 0.64F;
    private static final float STERN = 1.21F;
    private static final float PLATFORM = 1.41F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -6.2F, STERN, 0.0F),
            ShipSeat.passenger(1, -5.4F, STERN, 0.9F),
            ShipSeat.passenger(2, -5.4F, STERN, -0.9F),
            ShipSeat.passenger(3, -4.35F, BENCH, 0.95F),
            ShipSeat.passenger(4, -4.35F, BENCH, -0.95F),
            ShipSeat.passenger(5, -3.45F, BENCH, 0.95F),
            ShipSeat.passenger(6, -3.45F, BENCH, -0.95F),
            ShipSeat.passenger(7, -2.55F, BENCH, 0.95F),
            ShipSeat.passenger(8, -2.55F, BENCH, -0.95F),
            ShipSeat.passenger(9, -1.65F, BENCH, 0.95F),
            ShipSeat.passenger(10, -1.65F, BENCH, -0.95F),
            ShipSeat.passenger(11, -0.75F, BENCH, 0.95F),
            ShipSeat.passenger(12, -0.75F, BENCH, -0.95F),
            ShipSeat.passenger(13, 0.15F, BENCH, 0.95F),
            ShipSeat.passenger(14, 0.15F, BENCH, -0.95F),
            ShipSeat.passenger(15, 1.05F, BENCH, 0.95F),
            ShipSeat.passenger(16, 1.05F, BENCH, -0.95F),
            ShipSeat.passenger(17, 1.95F, BENCH, 0.95F),
            ShipSeat.passenger(18, 1.95F, BENCH, -0.95F),
            ShipSeat.passenger(19, 2.85F, BENCH, 0.95F),
            ShipSeat.passenger(20, 2.85F, BENCH, -0.95F),
            ShipSeat.cannon(21, 4.65F, PLATFORM, 1.05F, 0),
            ShipSeat.cannon(22, 4.65F, PLATFORM, -1.05F, 1),
            ShipSeat.gunner(23, 5.6F, PLATFORM, 0.65F, 0),
            ShipSeat.gunner(24, 5.6F, PLATFORM, -0.65F, 1),
            ShipSeat.gunner(25, 3.45F, GANGWAY, 0.35F, 2),
            ShipSeat.gunner(26, 3.45F, GANGWAY, -0.35F, 3)
    );

    /**
     * x is positive towards the stern, y upwards and z outwards, on either side.
     * The slots alternate: even ones to starboard, odd ones to port.
     */
    private static final List<CannonPosition> CANNONS = List.of(
            new CannonPosition(-3.58D, 2.8D, 0.81D, true),
            new CannonPosition(-3.58D, 2.8D, 0.81D, false),
            new CannonPosition(-2.65D, 2.18D, 1.04D, true),
            new CannonPosition(-2.65D, 2.18D, 1.04D, false)
    );

    /** The lanterns. On a long deck the last one is only light, thrown forward. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-7.78D, 5.01D, 0.0D), new Vec3(2D, 4.31D, 0.0D));

    public WarGalleyEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level, CrownsConfig.WAR_GALLEY);
    }

    public static WarGalleyEntity summon(Level level, double x, double y, double z) {
        return at(new WarGalleyEntity(ModEntities.WAR_GALLEY.get(), level), x, y, z);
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
        return new UpgradeCosts(8, 3, 6);
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 6.2F, 0.7F, -5.8F, 1.1F);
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
        return 1.43F;
    }

    /** Two lateen sails. */
    @Override
    public float getHeadWindMultiplier() {
        return 0.70F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.40F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 0.90F;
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
