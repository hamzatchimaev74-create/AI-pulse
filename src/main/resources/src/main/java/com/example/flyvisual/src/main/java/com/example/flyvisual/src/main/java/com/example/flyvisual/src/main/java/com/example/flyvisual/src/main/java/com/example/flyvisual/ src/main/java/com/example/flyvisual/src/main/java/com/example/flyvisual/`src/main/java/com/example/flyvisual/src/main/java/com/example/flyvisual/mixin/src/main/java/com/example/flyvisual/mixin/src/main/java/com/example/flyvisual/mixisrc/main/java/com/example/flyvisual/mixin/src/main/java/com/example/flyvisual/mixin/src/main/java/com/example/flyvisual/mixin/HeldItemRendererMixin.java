package com.example.flyvisual.mixin;

import com.example.flyvisual.ModuleManager;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (ModuleManager.isEnabled("LowShield") && item.isOf(Items.SHIELD)) {
            matrices.translate(0.0, -0.18, 0.0);
        }
        if (ModuleManager.isEnabled("ViewModel")) {
            float xOffset = (hand == Hand.MAIN_HAND) ? 0.08f : -0.08f;
            matrices.translate(xOffset, -0.06f, -0.12f);
            matrices.scale(0.85f, 0.85f, 0.85f);
        }
        if (ModuleManager.isEnabled("SwingAnimation") && swingProgress > 0 && hand == Hand.MAIN_HAND) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(swingProgress * 30.0f));
        }
    }
}
