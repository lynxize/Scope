package dev.lynxize.fabrizoom.config

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.Serializable

typealias ConfigurableValues = ConfigurableValuesV4

@Serializable
data class ConfigurableValuesV4(
	var mouseSensitivity: Int = 30,
	var cinematicCameraEnabled: Boolean = false,
	var cinematicCameraMultiplier: Double = 4.0,
	var targetZoomDivisor: Float = 4f,
	var minimumZoomDivisor: Float = 3f,
	var maximumZoomDivisor: Float = 20f,
	var playSoundOnZoom: Boolean = true,
	var linearStep: Float = 0.2f,
	var smoothMultiplier: Float = 0.4f,
	var scrollStep: Float = 1f,
	var scrollToZoom: Boolean = true,
	var overlay: ZoomOverlay = ZoomOverlay.NONE,
	var transition: ZoomTransition = ZoomTransition.LINEAR,
	var zoomMultiplierExpression: String = "current+(target-current)*smoothMultiplier*delta",
	var overlayAlphaExpression: String = "if(zooming,1,0)"
) : ConfigVersion {
	@EncodeDefault
	override val CONFIG_VERSION: Int = 4

}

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
	var zoomOverlay: ZoomOverlay = ZoomOverlay.NONE,
	var transition: ZoomTransition = ZoomTransition.LINEAR
) : ConfigVersion {
	@EncodeDefault
	override val CONFIG_VERSION: Int = 3

	override fun migrateForward() = ConfigurableValuesV4(
		mouseSensitivity = mouseSensitivity,
		cinematicCameraEnabled = cinematicCameraEnabled,
		cinematicCameraMultiplier = cinematicCameraMultiplier,
		targetZoomDivisor = zoomDivisor,
		minimumZoomDivisor = minimumZoomDivisor,
		maximumZoomDivisor = maximumZoomDivisor,
		playSoundOnZoom = zoomSound,
		smoothMultiplier = smoothMultiplier,
		scrollStep = scrollStep,
		scrollToZoom = zoomScroll,
		overlay = zoomOverlay,
		transition = transition
	)

}