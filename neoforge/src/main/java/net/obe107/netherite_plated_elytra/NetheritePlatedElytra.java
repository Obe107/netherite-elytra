package net.obe107.netherite_plated_elytra;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.obe107.netherite_plated_elytra.item.ModItems;

@Mod(Constants.MOD_ID)
public class NetheritePlatedElytra {
    public NetheritePlatedElytra(IEventBus eventBus) {
        ModItems.register(eventBus);
        eventBus.addListener(this::addCreative);
        eventBus.addListener(this::addFeaturePacks);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.insertAfter(
                    Items.ELYTRA.getDefaultInstance(),
                    ModItems.NETHERITE_ELYTRA.toStack(),
                    CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
            );
        }
    }

    private void addFeaturePacks(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES && ModList.get().isLoaded("elytratrims")) {
            event.addPackFinders(
                    Constants.id("elytratrims_compat"),
                    PackType.CLIENT_RESOURCES,
                    Component.literal("Netherite Plated Elytra - Elytra Trims Compat"),
                    PackSource.BUILT_IN,
                    true,
                    Pack.Position.TOP
            );
        }
    }
}
