package net.obe107.netherite_plated_elytra.neoforge.mixin;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.obe107.netherite_plated_elytra.compat.AccessoryElytraCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class MixinPlayer {
    @Inject(method = "tryToStartFallFlying", at = @At("RETURN"), cancellable = true)
    private void netheritePlatedElytra$tryToStartFallFlyingWithCurio(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            return;
        }
        Player self = (Player) (Object) this;
        if (!self.onGround()
                && !self.isFallFlying()
                && !self.isInWater()
                && !self.hasEffect(MobEffects.LEVITATION)
                && AccessoryElytraCompat.hasUsableAccessoryGlider(self)) {
            self.startFallFlying();
            cir.setReturnValue(true);
        }
    }
}
