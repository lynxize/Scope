package dev.lynxize.scopemod

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier

interface OverlayExtractor {
	fun invokeExtractSpyglassOverlay(context: GuiGraphicsExtractor?, scale: Float)
	fun invokeExtractTextureOverlay(context: GuiGraphicsExtractor?, texture: Identifier?, opacity: Float)
}