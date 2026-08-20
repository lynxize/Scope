package dev.lynxize.fabrizoom.expression

import net.minecraft.util.Mth.approach
import net.minecraft.util.Mth.lerp
import java.lang.Math.clamp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object Runner {
	// it would probably be possible to instead compile the ast into jvm bytecode or something
	// but I'm not smart enough to do that
	//
	// this is only meant for simple expressions so this should be fast enough, and is definitely safer

	class Function(
		val name: String,
		val argCount: Int,
		val body: (List<Float>) -> Float
	)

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
			name = "if",
			argCount = 3,
		) { args -> if (args[0] > 0) args[1] else args[2] }
	).associateBy { it.name }

	private class EvaluationContext(
		val constants: Map<String, Float>,
		val functions: Map<String, Function>,
		val maxDepth: Int
	) {
		var depth = 0
	}

	fun evaluate(
		ast: AstNode,
		constants: Map<String, Float> = defaultConstants,
		functions: Map<String, Function> = defaultFunctions,
		maxDepth: Int = 32,
	): Float {
		val ctx = EvaluationContext(constants, functions, maxDepth)
		context(ctx) {
			return eval(ast)
		}
	}


	context(ctx: EvaluationContext)
	private fun eval(node: AstNode): Float {
		// recursion depth check wrapper around evalNode
		if (ctx.depth > ctx.maxDepth) throw ExecutionError("Exceeded max recursion depth of ${ctx.maxDepth}")
		ctx.depth++
		val result = evalNode(node)
		ctx.depth--
		return result
	}

	@Suppress("NOTHING_TO_INLINE")
	context(ctx: EvaluationContext)
	private inline fun evalNode(node: AstNode): Float = when (node) {
		is Constant -> return node.value
		is Identifier -> return ctx.constants[node.name] ?: run {
			throw ExecutionError("Unknown constant '${node.name}'")
		}

		is PrefixExpression -> {
			when (node.type) {
				TokenType.Minus -> return -eval(node.operand)
				else -> throw ExecutionError("Unsupported prefix operator '${node.type}'")
			}
		}

		is OperatorExpression -> {
			val left = eval(node.left)
			val right = eval(node.right)

			when (node.type) {
				TokenType.Plus -> return left + right
				TokenType.Minus -> return left - right
				TokenType.Star -> return left * right
				TokenType.Slash -> return left / right
				TokenType.Caret -> return left.toDouble().pow(right.toDouble()).toFloat()
				else -> throw ExecutionError("Unsupported infix operator '${node.type}'")
			}
		}

		is FunctionCall -> {
			val func =
				ctx.functions[node.function] ?: throw ExecutionError("Unknown function '${node.function}'")

			if (node.arguments.size != func.argCount)
				throw ExecutionError("Wrong number of arguments (expected ${func.argCount}, got ${node.arguments.size}) for '${func.name}'")

			val args = node.arguments.map { eval(it) }
			return func.body(args)
		}
	}
}