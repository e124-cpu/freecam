package com.example.freecam.mixin;

import com.example.freecam.FreecamClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    // If this fails to apply, check Camera#update's signature in your Yarn version.
    @Inject(method = "update", at = @At("TAIL"))
    private void freecam$update(World area, Entity focused, boolean thirdPerson, boolean inverse,
                                float tickDelta, CallbackInfo ci) {
        if (!FreecamClient.active) return;
        Vec3d p = FreecamClient.prevPos.lerp(FreecamClient.pos, tickDelta);
        this.setRotation(FreecamClient.yaw, FreecamClient.pitch);
        this.setPos(p.x, p.y, p.z);
    }

    // Makes your real player model visible and hides the hand while in freecam.
    @Inject(method = "isThirdPerson", at = @At("HEAD"), cancellable = true)
    private void freecam$third(CallbackInfoReturnable<Boolean> cir) {
        if (FreecamClient.active) cir.setReturnValue(true);
    }
}
