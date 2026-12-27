package net.obe107.netherite_plated_elytra.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.client.TrinketRenderer;
import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.obe107.netherite_plated_elytra.client.AccessoryWingsRenderer;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

public final class TrinketsClientCompat {
    private TrinketsClientCompat() {
    }

    public static void init() {
        TrinketRendererRegistry.registerRenderer(ModItems.NETHERITE_ELYTRA, NetheriteElytraTrinketRenderer::new);
        if (ModConfig.get().enableVanillaElytraCuriosTrinkets) {
            TrinketRendererRegistry.registerRenderer(Items.ELYTRA, NetheriteElytraTrinketRenderer::new);
        }
    }

    private static final class NetheriteElytraTrinketRenderer implements TrinketRenderer {
        private final EntityRendererProvider.Context context;
        private final AccessoryWingsRenderer wingsRenderer = new AccessoryWingsRenderer();

        private NetheriteElytraTrinketRenderer(EntityRendererProvider.Context context) {
            this.context = context;
        }

        @Override
        public void submit(
                ItemStack stack,
                TrinketSlotAccess slotAccess,
                EntityModel<? extends LivingEntityRenderState> contextModel,
                PoseStack poseStack,
                SubmitNodeCollector nodeCollector,
                int light,
                LivingEntityRenderState renderState,
                float limbAngle,
                float limbDistance
        ) {
            if (!slotAccess.isVisible()) {
                return;
            }
            this.wingsRenderer.render(
                    stack,
                    poseStack,
                    nodeCollector,
                    light,
                    renderState,
                    this.context.getModelSet(),
                    this.context.getEquipmentRenderer()
            );
        }
    }
}
