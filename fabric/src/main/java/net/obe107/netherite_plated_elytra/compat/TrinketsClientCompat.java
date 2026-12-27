package net.obe107.netherite_plated_elytra.compat;

import dev.emi.trinkets.api.client.TrinketRenderer;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.item.Items;
import net.obe107.netherite_plated_elytra.client.AccessoryWingsRenderer;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

public final class TrinketsClientCompat {
    private static volatile EntityRendererProvider.Context rendererContext;

    private TrinketsClientCompat() {
    }

    public static void init() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
                (entityType, entityRenderer, registrationHelper, context) -> rendererContext = context
        );

        AccessoryWingsRenderer wingsRenderer = new AccessoryWingsRenderer();
        TrinketRenderer renderer = (stack, slotReference, contextModel, poseStack, nodeCollector, light, renderState, limbAngle, limbDistance) -> {
            EntityRendererProvider.Context context = rendererContext;
            if (context == null) {
                return;
            }
            wingsRenderer.render(
                    stack,
                    poseStack,
                    nodeCollector,
                    light,
                    renderState,
                    context.getModelSet(),
                    context.getEquipmentRenderer()
            );
        };
        TrinketRendererRegistry.registerRenderer(ModItems.NETHERITE_ELYTRA, renderer);
        if (ModConfig.get().enableVanillaElytraCuriosTrinkets) {
            TrinketRendererRegistry.registerRenderer(Items.ELYTRA, renderer);
        }
    }
}
