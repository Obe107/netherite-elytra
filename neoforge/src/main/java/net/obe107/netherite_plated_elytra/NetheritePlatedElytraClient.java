package net.obe107.netherite_plated_elytra;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.obe107.netherite_plated_elytra.compat.CuriosClientCompat;
import net.obe107.netherite_plated_elytra.config.ModConfig;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class NetheritePlatedElytraClient {
    public NetheritePlatedElytraClient(IEventBus eventBus) {
        eventBus.addListener(this::onClientSetup);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        if (ModConfig.get().enableCuriosTrinketsCompat && ModList.get().isLoaded("curios")) {
            event.enqueueWork(CuriosClientCompat::init);
        }
    }
}
