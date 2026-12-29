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

public class CarrackEntity extends ContainerShip implements Bannerable, Sailable, Cannonable, Seatable, Leashable, Ability {
    public static final String ID = "carrack";

    /** A big round hull with castles at both ends, and three sails to cut and sew. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 14,
            ShipUpgrade.COTTON_SAILS, 5,
            ShipUpgrade.COPPER_PLATING, 10
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerCarrackContainerSize.get();

    public CarrackEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private CarrackEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.CARRACK, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static CarrackEntity summon(Level level, double d, double e, double f) {
        return new CarrackEntity(level, d, e, f);
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.carrackAttributes;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.CARRACK_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierCarrackBiome.get();
    }

    /**
     * A box has a square footprint, so the hull is a row of them. The steps let a
     * player walk from the waist up to the castles.
     */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(1.0F, 0.0F, 0.0F, 4.6F, 1.81F),//waist
            ShipPartEntity.Definition.hull(-1.2F, 0.0F, 0.0F, 4.4F, 1.81F),//waist aft
            ShipPartEntity.Definition.hull(-3.9F, 0.0F, 0.0F, 4.2F, 3.81F),//stern castle
            ShipPartEntity.Definition.hull(-5.4F, 0.0F, 0.6F, 2.0F, 3.81F),//stern castle, starboard quarter
            ShipPartEntity.Definition.hull(-5.4F, 0.0F, -0.6F, 2.0F, 3.81F),//stern castle, port quarter
            ShipPartEntity.Definition.hull(-5.5F, 3.81F, 0.4F, 2.4F, 1.75F),//cabin and poop, starboard
            ShipPartEntity.Definition.hull(-5.5F, 3.81F, -0.4F, 2.4F, 1.75F),//cabin and poop, port
            ShipPartEntity.Definition.hull(4.6F, 0.0F, 0.4F, 2.6F, 4.36F),//forecastle, starboard
            ShipPartEntity.Definition.hull(4.6F, 0.0F, -0.4F, 2.6F, 4.36F),//forecastle, port
            ShipPartEntity.Definition.hull(6.6F, 3.0F, 0.0F, 1.5F, 1.36F),//beak of the forecastle
            ShipPartEntity.Definition.hull(6.2F, 0.0F, 0.0F, 0.9F, 3.7F),//stem
            ShipPartEntity.Definition.hull(-0.5F, 1.81F, 0.87F, 0.6F, 0.5F),//steps to the half deck
            ShipPartEntity.Definition.hull(-0.95F, 1.81F, 0.87F, 0.6F, 1.0F),//steps to the half deck
            ShipPartEntity.Definition.hull(-1.4F, 1.81F, 0.87F, 0.6F, 1.5F),//steps to the half deck
            ShipPartEntity.Definition.hull(-3.1F, 3.81F, -1.35F, 0.6F, 0.45F),//steps to the poop
            ShipPartEntity.Definition.hull(-3.55F, 3.81F, -1.35F, 0.6F, 0.9F),//steps to the poop
            ShipPartEntity.Definition.hull(-3.95F, 3.81F, -1.35F, 0.6F, 1.35F),//steps to the poop
            ShipPartEntity.Definition.hull(2.05F, 1.81F, -1.17F, 0.6F, 0.5F),//steps to the forecastle
            ShipPartEntity.Definition.hull(2.4F, 1.81F, -1.17F, 0.6F, 1.0F),//steps to the forecastle
            ShipPartEntity.Definition.hull(2.75F, 1.81F, -1.17F, 0.6F, 1.5F),//steps to the forecastle
            ShipPartEntity.Definition.hull(3.1F, 1.81F, -1.17F, 0.6F, 2.0F),//steps to the forecastle
            ShipPartEntity.Definition.mast(0.2F, 0.0F, 0.42F, 14.4F),//main mast
            ShipPartEntity.Definition.mast(4.9F, 0.0F, 0.32F, 11.0F),//fore mast
            ShipPartEntity.Definition.mast(-4.9F, 0.0F, 0.3F, 10.6F)//mizzen mast
    );

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }

    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float WAIST = 0.46F;
    private static final float HALF_DECK = 2.46F;
    private static final float POOP = 4.21F;
    private static final float FORECASTLE = 3.01F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -5.6F, POOP, 0.8F),
            ShipSeat.passenger(1, -5.6F, POOP, -0.8F),
            ShipSeat.passenger(2, -3.6F, HALF_DECK, 1.4F),
            ShipSeat.passenger(3, -3.6F, HALF_DECK, -1.4F),
            ShipSeat.passenger(4, -2.5F, HALF_DECK, 1.4F),
            ShipSeat.passenger(5, -2.5F, HALF_DECK, -1.4F),
            ShipSeat.passenger(6, -2.5F, HALF_DECK, 0.0F),
            ShipSeat.cannon(7, -1.25F, WAIST, 1.5F, 0),
            ShipSeat.gunner(8, -1.25F, WAIST, 0.6F, 0),
            ShipSeat.cannon(9, -1.25F, WAIST, -1.5F, 1),
            ShipSeat.gunner(10, -1.25F, WAIST, -0.6F, 1),
            ShipSeat.cannon(11, 0.0F, WAIST, 1.5F, 2),
            ShipSeat.gunner(12, 0.0F, WAIST, 0.6F, 2),
            ShipSeat.cannon(13, 0.0F, WAIST, -1.5F, 3),
            ShipSeat.gunner(14, 0.0F, WAIST, -0.6F, 3),
            ShipSeat.cannon(15, 1.25F, WAIST, 1.5F, 4),
            ShipSeat.gunner(16, 1.25F, WAIST, 0.6F, 4),
            ShipSeat.cannon(17, 1.25F, WAIST, -1.5F, 5),
            ShipSeat.gunner(18, 1.25F, WAIST, -0.6F, 5),
            ShipSeat.cannon(19, 2.5F, WAIST, 1.5F, 6),
            ShipSeat.gunner(20, 2.5F, WAIST, 0.6F, 6),
            ShipSeat.cannon(21, 2.5F, WAIST, -1.5F, 7),
            ShipSeat.gunner(22, 2.5F, WAIST, -0.6F, 7),
            ShipSeat.passenger(23, 4.2F, FORECASTLE, 1.0F),
            ShipSeat.passenger(24, 4.2F, FORECASTLE, -1.0F),
            ShipSeat.passenger(25, 6.0F, FORECASTLE, 0.4F),
            ShipSeat.passenger(26, 6.0F, FORECASTLE, -0.4F)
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
            new CannonPosition(0.96D, 1.9D, 1.19D, true),
            new CannonPosition(0.96D, 1.9D, 1.19D, false),
            new CannonPosition(-0.00D, 1.9D, 1.19D, true),
            new CannonPosition(-0.00D, 1.9D, 1.19D, false),
            new CannonPosition(-0.96D, 1.9D, 1.19D, true),
            new CannonPosition(-0.96D, 1.9D, 1.19D, false),
            new CannonPosition(-1.92D, 1.9D, 1.19D, true),
            new CannonPosition(-1.92D, 1.9D, 1.19D, false)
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
        return 4;
    }

    /** The lanterns at the stern, and the light they throw forward over a long deck. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-6.92D, 7.01D, 0.0D), new Vec3(2D, 5.31D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 5.6F, 1.0F, -5.6F, 1.6F);
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    /* ---------------- wind profile ---------------- */

    /**
     * Square sails on two masts want the wind astern, the lateen on the mizzen
     * lets it hold a course across the wind better than a galleon.
     * The three zone multipliers always sum to 3.0.
     */
    @Override
    public float getHeadWindMultiplier() {
        return 0.30F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.20F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 1.50F;
    }
}
