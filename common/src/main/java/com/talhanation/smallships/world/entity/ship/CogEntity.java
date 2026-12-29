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

public class CogEntity extends ContainerShip implements Bannerable, Sailable, Cannonable, Seatable, Leashable, Ability {
    public static final String ID = "cog";

    /** A sturdy, nailed trading hull with one plain square sail. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 4,
            ShipUpgrade.COTTON_SAILS, 1,
            ShipUpgrade.COPPER_PLATING, 4
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerCogContainerSize.get();
    public CogEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private CogEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.COG, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static CogEntity summon(Level level, double d, double e, double f) {
        return new CogEntity(level, d, e, f);
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.cogAttributes;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.COG_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierCogBiome.get();
    }

    /**
     * A box has a square footprint, so the hull is a row of them.
     * The castles are only platforms on posts, so a player can walk under them.
     */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-3.3F, 0.0F, 0.0F, 2.5F, 1.86F),//under the stern castle
            ShipPartEntity.Definition.hull(-1.6F, 0.0F, 0.0F, 3.4F, 1.86F),//waist aft
            ShipPartEntity.Definition.hull(0.4F, 0.0F, 0.0F, 3.7F, 1.86F),//waist
            ShipPartEntity.Definition.hull(2.2F, 0.0F, 0.0F, 3.2F, 1.86F),//waist forward
            ShipPartEntity.Definition.hull(3.5F, 0.0F, 0.0F, 2.2F, 1.86F),//under the forecastle
            ShipPartEntity.Definition.hull(4.6F, 0.6F, 0.0F, 1.0F, 2.6F),//bow
            ShipPartEntity.Definition.hull(-3.4F, 3.8F, 1.0F, 1.8F, 0.36F),//stern castle, starboard
            ShipPartEntity.Definition.hull(-3.4F, 3.8F, -1.0F, 1.8F, 0.36F),//stern castle, port
            ShipPartEntity.Definition.hull(-4.9F, 3.8F, 0.7F, 1.6F, 0.36F),//stern castle, starboard quarter
            ShipPartEntity.Definition.hull(-4.9F, 3.8F, -0.7F, 1.6F, 0.36F),//stern castle, port quarter
            ShipPartEntity.Definition.hull(4.3F, 3.8F, 0.6F, 1.3F, 0.36F),//forecastle, starboard
            ShipPartEntity.Definition.hull(4.3F, 3.8F, -0.6F, 1.3F, 0.36F),//forecastle, port
            ShipPartEntity.Definition.hull(5.2F, 3.8F, 0.0F, 1.3F, 0.36F),//forecastle, bow
            ShipPartEntity.Definition.hull(-1.3F, 1.86F, 0.57F, 0.6F, 0.5F),//steps to the stern castle
            ShipPartEntity.Definition.hull(-1.65F, 1.86F, 0.57F, 0.6F, 1.0F),//steps to the stern castle
            ShipPartEntity.Definition.hull(-2.0F, 1.86F, 0.57F, 0.6F, 1.5F),//steps to the stern castle
            ShipPartEntity.Definition.hull(-2.35F, 1.86F, 0.57F, 0.6F, 2.0F),//steps to the stern castle
            ShipPartEntity.Definition.hull(2.4F, 1.86F, -0.65F, 0.6F, 0.5F),//steps to the forecastle
            ShipPartEntity.Definition.hull(2.75F, 1.86F, -0.65F, 0.6F, 1.0F),//steps to the forecastle
            ShipPartEntity.Definition.hull(3.1F, 1.86F, -0.65F, 0.6F, 1.5F),//steps to the forecastle
            ShipPartEntity.Definition.hull(3.45F, 1.86F, -0.65F, 0.6F, 2.0F),//steps to the forecastle
            ShipPartEntity.Definition.mast(-0.1F, 0.0F, 0.42F, 11.1F)//mast
    );

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }
    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float DECK = 0.51F;
    private static final float CASTLE = 2.81F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -4.8F, CASTLE, 0.0F),
            ShipSeat.passenger(1, -3.6F, CASTLE, 1.0F),
            ShipSeat.passenger(2, -3.6F, CASTLE, -1.0F),
            ShipSeat.cannon(3, -1.3F, DECK, 1.17F, 0),
            ShipSeat.cannon(4, -1.3F, DECK, -1.17F, 1),
            ShipSeat.gunner(5, -0.75F, DECK, 0.55F, 0),
            ShipSeat.gunner(6, -0.75F, DECK, -0.55F, 1),
            ShipSeat.gunner(7, 0.55F, DECK, 0.55F, 2),
            ShipSeat.gunner(8, 0.55F, DECK, -0.55F, 3),
            ShipSeat.cannon(9, 1.1F, DECK, 1.183F, 2),
            ShipSeat.cannon(10, 1.1F, DECK, -1.183F, 3)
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
            new CannonPosition(1.0D, 1.974D, 0.9D, true),
            new CannonPosition(1.0D, 1.974D, 0.9D, false),
            new CannonPosition(-0.846D, 1.974D, 0.91D, true),
            new CannonPosition(-0.846D, 1.974D, 0.91D, false)
    );

    @Override
    public CannonPosition getCannonPosition(int index) {
        return CANNONS.get(index);
    }

    public double getCannonAimY(){
        return 3.00D;
    }

    @Override
    public byte getMaxCannonPerSide(){
        return 2;
    }

    /** The lantern at the stern. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-5.85D, 6.01D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 4.4F, 0.6F, -4.2F, 0.7F);
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    /* ---------------- wind profile ---------------- */

    /**
     * Single square sail, the classic North Sea trader: it waits for a fair wind
     * and runs before it. Readable reference profile for new players.
     * The three zone multipliers always sum to 3.0.
     */
    @Override
    public float getHeadWindMultiplier() {
        return 0.30F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.10F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 1.50F;
    }
}