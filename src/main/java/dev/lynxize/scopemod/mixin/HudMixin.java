package dev.lynxize.scopemod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.lynxize.scopemod.OverlayExtractor;
import dev.lynxize.scopemod.ZoomLogic;
import dev.lynxize.scopemod.ZoomOverlay;
import dev.lynxize.scopemod.config.ConfigHandler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//$ if >=26.2 '@Mixin(net.minecraft.client.gui.Hud.class)' else '@Mixin(net.minecraft.client.gui.Gui.class)'
@Mixin(net.minecraft.client.gui.Hud.class)
public abstract class HudMixin implements OverlayExtractor {

	//? if >=26 {
	@Invoker
	public abstract void invokeExtractSpyglassOverlay(GuiGraphicsExtractor context, float scale);
	@Invoker
	public abstract void invokeExtractTextureOverlay(GuiGraphicsExtractor context, Identifier texture, float opacity);
	 //?} else {
	/*@Invoker
	protected abstract void invokeRenderSpyglassOverlay(GuiGraphicsExtractor context, float scale);
	@Invoker
	protected abstract void invokeRenderTextureOverlay(GuiGraphicsExtractor context, Identifier texture, float opacity);
	@Unique
	public void invokeExtractSpyglassOverlay(GuiGraphicsExtractor context, float scale) {
		invokeRenderSpyglassOverlay(context, scale);
	}
	@Unique
	public void invokeExtractTextureOverlay(GuiGraphicsExtractor context, Identifier texture, float opacity) {
		invokeRenderTextureOverlay(context, texture, opacity);
	}
	*///?}

	@Inject(
		//? if >=1.21.11 {
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"),
		//? } else {
		/*at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getInventory()Lnet/minecraft/world/entity/player/Inventory;"),
		*///? }
		//$ if >=26.4 'method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"' else 'method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"'
		method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
	)
	//$ if >=26.4 'public void injectZoomOverlay(GuiGraphicsExtractor graphics, CallbackInfo ci) {' else 'public void injectZoomOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {'
	public void injectZoomOverlay(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		ZoomLogic.extractZoomOverlay(graphics, this);
	}

	@ModifyExpressionValue(
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isScoping()Z"),
		//$ if >=26.4 'method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"' else 'method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"'
		method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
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