package dev.lynxize.fabrizoom.mixin;

import dev.lynxize.fabrizoom.ZoomLogic;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(
            at = @At("RETURN"),
            method = "calculateFov(F)F",
            cancellable = true
    )
    private void getZoomedFov(float partialTicks, CallbackInfoReturnable<Float> info) {
        info.setReturnValue(ZoomLogic.calculateZoomFov(info.getReturnValue(), partialTicks));
    }
}
