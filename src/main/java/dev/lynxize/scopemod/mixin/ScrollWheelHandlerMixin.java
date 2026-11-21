package dev.lynxize.scopemod.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.lynxize.scopemod.ZoomLogic;
import dev.lynxize.scopemod.config.ConfigHandler;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//$ if >=1.21.11 'import net.minecraft.client.ScrollWheelHandler;' else 'import net.minecraft.client.MouseHandler;'
import net.minecraft.client.ScrollWheelHandler;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
	/*@Inject(
		method = "onScroll",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z")
	)
	private void onMouseScroll(
		long l, double d, double e, CallbackInfo ci,
		@Local(ordinal=0) LocalIntRef x, @Local(ordinal=1) LocalIntRef y
	) {
		if (y.get() == 0 || !ZoomLogic.isZooming() || !ConfigHandler.getValues().getScrollToZoom())
			return;

		ZoomLogic.stepZoomDivisor((float) y.get());
		y.set(0);
		x.set(0);
	}
	*///? }
}