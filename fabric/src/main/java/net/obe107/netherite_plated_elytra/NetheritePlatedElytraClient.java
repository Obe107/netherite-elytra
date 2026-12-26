package net.obe107.netherite_plated_elytra;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.obe107.netherite_plated_elytra.compat.TrinketsClientCompat;
import net.obe107.netherite_plated_elytra.config.ModConfig;

public class NetheritePlatedElytraClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        if (ModConfig.get().enableCuriosTrinketsCompat && FabricLoader.getInstance().isModLoaded("trinkets")) {
            TrinketsClientCompat.init();
        }
    }
}
