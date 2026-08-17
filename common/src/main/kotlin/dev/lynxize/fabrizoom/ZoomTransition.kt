package dev.lynxize.fabrizoom

enum class ZoomTransition(
	val translationKey: String
) {
	LINEAR("transition.fabrizoom.linear"),
	SMOOTH("transition.fabrizoom.smooth"),
	CUSTOM("transition.fabrizoom.custom"),
	INSTANT("transition.fabrizoom.instant");
}