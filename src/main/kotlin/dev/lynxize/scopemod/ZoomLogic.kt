package dev.lynxize.scopemod

import com.google.common.collect.Comparators.min
import dev.lynxize.scopemod.config.ConfigHandler.values
import dev.lynxize.scopemod.expression.Expression
import dev.lynxize.scopemod.expression.Expressions
import dev.lynxize.scopemod.expression.Function
import net.minecraft.client.Minecraft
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

	@JvmStatic
	val reachedTargetMultiplier get() = abs(targetZoomFovMultiplier - zoomFovMultiplier) < 0.005

	@JvmStatic
	var textureOverlayAlpha = 0f
		private set

	private var mouseSmootherX = SmoothDouble()
	private var mouseSmootherY = SmoothDouble()

	private var zoomKeyWasDown = false

	val transition: ZoomTransition get() = if (startingZoomFovMultiplier > targetZoomFovMultiplier)
		values.inTransition else values.outTransition

	val transitionTime get() = (if (startingZoomFovMultiplier > targetZoomFovMultiplier)
		values.inTransitionTime else values.outTransitionTime) * 1000

	private val zoomExpression = Expression()
	private val alphaExpression = Expression()
	private val mouseExpression = Expression()

	init {
		zoomExpression.addDefaults()
		alphaExpression.addDefaults()
		mouseExpression.addDefaults()
	}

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

		val stateChanged = (values.keyMode == ZoomKeyMode.HOLD && isZooming != Keybinds.zoom.isDown) ||
			// can't use consumeClick alone because holding down the key counts as repeated clicking
			(values.keyMode == ZoomKeyMode.TOGGLE && Keybinds.zoom.consumeClick() && !zoomKeyWasDown)

		zoomKeyWasDown = Keybinds.zoom.isDown

		if (stateChanged) {
			isZooming = !isZooming
			zoomStateChangeTime = TimeSource.Monotonic.markNow()
			startingZoomFovMultiplier = zoomFovMultiplier
			targetZoomFovMultiplier = if (isZooming) 1f / values.targetZoomDivisor else 1f

			if (values.playSoundOnZoom) Minecraft.getInstance().player?.playSound(
				if (isZooming) SoundEvents.SPYGLASS_USE else SoundEvents.SPYGLASS_STOP_USING,
				1f, 1f
			)
		}
	}

	private fun updateZoomMultiplier(delta: Duration) {
		val previousZoomFovMultiplier = zoomFovMultiplier

		val elapsedTime = zoomStateChangeTime.elapsedNow().milliseconds
		zoomExpression.apply {
			setInput("zooming", if (isZooming) 1f else -1f)
			setInput("start", startingZoomFovMultiplier)
			setInput("current", zoomFovMultiplier)
			setInput("target", targetZoomFovMultiplier)
			setInput("frame_delta", delta.milliseconds)
			setInput("time", elapsedTime)
			setInput("transition_time", transitionTime)
			// common enough it's worth precaculating
			setInput("time_progress", min(elapsedTime / transitionTime, 1f))

			zoomExpression.setSource(transition.expression ?: values.customZoomMultiplierExpression)
		}
		val newZoomFovMultiplier = zoomExpression.eval() ?: previousZoomFovMultiplier

		// sanity clamp
		zoomFovMultiplier =
			if (newZoomFovMultiplier.isNaN()) previousZoomFovMultiplier
			else newZoomFovMultiplier.coerceIn(0f, 100f)
	}

	private fun updateOverlayAlpha(delta: Duration) {
		val maxAlpha = 0.2f
		val previousOverlayAlpha = textureOverlayAlpha
		val targetOverlayAlpha = if (isZooming) maxAlpha else 0f

		// since this isn't actually stored, approximate it
		val startOverlayAlpha =
			// prevent changing the zoom target while zooming from resetting alpha
			if (isZooming) (if (1 / startingZoomFovMultiplier > 2) maxAlpha else 0f)
			else maxAlpha

		val elapsedTime = zoomStateChangeTime.elapsedNow().milliseconds

		alphaExpression.apply {
			setInput("zooming", if (isZooming) 1f else -1f)
			setInput("current", textureOverlayAlpha)
			setInput("target", targetOverlayAlpha)
			setInput("start", startOverlayAlpha)
			setInput("target_zoom", targetZoomFovMultiplier)
			setInput("frame_delta", delta.milliseconds)
			setInput("time", elapsedTime)
			setInput("transition_time", transitionTime)
			setInput("time_progress", min(elapsedTime / transitionTime, 1f))

			setSource(
				transition.expression ?: values.customOverlayAlphaExpression,
			)
		}

		val newOverlayAlpha = alphaExpression.eval() ?: previousOverlayAlpha

		textureOverlayAlpha =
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
		mouseExpression.setInput("mouse_delta", vanillaDeltaX.toFloat())
		mouseExpression.setInput("time_delta", mouseUpdateTimeDelta.toFloat())
		mouseExpression.setInput("vanilla_sensitivity", cursorSensitivity.toFloat())
		mouseExpression.setInput("sensitivity", values.mouseSensitivity)
		mouseExpression.setInput("cinematic_multiplier", values.cinematicMouseMultiplier)
		mouseExpression.setInput("zoom_multiplier", zoomFovMultiplier)

		// the smoothers are a bit annoying because they have state and aren't really possible
		// to emulate through plain expressions, so we just expose it as a function
		mouseExpression.setFunction(Function("smooth", 2) { args ->
			mouseSmootherX.getNewDeltaValue(
				args[0].toDouble(),
				args[1].toDouble()
			).toFloat()
		})

		mouseExpression.setSource(values.mouseMode.expression ?: values.customMouseModeExpression)

		val deltaX = mouseExpression.eval()?.toDouble() ?: vanillaDeltaX

		// swap out x for y
		mouseExpression.setInput("mouse_delta", vanillaDeltaY.toFloat())
		mouseExpression.setFunction(Function("smooth", 2) { args ->
			mouseSmootherY.getNewDeltaValue(
				args[0].toDouble(),
				args[1].toDouble()
			).toFloat()
		})

		val deltaY = mouseExpression.eval()?.toDouble() ?: vanillaDeltaY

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
		zoomStateChangeTime = TimeSource.Monotonic.markNow() - transitionTime.toInt().milliseconds / 2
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

	private val Duration.milliseconds get() = this.inWholeNanoseconds / 1_000_000f
}