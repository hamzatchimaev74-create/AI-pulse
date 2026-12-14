package com.example.flyvisual.mixin;

import com.example.flyvisual.ModuleManager;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class InGameHudMixin {
    @Inject(method = "renderTextureOverlay", at = @At("HEAD"), cancellable = true)
    private void onRenderOverlay(GuiGraphics graphics, ResourceLocation texture, float alpha, CallbackInfo ci) {
        if (ModuleManager.isEnabled("NoPumpkin") && texture.getPath().contains("pumpkinblur")) {
            ci.cancel();
        }
    }

    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void onRenderScoreboard(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
        if (ModuleManager.isEnabled("ScoreboardHide")) {
            ci.cancel();
        }
    }
}
