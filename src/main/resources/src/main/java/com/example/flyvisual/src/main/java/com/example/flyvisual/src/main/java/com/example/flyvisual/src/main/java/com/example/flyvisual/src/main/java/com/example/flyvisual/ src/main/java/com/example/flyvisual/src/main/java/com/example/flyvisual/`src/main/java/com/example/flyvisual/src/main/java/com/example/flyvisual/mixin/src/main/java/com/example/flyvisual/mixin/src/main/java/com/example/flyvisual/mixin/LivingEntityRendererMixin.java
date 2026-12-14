package com.example.flyvisual.mixin;

import com.example.flyvisual.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends Entity> {
    @Inject(method = "renderLabelIfPresent", at = @At("TAIL"))
    private void renderHealthBar(T entity, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float tickDelta, CallbackInfo ci) {
        if (!ModuleManager.isEnabled("HealthBars") || !(entity instanceof LivingEntity living)) return;
        if (entity == MinecraftClient.getInstance().player) return;

        float hp = living.getHealth();
        float maxHp = living.getMaxHealth();
        String hpText = String.format("§c❤ %.1f / %.1f", hp, maxHp);

        matrices.push();
        matrices.translate(0.0D, entity.getHeight() + 0.75D, 0.0D);
        matrices.multiply(MinecraftClient.getInstance().getEntityRenderDispatcher().getRotation());
        matrices.scale(-0.025F, -0.025F, 0.025F);

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        float x = -tr.getWidth(hpText) / 2.0F;
        tr.draw(hpText, x, 0, 0xFFFFFF, false, matrices.peek().getPositionMatrix(), vertexConsumers, TextRenderer.TextLayerType.NORMAL, 0x80000000, light);
        matrices.pop();
    }
}
