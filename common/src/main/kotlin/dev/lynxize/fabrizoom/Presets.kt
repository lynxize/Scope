package dev.lynxize.fabrizoom

import dev.lynxize.fabrizoom.config.ConfigurableValues

enum class Presets(
	val translationKey: String,
	val values: ConfigurableValues?
) {
	DEFAULT(
		"presets.fabrizoom.default",
		ConfigurableValues(
			4f,
			2f,
			20f,
			false,
			true,
			0.2f,
			0.2f,
			3f,
			30f,
			1f,
			ZoomMouseMode.SENSITIVITY,
			ZoomOverlay.NONE,
			ZoomTransition.LINEAR,
		)
	),
	CINEMATIC(
		"presets.fabrizoom.cinematic",
		ConfigurableValues(
			4f,
			2f,
			20f,
			false,
			true,
			0.2f,
			0.2f,
			3f,
			30f,
			1f,
			ZoomMouseMode.CINEMATIC,
			ZoomOverlay.VIGNETTE,
			ZoomTransition.SMOOTH,
		)
	),
	QUICK_TOGGLE(
		"presets.fabrizoom.quicktoggle",
		ConfigurableValues(
			4f,
			2f,
			20f,
			false,
			true,
			0.2f,
			0.2f,
			3f,
			30f,
			1f,
			ZoomMouseMode.SENSITIVITY,
			ZoomOverlay.NONE,
			ZoomTransition.NONE,
		)
	),
	CUSTOM(
		"presets.fabrizoom.custom",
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