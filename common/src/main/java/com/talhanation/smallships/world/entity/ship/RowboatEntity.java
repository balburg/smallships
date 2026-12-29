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

public class RowboatEntity extends ContainerShip implements Paddleable, Seatable, Leashable, Ability {
    public static final String ID = "rowboat";

    /** An open boat, there is not much to strengthen. Without a sail there is no better cloth to buy either. */
    private static final Map<ShipUpgrade, Integer> UPGRADE_COSTS = Map.of(
            ShipUpgrade.IRON_SCANTLINGS, 2,
            ShipUpgrade.COTTON_SAILS, 0,
            ShipUpgrade.COPPER_PLATING, 1
    );
    private static final int ORIGINAL_CONTAINER_SIZE = SmallShipsConfig.Server.shipContainerRowboatContainerSize.get();

    public RowboatEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level, ORIGINAL_CONTAINER_SIZE);
    }

    private RowboatEntity(Level level, double d, double e, double f) {
        this(ModEntityTypes.ROWBOAT, level);
        this.setPos(d, e, f);
        this.xo = d;
        this.yo = e;
        this.zo = f;
    }

    public static RowboatEntity summon(Level level, double d, double e, double f) {
        return new RowboatEntity(level, d, e, f);
    }

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        return UPGRADE_COSTS;
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return SmallShipsConfig.Server.rowboatAttributes;
    }

    @Override
    public @NotNull Item getDropItem() {
        if (!SmallShipsConfig.Server.shipGeneralDoItemDrop.get()) return ItemStack.EMPTY.getItem();
        return ModItems.ROWBOAT_ITEMS.get(this.getVariant());
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return SmallShipsConfig.Server.shipModifierRowboatBiome.get();
    }

    /** A box has a square footprint, so the hull is a row of them, as high as the benches. */
    private static final List<ShipPartEntity.Definition> PARTS = List.of(
            ShipPartEntity.Definition.hull(-1.35F, 0.0F, 0.0F, 1.2F, 1.18F),//stern
            ShipPartEntity.Definition.hull(-0.3F, 0.0F, 0.0F, 1.5F, 1.18F),//after oars
            ShipPartEntity.Definition.hull(0.8F, 0.0F, 0.0F, 1.3F, 1.18F),//forward oars
            ShipPartEntity.Definition.hull(1.65F, 0.0F, 0.0F, 0.7F, 1.18F)//bow
    );

    @Override
    public List<ShipPartEntity.Definition> getParts() {
        return PARTS;
    }

    /** Height of the benches, above the common deck baseline. */
    private static final float BENCH = -0.17F;

    private static final List<ShipSeat> SEATS = List.of(
            ShipSeat.driver(0, -1.45F, BENCH, 0.0F),
            ShipSeat.passenger(1, -0.55F, BENCH, 0.0F),
            ShipSeat.passenger(2, 0.45F, BENCH, 0.0F),
            ShipSeat.passenger(3, 1.25F, BENCH, 0.0F)
    );

    @Override
    public List<ShipSeat> getSeats() {
        return SEATS;
    }

    /** The lantern at the stern. */
    private static final List<Vec3> LIGHTS = List.of(new Vec3(-1.9D, 1.76D, 0.0D));

    @Override
    public List<Vec3> getLights() {
        return LIGHTS;
    }

    @Override
    public void waterSplash() {
        ShipWake.splash(this, this.random, 2.2F, 0.75F, -2.3F, 0.5F);
    }

    @Override
    public @Nullable Vec3 applyLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    /** Longer than it is tall, so the length decides how large the dockyard shows it. */
    @Override
    public float getModelHeight() {
        return 3.6F;
    }

    /** There is no sail to help, so the oars make the whole speed. */
    @Override
    public float getOarFactor() {
        return 1.0F;
    }
}
