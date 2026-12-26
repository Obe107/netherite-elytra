package net.obe107.netherite_plated_elytra.mixin;

import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingScreen.class)
public abstract class MixinSmithingScreen {
    private static final float DEFAULT_ELYTRA_X_ROT = (float) (Math.PI / 12);
    private static final float DEFAULT_ELYTRA_Z_ROT = (float) (-Math.PI / 12);

    @Shadow
    @Final
    private ArmorStandRenderState armorStandPreview;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void netheritePlatedElytra$initElytraPose(CallbackInfo ci) {
        this.armorStandPreview.elytraRotX = DEFAULT_ELYTRA_X_ROT;
        this.armorStandPreview.elytraRotZ = DEFAULT_ELYTRA_Z_ROT;
    }
}
