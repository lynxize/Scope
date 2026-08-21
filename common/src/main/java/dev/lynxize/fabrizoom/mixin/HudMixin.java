package dev.lynxize.fabrizoom.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.lynxize.fabrizoom.Overlay;
import dev.lynxize.fabrizoom.ZoomLogic;
import dev.lynxize.fabrizoom.ZoomOverlay;
import dev.lynxize.fabrizoom.config.ConfigHandler;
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
		ZoomLogic.extractZoomOverlay(graphics, this);
	}

	@ModifyExpressionValue(
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isScoping()Z"),
			method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
	)
	private boolean forceSpyglassOverlay(boolean isScoping) {
		// todo: be smarter than current me
		// stupid workaround for weird alpha blending issues I don't understand
		//
		// for some reason calling extractSpyglassOverlay within ZoomLogic.extractZoomOverlay results in weird
		// alpha blending issues, and I don't know why, because I can't figure out what state changes between there
		// and where vanilla does it. So as a workaround, just make vanilla do it for us
		//
		// At some point I'd rather this get moved back into ZoomLogic, but this works for now
		return isScoping || (ZoomLogic.isZooming() && ConfigHandler.getValues().getOverlay() == ZoomOverlay.SPYGLASS);
	}
}