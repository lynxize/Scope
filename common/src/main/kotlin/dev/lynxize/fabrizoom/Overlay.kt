package dev.lynxize.fabrizoom

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier

interface Overlay {
	fun invokeExtractSpyglassOverlay(context: GuiGraphicsExtractor?, scale: Float)
	fun invokeExtractTextureOverlay(context: GuiGraphicsExtractor?, texture: Identifier?, opacity: Float)
}