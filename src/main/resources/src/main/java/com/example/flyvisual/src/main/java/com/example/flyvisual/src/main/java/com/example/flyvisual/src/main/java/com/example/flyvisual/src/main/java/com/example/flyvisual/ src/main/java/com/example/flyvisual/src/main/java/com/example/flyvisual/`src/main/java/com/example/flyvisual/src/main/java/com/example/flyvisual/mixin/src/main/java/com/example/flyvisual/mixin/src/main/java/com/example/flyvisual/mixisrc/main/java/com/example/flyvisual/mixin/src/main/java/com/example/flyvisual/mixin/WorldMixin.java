package com.example.flyvisual.mixin;

import com.example.flyvisual.ModuleManager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void onGetTimeOfDay(CallbackInfoReturnable<Long> cir) {
        if (ModuleManager.isEnabled("MidnightMode")) cir.setReturnValue(18000L);
        else if (ModuleManager.isEnabled("SunsetMode") || ModuleManager.isEnabled("CustomTime")) cir.setReturnValue(13000L);
    }

    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void onGetRainGradient(float delta, CallbackInfoReturnable<Float> cir) {
        if (ModuleManager.isEnabled("NoWeather")) cir.setReturnValue(0.0f);
    }
}
