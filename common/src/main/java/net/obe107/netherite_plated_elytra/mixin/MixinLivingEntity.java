package net.obe107.netherite_plated_elytra.mixin;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.obe107.netherite_plated_elytra.compat.AccessoryElytraCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {
    @Inject(method = "canGlide", at = @At("RETURN"), cancellable = true)
    private void netheritePlatedElytra$canGlideWithAccessory(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.onGround()
                && !self.isPassenger()
                && !self.hasEffect(MobEffects.LEVITATION)
                && AccessoryElytraCompat.hasUsableAccessoryGlider(self)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "updateFallFlying",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/Util;getRandom(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/lang/Object;"
            ),
            cancellable = true
    )
    private void netheritePlatedElytra$damageAccessoryOnGlide(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (LivingEntity.canGlideUsing(self.getItemBySlot(slot), slot)) {
                return;
            }
        }
        if (AccessoryElytraCompat.damageAccessoryGlider(self)) {
            self.gameEvent(GameEvent.ELYTRA_GLIDE);
            ci.cancel();
        }
    }
}
