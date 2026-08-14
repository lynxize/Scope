package dev.lynxize.fabrizoom.config

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.Serializable

typealias ConfigurableValues = ConfigurableValuesV4

@Serializable
data class ConfigurableValuesV4(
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
		zoomDivisor = zoomDivisor,
		minimumZoomDivisor = minimumZoomDivisor,
		maximumZoomDivisor = maximumZoomDivisor,
		zoomSound = zoomSound,
		minimumLinearStep = minimumLinearStep,
		maximumLinearStep = maximumLinearStep,
		smoothMultiplier = smoothMultiplier,
		scrollStep = scrollStep,
		zoomScroll = zoomScroll,
		zoomOverlay = zoomOverlay,
		transition = transition
	)

}