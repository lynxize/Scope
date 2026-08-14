package dev.lynxize.fabrizoom.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.lynxize.fabrizoom.ZoomLogic;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public class CameraMixin {
    @ModifyReturnValue(
            at = @At("RETURN"),
            method = "calculateFov(F)F"
    )
    private float getZoomFov(float vanillaFov, float partialTicks) {
        return ZoomLogic.calculateZoomFov(vanillaFov, partialTicks);
    }
}
