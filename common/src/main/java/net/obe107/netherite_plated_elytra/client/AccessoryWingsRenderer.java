package net.obe107.netherite_plated_elytra.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.equipment.ElytraModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;
import net.obe107.netherite_plated_elytra.item.NetheriteElytraProperties;

public final class AccessoryWingsRenderer {
    private EntityModelSet cachedModelSet;
    private ElytraModel adultModel;
    private ElytraModel babyModel;

    public void render(
            ItemStack stack,
            PoseStack poseStack,
            SubmitNodeCollector nodeCollector,
            int light,
            LivingEntityRenderState renderState,
            EntityModelSet modelSet,
            EquipmentLayerRenderer equipmentRenderer
    ) {
        if (!(renderState instanceof HumanoidRenderState humanoidState)) {
            return;
        }
        if (humanoidState.chestEquipment.has(DataComponents.GLIDER)) {
            return;
        }

        ensureModels(modelSet);

        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        ResourceKey<EquipmentAsset> assetId = equippable != null && equippable.assetId().isPresent()
                ? equippable.assetId().get()
                : NetheriteElytraProperties.EQUIPMENT_ASSET_KEY;

        ElytraModel model = humanoidState.isBaby ? this.babyModel : this.adultModel;
        Identifier playerTexture = getPlayerElytraTexture(humanoidState);

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.0F, 0.125F);
        equipmentRenderer.renderLayers(
                EquipmentClientInfo.LayerType.WINGS,
                assetId,
                model,
                humanoidState,
                stack,
                poseStack,
                nodeCollector,
                light,
                playerTexture,
                humanoidState.outlineColor,
                0
        );
        poseStack.popPose();
    }

    private static Identifier getPlayerElytraTexture(HumanoidRenderState state) {
        if (state instanceof AvatarRenderState avatarState) {
            PlayerSkin skin = avatarState.skin;
            if (skin.elytra() != null) {
                return skin.elytra().texturePath();
            }
            if (skin.cape() != null && avatarState.showCape) {
                return skin.cape().texturePath();
            }
        }
        return null;
    }

    private void ensureModels(EntityModelSet modelSet) {
        if (this.cachedModelSet != modelSet) {
            this.cachedModelSet = modelSet;
            this.adultModel = new ElytraModel(modelSet.bakeLayer(ModelLayers.ELYTRA));
            this.babyModel = new ElytraModel(modelSet.bakeLayer(ModelLayers.ELYTRA_BABY));
        }
    }
}
