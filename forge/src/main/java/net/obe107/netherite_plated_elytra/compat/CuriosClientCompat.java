package net.obe107.netherite_plated_elytra.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.obe107.netherite_plated_elytra.client.NetheritePlatedElytraLayer;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public final class CuriosClientCompat {
    private CuriosClientCompat() {
    }

    public static void init() {
        CuriosRendererRegistry.register(ModItems.NETHERITE_ELYTRA.get(), NetheriteElytraCurioRenderer::new);
        if (ModConfig.get().enableVanillaElytraCuriosTrinkets) {
            CuriosRendererRegistry.register(Items.ELYTRA, NetheriteElytraCurioRenderer::new);
        }
    }

    private static final class NetheriteElytraCurioRenderer implements ICurioRenderer {
        private EntityModelSet cachedModelSet;
        private ElytraModel<LivingEntity> elytraModel;

        @Override
        @SuppressWarnings("unchecked")
        public <T extends LivingEntity, M extends EntityModel<T>> void render(
                ItemStack stack,
                SlotContext slotContext,
                PoseStack matrixStack,
                RenderLayerParent<T, M> renderLayerParent,
                MultiBufferSource renderTypeBuffer,
                int light,
                float limbSwing,
                float limbSwingAmount,
                float partialTicks,
                float ageInTicks,
                float netHeadYaw,
                float headPitch
        ) {
            if (!slotContext.visible()) {
                return;
            }
            EntityModelSet modelSet = Minecraft.getInstance().getEntityModels();
            if (this.cachedModelSet != modelSet) {
                this.cachedModelSet = modelSet;
                this.elytraModel = new ElytraModel<>(modelSet.bakeLayer(ModelLayers.ELYTRA));
            }
            NetheritePlatedElytraLayer.renderAccessoryWings(
                    (ElytraModel<T>) this.elytraModel,
                    renderLayerParent.getModel(),
                    matrixStack,
                    renderTypeBuffer,
                    light,
                    (T) slotContext.entity(),
                    stack,
                    limbSwing,
                    limbSwingAmount,
                    ageInTicks,
                    netHeadYaw,
                    headPitch
            );
        }
    }
}
