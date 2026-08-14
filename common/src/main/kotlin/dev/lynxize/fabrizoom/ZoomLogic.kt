package dev.lynxize.fabrizoom

import dev.lynxize.fabrizoom.FabriZoom.ZOOM_OVERLAY
import dev.lynxize.fabrizoom.config.ConfigHandler.values
import dev.lynxize.fabrizoom.config.ZoomOverlay
import dev.lynxize.fabrizoom.config.ZoomTransition
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.util.Mth
import net.minecraft.util.SmoothDouble

object ZoomLogic {
	@JvmStatic
	var zoomOverlayAlpha: Float = 0f
		private set

	@JvmStatic
	var previousZoomOverlayAlpha: Float = zoomOverlayAlpha
		private set

	@JvmStatic
	var isZooming = false

	@JvmStatic
	var zoomDivisor = values.zoomDivisor

	private val cursorXZoomSmoother = SmoothDouble()
	private val cursorYZoomSmoother = SmoothDouble()

	var zoomFovMultiplier = 1.0f
		private set

	private var previousZoomFovMultiplier = 1.0f

	@JvmStatic
	fun applyMouseXModifier(
		vanillaCursorDeltaX: Double,
		cursorSensitivity: Double,
		mouseUpdateTimeDelta: Double,
	): Double {
		return if (values.cinematicCameraEnabled) {
			val smoother: Double = mouseUpdateTimeDelta * values.cinematicCameraMultiplier * cursorSensitivity
			this.cursorXZoomSmoother.getNewDeltaValue(vanillaCursorDeltaX, smoother)
		} else {
			this.cursorXZoomSmoother.reset()
			vanillaCursorDeltaX * mouseUpdateTimeDelta * cursorSensitivity * values.mouseSensitivity
		}
	}

	@JvmStatic
	fun applyMouseYModifier(
		vanillaCursorDeltaY: Double,
		cursorSensitivity: Double,
		mouseUpdateTimeDelta: Double,
	): Double {
		return if (values.cinematicCameraEnabled) {
			val smoother: Double = mouseUpdateTimeDelta * values.cinematicCameraMultiplier * cursorSensitivity
			this.cursorYZoomSmoother.getNewDeltaValue(vanillaCursorDeltaY, smoother)
		} else {
			this.cursorYZoomSmoother.reset()
			vanillaCursorDeltaY * mouseUpdateTimeDelta * cursorSensitivity * values.mouseSensitivity
		}
	}

	@JvmStatic
	fun update(delta: Float) {
		if (!isZooming) {
			this.cursorXZoomSmoother.reset()
			this.cursorYZoomSmoother.reset()
		}

		previousZoomFovMultiplier = zoomFovMultiplier
		previousZoomOverlayAlpha = zoomOverlayAlpha

		val zoomMultiplier = if (isZooming) 1f / zoomDivisor else 1f

		zoomFovMultiplier = when (values.transition) {
			ZoomTransition.NONE -> previousZoomFovMultiplier
			ZoomTransition.LINEAR -> Mth.approach(
				zoomFovMultiplier,
				zoomMultiplier,
				zoomMultiplier.coerceIn(values.minimumLinearStep, values.maximumLinearStep) * delta
			)

			ZoomTransition.SMOOTH -> zoomFovMultiplier + (zoomMultiplier - zoomFovMultiplier) * values.smoothMultiplier * delta
		}

		zoomOverlayAlpha = when (values.transition) {
			ZoomTransition.NONE -> if (isZooming) 1f else 0f
			ZoomTransition.SMOOTH -> zoomOverlayAlpha + (zoomMultiplier - zoomOverlayAlpha) * values.smoothMultiplier * delta
			ZoomTransition.LINEAR -> {
				val linearStep = (1f / zoomDivisor).coerceIn(values.minimumLinearStep, values.maximumLinearStep)
				Mth.approach(zoomOverlayAlpha, zoomMultiplier, linearStep * delta)
			}
		}
	}

	@JvmStatic
	fun stepZoomDivisor(increase: Boolean) {
		val changedZoomDivisor =
			if (increase) zoomDivisor + values.scrollStep
			else zoomDivisor - values.scrollStep

		zoomDivisor = changedZoomDivisor.coerceIn(values.minimumZoomDivisor, values.maximumZoomDivisor)
	}

	@JvmStatic
	fun calculateZoomFov(vanillaFov: Float, frameDelta: Float): Float =
		when (values.transition) {
			ZoomTransition.NONE -> if (isZooming) vanillaFov / zoomDivisor else vanillaFov
			else if zoomFovMultiplier != 1.0f -> vanillaFov * Mth.lerp(
				frameDelta,
				previousZoomFovMultiplier,
				zoomFovMultiplier
			)

			else -> vanillaFov
		}

	@JvmStatic
	fun renderZoomOverlay(
		context: GuiGraphicsExtractor,
		tickDelta: Float,
		gui: Overlay
	) {
		if (zoomFovMultiplier >= 0.99) return

		when (values.zoomOverlay) {
			ZoomOverlay.VIGNETTE -> {
				val alpha = if (values.transition == ZoomTransition.NONE) zoomOverlayAlpha else {
					1 - Mth.lerp(tickDelta, previousZoomOverlayAlpha, zoomOverlayAlpha)
				}
				gui.invokeExtractTextureOverlay(context, ZOOM_OVERLAY, alpha)
			}

			ZoomOverlay.SPYGLASS if isZooming -> {
				var scale = 1f / zoomDivisor / zoomFovMultiplier
				scale += 0.125f // this is jank, but the vanilla spyglass lerps from 0.5 to 1.125
				scale = Mth.clamp(scale, 0.5f, 1.125f)
				gui.invokeExtractSpyglassOverlay(context, scale)
			}

			else -> {}
		}
	}
}