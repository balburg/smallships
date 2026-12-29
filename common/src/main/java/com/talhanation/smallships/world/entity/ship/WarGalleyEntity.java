package com.talhanation.smallships.world.entity.ship;

import com.talhanation.smallships.config.SmallShipsConfig;
import com.talhanation.smallships.world.entity.ModEntityTypes;
import com.talhanation.smallships.world.entity.ship.abilities.*;
import com.talhanation.smallships.world.entity.ship.hitbox.ShipPartEntity;
import com.talhanation.smallships.world.entity.ship.seat.ShipSeat;
import com.talhanation.smallships.world.item.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class WarGalleyEntity extends ContainerShip implements Bannerable, Sailable, Paddleable, Cannonable, Seatable, Leashable, Ability {
    public static final String ID = "war_galley";

    /** Half as long again as the galley and built to ram, but still a light shell under two sails. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 8,
            ShipUpgrade.COTTON_SAILS, 3,
            ShipUpgrade.COPPER_PLATING, 6
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerWarGalleyContainerSize.get();

    public WarGalleyEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private WarGalleyEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.WAR_GALLEY, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static WarGalleyEntity summon(Level level, double d, double e, double f) {
        return new WarGalleyEntity(level, d, e, f);
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.warGalleyAttributes;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.WAR_GALLEY_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierWarGalleyBiome.get();
    }

    /** A box has a square footprint, so the long hull is a row of them. */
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

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float BENCH = 0.38F;
    private static final float GANGWAY = 0.64F;
    private static final float STERN = 1.21F;
    private static final float PLATFORM = 1.41F;

    /** A bench for every oar: nine a side, plus the captain and the gun crews. */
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

    @Override
    public List<ShipSeat> getSeats() {
        return SEATS;
    }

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

    @Override
    public CannonPosition getCannonPosition(int index) {
        return CANNONS.get(index);
    }

    @Override
    public double getCannonAimY() {
        return 3.0D;
    }

    @Override
    public byte getMaxCannonPerSide() {
        return 2;
    }

    /** The lanterns at the stern, and the light they throw forward over a long deck. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-7.78D, 5.01D, 0.0D), new Vec3(2D, 4.31D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 6.2F, 0.7F, -5.8F, 1.1F);
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    /* ---------------- wind profile ---------------- */

    /**
     * Lateen rig plus a full oar bank, like the smaller galley.
     * The three zone multipliers always sum to 3.0.
     */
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

    /** Oars are a wind independent floor, never a bonus - see {@link GalleyEntity#getOarFactor()}. */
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
