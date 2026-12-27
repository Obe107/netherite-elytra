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
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.obe107.netherite_plated_elytra.compat.CuriosCompat;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

@Mod(Constants.MOD_ID)
public class NetheritePlatedElytra {
    public NetheritePlatedElytra(IEventBus eventBus) {
        ModConfig.load(FMLPaths.CONFIGDIR.get());
        ModItems.register(eventBus);
        eventBus.addListener(this::onCommonSetup);
        eventBus.addListener(this::addCreative);
        eventBus.addListener(this::addFeaturePacks);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        if (ModConfig.get().enableCuriosTrinketsCompat && ModList.get().isLoaded("curios")) {
            event.enqueueWork(CuriosCompat::init);
        }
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
        ModConfig config = ModConfig.get();
        if (event.getPackType() == PackType.CLIENT_RESOURCES
                && config.enableElytraTrimsCompat
                && ModList.get().isLoaded("elytratrims")) {
            event.addPackFinders(
                    Constants.id("elytratrims_compat"),
                    PackType.CLIENT_RESOURCES,
                    Component.literal("Netherite Plated Elytra - Elytra Trims Compat"),
                    PackSource.BUILT_IN,
                    true,
                    Pack.Position.TOP
            );
        }

        if (event.getPackType() == PackType.SERVER_DATA
                && config.enableCuriosTrinketsCompat
                && ModList.get().isLoaded("curios")) {
            event.addPackFinders(
                    Constants.id("curios_compat"),
                    PackType.SERVER_DATA,
                    Component.literal("Netherite Plated Elytra - Curios Compat"),
                    PackSource.BUILT_IN,
                    true,
                    Pack.Position.TOP
            );
            if (config.enableVanillaElytraCuriosTrinkets) {
                event.addPackFinders(
                        Constants.id("curios_vanilla_elytra"),
                        PackType.SERVER_DATA,
                        Component.literal("Netherite Plated Elytra - Vanilla Elytra Curios Compat"),
                        PackSource.BUILT_IN,
                        true,
                        Pack.Position.TOP
                );
            }
        }
    }
}
