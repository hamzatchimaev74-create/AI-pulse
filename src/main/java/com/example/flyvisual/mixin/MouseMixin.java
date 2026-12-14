package com.example.flyvisual.mixin;

import com.example.flyvisual.FlyVisualMod;
import net.minecraft.client.MouseHandler;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void onTurnPlayer(CallbackInfo ci) {
        if (FlyVisualMod.isFreeLooking) {
            FlyVisualMod.freeLookYaw += (float) (this.accumulatedDX * 0.15);
            FlyVisualMod.freeLookPitch = Mth.clamp(FlyVisualMod.freeLookPitch + (float) (this.accumulatedDY * 0.15), -90.0F, 90.0F);
            this.accumulatedDX = 0;
            this.accumulatedDY = 0;
            ci.cancel();
        }
    }
}
