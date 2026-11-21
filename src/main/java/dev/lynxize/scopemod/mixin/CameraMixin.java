package dev.lynxize.scopemod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.lynxize.scopemod.ZoomLogic;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26 {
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
 //?} else {
/*// todo: I don't like that this is cosplaying as CameraMixin, there's probably
// a better way to handle version-specific mixins with stonecutter
@Mixin(net.minecraft.client.renderer.GameRenderer.class)
public class CameraMixin {
	@ModifyReturnValue(
		at = @At(value = "RETURN"),
		method = "getFov"
	)
	//? if 1.21.1 {
	/^private double getZoomFov(double original, @Local(argsOnly = true) boolean bl) {
		float vanillaFov = (float) original;
	^///? } else {
	 private float getZoomFov(float vanillaFov, @Local(argsOnly = true) boolean bl) {
	//? }
		if (bl) return ZoomLogic.calculateZoomFov(vanillaFov);
		else return ZoomLogic.calculateHudFov(vanillaFov);
	}
}
*///?}