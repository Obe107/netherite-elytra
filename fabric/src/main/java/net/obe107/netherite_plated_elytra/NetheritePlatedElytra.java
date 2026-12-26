package net.obe107.netherite_plated_elytra;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.obe107.netherite_plated_elytra.item.ModItems;

public class NetheritePlatedElytra implements ModInitializer {
    @Override
    public void onInitialize() {
        ModItems.register();

        if (FabricLoader.getInstance().isModLoaded("elytratrims")) {
            FabricLoader.getInstance().getModContainer(Constants.MOD_ID).ifPresent(modContainer ->
                    ResourceManagerHelper.registerBuiltinResourcePack(
                            Constants.id("elytratrims_compat"),
                            modContainer,
                            ResourcePackActivationType.ALWAYS_ENABLED
                    )
            );
        }
    }
}
