package com.example.flyvisual.mixin;

import com.example.flyvisual.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void onIsGlowing(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if ((ModuleManager.isEnabled("ItemGlow") && self instanceof ItemEntity) ||
            (ModuleManager.isEnabled("PlayerESP") && self instanceof PlayerEntity && self != MinecraftClient.getInstance().player) ||
            (ModuleManager.isEnabled("MobESP") && self instanceof MobEntity)) {
            cir.setReturnValue(true);
        }
    }
}
