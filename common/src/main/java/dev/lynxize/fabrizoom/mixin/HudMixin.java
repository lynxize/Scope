package dev.lynxize.fabrizoom.mixin;

import dev.lynxize.fabrizoom.Overlay;
import dev.lynxize.fabrizoom.ZoomLogic;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin implements Overlay {

	@Invoker
	public abstract void invokeExtractSpyglassOverlay(GuiGraphicsExtractor context, float scale);

	@Invoker
	public abstract void invokeExtractTextureOverlay(GuiGraphicsExtractor context, Identifier texture, float opacity);

	@Inject(
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"),
			method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
	)
	public void injectZoomOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		ZoomLogic.renderZoomOverlay(graphics, deltaTracker.getGameTimeDeltaTicks(), this);
	}
}