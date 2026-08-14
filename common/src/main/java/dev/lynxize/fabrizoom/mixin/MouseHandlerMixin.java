package dev.lynxize.fabrizoom.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.lynxize.fabrizoom.ZoomLogic;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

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
			x = ZoomLogic.applyMouseXModifier(x, sensitivity, delta);
			y = ZoomLogic.applyMouseYModifier(y, sensitivity, delta);
		}
		original.call(instance, x, y);
	}
}
