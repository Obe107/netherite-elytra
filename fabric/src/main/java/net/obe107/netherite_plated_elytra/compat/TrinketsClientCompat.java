package net.obe107.netherite_plated_elytra.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.client.TrinketRenderer;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.obe107.netherite_plated_elytra.client.NetheritePlatedElytraLayer;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

public final class TrinketsClientCompat {
    private TrinketsClientCompat() {
    }

    public static void init() {
        NetheriteElytraTrinketRenderer renderer = new NetheriteElytraTrinketRenderer();
        TrinketRendererRegistry.registerRenderer(ModItems.NETHERITE_ELYTRA, renderer);
        if (ModConfig.get().enableVanillaElytraCuriosTrinkets) {
            TrinketRendererRegistry.registerRenderer(Items.ELYTRA, renderer);
        }
    }

    private static final class NetheriteElytraTrinketRenderer implements TrinketRenderer {
        private EntityModelSet cachedModelSet;
        private ElytraModel<LivingEntity> elytraModel;

        @Override
        @SuppressWarnings("unchecked")
        public void render(
                ItemStack stack,
                SlotReference slotReference,
                EntityModel<? extends LivingEntity> contextModel,
                PoseStack matrices,
                MultiBufferSource vertexConsumers,
                int light,
                LivingEntity entity,
                float limbAngle,
                float limbDistance,
                float tickDelta,
                float animationProgress,
                float headYaw,
                float headPitch
        ) {
            EntityModelSet modelSet = Minecraft.getInstance().getEntityModels();
            if (this.cachedModelSet != modelSet) {
                this.cachedModelSet = modelSet;
                this.elytraModel = new ElytraModel<>(modelSet.bakeLayer(ModelLayers.ELYTRA));
            }
            NetheritePlatedElytraLayer.renderAccessoryWings(
                    this.elytraModel,
                    (EntityModel<LivingEntity>) contextModel,
                    matrices,
                    vertexConsumers,
                    light,
                    entity,
                    stack,
                    limbAngle,
                    limbDistance,
                    animationProgress,
                    headYaw,
                    headPitch
            );
        }
    }
}
