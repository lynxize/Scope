package dev.lynxize.fabrizoom.config

/**
 * Presets of [ConfigurableValues]
 */
enum class Presets(
	val translationKey: String,
	val values: ConfigurableValues?
) {
	DEFAULT(
		"presets.fabrizoom.default",
		ConfigurableValues(
			30,
			false,
			4.0,
			4f,
			3f,
			20f,
			true,
			0.125f,
			0.25f,
			0.4f,
			1f,
			true,
			ZoomOverlay.NONE,
			ZoomTransition.LINEAR
		)
	),
	CINEMATIC(
		"presets.fabrizoom.cinematic",
		ConfigurableValues(
			30,
			true,
			4.0,
			4f,
			3f,
			20f,
			true,
			0.125f,
			0.25f,
			0.4f,
			1f,
			false,
			ZoomOverlay.VIGNETTE,
			ZoomTransition.SMOOTH
		)
	),
	QUICK_TOGGLE(
		"presets.fabrizoom.quicktoggle",
		ConfigurableValues(
			30,
			false,
			4.0,
			4f,
			3f,
			20f,
			false,
			0.125f,
			0.25f,
			0.4f,
			1f,
			true,
			ZoomOverlay.NONE,
			ZoomTransition.NONE
		)
	),
	OPTIFINE(
		"presets.fabrizoom.optifine",
		ConfigurableValues(
			30,
			true,
			1.5,
			5f,
			3f,
			20f,
			false,
			0.125f,
			0.25f,
			0.4f,
			1f,
			false,
			ZoomOverlay.NONE,
			ZoomTransition.NONE
		)
	),
	CUSTOM(
		"presets.fabrizoom.custom",
		null
	);

	fun next(): Presets { // used for toggle button in gui
		return try {
			entries[this.ordinal + 1]
		} catch (e: IndexOutOfBoundsException) {
			entries.first()
		}
	}
}