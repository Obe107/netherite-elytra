package net.obe107.netherite_plated_elytra.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.obe107.netherite_plated_elytra.Constants;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.NetheritePlatedElytraItem;

import java.lang.reflect.Method;

public class NetheritePlatedElytraLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation WINGS_LOCATION = Constants.id("textures/entity/equipment/wings/netherite_elytra.png");
    private static final ResourceLocation VANILLA_WINGS_LOCATION = new ResourceLocation("textures/entity/elytra.png");

    private static Method renderFeatures11 = null;
    private static Method renderFeatures10 = null;
    private static Method shouldRenderBase = null;

    static {
        try {
            Class<?> apiClass = Class.forName("dev.kikugie.elytratrims.api.ElytraTrimsAPI");
            for (Method m : apiClass.getDeclaredMethods()) {
                if (m.getName().equals("renderFeatures") && m.getParameterCount() == 11) {
                    renderFeatures11 = m;
                } else if (m.getName().equals("renderFeatures") && m.getParameterCount() == 10) {
                    renderFeatures10 = m;
                } else if (m.getName().equals("shouldRenderBase") && m.getParameterCount() == 1) {
                    shouldRenderBase = m;
                }
            }
        } catch (ClassNotFoundException ignored) {
            // Elytra Trims not installed
        }
    }

    private final ElytraModel<T> elytraModel;

    public NetheritePlatedElytraLayer(RenderLayerParent<T, M> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.elytraModel = new ElytraModel<>(modelSet.bakeLayer(ModelLayers.ELYTRA));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T livingEntity,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ItemStack itemStack = livingEntity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(itemStack.getItem() instanceof NetheritePlatedElytraItem)) {
            return;
        }

        renderWings(this.elytraModel, this.getParentModel(), poseStack, buffer, packedLight, livingEntity, itemStack,
                WINGS_LOCATION, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }

    public static <T extends LivingEntity> void renderAccessoryWings(
            ElytraModel<T> elytraModel,
            EntityModel<T> parentModel,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            T livingEntity,
            ItemStack itemStack,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        if (livingEntity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ElytraItem) {
            return;
        }
        ResourceLocation texture = itemStack.getItem() instanceof NetheritePlatedElytraItem
                ? WINGS_LOCATION
                : getVanillaElytraTexture(livingEntity);
        renderWings(elytraModel, parentModel, poseStack, buffer, packedLight, livingEntity, itemStack,
                texture, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }

    private static ResourceLocation getVanillaElytraTexture(LivingEntity livingEntity) {
        if (livingEntity instanceof AbstractClientPlayer player) {
            if (player.isElytraLoaded() && player.getElytraTextureLocation() != null) {
                return player.getElytraTextureLocation();
            }
            if (player.isCapeLoaded() && player.getCloakTextureLocation() != null && player.isModelPartShown(PlayerModelPart.CAPE)) {
                return player.getCloakTextureLocation();
            }
        }
        return VANILLA_WINGS_LOCATION;
    }

    private static <T extends LivingEntity> void renderWings(
            ElytraModel<T> elytraModel,
            EntityModel<T> parentModel,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            T livingEntity,
            ItemStack itemStack,
            ResourceLocation wingsLocation,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);
        parentModel.copyPropertiesTo(elytraModel);
        elytraModel.setupAnim(livingEntity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        if (shouldRenderBaseLayer(itemStack)) {
            VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(
                    buffer, RenderType.armorCutoutNoCull(wingsLocation), false, itemStack.hasFoil());
            elytraModel.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        renderElytraTrimsFeatures(elytraModel, poseStack, buffer, livingEntity, itemStack, wingsLocation, packedLight);
        poseStack.popPose();
    }

    private static boolean shouldRenderBaseLayer(ItemStack stack) {
        if (!ModConfig.get().enableElytraTrimsCompat || shouldRenderBase == null) {
            return true;
        }
        try {
            return (boolean) shouldRenderBase.invoke(null, stack);
        } catch (ReflectiveOperationException e) {
            return true;
        }
    }

    private static <T extends LivingEntity> void renderElytraTrimsFeatures(
            ElytraModel<T> elytraModel,
            PoseStack poseStack,
            MultiBufferSource buffer,
            T entity,
            ItemStack stack,
            ResourceLocation wingsLocation,
            int packedLight
    ) {
        if (!ModConfig.get().enableElytraTrimsCompat) {
            return;
        }
        try {
            if (renderFeatures11 != null) {
                renderFeatures11.invoke(null, elytraModel, poseStack, buffer, entity, stack, wingsLocation, packedLight, 1.0F, 1.0F, 1.0F, 1.0F);
            } else if (renderFeatures10 != null) {
                renderFeatures10.invoke(null, elytraModel, poseStack, buffer, entity, stack, packedLight, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        } catch (ReflectiveOperationException e) {
            Constants.LOG.debug("Failed to render Elytra Trims features", e);
        }
    }
}
