package crowns.ships;

import com.talhanation.smallships.api.ShipItems;
import com.talhanation.smallships.api.ShipRegistry;
import com.talhanation.smallships.api.ShipType;
import crowns.ships.client.ClientSetup;
import crowns.ships.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

/** Eleven ships for Small Ships, added through its ship registry. */
@Mod(CrownsShips.MOD_ID)
public class CrownsShips {
    public static final String MOD_ID = "crowns_ships";

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final RegistryObject<Block> SHIP_LIGHT = BLOCKS.register(ShipLightBlock.ID, ShipLightBlock::new);

    /** In the order of the dockyard: by the size of the ship. */
    public static final Map<String, ShipType.Factory> SHIPS = new LinkedHashMap<>();
    static {
        SHIPS.put(RowboatEntity.ID, RowboatEntity::summon);
        SHIPS.put(ScoutGalleyEntity.ID, ScoutGalleyEntity::summon);
        SHIPS.put(WarGalleyEntity.ID, WarGalleyEntity::summon);
        SHIPS.put(XebecEntity.ID, XebecEntity::summon);
        SHIPS.put(OceanDhowEntity.ID, OceanDhowEntity::summon);
        SHIPS.put(LateenCaravelEntity.ID, LateenCaravelEntity::summon);
        SHIPS.put(HanseCogEntity.ID, HanseCogEntity::summon);
        SHIPS.put(HulkEntity.ID, HulkEntity::summon);
        SHIPS.put(RoyalBrigEntity.ID, RoyalBrigEntity::summon);
        SHIPS.put(CarrackEntity.ID, CarrackEntity::summon);
        SHIPS.put(GreatGalleonEntity.ID, GreatGalleonEntity::summon);
    }

    public CrownsShips() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, CrownsConfig.SPEC);
        BLOCKS.register(bus);
        ModEntities.ENTITIES.register(bus);
        SHIPS.forEach((id, factory) -> ShipItems.register(MOD_ID, id, factory));
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(CrownsShips::registerShipTypes));
        MinecraftForge.EVENT_BUS.addListener(OldWorlds::onMissingMappings);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSetup.register(bus));
    }

    /** What a ship costs is in data/crowns_ships/dockyard_recipes, this is only the fallback the registry asks for. */
    private static void registerShipTypes() {
        SHIPS.forEach((id, factory) -> ShipRegistry.register(ShipType.builder(new ResourceLocation(MOD_ID, id), factory)
                .buildTime(180 * 20)
                .ingredient(ItemTags.PLANKS, 192)
                .ingredient(Items.STRING, 24)
                .build()));
    }
}
