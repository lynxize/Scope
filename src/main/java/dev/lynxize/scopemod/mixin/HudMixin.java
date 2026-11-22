package dev.lynxize.scopemod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.lynxize.scopemod.ScopeMod;
import dev.lynxize.scopemod.ZoomLogic;
import dev.lynxize.scopemod.ZoomOverlay;
import dev.lynxize.scopemod.config.ConfigHandler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//$ if >=26.2 '@Mixin(net.minecraft.client.gui.Hud.class)' else '@Mixin(net.minecraft.client.gui.Gui.class)'
@Mixin(net.minecraft.client.gui.Hud.class)
public abstract class HudMixin {

	@Shadow
	protected abstract void extractTextureOverlay(GuiGraphicsExtractor graphics, Identifier texture, float alpha);

	@Inject(
		at = @At(
			value = "INVOKE",
			//? if >=1.21.11 {
			target = "Lnet/minecraft/client/player/LocalPlayer;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"
			//? } else {
			/*target = "Lnet/minecraft/client/player/LocalPlayer;getInventory()Lnet/minecraft/world/entity/player/Inventory;"
			*///? }
		),
		//$ if >=26.4 'method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"' else 'method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"'
		method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
	)
	public void injectZoomOverlay(
		GuiGraphicsExtractor graphics,
		//$ if <26.4 'DeltaTracker deltaTracker, CallbackInfo ci' else 'CallbackInfo ci'
		CallbackInfo ci
	) {
		if (ConfigHandler.getValues().getOverlay() == ZoomOverlay.VIGNETTE && (ZoomLogic.isZooming() || !ZoomLogic.getReachedTargetMultiplier()))
			extractTextureOverlay(
				graphics, ScopeMod.INSTANCE.getZOOM_OVERLAY(),
				// I honestly have no idea why this multiplier is necessary, but it is
				// todo: newer versions must do different alpha blending or something, there's also worse banding
				//$ if >=1.21.11 'ZoomLogic.getTextureOverlayAlpha()' else 'ZoomLogic.getTextureOverlayAlpha() * 5'
				ZoomLogic.getTextureOverlayAlpha()
			);
	}

	@ModifyExpressionValue(
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isScoping()Z"),
		//$ if >=26.4 'method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"' else 'method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"'
		method = "extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
	)
	private boolean forceSpyglassOverlay(boolean isScoping) {
		return isScoping || (ZoomLogic.isZooming() && ConfigHandler.getValues().getOverlay() == ZoomOverlay.SPYGLASS);
	}
}