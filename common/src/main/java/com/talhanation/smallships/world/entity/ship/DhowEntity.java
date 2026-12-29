package com.talhanation.smallships.world.entity.ship;

import com.talhanation.smallships.config.SmallShipsConfig;
import com.talhanation.smallships.world.entity.ModEntityTypes;
import com.talhanation.smallships.world.entity.ship.hitbox.ShipPartEntity;
import com.talhanation.smallships.world.entity.ship.seat.ShipSeat;
import com.talhanation.smallships.world.entity.ship.abilities.*;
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

public class DhowEntity extends ContainerShip implements Bannerable, Sailable, Cannonable, Seatable, Leashable, Ability {
    public static final String ID = "dhow";

    /** The lightest hull of the mod under the largest lateen sail, and not a nail of iron in it. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 3,
            ShipUpgrade.COTTON_SAILS, 2,
            ShipUpgrade.COPPER_PLATING, 3
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerCogContainerSize.get();
    public DhowEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private DhowEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.DHOW, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static DhowEntity summon(Level level, double d, double e, double f) {
        return new DhowEntity(level, d, e, f);
    }

    public boolean isEffectedByCargoPenalty(){
        return false;
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.dhowAttributes;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.DHOW_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierDhowBiome.get();
    }

    /**
     * A box has a square footprint, so the hull is a row of them.
     * The masts lean forward, their boxes stand where a player meets them.
     */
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
    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }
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

    @Override
    public List<ShipSeat> getSeats() {
        return SEATS;
    }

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

    @Override
    public CannonPosition getCannonPosition(int index) {
        return CANNONS.get(index);
    }

    @Override
    public byte getMaxCannonPerSide(){
        return 2;
    }
    public double getCannonAimY(){
        return 3.0D;
    }

    /** The lantern at the stern. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-5.75D, 4.56D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 4.4F, 0.5F, -4.9F, 1.0F);
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    /* ---------------- wind profile ---------------- */

    /**
     * Most extreme side wind profile in the mod. Monsoon sailing was crosswind
     * sailing. Briefly the fastest thing on the water, which is harmless at
     * 150 HP and no cannons - it is exactly the escape ability it needs.
     * The three zone multipliers always sum to 3.0.
     */
    @Override
    public float getHeadWindMultiplier() {
        return 0.60F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.20F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 1.00F;
    }
}