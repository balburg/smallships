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

public class GalleyEntity extends ContainerShip implements Bannerable, Sailable, Cannonable, Paddleable, Seatable, Leashable, Ability {
    public static final String ID = "galley";

    /** Long, narrow and almost all rowing benches: much timber, but the smallest sail in the fleet. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 5,
            ShipUpgrade.COTTON_SAILS, 1,
            ShipUpgrade.COPPER_PLATING, 4
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerGalleyContainerSize.get();

    public GalleyEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private GalleyEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.GALLEY, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static GalleyEntity summon(Level level, double d, double e, double f) {
        return new GalleyEntity(level, d, e, f);
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.galleyAttributes;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.GALLEY_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierGalleyBiome.get();
    }

    /**
     * A box has a square footprint, so the hull is a row of them.
     * The rowing deck reaches up to the benches.
     */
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

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }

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

    @Override
    public List<ShipSeat> getSeats() {
        return SEATS;
    }

    /** The lantern at the stern. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-6.05D, 4.91D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 5.0F, 0.4F, -4.9F, 0.8F);
    }

    /**
     * x is positive towards the stern, y upwards and z outwards, on either side.
     * The slots alternate: even ones to starboard, odd ones to port.
     */
    private static final List<CannonPosition> CANNONS = List.of(
            new CannonPosition(-2.538D, 2.166D, 0.577D, true),
            new CannonPosition(-2.538D, 2.166D, 0.577D, false)
    );

    @Override
    public CannonPosition getCannonPosition(int index) {
        return CANNONS.get(index);
    }

    public double getCannonAimY(){
        return 3.0D;
    }

    @Override
    public byte getMaxCannonPerSide(){
        return 1;
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    /* ---------------- wind profile ---------------- */

    /**
     * Lateen rig plus a full oar bank. The oars are its real protection from
     * the wind, so the sail values stay moderate. Side wind focus fits the
     * Mediterranean coastal trade it was built for.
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
        return 1.00F;
    }

    /**
     * Oars are a wind independent floor, never a bonus: with furled sails the
     * ship still makes this fraction of its max speed, and it can never be
     * pushed past the ceiling by rowing.
     */
    @Override
    public float getOarFactor() {
        return 0.85F;
    }

    @Override
    public float getRamSelfDamageFactor() {
        return 0.0F;
    }
}