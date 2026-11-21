package dev.lynxize.scopemod.mixin;

import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.lynxize.scopemod.ZoomLogic;
import dev.lynxize.scopemod.config.ConfigHandler;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//$ if >=1.21.11 'import net.minecraft.client.ScrollWheelHandler;' else 'import net.minecraft.client.MouseHandler;'
import net.minecraft.client.ScrollWheelHandler;

//$ if >=1.21.11 '@Mixin(ScrollWheelHandler.class)' else '@Mixin(MouseHandler.class)'
@Mixin(ScrollWheelHandler.class)
public class ScrollWheelHandlerMixin {

	//? if >=1.21.11 {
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
	//? } else {
	/*@ModifyVariable(method = "onScroll", at = @At(value = "STORE"), ordinal = 1)
	private int onMouseScroll(int y) {
		if (y == 0 || !ZoomLogic.isZooming() || !ConfigHandler.getValues().getScrollToZoom())
			return y;

		// using 1/-1 rather than y because y is very big for some reason?
		// should probably figure out why
		ZoomLogic.stepZoomDivisor(Math.signum(y));
		return 0;
	}
	*///? }
}