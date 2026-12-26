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
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.resource.PathPackResources;
import net.obe107.netherite_plated_elytra.item.ModItems;

import java.nio.file.Path;

@Mod(Constants.MOD_ID)
public class NetheritePlatedElytra {
    public NetheritePlatedElytra() {
        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(eventBus);
        eventBus.addListener(this::addCreative);
        eventBus.addListener(this::addFeaturePacks);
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
        if (event.getPackType() == PackType.CLIENT_RESOURCES && ModList.get().isLoaded("elytratrims")) {
            Path packPath = ModList.get().getModFileById(Constants.MOD_ID).getFile().findResource("elytratrims_compat");
            Pack pack = Pack.readMetaAndCreate(
                    Constants.MOD_ID + ":elytratrims_compat",
                    Component.literal("Netherite Plated Elytra - Elytra Trims Compat"),
                    true,
                    id -> new PathPackResources(id, true, packPath),
                    PackType.CLIENT_RESOURCES,
                    Pack.Position.TOP,
                    PackSource.BUILT_IN
            );
            if (pack != null) {
                event.addRepositorySource(consumer -> consumer.accept(pack));
            }
        }
    }
}
