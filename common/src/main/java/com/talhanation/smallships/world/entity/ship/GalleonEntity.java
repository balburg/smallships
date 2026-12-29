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

public class GalleonEntity extends ContainerShip implements Bannerable, Sailable, Cannonable, Seatable, Leashable, Ability {
    public static final String ID = "galleon";

    /** The biggest hull of the fleet, four sails and the most plating of all - nothing here is cheap. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 16,
            ShipUpgrade.COTTON_SAILS, 8,
            ShipUpgrade.COPPER_PLATING, 12
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerGalleonContainerSize.get();

    /**
     * A box has a square footprint, so the hull is a row of them.
     * The gun deck is closed; cabin and forecastle are solid as well.
     */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-1.6F, 0.0F, 0.0F, 5.0F, 2.845F),//waist aft
            ShipPartEntity.Definition.hull(1.6F, 0.0F, 0.0F, 5.0F, 2.845F),//waist
            ShipPartEntity.Definition.hull(-4.5F, 0.0F, 0.95F, 2.8F, 5.045F),//quarterdeck, starboard
            ShipPartEntity.Definition.hull(-4.5F, 0.0F, -0.95F, 2.8F, 5.045F),//quarterdeck, port
            ShipPartEntity.Definition.hull(-6.9F, 0.0F, 0.6F, 2.4F, 5.045F),//stern, starboard
            ShipPartEntity.Definition.hull(-6.9F, 0.0F, -0.6F, 2.4F, 5.045F),//stern, port
            ShipPartEntity.Definition.hull(-7.2F, 5.045F, 0.45F, 2.4F, 1.815F),//poop, starboard
            ShipPartEntity.Definition.hull(-7.2F, 5.045F, -0.45F, 2.4F, 1.815F),//poop, port
            ShipPartEntity.Definition.hull(-8.5F, 3.6F, 0.35F, 1.6F, 3.26F),//gallery, starboard
            ShipPartEntity.Definition.hull(-8.5F, 3.6F, -0.35F, 1.6F, 3.26F),//gallery, port
            ShipPartEntity.Definition.hull(5.1F, 0.0F, 0.95F, 2.1F, 4.935F),//forecastle, starboard
            ShipPartEntity.Definition.hull(5.1F, 0.0F, -0.95F, 2.1F, 4.935F),//forecastle, port
            ShipPartEntity.Definition.hull(6.9F, 0.0F, 0.0F, 2.2F, 4.935F),//forecastle, bow
            ShipPartEntity.Definition.hull(8.4F, 1.5F, 0.0F, 1.0F, 3.3F),//stem
            ShipPartEntity.Definition.hull(9.4F, 3.9F, 0.0F, 1.2F, 0.7F),//beak
            ShipPartEntity.Definition.hull(10.6F, 4.1F, 0.0F, 1.2F, 0.7F),//beak
            ShipPartEntity.Definition.hull(11.8F, 4.3F, 0.0F, 1.1F, 0.95F),//figurehead
            ShipPartEntity.Definition.hull(-2.0F, 2.845F, 1.46F, 0.6F, 0.5F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-2.3F, 2.845F, 1.46F, 0.6F, 1.0F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-2.6F, 2.845F, 1.46F, 0.6F, 1.5F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-2.9F, 2.845F, 1.46F, 0.6F, 1.95F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-2.0F, 2.845F, -1.46F, 0.6F, 0.5F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-2.3F, 2.845F, -1.46F, 0.6F, 1.0F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-2.6F, 2.845F, -1.46F, 0.6F, 1.5F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-2.9F, 2.845F, -1.46F, 0.6F, 1.95F),//steps to the quarterdeck
            ShipPartEntity.Definition.hull(-4.95F, 5.045F, 1.16F, 0.6F, 0.5F),//steps to the poop
            ShipPartEntity.Definition.hull(-5.3F, 5.045F, 1.16F, 0.6F, 1.0F),//steps to the poop
            ShipPartEntity.Definition.hull(-5.65F, 5.045F, 1.16F, 0.6F, 1.45F),//steps to the poop
            ShipPartEntity.Definition.hull(3.0F, 2.845F, 0.0F, 0.6F, 0.5F),//steps to the forecastle
            ShipPartEntity.Definition.hull(3.3F, 2.845F, 0.0F, 0.6F, 1.0F),//steps to the forecastle
            ShipPartEntity.Definition.hull(3.6F, 2.845F, 0.0F, 0.6F, 1.5F),//steps to the forecastle
            ShipPartEntity.Definition.hull(3.85F, 2.845F, 0.0F, 0.6F, 1.85F),//steps to the forecastle
            ShipPartEntity.Definition.mast(5.64F, 0.0F, 0.42F, 14.0F),//fore mast
            ShipPartEntity.Definition.mast(0.0F, 0.0F, 0.54F, 15.8F),//main mast
            ShipPartEntity.Definition.mast(-6.48F, 0.0F, 0.31F, 13.2F)//mizzen mast
    );

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }
    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float DECK = 1.495F;
    private static final float QUARTERDECK = 3.695F;
    private static final float POOP = 5.51F;
    private static final float FORECASTLE = 3.585F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -7.4F, POOP, 0.0F),
            ShipSeat.passenger(1, -6.9F, POOP, 1.1F),
            ShipSeat.passenger(2, -6.9F, POOP, -1.1F),
            ShipSeat.passenger(3, -5.4F, QUARTERDECK, -1.4F),
            ShipSeat.passenger(4, -5.4F, QUARTERDECK, 0.0F),
            ShipSeat.passenger(5, -4.4F, QUARTERDECK, -1.5F),
            ShipSeat.passenger(6, -4.4F, QUARTERDECK, 0.0F),
            ShipSeat.passenger(7, -4.4F, QUARTERDECK, 1.5F),
            ShipSeat.passenger(8, -3.5F, QUARTERDECK, 1.5F),
            ShipSeat.passenger(9, -3.5F, QUARTERDECK, -1.5F),
            ShipSeat.passenger(10, 1.3F, DECK, 0.0F),
            ShipSeat.cannon(11, -1.5F, DECK, 1.807F, 0),
            ShipSeat.gunner(12, -1.5F, DECK, 0.957F, 0),
            ShipSeat.gunner(13, -1.5F, DECK, -0.957F, 1),
            ShipSeat.cannon(14, -1.5F, DECK, -1.807F, 1),
            ShipSeat.passenger(15, -0.55F, DECK, 1.9F),
            ShipSeat.passenger(16, -1.3F, DECK, 0.0F),
            ShipSeat.passenger(17, 2.3F, DECK, 0.0F),
            ShipSeat.passenger(18, -0.55F, DECK, -1.9F),
            ShipSeat.cannon(19, 0.36F, DECK, 1.822F, 2),
            ShipSeat.gunner(20, 0.36F, DECK, 0.972F, 2),
            ShipSeat.gunner(21, 0.36F, DECK, -0.972F, 3),
            ShipSeat.cannon(22, 0.36F, DECK, -1.822F, 3),
            ShipSeat.passenger(23, 1.3F, DECK, 1.9F),
            ShipSeat.cannon(24, 2.22F, DECK, 1.739F, 4),
            ShipSeat.gunner(25, 2.22F, DECK, 0.889F, 4),
            ShipSeat.gunner(26, 2.22F, DECK, -0.889F, 5),
            ShipSeat.passenger(27, 1.3F, DECK, -1.9F),
            ShipSeat.cannon(28, 2.22F, DECK, -1.739F, 5),
            ShipSeat.passenger(29, 4.7F, FORECASTLE, 1.4F),
            ShipSeat.passenger(30, 4.7F, FORECASTLE, -1.4F),
            ShipSeat.passenger(31, 6.6F, FORECASTLE, 0.9F),
            ShipSeat.passenger(32, 7.4F, FORECASTLE, 0.0F),
            ShipSeat.passenger(33, 6.6F, FORECASTLE, -0.9F)
    );

    @Override
    public List<ShipSeat> getSeats() {
        return SEATS;
    }
    public GalleonEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private GalleonEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.GALLEON, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    @Override
    public boolean isEffectedByCannonPenalty() {
        return false;
    }

    public static GalleonEntity summon(Level level, double d, double e, double f) {
        return new GalleonEntity(level, d, e, f);
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.galleonAttributes;
    }

    @Override
    public int getMaxPassengers() {
        return this.getSeats().size();
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.GALLEON_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierGalleonBiome.get();
    }

    /** The lanterns at the stern, and the light they throw forward over a long deck. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-9.54D, 9.01D, 0.0D), new Vec3(2D, 6.01D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 7.6F, 0.9F, -7.6F, 1.5F);
    }

    /**
     * x is positive towards the stern, y upwards and z outwards, on either side.
     * The slots alternate: even ones to starboard, odd ones to port.
     */
    private static final List<CannonPosition> CANNONS = List.of(
            new CannonPosition(1.154D, 2.731D, 1.39D, true),
            new CannonPosition(1.154D, 2.731D, 1.39D, false),
            new CannonPosition(-0.277D, 2.731D, 1.401D, true),
            new CannonPosition(-0.277D, 2.731D, 1.401D, false),
            new CannonPosition(-1.708D, 2.731D, 1.338D, true),
            new CannonPosition(-1.708D, 2.731D, 1.338D, false),
            new CannonPosition(3.785D, 1.547D, 1.274D, true),
            new CannonPosition(3.785D, 1.547D, 1.274D, false),
            new CannonPosition(2.215D, 1.547D, 1.425D, true),
            new CannonPosition(2.215D, 1.547D, 1.425D, false),
            new CannonPosition(0.646D, 1.547D, 1.484D, true),
            new CannonPosition(0.646D, 1.547D, 1.484D, false),
            new CannonPosition(-0.923D, 1.547D, 1.456D, true),
            new CannonPosition(-0.923D, 1.547D, 1.456D, false),
            new CannonPosition(-2.492D, 1.547D, 1.321D, true),
            new CannonPosition(-2.492D, 1.547D, 1.321D, false)
    );

    @Override
    public CannonPosition getCannonPosition(int index) {
        return CANNONS.get(index);
    }

    public double getCannonAimY(){
        return 4.5D;
    }

    @Override
    public byte getMaxCannonPerSide(){
        return 8;
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    /* ---------------- wind profile ---------------- */

    /**
     * Two masts with a mixed rig, historically described as both fast and
     * handy. Flattest profile in the mod: never strong, never weak - that is
     * the all rounder identity and keeps it from dominating through wind too.
     * The three zone multipliers always sum to 3.0.
     */
    @Override
    public float getHeadWindMultiplier() {
        return 0.00F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 0.80F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 1.50F;
    }
}