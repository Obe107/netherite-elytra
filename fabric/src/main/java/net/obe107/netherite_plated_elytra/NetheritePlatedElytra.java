package net.obe107.netherite_plated_elytra;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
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
                    ResourceLoader.registerBuiltinPack(
                            Constants.id("elytratrims_compat"),
                            modContainer,
                            Component.literal("Netherite Plated Elytra - Elytra Trims Compat"),
                            PackActivationType.ALWAYS_ENABLED
                    )
            );
        }

        if (config.enableCuriosTrinketsCompat && FabricLoader.getInstance().isModLoaded("trinkets")) {
            FabricLoader.getInstance().getModContainer(Constants.MOD_ID).ifPresent(modContainer -> {
                ResourceLoader.registerBuiltinPack(
                        Constants.id("trinkets_compat"),
                        modContainer,
                        Component.literal("Netherite Plated Elytra - Trinkets Compat"),
                        PackActivationType.ALWAYS_ENABLED
                );
                if (config.enableVanillaElytraCuriosTrinkets) {
                    ResourceLoader.registerBuiltinPack(
                            Constants.id("trinkets_vanilla_elytra"),
                            modContainer,
                            Component.literal("Netherite Plated Elytra - Vanilla Elytra Trinkets Compat"),
                            PackActivationType.ALWAYS_ENABLED
                    );
                }
            });
            TrinketsCompat.init();
        }
    }
}
