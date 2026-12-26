package dev.lynxize.scopemod

import dev.lynxize.scopemod.config.ConfigurableValues

enum class Presets(
	val translationKey: String,
	val values: ConfigurableValues
) {
	DEFAULT(
		"preset.scope.default",
		ConfigurableValues()
	),
	CINEMATIC(
		"preset.scope.cinematic",
		ConfigurableValues(
			mouseMode = ZoomMouseMode.CINEMATIC,
			overlay = ZoomOverlay.VIGNETTE,
			playSoundOnZoom = true
		)
	),
	QUICK_TOGGLE(
		"preset.scope.quicktoggle",
		ConfigurableValues(
			mouseMode = ZoomMouseMode.BASIC,
			overlay = ZoomOverlay.NONE,
			inTransition = ZoomTransition.INSTANT,
			outTransition = ZoomTransition.INSTANT
		)
	),
	OPTIFINE(
		// honestly optifine's zoom is kinda gross
		// not sure why anyone would actually want this
		"preset.scope.optifine",
		ConfigurableValues(
			mouseMode = ZoomMouseMode.CINEMATIC,
			inTransition = ZoomTransition.INSTANT,
			outTransition = ZoomTransition.INSTANT,
			scrollToZoom = false,
			targetZoomDivisor = 4.5f,
			cinematicMouseMultiplier = 3f
		)
	);

	fun next(): Presets { // used for toggle button in gui
		return try {
			entries[this.ordinal + 1]
		} catch (_: IndexOutOfBoundsException) {
			entries.first()
		}
	}
}