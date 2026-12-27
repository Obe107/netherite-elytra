package net.obe107.netherite_plated_elytra;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.obe107.netherite_plated_elytra.compat.TrinketsCompat;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

public class NetheritePlatedElytra implements ModInitializer {
    @Override
    public void onInitialize() {
        ModConfig config = ModConfig.load(FabricLoader.getInstance().getConfigDir());
        ModItems.register();

        if (config.enableElytraTrimsCompat && FabricLoader.getInstance().isModLoaded("elytratrims")) {
            FabricLoader.getInstance().getModContainer(Constants.MOD_ID).ifPresent(modContainer ->
                    ResourceManagerHelper.registerBuiltinResourcePack(
                            Constants.id("elytratrims_compat"),
                            modContainer,
                            ResourcePackActivationType.ALWAYS_ENABLED
                    )
            );
        }

        if (config.enableCuriosTrinketsCompat && FabricLoader.getInstance().isModLoaded("trinkets")) {
            FabricLoader.getInstance().getModContainer(Constants.MOD_ID).ifPresent(modContainer -> {
                ResourceManagerHelper.registerBuiltinResourcePack(
                        Constants.id("trinkets_compat"),
                        modContainer,
                        ResourcePackActivationType.ALWAYS_ENABLED
                );
                if (config.enableVanillaElytraCuriosTrinkets) {
                    ResourceManagerHelper.registerBuiltinResourcePack(
                            Constants.id("trinkets_vanilla_elytra"),
                            modContainer,
                            ResourcePackActivationType.ALWAYS_ENABLED
                    );
                }
            });
            TrinketsCompat.init();
        }
    }
}
