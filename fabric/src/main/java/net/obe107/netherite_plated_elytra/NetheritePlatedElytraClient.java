package net.obe107.netherite_plated_elytra;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ElytraItem;
import net.obe107.netherite_plated_elytra.client.NetheritePlatedElytraLayer;
import net.obe107.netherite_plated_elytra.compat.TrinketsClientCompat;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

public class NetheritePlatedElytraClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemProperties.register(
                ModItems.NETHERITE_ELYTRA,
                ResourceLocation.withDefaultNamespace("broken"),
                (stack, level, entity, seed) -> ElytraItem.isFlyEnabled(stack) ? 0.0F : 1.0F
        );

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                registrationHelper.register(new NetheritePlatedElytraLayer<>(playerRenderer, context.getModelSet()));
            } else if (entityRenderer instanceof ArmorStandRenderer armorStandRenderer) {
                registrationHelper.register(new NetheritePlatedElytraLayer<>(armorStandRenderer, context.getModelSet()));
            }
        });

        if (ModConfig.get().enableCuriosTrinketsCompat && FabricLoader.getInstance().isModLoaded("trinkets")) {
            TrinketsClientCompat.init();
        }
    }
}
