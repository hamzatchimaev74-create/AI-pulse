package com.example.flyvisual.mixin;

import com.example.flyvisual.ModuleManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void onApplyFog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (ModuleManager.isEnabled("NoFog")) {
            RenderSystem.setShaderFogStart(9999.0f);
            RenderSystem.setShaderFogEnd(10000.0f);
        } else if (ModuleManager.isEnabled("ClearWater") && camera.getSubmersionType() == CameraSubmersionType.WATER) {
            RenderSystem.setShaderFogStart(0.0f);
            RenderSystem.setShaderFogEnd(160.0f);
        } else if (ModuleManager.isEnabled("CustomFog")) {
            int theme = ModuleManager.getThemeColor();
            float r = ((theme >> 16) & 0xFF) / 255.0f;
            float g = ((theme >> 8) & 0xFF) / 255.0f;
            float b = (theme & 0xFF) / 255.0f;
            RenderSystem.setShaderFogColor(r, g, b, 1.0f);
            RenderSystem.setShaderFogStart(viewDistance * 0.25f);
            RenderSystem.setShaderFogEnd(viewDistance * 0.9f);
        }
    }
}
