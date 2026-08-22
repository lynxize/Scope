package dev.lynxize.scopemod

import dev.lynxize.scopemod.ScopeMod.ZOOM_OVERLAY
import dev.lynxize.scopemod.ScopeMod.logger
import dev.lynxize.scopemod.config.ConfigHandler.values
import dev.lynxize.scopemod.expression.Expressions
import dev.lynxize.scopemod.expression.Function
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.SmoothDouble
import org.joml.Vector2d
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

object ZoomLogic {
	@JvmStatic
	var isZooming = false

	// rather than fight with Minecraft's deltaTicks, it's easier just to track delta ourselves
	private var zoomStateChangeTime: TimeMark = TimeSource.Monotonic.markNow()
	private var lastUpdateTime: TimeMark = TimeSource.Monotonic.markNow()

	private var targetZoomDivisor = values.targetZoomDivisor

	private var zoomFovMultiplier = 1.0f
	private var overlayAlpha = 0f

	private var mouseSmootherX = SmoothDouble()
	private var mouseSmootherY = SmoothDouble()

	fun update() {
		// sorry to anyone under 30fps
		val delta = lastUpdateTime.elapsedNow().coerceAtMost(32.milliseconds)
		lastUpdateTime = TimeSource.Monotonic.markNow()

		updateZoomState(delta)
		if (isZooming || zoomFovMultiplier < 0.99f) {
			updateZoomMultiplier(delta)
			updateOverlayAlpha(delta)
		}

		if (!isZooming) {
			this.mouseSmootherX.reset()
			this.mouseSmootherY.reset()
		}
	}

	fun updateZoomState(delta: Duration) {
		if (isZooming) {
			// dividing by 50 behaves better with scrollMultiplier
			if (Keybinds.decreaseZoom.isDown) stepZoomDivisor(-delta.milliseconds / 50)
			if (Keybinds.increaseZoom.isDown) stepZoomDivisor(-delta.milliseconds / 50)
			if (Keybinds.resetZoom.isDown || !Keybinds.zoom.isDown)
				targetZoomDivisor = values.targetZoomDivisor
		}

		if (values.playSoundOnZoom) {
			val client = Minecraft.getInstance()

			if (!isZooming && Keybinds.zoom.isDown)
				client.player?.playSound(SoundEvents.SPYGLASS_USE, 1f, 1f)

			if (isZooming && !Keybinds.zoom.isDown)
				client.player?.playSound(SoundEvents.SPYGLASS_STOP_USING, 1f, 1f)
		}

		val isNowZooming = Keybinds.zoom.isDown
		if (isZooming != isNowZooming) {
			isZooming = isNowZooming
			zoomStateChangeTime = TimeSource.Monotonic.markNow()
		}
	}

	fun updateZoomMultiplier(delta: Duration) {
		val previousZoomFovMultiplier = zoomFovMultiplier
		val targetZoomMultiplier = if (isZooming) 1f / targetZoomDivisor else 1f

		val constants = mapOf(
			"zooming" to if (isZooming) 1f else -1f,
			"previous" to previousZoomFovMultiplier,
			"current" to zoomFovMultiplier,
			"target" to targetZoomMultiplier,
			"linear_step" to values.linearStep,
			"smooth_multiplier" to values.smoothMultiplier,
			"time" to zoomStateChangeTime.elapsedNow().milliseconds,
			"time_delta" to delta.milliseconds
		)

		val zoomMultiplierExpression = when (values.transition) {
			ZoomTransition.INSTANT -> "target"
			ZoomTransition.LINEAR -> "approach(current,target,linear_step*time_delta/100)"
			ZoomTransition.SMOOTH -> "current+(target-current)*smooth_multiplier*time_delta/100"
			ZoomTransition.CUSTOM -> values.customZoomMultiplierExpression
		}

		zoomFovMultiplier = Expressions.evaluate(
			zoomMultiplierExpression,
			constants
		) ?: previousZoomFovMultiplier
	}

	fun updateOverlayAlpha(delta: Duration) {
		val previousOverlayAlpha = overlayAlpha
		val targetOverlayAlpha = if (isZooming) 0.2f else 0f

		val constants = mapOf(
			"zooming" to if (isZooming) 1f else -1f,
			"previous" to previousOverlayAlpha,
			"current" to overlayAlpha,
			"target" to targetOverlayAlpha,
			"linear_step" to values.linearStep,
			"smooth_multiplier" to values.smoothMultiplier,
			"target_zoom_multiplier" to if (isZooming) 1f / targetZoomDivisor else 1f,
			"time" to zoomStateChangeTime.elapsedNow().milliseconds,
			"time_delta" to delta.milliseconds
		)

		val overlayAlphaExpression = when (values.transition) {
			ZoomTransition.INSTANT -> "target"
			ZoomTransition.LINEAR -> "approach(current,target,linear_step*time_delta/100)"
			ZoomTransition.SMOOTH -> "current+(target-current)*smooth_multiplier*time_delta/100"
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
			"smooth" to Function(
				name = "smooth",
				argCount = 2
			) { args ->
				mouseSmootherX.getNewDeltaValue(
					args[0].toDouble(),
					args[1].toDouble()
				).toFloat()
			}
		)

		val expression = when (values.mouseMode) {
			ZoomMouseMode.SENSITIVITY -> "mouse_delta*vanilla_sensitivity*sensitivity"
			ZoomMouseMode.CINEMATIC -> "smooth(mouse_delta*vanilla_sensitivity*sensitivity,time_delta*cinematic_multiplier)"
			ZoomMouseMode.CUSTOM -> values.customMouseModeExpression
		}

		val deltaX = Expressions.evaluate(
			expression,
			constants,
			functions
		)?.toDouble() ?: vanillaDeltaX

		// swap out x for y
		constants["mouse_delta"] = vanillaDeltaY.toFloat()
		functions["smooth"] = Function(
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
	fun stepZoomDivisor(delta: Float) {
		if (!isZooming) return

		val newZoomDivisor = targetZoomDivisor + delta * values.scrollMultiplier
		targetZoomDivisor = newZoomDivisor.coerceIn(values.minimumZoomDivisor, values.maximumZoomDivisor)
	}

	@JvmStatic
	fun calculateZoomFov(vanillaFov: Float): Float {
		return if (zoomFovMultiplier >= 0.99f) vanillaFov
		else vanillaFov * zoomFovMultiplier
	}

	@JvmStatic
	fun calculateHudFov(vanillaFov: Float): Float {
		return if (zoomFovMultiplier >= 0.99f || !values.zoomHud) vanillaFov
		else vanillaFov * zoomFovMultiplier
	}

	@JvmStatic
	fun extractZoomOverlay(
		graphics: GuiGraphicsExtractor,
		overlayExtractor: OverlayExtractor
	) = when (values.overlay) {
		ZoomOverlay.VIGNETTE if zoomFovMultiplier < 0.99f ->
			overlayExtractor.invokeExtractTextureOverlay(graphics, ZOOM_OVERLAY, overlayAlpha)

		// spyglass overlay temporarily handled in hud mixin, see comment there
		/*
		ZoomOverlay.SPYGLASS if isZooming -> {
			// spyglass ignores alpha and instead has a scaling effect
			// this is jank, but the vanilla spyglass lerps from 0.5 to 1.125
			val scale = Mth.clamp((1f / (values.targetZoomDivisor * zoomFovMultiplier)) + 0.125f, 0.5f, 1.125f)
			overlayExtractor.invokeExtractSpyglassOverlay(context, scale)
		}
		 */
		else -> {}
	}

	private val Duration.milliseconds get() = this.inWholeNanoseconds / 1_000_000f
}