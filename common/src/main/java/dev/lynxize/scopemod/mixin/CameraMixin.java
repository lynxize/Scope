package dev.lynxize.scopemod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.lynxize.scopemod.ZoomLogic;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public class CameraMixin {
    @ModifyReturnValue(
            at = @At(value = "RETURN"),
            method = "calculateFov(F)F"
    )
    private float getZoomFov(float vanillaFov, float partialTicks) {
        return ZoomLogic.calculateZoomFov(vanillaFov);
    }

    @ModifyReturnValue(
            at = @At(value = "RETURN"),
            method = "calculateHudFov(F)F"
    )
    private float getHudFov(float vanillaFov, float partialTicks) {
        return ZoomLogic.calculateHudFov(vanillaFov);
    }
}
