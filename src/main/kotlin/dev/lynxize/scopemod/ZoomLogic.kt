package dev.lynxize.scopemod

import com.google.common.collect.Comparators.min
import dev.lynxize.scopemod.ScopeMod.ZOOM_OVERLAY
import dev.lynxize.scopemod.config.ConfigHandler.values
import dev.lynxize.scopemod.expression.Expressions
import dev.lynxize.scopemod.expression.Function
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.SmoothDouble
import org.joml.Vector2d
import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

object ZoomLogic {
	// whether the player is currently trying to zoom in
	// (this is false when zooming out)
	@JvmStatic
	var isZooming = false
		private set

	// rather than fight with Minecraft's deltaTicks, it's easier just to track delta ourselves
	private var zoomStateChangeTime: TimeMark = TimeSource.Monotonic.markNow()
	private var lastUpdateTime: TimeMark = TimeSource.Monotonic.markNow()

	private var targetZoomFovMultiplier = 1.0f
	private var startingZoomFovMultiplier = 1.0f
	private var zoomFovMultiplier = 1.0f

	private val reachedTargetMultiplier get() = abs(targetZoomFovMultiplier - zoomFovMultiplier) < 0.005

	private var overlayAlpha = 0f

	private var mouseSmootherX = SmoothDouble()
	private var mouseSmootherY = SmoothDouble()

	fun update() {
		// sorry to anyone under 30fps
		val delta = lastUpdateTime.elapsedNow().coerceAtMost(32.milliseconds)
		lastUpdateTime = TimeSource.Monotonic.markNow()

		updateZoomState(delta)

		// cutoff so we aren't constantly running expressions when not zooming
		if (isZooming || !reachedTargetMultiplier) {
			updateZoomMultiplier(delta)
			updateOverlayAlpha(delta)
		} else {
			this.mouseSmootherX.reset()
			this.mouseSmootherY.reset()
		}
	}

	private fun updateZoomState(delta: Duration) {
		if (isZooming) {
			// dividing by 50 behaves better with scrollMultiplier
			if (Keybinds.decreaseZoom.isDown) stepZoomDivisor(-delta.milliseconds / 50)
			if (Keybinds.increaseZoom.isDown) stepZoomDivisor(delta.milliseconds / 50)
			if (Keybinds.resetZoom.isDown || !Keybinds.zoom.isDown)
				targetZoomFovMultiplier = 1f / values.targetZoomDivisor
		}

		if (values.playSoundOnZoom) {
			val client = Minecraft.getInstance()

			if (!isZooming && Keybinds.zoom.isDown)
				client.player?.playSound(SoundEvents.SPYGLASS_USE, 1f, 1f)

			if (isZooming && !Keybinds.zoom.isDown)
				client.player?.playSound(SoundEvents.SPYGLASS_STOP_USING, 1f, 1f)
		}

		if (isZooming != Keybinds.zoom.isDown) {
			isZooming = Keybinds.zoom.isDown
			zoomStateChangeTime = TimeSource.Monotonic.markNow()
			startingZoomFovMultiplier = zoomFovMultiplier
			targetZoomFovMultiplier = if (isZooming) 1f / values.targetZoomDivisor else 1f
		}
	}

	private fun updateZoomMultiplier(delta: Duration) {
		val previousZoomFovMultiplier = zoomFovMultiplier

		val transitionTime = values.transitionTime * 1000
		val elapsedTime = zoomStateChangeTime.elapsedNow().milliseconds
		val constants = mapOf(
			"zooming" to if (isZooming) 1f else -1f,
			"start" to startingZoomFovMultiplier,
			"current" to zoomFovMultiplier,
			"target" to targetZoomFovMultiplier,
			"frame_delta" to delta.milliseconds,
			"time" to elapsedTime,
			"transition_time" to transitionTime,
			// common enough it's worth precaculating
			"time_progress" to min(elapsedTime / transitionTime, 1f),
		)

		val newZoomFovMultiplier = Expressions.evaluate(
			values.transition.expression ?: values.customZoomMultiplierExpression,
			constants
		) ?: previousZoomFovMultiplier

		// sanity clamp
		zoomFovMultiplier =
			if (newZoomFovMultiplier.isNaN()) previousZoomFovMultiplier
			else newZoomFovMultiplier.coerceIn(0f, 100f)
	}

	private fun updateOverlayAlpha(delta: Duration) {
		val maxAlpha = 0.2f
		val previousOverlayAlpha = overlayAlpha
		val targetOverlayAlpha = if (isZooming) maxAlpha else 0f

		// since this isn't actually stored, approximate it
		val startOverlayAlpha =
			// prevent changing the zoom target while zooming from resetting alpha
			if (isZooming) (if (1 / startingZoomFovMultiplier > 2) maxAlpha else 0f)
			else maxAlpha

		val transitionTime = values.transitionTime * 1000
		val elapsedTime = zoomStateChangeTime.elapsedNow().milliseconds
		val constants = mapOf(
			"zooming" to if (isZooming) 1f else -1f,
			"current" to overlayAlpha,
			"target" to targetOverlayAlpha,
			"start" to startOverlayAlpha,
			"target_zoom" to targetZoomFovMultiplier,
			"frame_delta" to delta.milliseconds,
			"time" to elapsedTime,
			"transition_time" to transitionTime,
			"time_progress" to min(elapsedTime / transitionTime, 1f),
		)

		val newOverlayAlpha = Expressions.evaluate(
			values.transition.expression ?: values.customOverlayAlphaExpression,
			constants
		) ?: previousOverlayAlpha

		overlayAlpha =
			if (newOverlayAlpha.isNaN()) previousOverlayAlpha
			else newOverlayAlpha.coerceIn(0f, 1f)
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
			"zoom_multiplier" to zoomFovMultiplier,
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

		val deltaX = Expressions.evaluate(
			values.mouseMode.expression ?: values.customMouseModeExpression,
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
			values.mouseMode.expression ?: values.customMouseModeExpression,
			constants,
			functions
		)?.toDouble() ?: vanillaDeltaY

		return Vector2d(deltaX, deltaY)
	}

	@JvmStatic
	fun stepZoomDivisor(delta: Float) {
		if (!isZooming) return

		val newZoomDivisor = (1f / targetZoomFovMultiplier) + delta * values.scrollMultiplier
		targetZoomFovMultiplier = 1f / newZoomDivisor.coerceIn(values.minimumZoomDivisor, values.maximumZoomDivisor)

		// if we don't reset the start time, some expressions do *weird* things
		// pretending we're halfway done makes transitions that start slow actually function
		// so that holding the increase/decrease keys actually works
		// todo: this is jank, do better
		zoomStateChangeTime = TimeSource.Monotonic.markNow() - (values.transitionTime * 1000).toInt().milliseconds / 2
		startingZoomFovMultiplier = zoomFovMultiplier
	}

	@JvmStatic
	fun calculateZoomFov(vanillaFov: Float): Float {
		return if (!isZooming && reachedTargetMultiplier) vanillaFov
		else vanillaFov * zoomFovMultiplier
	}

	@JvmStatic
	fun calculateHudFov(vanillaFov: Float): Float {
		return if (!values.zoomHud || (!isZooming && reachedTargetMultiplier)) vanillaFov
		else vanillaFov * zoomFovMultiplier
	}

	@JvmStatic
	fun extractZoomOverlay(
		graphics: GuiGraphicsExtractor,
		overlayExtractor: OverlayExtractor
	) = when (values.overlay) {
		ZoomOverlay.VIGNETTE if (isZooming || !reachedTargetMultiplier) ->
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