package crowns.ships;

import crowns.ships.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CrownsShips.MOD_ID);

    public static final RegistryObject<EntityType<CarrackEntity>> CARRACK = ship(CarrackEntity.ID, CarrackEntity::new, 3.5F);
    public static final RegistryObject<EntityType<WarGalleyEntity>> WAR_GALLEY = ship(WarGalleyEntity.ID, WarGalleyEntity::new, 3.5F);
    public static final RegistryObject<EntityType<XebecEntity>> XEBEC = ship(XebecEntity.ID, XebecEntity::new, 3.5F);
    public static final RegistryObject<EntityType<HulkEntity>> HULK = ship(HulkEntity.ID, HulkEntity::new, 3.5F);
    public static final RegistryObject<EntityType<RowboatEntity>> ROWBOAT = ship(RowboatEntity.ID, RowboatEntity::new, 1.8F);
    public static final RegistryObject<EntityType<HanseCogEntity>> HANSE_COG = ship(HanseCogEntity.ID, HanseCogEntity::new, 1.0F);
    public static final RegistryObject<EntityType<LateenCaravelEntity>> LATEEN_CARAVEL = ship(LateenCaravelEntity.ID, LateenCaravelEntity::new, 3.5F);
    public static final RegistryObject<EntityType<RoyalBrigEntity>> ROYAL_BRIG = ship(RoyalBrigEntity.ID, RoyalBrigEntity::new, 3.5F);
    public static final RegistryObject<EntityType<ScoutGalleyEntity>> SCOUT_GALLEY = ship(ScoutGalleyEntity.ID, ScoutGalleyEntity::new, 3.5F);
    public static final RegistryObject<EntityType<OceanDhowEntity>> OCEAN_DHOW = ship(OceanDhowEntity.ID, OceanDhowEntity::new, 1.0F);
    public static final RegistryObject<EntityType<GreatGalleonEntity>> GREAT_GALLEON = ship(GreatGalleonEntity.ID, GreatGalleonEntity::new, 3.5F);

    private ModEntities() {
    }

    /** @param width of the box that floats. What can be walked on are the parts of each ship. */
    private static <T extends CrownShip> RegistryObject<EntityType<T>> ship(String id, EntityType.EntityFactory<T> factory, float width) {
        return ENTITIES.register(id, () -> EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(width, 1.25F)
                .clientTrackingRange(20)
                .setUpdateInterval(10)
                .setShouldReceiveVelocityUpdates(true)
                .build(id));
    }
}
