package net.obe107.netherite_plated_elytra.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.obe107.netherite_plated_elytra.client.AccessoryWingsRenderer;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public final class CuriosClientCompat {
    private CuriosClientCompat() {
    }

    public static void init() {
        ICurioRenderer.register(ModItems.NETHERITE_ELYTRA.get(), NetheriteElytraCurioRenderer::new);
        if (ModConfig.get().enableVanillaElytraCuriosTrinkets) {
            ICurioRenderer.register(Items.ELYTRA, NetheriteElytraCurioRenderer::new);
        }
    }

    private static final class NetheriteElytraCurioRenderer implements ICurioRenderer {
        private final AccessoryWingsRenderer wingsRenderer = new AccessoryWingsRenderer();

        @Override
        public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
                ItemStack stack,
                SlotContext slotContext,
                PoseStack poseStack,
                SubmitNodeCollector nodeCollector,
                int light,
                S renderState,
                RenderLayerParent<S, M> renderLayerParent,
                EntityRendererProvider.Context context,
                float yRotation,
                float xRotation
        ) {
            if (!slotContext.visible()) {
                return;
            }
            this.wingsRenderer.render(
                    stack,
                    poseStack,
                    nodeCollector,
                    light,
                    renderState,
                    context.getModelSet(),
                    context.getEquipmentRenderer()
            );
        }
    }
}
