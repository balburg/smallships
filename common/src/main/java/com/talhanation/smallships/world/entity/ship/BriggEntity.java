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

public class BriggEntity extends ContainerShip implements Bannerable, Sailable, Cannonable, Seatable, Leashable, Ability {
    public static final String ID = "brigg";

    /** Two fully square rigged masts: by far the largest canvas and a heavy iron bound hull. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 12,
            ShipUpgrade.COTTON_SAILS, 4,
            ShipUpgrade.COPPER_PLATING, 8
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerBriggContainerSize.get();

    public BriggEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private BriggEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.BRIGG, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static BriggEntity summon(Level level, double d, double e, double f) {
        return new BriggEntity(level, d, e, f);
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.briggAttributes;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.BRIGG_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierBriggBiome.get();
    }

    /**
     * A box has a square footprint, so the hull is a row of them.
     * A flush deck with a quarterdeck one step higher.
     */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-1.8F, 0.0F, 0.0F, 3.9F, 1.81F),//deck aft
            ShipPartEntity.Definition.hull(0.6F, 0.0F, 0.0F, 4.0F, 1.81F),//deck
            ShipPartEntity.Definition.hull(2.6F, 0.0F, 0.0F, 3.4F, 1.81F),//deck forward
            ShipPartEntity.Definition.hull(4.2F, 0.0F, 0.0F, 2.2F, 1.81F),//bow
            ShipPartEntity.Definition.hull(5.5F, 0.4F, 0.0F, 0.9F, 3.2F),//stem
            ShipPartEntity.Definition.hull(-4.35F, 0.0F, 0.7F, 2.1F, 2.56F),//quarterdeck, starboard
            ShipPartEntity.Definition.hull(-4.35F, 0.0F, -0.7F, 2.1F, 2.56F),//quarterdeck, port
            ShipPartEntity.Definition.hull(-3.05F, 1.81F, 0.0F, 0.6F, 0.4F),//step to the quarterdeck
            ShipPartEntity.Definition.mast(2.7F, 0.0F, 0.38F, 12.8F),//fore mast
            ShipPartEntity.Definition.mast(-1.5F, 0.0F, 0.4F, 13.4F)//main mast
    );

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }
    /** Height of the seats on each deck, above the common deck baseline. */
    private static final float DECK = 0.46F;
    private static final float QUARTERDECK = 1.21F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -4.95F, QUARTERDECK, 0.0F),
            ShipSeat.passenger(1, -3.8F, QUARTERDECK, -1.1F),
            ShipSeat.cannon(2, -2.1F, DECK, 1.235F, 0),
            ShipSeat.cannon(3, -2.1F, DECK, -1.235F, 1),
            ShipSeat.gunner(4, -2.1F, DECK, 0.55F, 0),
            ShipSeat.gunner(5, -2.1F, DECK, -0.55F, 1),
            ShipSeat.passenger(6, -3.8F, QUARTERDECK, 1.1F),
            ShipSeat.cannon(7, 0.0F, DECK, 1.287F, 2),
            ShipSeat.passenger(8, 1.15F, DECK, 0.0F),
            ShipSeat.cannon(9, 0.0F, DECK, -1.287F, 3),
            ShipSeat.gunner(13, 0.0F, DECK, 0.5F, 2),
            ShipSeat.passenger(11, 3.7F, DECK, 0.0F),
            ShipSeat.gunner(14, 0.0F, DECK, -0.5F, 3),
            ShipSeat.cannon(10, 2.1F, DECK, 1.117F, 4),
            ShipSeat.cannon(12, 2.1F, DECK, -1.117F, 5),
            ShipSeat.gunner(15, 2.1F, DECK, 0.5F, 4),
            ShipSeat.gunner(16, 2.1F, DECK, -0.5F, 5)
    );

    @Override
    public List<ShipSeat> getSeats() {
        return SEATS;
    }

    /** Between the two lanterns at the stern. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-5.5D, 4.51D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 5.4F, 0.6F, -5.2F, 1.3F);
    }

    /**
     * x is positive towards the stern, y upwards and z outwards, on either side.
     * The slots alternate: even ones to starboard, odd ones to port.
     */
    private static final List<CannonPosition> CANNONS = List.of(
            new CannonPosition(1.615D, 1.935D, 0.95D, true),
            new CannonPosition(1.615D, 1.935D, 0.95D, false),
            new CannonPosition(0.0D, 1.935D, 0.99D, true),
            new CannonPosition(0.0D, 1.935D, 0.99D, false),
            new CannonPosition(-1.615D, 1.935D, 0.859D, true),
            new CannonPosition(-1.615D, 1.935D, 0.859D, false)
    );

    @Override
    public CannonPosition getCannonPosition(int index) {
        return CANNONS.get(index);
    }

    public double getCannonAimY(){
        return 3.5D;
    }

    @Override
    public byte getMaxCannonPerSide(){
        return 3;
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
        return 0.25F;
    }

    @Override
    public float getSideWindMultiplier() {
        return 1.20F;
    }

    @Override
    public float getTailWindMultiplier() {
        return 1.40F;
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }
}