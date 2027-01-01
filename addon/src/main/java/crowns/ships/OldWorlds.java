package crowns.ships;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;

/**
 * Before this addon the carrack, war galley, xebec, hulk and rowing boat were
 * part of a changed Small Ships, under its own name. Worlds from that time keep
 * their ships, their items and the light of their lanterns.
 */
final class OldWorlds {
    private static final String OLD_NAMESPACE = "smallships";

    private OldWorlds() {
    }

    static void onMissingMappings(MissingMappingsEvent event) {
        remap(event, ForgeRegistries.ENTITY_TYPES);
        remap(event, ForgeRegistries.ITEMS);
        remap(event, ForgeRegistries.BLOCKS);
    }

    private static <T> void remap(MissingMappingsEvent event, IForgeRegistry<T> registry) {
        for (MissingMappingsEvent.Mapping<T> mapping : event.getMappings(registry.getRegistryKey(), OLD_NAMESPACE)) {
            ResourceLocation now = new ResourceLocation(CrownsShips.MOD_ID, mapping.getKey().getPath());
            if (registry.containsKey(now)) mapping.remap(registry.getValue(now));
        }
    }
}
