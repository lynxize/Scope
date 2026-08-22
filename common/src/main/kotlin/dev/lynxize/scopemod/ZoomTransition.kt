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
		"lerp(time/transition_time,current,target)"
	),
	SMOOTH(
		"transition.scope.smooth",
		"current+(target-current)*(time/transition_time)"
	),
	SINE(
		"transition.scope.sine",
		"previous+(target-previous)*(1-cos(pi*time/transition_time))*0.5"
	),
	INSTANT(
		"transition.scope.instant",
		"target"
	);
}