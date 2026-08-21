package dev.lynxize.scopemod

enum class ZoomTransition(
	val translationKey: String
) {
	LINEAR("transition.scope.linear"),
	SMOOTH("transition.scope.smooth"),
	CUSTOM("transition.scope.custom"),
	INSTANT("transition.scope.instant");
}