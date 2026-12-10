package com.example.freecam.mixin;

import com.example.freecam.FreecamClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void freecam$look(double dx, double dy, CallbackInfo ci) {
        if (FreecamClient.active && (Object) this == MinecraftClient.getInstance().player) {
            FreecamClient.yaw += (float) dx * 0.15f;
            FreecamClient.pitch = MathHelper.clamp(FreecamClient.pitch + (float) dy * 0.15f, -90f, 90f);
            ci.cancel();
        }
    }
}
