package dev.lynxize.scopemod.config

import dev.lynxize.scopemod.ZoomMouseMode
import dev.lynxize.scopemod.ZoomOverlay
import dev.lynxize.scopemod.ZoomTransition
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.Serializable

typealias ConfigurableValues = ConfigurableValuesV4

@Serializable
data class ConfigurableValuesV4(
	var targetZoomDivisor: Float = 4f,
	var minimumZoomDivisor: Float = 3f,
	var maximumZoomDivisor: Float = 20f,

	var playSoundOnZoom: Boolean = false,
	var zoomHud: Boolean = true,
	var scrollToZoom: Boolean = true,
	var scrollMultiplier: Float = 1f,

	var linearStep: Float = 0.3f,
	var smoothMultiplier: Float = 0.7f,
	var mouseSensitivity: Float = 0.4f,
	var cinematicMouseMultiplier: Float = 5f,

	var mouseMode: ZoomMouseMode = ZoomMouseMode.SENSITIVITY,
	var overlay: ZoomOverlay = ZoomOverlay.NONE,
	var transition: ZoomTransition = ZoomTransition.SMOOTH,

	var customZoomMultiplierExpression: String = "approach(current,target,linear_step*time_delta)",
	var customOverlayAlphaExpression: String = "if(zooming,target,0)",
	var customMouseModeExpression: String = "mouse_delta*vanilla_sensitivity*sensitivity",

	var enableDebug: Boolean = false
) : ConfigVersion {
	@EncodeDefault
	override val CONFIG_VERSION: Int = 4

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
) : ConfigVersion {
	@EncodeDefault
	override val CONFIG_VERSION: Int = 3

	override fun migrateForward() = ConfigurableValuesV4(
		mouseSensitivity = mouseSensitivity.toFloat(),
		cinematicMouseMultiplier = cinematicCameraMultiplier.toFloat(),
		targetZoomDivisor = zoomDivisor,
		minimumZoomDivisor = minimumZoomDivisor,
		maximumZoomDivisor = maximumZoomDivisor,
		playSoundOnZoom = zoomSound,
		smoothMultiplier = smoothMultiplier,
		scrollMultiplier = scrollStep,
		scrollToZoom = zoomScroll,
		overlay = zoomOverlay,
		transition = transition,
		mouseMode = if (cinematicCameraEnabled) ZoomMouseMode.CINEMATIC else ZoomMouseMode.SENSITIVITY,
	)

}