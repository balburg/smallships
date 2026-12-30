package crowns.ships;

import com.talhanation.smallships.config.SmallShipsConfig;
import com.talhanation.smallships.world.entity.ship.Ship.BiomeModifierType;
import net.minecraftforge.common.ForgeConfigSpec;

/** The numbers of every ship, in {@code serverconfig/crowns_ships-server.toml} of a world. */
public final class CrownsConfig {
    /** What a server can set for one ship. */
    public record ShipConfig(SmallShipsConfig.ShipAttributes attributes, ForgeConfigSpec.ConfigValue<Integer> slots,
                             ForgeConfigSpec.EnumValue<BiomeModifierType> water) {
    }

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    //                                                          hull   km/h  turning        slots
    public static final ShipConfig CARRACK = ship("Carrack", 550, 26, 2.5, 0.009, 0.55, 189, BiomeModifierType.NONE);
    public static final ShipConfig WAR_GALLEY = ship("WarGalley", 320, 33, 3.75, 0.010, 0.75, 81, BiomeModifierType.NONE);
    public static final ShipConfig XEBEC = ship("Xebec", 280, 36, 4.5, 0.011, 0.75, 81, BiomeModifierType.NONE);
    public static final ShipConfig HULK = ship("Hulk", 450, 24, 2.5, 0.008, 0.55, 216, BiomeModifierType.NONE);
    public static final ShipConfig ROWBOAT = ship("Rowboat", 60, 20, 5.0, 0.015, 0.90, 27, BiomeModifierType.NONE);
    public static final ShipConfig HANSE_COG = ship("HanseCog", 400, 27, 4.0, 0.010, 0.75, 108, BiomeModifierType.COLD);
    public static final ShipConfig LATEEN_CARAVEL = ship("LateenCaravel", 250, 32, 4.75, 0.010, 0.75, 81, BiomeModifierType.NONE);
    public static final ShipConfig ROYAL_BRIG = ship("RoyalBrig", 500, 30, 3.0, 0.010, 0.60, 162, BiomeModifierType.COLD);
    public static final ShipConfig SCOUT_GALLEY = ship("ScoutGalley", 200, 35, 5.0, 0.010, 0.90, 54, BiomeModifierType.WARM);
    public static final ShipConfig OCEAN_DHOW = ship("OceanDhow", 200, 32, 4.5, 0.010, 0.75, 135, BiomeModifierType.WARM);
    public static final ShipConfig GREAT_GALLEON = ship("GreatGalleon", 700, 25, 1.5, 0.007, 0.50, 216, BiomeModifierType.NONE);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    private CrownsConfig() {
    }

    private static ShipConfig ship(String name, double hull, double speed, double turning, double acceleration, double turnAcceleration, int slots, BiomeModifierType water) {
        BUILDER.comment("Hull in health points, speeds in km/h.").push(name);
        // Small Ships sends these to the clients by their name, so it has to be unique among all addons
        SmallShipsConfig.ShipAttributes attributes = SmallShipsConfig.defineAttributes(BUILDER, "crowns" + name,
                hull, speed, 0.1D, turning, acceleration, turnAcceleration);
        ForgeConfigSpec.ConfigValue<Integer> size = BUILDER.comment("Slots of the hold, a multiple of 9.")
                .define("containerSize", slots, value -> value instanceof Integer i && i > 0 && i % 9 == 0);
        ForgeConfigSpec.EnumValue<BiomeModifierType> biome = BUILDER.comment("Waters this ship is fastest in: NONE, COLD, NEUTRAL or WARM.")
                .defineEnum("water", water);
        BUILDER.pop();
        return new ShipConfig(attributes, size, biome);
    }
}
