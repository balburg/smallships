package crowns.ships.client;

import com.talhanation.smallships.api.client.ShipRenderRegistry;
import com.talhanation.smallships.client.model.ShipModel;
import crowns.ships.ModEntities;
import crowns.ships.client.model.*;
import crowns.ships.client.model.sail.*;
import crowns.ships.client.model.sail.banner.ClothSailBannerModel;
import crowns.ships.client.model.sail.banner.PoleFlagsModel;
import crowns.ships.entity.*;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.joml.Vector3f;

import java.util.function.Function;
import java.util.function.Supplier;

public final class ClientSetup {
    private ClientSetup() {
    }

    public static void register(IEventBus bus) {
        bus.addListener(ClientSetup::layers);
        bus.addListener(ClientSetup::renderers);
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ClientSetup::rigging));
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CarrackModel.LAYER_LOCATION, CarrackModel::createBodyLayer);
        event.registerLayerDefinition(WarGalleyModel.LAYER_LOCATION, WarGalleyModel::createBodyLayer);
        event.registerLayerDefinition(XebecModel.LAYER_LOCATION, XebecModel::createBodyLayer);
        event.registerLayerDefinition(HulkModel.LAYER_LOCATION, HulkModel::createBodyLayer);
        event.registerLayerDefinition(RowboatModel.LAYER_LOCATION, RowboatModel::createBodyLayer);
        event.registerLayerDefinition(HanseCogModel.LAYER_LOCATION, HanseCogModel::createBodyLayer);
        event.registerLayerDefinition(LateenCaravelModel.LAYER_LOCATION, LateenCaravelModel::createBodyLayer);
        event.registerLayerDefinition(RoyalBrigModel.LAYER_LOCATION, RoyalBrigModel::createBodyLayer);
        event.registerLayerDefinition(ScoutGalleyModel.LAYER_LOCATION, ScoutGalleyModel::createBodyLayer);
        event.registerLayerDefinition(OceanDhowModel.LAYER_LOCATION, OceanDhowModel::createBodyLayer);
        event.registerLayerDefinition(GreatGalleonModel.LAYER_LOCATION, GreatGalleonModel::createBodyLayer);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        renderer(event, ModEntities.CARRACK, CarrackModel.LAYER_LOCATION, CarrackModel::new);
        renderer(event, ModEntities.WAR_GALLEY, WarGalleyModel.LAYER_LOCATION, WarGalleyModel::new);
        renderer(event, ModEntities.XEBEC, XebecModel.LAYER_LOCATION, XebecModel::new);
        renderer(event, ModEntities.HULK, HulkModel.LAYER_LOCATION, HulkModel::new);
        renderer(event, ModEntities.ROWBOAT, RowboatModel.LAYER_LOCATION, RowboatModel::new);
        renderer(event, ModEntities.HANSE_COG, HanseCogModel.LAYER_LOCATION, HanseCogModel::new);
        renderer(event, ModEntities.LATEEN_CARAVEL, LateenCaravelModel.LAYER_LOCATION, LateenCaravelModel::new);
        renderer(event, ModEntities.ROYAL_BRIG, RoyalBrigModel.LAYER_LOCATION, RoyalBrigModel::new);
        renderer(event, ModEntities.SCOUT_GALLEY, ScoutGalleyModel.LAYER_LOCATION, ScoutGalleyModel::new);
        renderer(event, ModEntities.OCEAN_DHOW, OceanDhowModel.LAYER_LOCATION, OceanDhowModel::new);
        renderer(event, ModEntities.GREAT_GALLEON, GreatGalleonModel.LAYER_LOCATION, GreatGalleonModel::new);
    }

    private static <T extends CrownShip> void renderer(EntityRenderersEvent.RegisterRenderers event, Supplier<EntityType<T>> type, ModelLayerLocation layer, Function<ModelPart, CrownShipModel<T>> model) {
        // the renderer class of Small Ships must not be touched before the models are loaded, so only in here
        event.registerEntityRenderer(type.get(), provided -> new CrownShipRenderer<>(provided) {
            // asked for while the parent is still being built, which is why this is no field
            @Override
            protected ShipModel<T> createBoatModel(EntityRendererProvider.Context context, Boat.Type wood) {
                return model.apply(context.bakeLayer(layer));
            }
        });
    }

    /** Sails, the banners sewn on them and the flags at the mastheads. */
    private static void rigging() {
        ShipRenderRegistry.registerSail(CarrackEntity.class, new CarrackSailModel());
        ShipRenderRegistry.registerSailBanner(CarrackEntity.class, new ClothSailBannerModel(CarrackSailModel.MAIN, CarrackSailModel.FORE));
        ShipRenderRegistry.registerMastBanner(CarrackEntity.class, new PoleFlagsModel(new Vector3f(0.2F, 13.4F, 0.0F), new Vector3f(4.9F, 11.1F, 0.0F), new Vector3f(-4.9F, 10.7F, 0.0F)));
        ShipRenderRegistry.registerSail(WarGalleyEntity.class, new WarGalleySailModel());
        ShipRenderRegistry.registerSailBanner(WarGalleyEntity.class, new ClothSailBannerModel(WarGalleySailModel.MAIN));
        ShipRenderRegistry.registerMastBanner(WarGalleyEntity.class, new PoleFlagsModel(new Vector3f(0.2F, 9.9F, 0.0F), new Vector3f(4.35F, 8.4F, 0.0F)));
        ShipRenderRegistry.registerSail(XebecEntity.class, new XebecSailModel());
        ShipRenderRegistry.registerSailBanner(XebecEntity.class, new ClothSailBannerModel(XebecSailModel.MAIN));
        ShipRenderRegistry.registerMastBanner(XebecEntity.class, new PoleFlagsModel(new Vector3f(0.4F, 10.9F, 0.0F), new Vector3f(5.0F, 9.0F, 0.0F), new Vector3f(-4.3F, 8.6F, 0.0F)));
        ShipRenderRegistry.registerSail(HulkEntity.class, new HulkSailModel());
        ShipRenderRegistry.registerSailBanner(HulkEntity.class, new ClothSailBannerModel(HulkSailModel.MAIN));
        ShipRenderRegistry.registerMastBanner(HulkEntity.class, new PoleFlagsModel(new Vector3f(-0.4F, 13.2F, 0.0F), new Vector3f(-5.2F, 9.5F, 0.0F)));
        ShipRenderRegistry.registerSail(HanseCogEntity.class, new HanseCogSailModel());
        ShipRenderRegistry.registerSailBanner(HanseCogEntity.class, new ClothSailBannerModel(HanseCogSailModel.MAIN));
        ShipRenderRegistry.registerMastBanner(HanseCogEntity.class, new PoleFlagsModel(new Vector3f(-0.1F, 11.5F, 0.0F)));
        ShipRenderRegistry.registerSail(LateenCaravelEntity.class, new LateenCaravelSailModel());
        ShipRenderRegistry.registerSailBanner(LateenCaravelEntity.class, new ClothSailBannerModel(LateenCaravelSailModel.MAIN));
        ShipRenderRegistry.registerMastBanner(LateenCaravelEntity.class, new PoleFlagsModel(new Vector3f(2.2F, 11.6F, 0.0F), new Vector3f(-3.2F, 9.3F, 0.0F)));
        ShipRenderRegistry.registerSail(RoyalBrigEntity.class, new RoyalBrigSailModel());
        ShipRenderRegistry.registerSailBanner(RoyalBrigEntity.class, new ClothSailBannerModel(RoyalBrigSailModel.MAIN, RoyalBrigSailModel.FORE));
        ShipRenderRegistry.registerMastBanner(RoyalBrigEntity.class, new PoleFlagsModel(new Vector3f(-1.5F, 13.5F, 0.0F), new Vector3f(2.7F, 13.0F, 0.0F)));
        ShipRenderRegistry.registerSail(ScoutGalleyEntity.class, new ScoutGalleySailModel());
        ShipRenderRegistry.registerSailBanner(ScoutGalleyEntity.class, new ClothSailBannerModel(ScoutGalleySailModel.MAIN));
        ShipRenderRegistry.registerMastBanner(ScoutGalleyEntity.class, new PoleFlagsModel(new Vector3f(0.0F, 9.3F, 0.0F)));
        ShipRenderRegistry.registerSail(OceanDhowEntity.class, new OceanDhowSailModel());
        ShipRenderRegistry.registerSailBanner(OceanDhowEntity.class, new ClothSailBannerModel(OceanDhowSailModel.MAIN));
        ShipRenderRegistry.registerMastBanner(OceanDhowEntity.class, new PoleFlagsModel(new Vector3f(2.4F, 10.3F, 0.0F), new Vector3f(-1.7F, 8.9F, 0.0F)));
        ShipRenderRegistry.registerSail(GreatGalleonEntity.class, new GreatGalleonSailModel());
        ShipRenderRegistry.registerSailBanner(GreatGalleonEntity.class, new ClothSailBannerModel(GreatGalleonSailModel.MAIN, GreatGalleonSailModel.FORE));
        ShipRenderRegistry.registerMastBanner(GreatGalleonEntity.class, new PoleFlagsModel(new Vector3f(0.0F, 16.0F, 0.0F), new Vector3f(5.64F, 14.25F, 0.0F), new Vector3f(-6.48F, 13.35F, 0.0F)));
    }
}
