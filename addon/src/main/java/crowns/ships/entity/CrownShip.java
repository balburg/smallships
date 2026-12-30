package crowns.ships.entity;

import com.talhanation.smallships.config.SmallShipsConfig;
import com.talhanation.smallships.world.entity.ship.ContainerShip;
import com.talhanation.smallships.world.entity.ship.ShipUpgrade;
import com.talhanation.smallships.world.entity.ship.abilities.Ability;
import com.talhanation.smallships.world.entity.ship.abilities.Leashable;
import com.talhanation.smallships.world.entity.ship.abilities.Seatable;
import com.talhanation.smallships.world.entity.ship.hitbox.ShipPartEntity;
import crowns.ships.CrownsConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.text.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/** What all ships of this addon have in common: their numbers come from the config, and their lanterns burn at night. */
public abstract class CrownShip extends ContainerShip implements Seatable, Leashable, Ability {
    /** as far as a chest can be used */
    private static final double REACH = 8.0D;

    /** How far above its position a ship is drawn, in blocks. */
    public static final float RENDER_LIFT = 2.15F;

    /** How many of each material the dockyard asks for to improve a ship. */
    protected record UpgradeCosts(int ironScantlings, int cottonSails, int copperPlating) {
    }

    private final CrownsConfig.ShipConfig config;
    /** server side only */
    private final ShipLights lights = new ShipLights(this);

    protected CrownShip(EntityType<? extends Boat> type, Level level, CrownsConfig.ShipConfig config) {
        super(type, level, config.slots().get());
        this.config = config;
        // Small Ships names a new ship after its id, which would read "War_galley"
        this.setCustomName(Component.literal(WordUtils.capitalize(EntityType.getKey(type).getPath().replace('_', ' '))));
    }

    protected static <T extends CrownShip> T at(T ship, double x, double y, double z) {
        ship.setPos(x, y, z);
        ship.xo = x;
        ship.yo = y;
        ship.zo = z;
        return ship;
    }

    protected abstract UpgradeCosts upgradeCosts();

    /**
     * Where this ship gives light at night: x along the keel and positive
     * towards the bow, y above the position of the entity, z sideways.
     */
    public abstract List<Vec3> getLights();

    @Override
    public Map<ShipUpgrade, Integer> getUpgradeCosts() {
        UpgradeCosts costs = this.upgradeCosts();
        return Map.of(
                ShipUpgrade.IRON_SCANTLINGS, costs.ironScantlings(),
                ShipUpgrade.COTTON_SAILS, costs.cottonSails(),
                ShipUpgrade.COPPER_PLATING, costs.copperPlating());
    }

    @Override
    public SmallShipsConfig.ShipAttributes getConfiguredAttributes() {
        return this.config.attributes();
    }

    @Override
    public BiomeModifierType getBiomeModifierType() {
        return this.config.water().get();
    }

    /** Small Ships lets the cannon balls start from here, so that they leave the barrels where these are drawn. */
    @Override
    public float getRenderPoseHeight() {
        return RENDER_LIFT;
    }

    @Override
    public Vec3 applyLeashOffset() {
        return new Vec3(0.0D, this.getEyeHeight(), this.getBbWidth() * 0.1F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) this.lights.tick();
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        // a chunk on its way out must not be touched, the lights in it go out on their own
        if (!this.level().isClientSide() && reason.shouldDestroy()) this.lights.clear();
        super.remove(reason);
    }

    /** From dusk to dawn, on every ship that still floats. */
    public boolean areLanternsLit() {
        return !this.isSunken() && !this.isSinking() && ShipLights.isDark(this.level());
    }

    public ShipLights getShipLights() {
        return this.lights;
    }

    /** Whoever steers a long ship stands further from its middle than a chest can be used from. */
    @Override
    public boolean stillValid(@NotNull Player player) {
        if (this.isRemoved()) return false;
        if (player.getVehicle() == this) return true;
        Vec3 feet = player.position();
        if (this.position().closerThan(feet, REACH)) return true;
        for (ShipPartEntity.Definition part : this.getParts()) {
            AABB box = part.boxAt(this.getX(), this.getY(), this.getZ(), this.getYRot());
            if (box.distanceToSqr(feet) < REACH * REACH) return true;
        }
        return false;
    }
}
