package com.example.freecam.mixin;

import com.example.freecam.FreecamClient;
import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyBinding.class)
public class KeyBindingMixin {
    @Inject(method = "isPressed", at = @At("HEAD"), cancellable = true)
    private void freecam$isPressed(CallbackInfoReturnable<Boolean> cir) {
        if (FreecamClient.shouldBlock((KeyBinding) (Object) this)) cir.setReturnValue(false);
    }

    @Inject(method = "wasPressed", at = @At("HEAD"), cancellable = true)
    private void freecam$wasPressed(CallbackInfoReturnable<Boolean> cir) {
        if (FreecamClient.shouldBlock((KeyBinding) (Object) this)) cir.setReturnValue(false);
    }
}
