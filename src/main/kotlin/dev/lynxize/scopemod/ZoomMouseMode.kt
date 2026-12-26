package dev.lynxize.scopemod

@Suppress("Unused")
enum class ZoomMouseMode(
	val translationKey: String,
	val expression: String?
) {
	CUSTOM(
		"mousemode.scope.custom",
		null
	),
	BASIC(
		"mousemode.scope.basic",
		"mouse_delta*sensitivity*zoom_multiplier"
	),
	NONE(
		"mousemode.scope.none",
		"mouse_delta"
	),
	CINEMATIC(
		"mousemode.scope.cinematic",
		"smooth(mouse_delta*sensitivity*zoom_multiplier,time_delta*cinematic_multiplier)"
	),
}