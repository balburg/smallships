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

public class XebecEntity extends ContainerShip implements Bannerable, Sailable, Cannonable, Seatable, Leashable, Ability {
    public static final String ID = "xebec";

    /** A slender corsair: little timber to strengthen, but three big sails. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 7,
            ShipUpgrade.COTTON_SAILS, 5,
            ShipUpgrade.COPPER_PLATING, 5
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerXebecContainerSize.get();

    public XebecEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private XebecEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.XEBEC, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static XebecEntity summon(Level level, double d, double e, double f) {
        return new XebecEntity(level, d, e, f);
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.xebecAttributes;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.XEBEC_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierXebecBiome.get();
    }

    /** A box has a square footprint, so the hull is a row of them. */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-1.3F, 0.0F, 0.0F, 3.0F, 1.66F),//waist aft
            ShipPartEntity.Definition.hull(1.2F, 0.0F, 0.0F, 2.9F, 1.66F),//waist
            ShipPartEntity.Definition.hull(3.0F, 0.0F, 0.0F, 2.2F, 1.66F),//waist forward
            ShipPartEntity.Definition.hull(4.3F, 0.0F, 0.0F, 1.7F, 2.43F),//foredeck
            ShipPartEntity.Definition.hull(5.5F, 0.0F, 0.0F, 0.9F, 2.6F),//bow
            ShipPartEntity.Definition.hull(-3.9F, 0.0F, 0.0F, 3.0F, 3.16F),//quarterdeck
            ShipPartEntity.Definition.hull(-4.9F, 0.0F, 0.0F, 2.4F, 3.16F),//quarterdeck aft
            ShipPartEntity.Definition.hull(-6.5F, 2.4F, 0.0F, 2.2F, 0.76F),//overhang of the stern
            ShipPartEntity.Definition.hull(6.7F, 2.75F, 0.0F, 0.7F, 0.4F),//beak
            ShipPartEntity.Definition.hull(7.6F, 2.95F, 0.0F, 0.6F, 0.4F),//beak
            ShipPartEntity.Definition.hull(8.6F, 3.2F, 0.0F, 0.6F, 0.5F),//head of the beak
            ShipPartEntity.Definition.hull(-1.75F, 1.66F, 0.0F, 0.6F, 0.5F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-2.15F, 1.66F, 0.0F, 0.6F, 1.0F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(3.1F, 1.66F, 0.0F, 0.7F, 0.4F),//step to the foredeck
            ShipPartEntity.Definition.mast(0.4F, 0.0F, 0.34F, 10.8F),//main mast
            ShipPartEntity.Definition.mast(4.4F, 0.0F, 0.3F, 8.9F),//fore mast
            ShipPartEntity.Definition.mast(-4.3F, 0.0F, 0.28F, 8.5F)//mizzen mast
    );

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float WAIST = 0.31F;
    private static final float FOREDECK = 1.08F;
    private static final float QUARTERDECK = 1.81F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -6.4F, QUARTERDECK, 0.0F),
            ShipSeat.passenger(1, -5.6F, QUARTERDECK, 0.95F),
            ShipSeat.passenger(2, -5.6F, QUARTERDECK, -0.95F),
            ShipSeat.passenger(3, -3.7F, QUARTERDECK, 1.05F),
            ShipSeat.passenger(4, -3.7F, QUARTERDECK, -1.05F),
            ShipSeat.cannon(5, -1.7F, WAIST, 1.1F, 0),
            ShipSeat.gunner(6, -1.7F, WAIST, 0.5F, 0),
            ShipSeat.cannon(7, -1.7F, WAIST, -1.1F, 1),
            ShipSeat.gunner(8, -1.7F, WAIST, -0.5F, 1),
            ShipSeat.cannon(9, -0.2F, WAIST, 1.1F, 2),
            ShipSeat.gunner(10, -0.2F, WAIST, 0.5F, 2),
            ShipSeat.cannon(11, -0.2F, WAIST, -1.1F, 3),
            ShipSeat.gunner(12, -0.2F, WAIST, -0.5F, 3),
            ShipSeat.cannon(13, 1.3F, WAIST, 1.1F, 4),
            ShipSeat.gunner(14, 1.3F, WAIST, 0.5F, 4),
            ShipSeat.cannon(15, 1.3F, WAIST, -1.1F, 5),
            ShipSeat.gunner(16, 1.3F, WAIST, -0.5F, 5),
            ShipSeat.passenger(17, 2.5F, WAIST, 0.8F),
            ShipSeat.passenger(18, 2.5F, WAIST, -0.8F),
            ShipSeat.passenger(19, 4.6F, FOREDECK, 0.4F),
            ShipSeat.passenger(20, 4.6F, FOREDECK, -0.4F)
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
            new CannonPosition(1.31D, 1.75D, 0.85D, true),
            new CannonPosition(1.31D, 1.75D, 0.85D, false),
            new CannonPosition(0.15D, 1.75D, 0.85D, true),
            new CannonPosition(0.15D, 1.75D, 0.85D, false),
            new CannonPosition(-1.00D, 1.75D, 0.85D, true),
            new CannonPosition(-1.00D, 1.75D, 0.85D, false)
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
        return 3;
    }

    /** The lantern at the stern. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-7.9D, 4.91D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 5.8F, 0.4F, -5.3F, 1.0F);
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    /* ---------------- wind profile ---------------- */

    /**
     * Three lateens: nothing afloat points higher into the wind.
     * The three zone multipliers always sum to 3.0.
     */
    @Override
    public float getHeadWindMultiplier() {
        return 0.65F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.45F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 0.90F;
    }
}
