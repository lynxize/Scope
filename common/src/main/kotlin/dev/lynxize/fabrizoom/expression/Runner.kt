package dev.lynxize.fabrizoom.expression

import java.lang.Math.clamp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object Runner {
	// it would probably be possible to instead compile the ast into jvm bytecode or something
	// but I'm not smart enough to do that
	//
	// this is only meant for simple expressions so this should be fast enough, and is definitely safer

	class EvaluationContext(
		val values: Map<String, Float>,
		functions: List<FunctionInfo>
	) {
		val functions = functions.associateBy { it.name }
	}

	class FunctionInfo(
		val name: String,
		val arguments: Int,
		val body: (FloatArray) -> Float
	)

	val defaultCtx = EvaluationContext(
		values = mutableMapOf(
			"pi" to Math.PI.toFloat(),
			"e" to Math.E.toFloat()
		),
		listOf(
			FunctionInfo(
				name = "max",
				arguments = 2
			) { args ->
				max(args[0], args[1])
			},
			FunctionInfo(
				name = "min",
				arguments = 2
			) { args ->
				min(args[0], args[1])
			},
			FunctionInfo(
				name = "clamp",
				arguments = 3
			) { args ->
				clamp(args[0], args[1], args[2])
			}
		)
	)

	fun evaluate(ast: AstNode, ctx: EvaluationContext = defaultCtx): Float {
		context(ctx) {
			return eval(ast)
		}
	}

	context(ctx: EvaluationContext)
	private fun eval(node: AstNode, ): Float {
		when (node) {
			is Constant -> return node.value
			is Identifier -> return ctx.values[node.name] ?: run {
				throw IllegalStateException("Unknown identifier ${node.name}")
			}
			is PrefixExpression -> {
				when (node.type) {
					TokenType.Minus -> return -eval(node.operand)
					else -> throw IllegalStateException("Unsupported prefix operator ${node.type}")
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
					else -> throw IllegalStateException("Unsupported infix operator ${node.type}")
				}
			}
			is Call -> {
				val func = ctx.functions[node.function] ?: run {
					throw IllegalStateException("Unknown function ${node.function}")
				}

				check(node.arguments.size == func.arguments) {
					"Wrong number of arguments (expected ${func.arguments}, got ${node.arguments.size}) for ${func.name}"
				}

				val args = node.arguments.map { eval(it) }.toFloatArray()
				return func.body(args)
			}
		}
	}
}