package dev.lynxize.scopemod.expression

class Function(
	val name: String,
	val argCount: Int,
	val body: (List<Float>) -> Float
)