package com.talhanation.smallships.client;

import com.talhanation.smallships.api.client.ShipRenderRegistry;
import com.talhanation.smallships.client.gui.screens.inventory.DockyardScreen;
import com.talhanation.smallships.client.gui.screens.inventory.ShipContainerScreen;
import com.talhanation.smallships.client.model.sail.*;
import com.talhanation.smallships.client.model.sail.banner.*;
import com.talhanation.smallships.world.entity.ship.*;
import com.talhanation.smallships.world.inventory.ModMenuTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import org.joml.Vector3f;

public class ClientInitializer {
    public static void init() {
        //common client
        MenuScreens.register(ModMenuTypes.SHIP_CONTAINER, ShipContainerScreen::new);
        MenuScreens.register(ModMenuTypes.DOCKYARD, DockyardScreen::new);

        initRegisterShipRenderLayers();
    }

    /**
     * Sail and sail banner layers of the built-in ships. Addons register their
     * own the same way from their client entry point, the shared ShipRenderer
     * picks them up without knowing the ship class.
     */
    private static void initRegisterShipRenderLayers() {
        ShipRenderRegistry.registerSail(CogEntity.class, new CogSailModel());
        ShipRenderRegistry.registerSail(BriggEntity.class, new BriggSailModel());
        ShipRenderRegistry.registerSail(GalleyEntity.class, new GalleySailModel());
        ShipRenderRegistry.registerSail(DhowEntity.class, new DhowSailModel());
        ShipRenderRegistry.registerSail(DrakkarEntity.class, new DrakkarSailModel());
        ShipRenderRegistry.registerSail(GalleonEntity.class, new GalleonSailModel());
        ShipRenderRegistry.registerSail(CaravelEntity.class, new CaravelSailModel());
        ShipRenderRegistry.registerSail(CarrackEntity.class, new CarrackSailModel());
        ShipRenderRegistry.registerSail(WarGalleyEntity.class, new WarGalleySailModel());
        ShipRenderRegistry.registerSail(XebecEntity.class, new XebecSailModel());
        ShipRenderRegistry.registerSail(HulkEntity.class, new HulkSailModel());

        //MAST BANNER
        ShipRenderRegistry.registerMastBanner(CogEntity.class, new PoleFlagsModel(
                new Vector3f(-0.1F, 11.5F, 0.0F)));
        ShipRenderRegistry.registerMastBanner(GalleyEntity.class, new PoleFlagsModel(
                new Vector3f(0.0F, 9.3F, 0.0F)));
        ShipRenderRegistry.registerMastBanner(DrakkarEntity.class, new DrakkarMastBannerModel());
        ShipRenderRegistry.registerMastBanner(DhowEntity.class, new PoleFlagsModel(
                new Vector3f(2.4F, 10.3F, 0.0F),
                new Vector3f(-1.7F, 8.9F, 0.0F)));
        ShipRenderRegistry.registerMastBanner(CaravelEntity.class, new PoleFlagsModel(
                new Vector3f(2.2F, 11.6F, 0.0F),
                new Vector3f(-3.2F, 9.3F, 0.0F)));
        ShipRenderRegistry.registerMastBanner(CarrackEntity.class, new PoleFlagsModel(
                new Vector3f(0.2F, 13.4F, 0.0F), new Vector3f(4.9F, 11.1F, 0.0F), new Vector3f(-4.9F, 10.7F, 0.0F)));
        ShipRenderRegistry.registerMastBanner(WarGalleyEntity.class, new PoleFlagsModel(
                new Vector3f(0.2F, 9.9F, 0.0F), new Vector3f(4.35F, 8.4F, 0.0F)));
        ShipRenderRegistry.registerMastBanner(XebecEntity.class, new PoleFlagsModel(
                new Vector3f(0.4F, 10.9F, 0.0F), new Vector3f(5.0F, 9.0F, 0.0F), new Vector3f(-4.3F, 8.6F, 0.0F)));
        ShipRenderRegistry.registerMastBanner(HulkEntity.class, new PoleFlagsModel(
                new Vector3f(-0.4F, 13.2F, 0.0F), new Vector3f(-5.2F, 9.5F, 0.0F)));
        ShipRenderRegistry.registerMastBanner(BriggEntity.class, new PoleFlagsModel(
                new Vector3f(-1.5F, 13.5F, 0.0F),
                new Vector3f(2.7F, 13.0F, 0.0F)));
        ShipRenderRegistry.registerMastBanner(GalleonEntity.class, new PoleFlagsModel(
                new Vector3f(0.0F, 16.0F, 0.0F),
                new Vector3f(5.64F, 14.25F, 0.0F),
                new Vector3f(-6.48F, 13.35F, 0.0F)));

        //SAIL BANNER
        ShipRenderRegistry.registerSailBanner(CogEntity.class, new ClothSailBannerModel(CogSailModel.MAIN));
        ShipRenderRegistry.registerSailBanner(GalleyEntity.class, new ClothSailBannerModel(GalleySailModel.MAIN));
        ShipRenderRegistry.registerSailBanner(DrakkarEntity.class, new DrakkarSailBannerModel());
        ShipRenderRegistry.registerSailBanner(DhowEntity.class, new ClothSailBannerModel(DhowSailModel.MAIN));
        ShipRenderRegistry.registerSailBanner(CaravelEntity.class, new ClothSailBannerModel(CaravelSailModel.MAIN));
        ShipRenderRegistry.registerSailBanner(CarrackEntity.class, new ClothSailBannerModel(CarrackSailModel.MAIN, CarrackSailModel.FORE));
        ShipRenderRegistry.registerSailBanner(WarGalleyEntity.class, new ClothSailBannerModel(WarGalleySailModel.MAIN));
        ShipRenderRegistry.registerSailBanner(XebecEntity.class, new ClothSailBannerModel(XebecSailModel.MAIN));
        ShipRenderRegistry.registerSailBanner(HulkEntity.class, new ClothSailBannerModel(HulkSailModel.MAIN));
        ShipRenderRegistry.registerSailBanner(BriggEntity.class, new ClothSailBannerModel(BriggSailModel.MAIN, BriggSailModel.FORE));
        ShipRenderRegistry.registerSailBanner(GalleonEntity.class, new ClothSailBannerModel(GalleonSailModel.MAIN, GalleonSailModel.FORE));
    }
}