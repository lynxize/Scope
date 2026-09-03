package dev.lynxize.scopemod

@Suppress("Unused")
enum class ZoomTransition(
	val translationKey: String,
	val expression: String?
) {
	CUSTOM(
		"transition.scope.custom",
		null
	),
	LINEAR(
		"transition.scope.linear",
		"start+(target-start)*time_progress"
	),
	SMOOTH(
		"transition.scope.smooth",
		"start+(target-start)*(1-2^(-10*time_progress))"
	),
	CUBIC(
		"transition.scope.cubic",
		"start+(target-start)*if(time_progress-0.5,1-((-2*time_progress+2)^3)/2,4*time_progress^3)",
	),
	SINE(
		"transition.scope.sine",
		"start+(target-start)*(1-cos(pi*time_progress))*0.5"
	),
	INSTANT(
		"transition.scope.instant",
		"target"
	);
}