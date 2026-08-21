package dev.lynxize.scopemod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.lynxize.scopemod.ZoomLogic;
import dev.lynxize.scopemod.config.ConfigHandler;
import net.minecraft.client.ScrollWheelHandler;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScrollWheelHandler.class)
public class ScrollWheelHandlerMixin {

	@ModifyReturnValue(
			at = @At(value = "RETURN", ordinal = 1),
			method = "onMouseScroll"
	)
	private Vector2i onMouseScroll(Vector2i original) {
		if (original.y == 0 || !ZoomLogic.isZooming() || !ConfigHandler.getValues().getScrollToZoom())
			return original;

		ZoomLogic.stepZoomDivisor((float) original.y);
		return new Vector2i(0, 0);
	}
}