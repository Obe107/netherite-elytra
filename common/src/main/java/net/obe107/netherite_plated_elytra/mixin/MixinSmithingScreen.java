package net.obe107.netherite_plated_elytra.mixin;

import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.obe107.netherite_plated_elytra.item.NetheritePlatedElytraItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingScreen.class)
public abstract class MixinSmithingScreen {
    @Shadow
    private ArmorStand armorStandPreview;

    @Inject(method = "updateArmorStandPreview", at = @At("TAIL"))
    private void netheritePlatedElytra$equipElytraOnPreview(ItemStack stack, CallbackInfo ci) {
        if (this.armorStandPreview != null && stack.getItem() instanceof NetheritePlatedElytraItem) {
            this.armorStandPreview.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            this.armorStandPreview.setItemSlot(EquipmentSlot.CHEST, stack.copy());
        }
    }
}
