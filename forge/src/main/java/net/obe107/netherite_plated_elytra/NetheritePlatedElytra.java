package net.obe107.netherite_plated_elytra;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.resource.PathPackResources;
import net.obe107.netherite_plated_elytra.compat.CuriosCompat;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

import java.nio.file.Path;

@Mod(Constants.MOD_ID)
public class NetheritePlatedElytra {
    public NetheritePlatedElytra() {
        ModConfig.load(FMLPaths.CONFIGDIR.get());
        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();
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
            event.getEntries().putAfter(
                    new ItemStack(Items.ELYTRA),
                    new ItemStack(ModItems.NETHERITE_ELYTRA.get()),
                    CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
            );
        }
    }

    private void addFeaturePacks(AddPackFindersEvent event) {
        ModConfig config = ModConfig.get();
        if (event.getPackType() == PackType.CLIENT_RESOURCES
                && config.enableElytraTrimsCompat
                && ModList.get().isLoaded("elytratrims")) {
            addBuiltinPack(event, "elytratrims_compat", "Netherite Plated Elytra - Elytra Trims Compat", PackType.CLIENT_RESOURCES);
        }

        if (event.getPackType() == PackType.SERVER_DATA
                && config.enableCuriosTrinketsCompat
                && ModList.get().isLoaded("curios")) {
            addBuiltinPack(event, "curios_compat", "Netherite Plated Elytra - Curios Compat", PackType.SERVER_DATA);
            if (config.enableVanillaElytraCuriosTrinkets) {
                addBuiltinPack(event, "curios_vanilla_elytra", "Netherite Plated Elytra - Vanilla Elytra Curios Compat", PackType.SERVER_DATA);
            }
        }
    }

    private static void addBuiltinPack(AddPackFindersEvent event, String packName, String title, PackType packType) {
        Path packPath = ModList.get().getModFileById(Constants.MOD_ID).getFile().findResource(packName);
        Pack pack = Pack.readMetaAndCreate(
                Constants.MOD_ID + ":" + packName,
                Component.literal(title),
                true,
                id -> new PathPackResources(id, true, packPath),
                packType,
                Pack.Position.TOP,
                PackSource.BUILT_IN
        );
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }
}
