package dev.lynxize.fabrizoom.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.lynxize.fabrizoom.ZoomLogic;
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
			@Local(name="sens") double sensitivity,
			@Local(name = "mousea", argsOnly = true) double delta
	) {
		if (ZoomLogic.isZooming()) {
			Vector2d result = ZoomLogic.applyMouseModifier(x, y, sensitivity, delta);

			x = result.x;
			y = result.y;
		}
		original.call(instance, x, y);
	}
}
