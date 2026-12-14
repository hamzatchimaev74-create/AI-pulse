package com.example.flyvisual.mixin;

import com.example.flyvisual.FlyVisualMod;
import com.example.flyvisual.ModuleManager;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void onUpdate(CallbackInfo ci) {
        if (FlyVisualMod.isFreeLooking) {
            this.setRotation(FlyVisualMod.freeLookYaw, FlyVisualMod.freeLookPitch);
        }
    }

    @Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true)
    private void onClipToSpace(float desiredCameraDistance, CallbackInfoReturnable<Float> cir) {
        if (ModuleManager.isEnabled("CameraNoClip")) {
            cir.setReturnValue(desiredCameraDistance);
        }
    }
}
