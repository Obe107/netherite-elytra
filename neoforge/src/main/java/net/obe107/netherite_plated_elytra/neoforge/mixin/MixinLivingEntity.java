package net.obe107.netherite_plated_elytra.neoforge.mixin;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.obe107.netherite_plated_elytra.compat.AccessoryElytraCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {
    @ModifyVariable(
            method = "updateFallFlying",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;level()Lnet/minecraft/world/level/Level;"),
            index = 1
    )
    private boolean netheritePlatedElytra$keepFallFlyingWithCurio(boolean flag) {
        if (flag) {
            return true;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        return self.isFallFlying()
                && !self.onGround()
                && !self.isPassenger()
                && !self.hasEffect(MobEffects.LEVITATION)
                && AccessoryElytraCompat.tickAccessoryFlight(self);
    }
}
