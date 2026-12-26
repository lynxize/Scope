@file:Suppress("unused")

package dev.lynxize.scopemod.config

import dev.lynxize.scopemod.ZoomKeyMode
import dev.lynxize.scopemod.ZoomMouseMode
import dev.lynxize.scopemod.ZoomOverlay
import dev.lynxize.scopemod.ZoomTransition
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.Serializable

typealias ConfigurableValues = ConfigurableValuesV5

@Serializable
data class ConfigurableValuesV5(
	var targetZoomDivisor: Float = 4f,
	var minimumZoomDivisor: Float = 3f,
	var maximumZoomDivisor: Float = 20f,

	var playSoundOnZoom: Boolean = false,
	var zoomHud: Boolean = true,
	var scrollToZoom: Boolean = true,
	var scrollMultiplier: Float = 1f,

	var mouseSensitivity: Float = 1f,
	var cinematicMouseMultiplier: Float = 5f,

	var keyMode: ZoomKeyMode = ZoomKeyMode.HOLD,
	var mouseMode: ZoomMouseMode = ZoomMouseMode.BASIC,
	var overlay: ZoomOverlay = ZoomOverlay.NONE,

	var inTransition: ZoomTransition = ZoomTransition.SMOOTH,
	var outTransition: ZoomTransition = ZoomTransition.SMOOTH,
	var inTransitionTime: Float = 0.4f,
	var outTransitionTime: Float = 0.4f,

	var customZoomMultiplierExpression: String = ZoomTransition.SMOOTH.expression!!,
	var customOverlayAlphaExpression: String = ZoomTransition.LINEAR.expression!!,
	var customMouseModeExpression: String = ZoomMouseMode.BASIC.expression!!,

	var enableDebug: Boolean = false
) : VersionedConfig {
	@EncodeDefault
	override val CONFIG_VERSION: Int = 5

}

@Serializable
data class ConfigurableValuesV4(
	var targetZoomDivisor: Float = 4f,
	var minimumZoomDivisor: Float = 3f,
	var maximumZoomDivisor: Float = 20f,

	var playSoundOnZoom: Boolean = false,
	var zoomHud: Boolean = true,
	var scrollToZoom: Boolean = true,
	var scrollMultiplier: Float = 1f,

	var transitionTime: Float = 0.4f,
	var mouseSensitivity: Float = 1f,
	var cinematicMouseMultiplier: Float = 5f,

	var mouseMode: ZoomMouseMode = ZoomMouseMode.BASIC,
	var overlay: ZoomOverlay = ZoomOverlay.NONE,
	var transition: ZoomTransition = ZoomTransition.SMOOTH,

	var customZoomMultiplierExpression: String = ZoomTransition.SMOOTH.expression!!,
	var customOverlayAlphaExpression: String = ZoomTransition.LINEAR.expression!!,
	var customMouseModeExpression: String = ZoomMouseMode.BASIC.expression!!,

	var enableDebug: Boolean = false
) : VersionedConfig {
	@EncodeDefault
	override val CONFIG_VERSION: Int = 4

	override fun migrateForward() = ConfigurableValuesV5(
		targetZoomDivisor = targetZoomDivisor,
		minimumZoomDivisor = minimumZoomDivisor,
		maximumZoomDivisor = maximumZoomDivisor,
		playSoundOnZoom = playSoundOnZoom,
		zoomHud = zoomHud,
		scrollToZoom = scrollToZoom,
		scrollMultiplier = scrollMultiplier,
		inTransitionTime = transitionTime,
		outTransitionTime = transitionTime,
		mouseSensitivity = mouseSensitivity,
		cinematicMouseMultiplier = cinematicMouseMultiplier,
		keyMode = ZoomKeyMode.HOLD,
		mouseMode = mouseMode,
		overlay = overlay,
		inTransition = transition,
		outTransition = transition,
		customZoomMultiplierExpression = customZoomMultiplierExpression,
		customOverlayAlphaExpression = customOverlayAlphaExpression,
		customMouseModeExpression = customMouseModeExpression,
	)

}

// pre 3.0 versions, likely nobody is actually migrating those old configs
// because there was a fairly large minecraft version/time gap there, so this somewhat
// low-effort
@Serializable
data class ConfigurableValuesV3(
	var mouseSensitivity: Int = 30,
	var cinematicCameraEnabled: Boolean = false,
	var cinematicCameraMultiplier: Double = 4.0,
	var zoomDivisor: Float = 4f,
	var minimumZoomDivisor: Float = 3f,
	var maximumZoomDivisor: Float = 20f,
	var zoomSound: Boolean = true,
	var minimumLinearStep: Float = 0.125f,
	var maximumLinearStep: Float = 0.25f,
	var smoothMultiplier: Float = 0.4f,
	var scrollStep: Float = 1f,
	var zoomScroll: Boolean = true,
	// these might not work because some enum entries were renamed
	// (tbh I don't really care)
	var zoomOverlay: ZoomOverlay = ZoomOverlay.NONE,
	var transition: ZoomTransition = ZoomTransition.LINEAR
) : VersionedConfig {
	@EncodeDefault
	override val CONFIG_VERSION: Int = 3

	override fun migrateForward() = ConfigurableValuesV4(
		mouseSensitivity = mouseSensitivity.toFloat(),
		cinematicMouseMultiplier = cinematicCameraMultiplier.toFloat(),
		targetZoomDivisor = zoomDivisor,
		minimumZoomDivisor = minimumZoomDivisor,
		maximumZoomDivisor = maximumZoomDivisor,
		playSoundOnZoom = zoomSound,
		scrollMultiplier = scrollStep,
		scrollToZoom = zoomScroll,
		overlay = zoomOverlay,
		transition = transition,
		mouseMode = if (cinematicCameraEnabled) ZoomMouseMode.CINEMATIC else ZoomMouseMode.BASIC,
	)

}