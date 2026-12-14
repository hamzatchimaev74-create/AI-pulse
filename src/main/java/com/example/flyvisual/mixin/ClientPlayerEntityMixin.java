package com.example.flyvisual.mixin;

import com.example.flyvisual.ModuleManager;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class ClientPlayerEntityMixin {
    @Inject(method = "handleConfusionTransitionEffect", at = @At("HEAD"), cancellable = true)
    private void onPortalEffect(boolean hasPortal, CallbackInfo ci) {
        if (ModuleManager.isEnabled("NoPortal")) {
            ci.cancel();
        }
    }
}
