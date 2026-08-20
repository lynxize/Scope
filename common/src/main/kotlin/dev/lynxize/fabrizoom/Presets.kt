package dev.lynxize.fabrizoom

import dev.lynxize.fabrizoom.config.ConfigurableValues

enum class Presets(
	val translationKey: String,
	val values: ConfigurableValues?
) {
	DEFAULT(
		"preset.fabrizoom.default",
		ConfigurableValues()
	),
	CINEMATIC(
		"preset.fabrizoom.cinematic",
		ConfigurableValues(
			mouseMode = ZoomMouseMode.CINEMATIC,
			overlay = ZoomOverlay.VIGNETTE,
			transition = ZoomTransition.SMOOTH,
		)
	),
	QUICK_TOGGLE(
		"preset.fabrizoom.quicktoggle",
		ConfigurableValues(
			mouseMode = ZoomMouseMode.SENSITIVITY,
			overlay = ZoomOverlay.NONE,
			transition = ZoomTransition.INSTANT,
		)
	),
	CUSTOM(
		"preset.fabrizoom.custom",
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