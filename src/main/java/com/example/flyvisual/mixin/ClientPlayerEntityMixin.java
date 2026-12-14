package com.example.flyvisual.mixin;

import com.example.flyvisual.ModuleManager;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {
    @Inject(method = "updateNausea", at = @At("HEAD"), cancellable = true)
    private void onUpdateNausea(CallbackInfo ci) {
        if (ModuleManager.isEnabled("NoPortal")) {
            ci.cancel();
        }
    }
}
