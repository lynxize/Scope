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
	SENSITIVITY(
		"mousemode.scope.sensitivity",
		"mouse_delta*vanilla_sensitivity*sensitivity"
	),
	CINEMATIC(
		"mousemode.scope.cinematic",
		"smooth(mouse_delta*vanilla_sensitivity*sensitivity,time_delta*cinematic_multiplier)"
	),
}