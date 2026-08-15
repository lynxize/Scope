package dev.lynxize.fabrizoom

import dev.lynxize.fabrizoom.FabriZoom.ZOOM_OVERLAY
import dev.lynxize.fabrizoom.config.ConfigHandler.values
import dev.lynxize.fabrizoom.config.ZoomOverlay
import dev.lynxize.fabrizoom.config.ZoomTransition
import dev.lynxize.fabrizoom.expression.Expressions
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.util.Mth
import net.minecraft.util.SmoothDouble

object ZoomLogic {
	@JvmStatic
	var isZooming = false

	var targetZoomDivisor = values.targetZoomDivisor

	private val cursorXZoomSmoother = SmoothDouble()
	private val cursorYZoomSmoother = SmoothDouble()

	private var zoomFovMultiplier = 1.0f
	private var overlayAlpha: Float = 0f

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

		val previousZoomFovMultiplier = zoomFovMultiplier
		val previousOverlayAlpha = overlayAlpha

		val targetZoomMultiplier = if (isZooming) 1f / targetZoomDivisor else 1f
		val targetOverlayAlpha = if (isZooming) 1f else 0f

		val constants = mutableMapOf(
			"zooming" to if (isZooming) 1f else -1f,
			"previous" to previousZoomFovMultiplier,
			"current" to zoomFovMultiplier,
			"target" to targetZoomMultiplier,
			"linear_step" to values.linearStep,
			"smooth_multiplier" to values.smoothMultiplier,
			"delta" to delta
		)

		val zoomMultiplierExpression = when (values.transition) {
			ZoomTransition.NONE -> "target"
			ZoomTransition.LINEAR -> "approach(current,target,linear_step*delta)"
			ZoomTransition.SMOOTH -> "current+(target-current)*smooth_multiplier*delta"
			ZoomTransition.CUSTOM -> values.zoomMultiplierExpression
		}

		zoomFovMultiplier = Expressions.evaluate(
			zoomMultiplierExpression,
			constants
		) ?: previousZoomFovMultiplier

		constants["target"] = targetOverlayAlpha
		constants["previous"] = previousOverlayAlpha
		constants["current"] = overlayAlpha
		constants["target_zoom_multiplier"] = targetZoomMultiplier

		val overlayAlphaExpression = when (values.transition) {
			ZoomTransition.NONE -> "target"
			ZoomTransition.LINEAR -> "approach(current,target,linear_step*delta)"
			ZoomTransition.SMOOTH -> "current+(target-current)*smooth_multiplier*delta"
			ZoomTransition.CUSTOM -> values.overlayAlphaExpression
		}

		overlayAlpha = Expressions.evaluate(overlayAlphaExpression, constants) ?: previousOverlayAlpha
	}

	@JvmStatic
	fun stepZoomDivisor(increase: Boolean) {
		val changedZoomDivisor =
			if (increase) targetZoomDivisor + values.scrollStep
			else targetZoomDivisor - values.scrollStep

		targetZoomDivisor = changedZoomDivisor.coerceIn(values.minimumZoomDivisor, values.maximumZoomDivisor)
	}

	@JvmStatic
	fun calculateZoomFov(vanillaFov: Float): Float =
		if (zoomFovMultiplier >= 0.99f) vanillaFov
		else vanillaFov * zoomFovMultiplier

	@JvmStatic
	fun renderZoomOverlay(
		context: GuiGraphicsExtractor,
		gui: Overlay
	) {
		if (zoomFovMultiplier >= 0.99f) return

		when (values.overlay) {
			ZoomOverlay.VIGNETTE -> gui.invokeExtractTextureOverlay(context, ZOOM_OVERLAY, overlayAlpha)

			// spyglass ignores alpha and instead has a scaling effect
			ZoomOverlay.SPYGLASS if isZooming -> {
				var scale = 1f / targetZoomDivisor / zoomFovMultiplier
				scale += 0.125f // this is jank, but the vanilla spyglass lerps from 0.5 to 1.125
				scale = Mth.clamp(scale, 0.5f, 1.125f)
				gui.invokeExtractSpyglassOverlay(context, scale)
			}

			else -> {}
		}
	}
}