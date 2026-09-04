package dev.lynxize.scopemod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.lynxize.scopemod.ZoomLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.joml.Vector2d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

	@SuppressWarnings("NameDoesntMatchTargetClass")
	@WrapOperation(
		method = "turnPlayer(D)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
		)
	)
	private void modifyPlayerTurn(
		LocalPlayer instance,
		double x, double y,
		Operation<Void> original,
		//? if >26 {
		@Local(name = "sens") double sensitivity,
		@Local(name = "mousea", argsOnly = true) double delta
		 //? } else {
		/*@Local(ordinal = 0, argsOnly = true) double delta
		*///?}
	) {
		//? if <26 {
		/*// capturing the sensitivity was annoying so just calculate it ourselves
		double a = Minecraft.getInstance().options.sensitivity().get() * 0.6 + 0.2;
		double sensitivity = (a * a * a) * 8.0;
		*///?}
		if (ZoomLogic.isZooming()) {
			Vector2d result = ZoomLogic.applyMouseModifier(x, y, sensitivity, delta);

			x = result.x;
			y = result.y;
		}
		original.call(instance, x, y);
	}
}
