package dev.lynxize.scopemod

import dev.lynxize.scopemod.config.ConfigurableValues

enum class Presets(
	val translationKey: String,
	val values: ConfigurableValues?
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
			transition = ZoomTransition.SMOOTH,
			playSoundOnZoom = true
		)
	),
	QUICK_TOGGLE(
		"preset.scope.quicktoggle",
		ConfigurableValues(
			mouseMode = ZoomMouseMode.SENSITIVITY,
			overlay = ZoomOverlay.NONE,
			transition = ZoomTransition.INSTANT,
		)
	),
	CUSTOM(
		"preset.scope.custom",
		null
	);

	fun next(): Presets { // used for toggle button in gui
		return try {
			entries[this.ordinal + 1]
		} catch (_: IndexOutOfBoundsException) {
			entries.first()
		}
	}
}