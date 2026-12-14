package com.example.flyvisual.mixin;

import com.example.flyvisual.FlyVisualMod;
import net.minecraft.client.Mouse;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Shadow private double cursorDeltaX;
    @Shadow private double cursorDeltaY;

    @Inject(method = "updateMouse", at = @At("HEAD"), cancellable = true)
    private void onUpdateMouse(double timeDelta, CallbackInfo ci) {
        if (FlyVisualMod.isFreeLooking) {
            FlyVisualMod.freeLookYaw += (float) (this.cursorDeltaX * 0.15);
            FlyVisualMod.freeLookPitch = MathHelper.clamp(FlyVisualMod.freeLookPitch + (float) (this.cursorDeltaY * 0.15), -90.0F, 90.0F);
            this.cursorDeltaX = 0;
            this.cursorDeltaY = 0;
            ci.cancel();
        }
    }
}
