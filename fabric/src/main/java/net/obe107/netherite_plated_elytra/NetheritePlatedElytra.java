package net.obe107.netherite_plated_elytra;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.obe107.netherite_plated_elytra.item.ModItems;

public class NetheritePlatedElytra implements ModInitializer {
    @Override
    public void onInitialize() {
        ModItems.register();

        if (FabricLoader.getInstance().isModLoaded("elytratrims")) {
            FabricLoader.getInstance().getModContainer(Constants.MOD_ID).ifPresent(modContainer ->
                    ResourceLoader.registerBuiltinPack(
                            Constants.id("elytratrims_compat"),
                            modContainer,
                            Component.literal("Netherite Plated Elytra - Elytra Trims Compat"),
                            PackActivationType.ALWAYS_ENABLED
                    )
            );
        }
    }
}
