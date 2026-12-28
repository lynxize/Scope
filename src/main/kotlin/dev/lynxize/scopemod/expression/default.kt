package dev.lynxize.scopemod.expression

import net.minecraft.util.Mth.approach
import net.minecraft.util.Mth.lerp
import java.lang.Math.clamp
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.log
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

val defaultConstants = mapOf(
	"pi" to Math.PI.toFloat(),
	"tau" to Math.TAU.toFloat(),
	"e" to Math.E.toFloat()
)

val defaultFunctions = arrayOf(
	Function(
		name = "max",
		argCount = 2
	) { args -> max(args[0], args[1]) },
	Function(
		name = "min",
		argCount = 2
	) { args -> min(args[0], args[1]) },
	Function(
		name = "clamp",
		argCount = 3
	) { args -> clamp(args[0], args[1], args[2]) },
	Function(
		name = "ceil",
		argCount = 1
	) { args -> ceil(args[0]) },
	Function(
		name = "floor",
		argCount = 1
	) { args -> floor(args[0]) },
	Function(
		name = "sqrt",
		argCount = 1
	) { args -> sqrt(args[0]) },
	Function(
		name = "log",
		argCount = 2
	) { args -> log(args[0], args[1]) },
	Function(
		name = "lerp",
		argCount = 3
	) { args -> lerp(args[0], args[1], args[2]) },
	Function(
		name = "approach",
		argCount = 3
	) { args -> approach(args[0], args[1], args[2]) },
	Function(
		name = "abs",
		argCount = 1
	) { args -> abs(args[0]) },
	Function(
		name = "sign",
		argCount = 1
	) { args -> sign(args[0]) },
	Function(
		name = "sin",
		argCount = 1
	) { args -> sin(args[0]) },
	Function(
		name = "cos",
		argCount = 1
	) { args -> cos(args[0]) },
	Function(
		name = "tan",
		argCount = 1
	) { args -> tan(args[0]) },
	Function(
		name = "asin",
		argCount = 1
	) { args -> asin(args[0]) },
	Function(
		name = "acos",
		argCount = 1
	) { args -> acos(args[0]) },
	Function(
		name = "atan",
		argCount = 1
	) { args -> atan(args[0]) },
	Function(
		name = "if",
		argCount = 3,
	) { args -> if (args[0] > 0) args[1] else args[2] },
)

val defaultFunctionsByName = defaultFunctions.associateBy { it.name }