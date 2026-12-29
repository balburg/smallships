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

public class HulkEntity extends ContainerShip implements Bannerable, Sailable, Cannonable, Seatable, Leashable, Ability {
    public static final String ID = "hulk";

    /** A great deal of hull for a single big sail and a small one. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 12,
            ShipUpgrade.COTTON_SAILS, 3,
            ShipUpgrade.COPPER_PLATING, 9
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerHulkContainerSize.get();

    public HulkEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private HulkEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.HULK, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static HulkEntity summon(Level level, double d, double e, double f) {
        return new HulkEntity(level, d, e, f);
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.hulkAttributes;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.HULK_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierHulkBiome.get();
    }

    /**
     * A box has a square footprint, so the hull is a row of them. The forecastle
     * is only a platform, so a player can walk under it.
     */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-1.6F, 0.0F, 0.0F, 4.4F, 1.96F),//waist aft
            ShipPartEntity.Definition.hull(0.9F, 0.0F, 0.0F, 4.6F, 1.96F),//waist
            ShipPartEntity.Definition.hull(3.2F, 0.0F, 0.0F, 3.9F, 1.96F),//waist forward
            ShipPartEntity.Definition.hull(4.8F, 0.0F, 0.0F, 2.8F, 1.96F),//under the forecastle
            ShipPartEntity.Definition.hull(5.8F, 0.0F, 0.0F, 1.2F, 4.2F),//bow
            ShipPartEntity.Definition.hull(-4.6F, 0.0F, 0.0F, 3.6F, 4.26F),//stern castle
            ShipPartEntity.Definition.hull(-4.0F, 3.9F, 1.1F, 2.2F, 0.36F),//stern castle, starboard
            ShipPartEntity.Definition.hull(-4.0F, 3.9F, -1.1F, 2.2F, 0.36F),//stern castle, port
            ShipPartEntity.Definition.hull(-6.2F, 3.9F, 0.6F, 1.7F, 0.36F),//stern castle, starboard quarter
            ShipPartEntity.Definition.hull(-6.2F, 3.9F, -0.6F, 1.7F, 0.36F),//stern castle, port quarter
            ShipPartEntity.Definition.hull(4.8F, 4.2F, 0.8F, 1.7F, 0.36F),//forecastle, starboard
            ShipPartEntity.Definition.hull(4.8F, 4.2F, -0.8F, 1.7F, 0.36F),//forecastle, port
            ShipPartEntity.Definition.hull(5.9F, 4.2F, 0.0F, 1.6F, 0.36F),//forecastle, bow
            ShipPartEntity.Definition.hull(-1.1F, 1.96F, -0.62F, 0.6F, 0.5F),//steps to the stern castle
            ShipPartEntity.Definition.hull(-1.5F, 1.96F, -0.62F, 0.6F, 1.0F),//steps to the stern castle
            ShipPartEntity.Definition.hull(-1.9F, 1.96F, -0.62F, 0.6F, 1.5F),//steps to the stern castle
            ShipPartEntity.Definition.hull(-2.3F, 1.96F, -0.62F, 0.6F, 2.0F),//steps to the stern castle
            ShipPartEntity.Definition.hull(2.25F, 1.96F, 0.72F, 0.6F, 0.5F),//steps to the forecastle
            ShipPartEntity.Definition.hull(2.6F, 1.96F, 0.72F, 0.6F, 1.0F),//steps to the forecastle
            ShipPartEntity.Definition.hull(2.95F, 1.96F, 0.72F, 0.6F, 1.5F),//steps to the forecastle
            ShipPartEntity.Definition.hull(3.3F, 1.96F, 0.72F, 0.6F, 2.0F),//steps to the forecastle
            ShipPartEntity.Definition.hull(3.65F, 1.96F, 0.72F, 0.6F, 2.4F),//steps to the forecastle
            ShipPartEntity.Definition.mast(-0.4F, 0.0F, 0.46F, 12.8F),//main mast
            ShipPartEntity.Definition.mast(-5.2F, 0.0F, 0.28F, 9.4F)//mizzen mast
    );

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float WAIST = 0.61F;
    private static final float STERN_CASTLE = 2.91F;
    private static final float FORECASTLE = 3.21F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -6.0F, STERN_CASTLE, 0.0F),
            ShipSeat.passenger(1, -6.0F, STERN_CASTLE, 1.0F),
            ShipSeat.passenger(2, -6.0F, STERN_CASTLE, -1.0F),
            ShipSeat.passenger(3, -4.4F, STERN_CASTLE, 1.4F),
            ShipSeat.passenger(4, -4.4F, STERN_CASTLE, -1.4F),
            ShipSeat.passenger(5, -3.4F, STERN_CASTLE, 1.4F),
            ShipSeat.passenger(6, -3.4F, STERN_CASTLE, -1.4F),
            ShipSeat.cannon(7, -1.75F, WAIST, 1.75F, 0),
            ShipSeat.gunner(8, -1.75F, WAIST, 1.0F, 0),
            ShipSeat.cannon(9, -1.75F, WAIST, -1.75F, 1),
            ShipSeat.gunner(10, -1.75F, WAIST, -1.0F, 1),
            ShipSeat.cannon(11, -0.15F, WAIST, 1.75F, 2),
            ShipSeat.gunner(12, -0.15F, WAIST, 1.0F, 2),
            ShipSeat.cannon(13, -0.15F, WAIST, -1.75F, 3),
            ShipSeat.gunner(14, -0.15F, WAIST, -1.0F, 3),
            ShipSeat.passenger(15, 1.1F, WAIST, 1.75F),
            ShipSeat.passenger(16, 1.1F, WAIST, -1.75F),
            ShipSeat.passenger(17, 2.4F, WAIST, 1.75F),
            ShipSeat.passenger(18, 2.4F, WAIST, -1.75F),
            ShipSeat.passenger(19, 4.8F, FORECASTLE, 0.95F),
            ShipSeat.passenger(20, 4.8F, FORECASTLE, -0.95F),
            ShipSeat.passenger(21, 5.9F, FORECASTLE, 0.0F)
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
            new CannonPosition(1.35D, 2.05D, 1.35D, true),
            new CannonPosition(1.35D, 2.05D, 1.35D, false),
            new CannonPosition(0.12D, 2.05D, 1.35D, true),
            new CannonPosition(0.12D, 2.05D, 1.35D, false)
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
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-7.25D, 6.71D, 0.0D), new Vec3(2D, 4.81D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 5.4F, 1.2F, -5.6F, 1.5F);
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    /* ---------------- wind profile ---------------- */

    /**
     * One great square sail: it runs before the wind and does little else.
     * The three zone multipliers always sum to 3.0.
     */
    @Override
    public float getHeadWindMultiplier() {
        return 0.25F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.05F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 1.70F;
    }
}
