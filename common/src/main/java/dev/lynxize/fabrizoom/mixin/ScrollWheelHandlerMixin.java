package dev.lynxize.fabrizoom.mixin;

import dev.lynxize.fabrizoom.ZoomLogic;
import dev.lynxize.fabrizoom.config.ConfigHandler;
import net.minecraft.client.ScrollWheelHandler;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ScrollWheelHandler.class)
public class ScrollWheelHandlerMixin {

	@Shadow
	private double accumulatedScrollY;

	@Inject(
			at = @At(
					value = "FIELD",
					target = "Lnet/minecraft/client/ScrollWheelHandler;accumulatedScrollY:D",
					ordinal = 7
			),
			method = "onMouseScroll",
			cancellable = true
	)
	private void onMouseScroll(CallbackInfoReturnable<Vector2i> ci) {
		if (this.accumulatedScrollY == 0.0 || !ZoomLogic.isZooming() || !ConfigHandler.getValues().getScrollToZoom())
			return;

		ZoomLogic.stepZoomDivisor(this.accumulatedScrollY > 0.0);
		ci.cancel();
	}
}