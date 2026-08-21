package dev.lynxize.fabrizoom

import dev.lynxize.fabrizoom.FabriZoom.ZOOM_OVERLAY
import dev.lynxize.fabrizoom.config.ConfigHandler.values
import dev.lynxize.fabrizoom.expression.Expressions
import dev.lynxize.fabrizoom.expression.Runner
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.util.Mth
import net.minecraft.util.SmoothDouble
import org.joml.Vector2d

object ZoomLogic {
	@JvmStatic
	var isZooming = false

	var targetZoomDivisor = values.targetZoomDivisor

	private var zoomFovMultiplier = 1.0f
	private var overlayAlpha = 0f

	private var mouseSmootherX = SmoothDouble()
	private var mouseSmootherY = SmoothDouble()

	fun update(delta: Float) {
		if (!isZooming) {
			this.mouseSmootherX.reset()
			this.mouseSmootherY.reset()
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
			"time_delta" to delta
		)

		val zoomMultiplierExpression = when (values.transition) {
			ZoomTransition.INSTANT -> "target"
			ZoomTransition.LINEAR -> "approach(current,target,linear_step*time_delta)"
			ZoomTransition.SMOOTH -> "current+(target-current)*smooth_multiplier*time_delta"
			ZoomTransition.CUSTOM -> values.customZoomMultiplierExpression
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
			ZoomTransition.INSTANT -> "target"
			ZoomTransition.LINEAR -> "approach(current,target,linear_step*time_delta)"
			ZoomTransition.SMOOTH -> "current+(target-current)*smooth_multiplier*time_delta"
			ZoomTransition.CUSTOM -> values.customOverlayAlphaExpression
		}

		overlayAlpha = Expressions.evaluate(overlayAlphaExpression, constants) ?: previousOverlayAlpha
	}

	@JvmStatic
	fun applyMouseModifier(
		vanillaDeltaX: Double,
		vanillaDeltaY: Double,
		cursorSensitivity: Double,
		mouseUpdateTimeDelta: Double,
	): Vector2d {

		val constants = mutableMapOf(
			"mouse_delta" to vanillaDeltaX.toFloat(),
			"time_delta" to mouseUpdateTimeDelta.toFloat(),
			"vanilla_sensitivity" to cursorSensitivity.toFloat(),
			"sensitivity" to values.mouseSensitivity,
			"cinematic_multiplier" to values.cinematicMouseMultiplier,
		)

		// the smoothers are a bit annoying because they have state and aren't really possible
		// to emulate through plain expressions, so we just expose it as a function
		val functions = mutableMapOf(
			"smooth" to Runner.Function(
				name = "smooth",
				argCount = 2
			) { args ->
				mouseSmootherX.getNewDeltaValue(
					args[0].toDouble(),
					args[1].toDouble()
				).toFloat()
			}
		)

		val expression = when(values.mouseMode) {
			ZoomMouseMode.SENSITIVITY -> "mouse_delta*vanilla_sensitivity*sensitivity"
			ZoomMouseMode.CINEMATIC -> "smooth(mouse_delta*vanilla_sensitivity,time_delta*cinematic_multiplier)"
			ZoomMouseMode.CUSTOM -> values.customMouseModeExpression
		}

		val deltaX = Expressions.evaluate(
			expression,
			constants,
			functions
		)?.toDouble() ?: vanillaDeltaX

		// swap out x for y
		constants["mouse_delta"] = vanillaDeltaY.toFloat()
		functions["smooth"] = Runner.Function(
			name = "smooth",
			argCount = 2
		) { args ->
			mouseSmootherY.getNewDeltaValue(
				args[0].toDouble(),
				args[1].toDouble()
			).toFloat()
		}
		val deltaY = Expressions.evaluate(
			expression,
			constants,
			functions
		)?.toDouble() ?: vanillaDeltaY

		return Vector2d(deltaX, deltaY)
	}

	@JvmStatic
	fun stepZoomDivisor(increase: Boolean) {
		if (!isZooming) return

		val newZoomDivisor = targetZoomDivisor +
			if (increase) values.scrollStep
			else -values.scrollStep

		targetZoomDivisor = newZoomDivisor.coerceIn(values.minimumZoomDivisor, values.maximumZoomDivisor)
	}

	@JvmStatic
	fun calculateZoomFov(vanillaFov: Float): Float {
		return if (zoomFovMultiplier >= 0.99f) vanillaFov
		else vanillaFov * zoomFovMultiplier
	}

	@JvmStatic
	fun extractZoomOverlay(
		context: GuiGraphicsExtractor,
		gui: Overlay
	) = when (values.overlay) {
		ZoomOverlay.VIGNETTE if zoomFovMultiplier < 0.99f ->
			gui.invokeExtractTextureOverlay(context, ZOOM_OVERLAY, overlayAlpha)

		// spyglass overlay temporarily handled in hud mixin, see comment there
		/*
		ZoomOverlay.SPYGLASS if isZooming -> {
			// spyglass ignores alpha and instead has a scaling effect
			// this is jank, but the vanilla spyglass lerps from 0.5 to 1.125
			val scale = Mth.clamp(
				(1f / (values.targetZoomDivisor * zoomFovMultiplier)) + 0.125f,
				0.5f,
				1.125f
			)
			gui.invokeExtractSpyglassOverlay(context, scale)
		}
		 */
		else -> {}
	}
}