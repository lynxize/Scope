package dev.lynxize.scopemod.expression

import kotlin.math.pow

@Suppress("SpellCheckingInspection")
object Closureizer {
	fun closurize(node: AstNode, inputs: List<String>, functions: Map<String, Function>): Thing = when(node) {
		is AstNode.Constant -> Thing { node.value }
		is AstNode.Identifier -> {
			val index = inputs.indexOf(node.name)
			if (index == -1) throw ExecutionError("Unknown constant '${node.name}'")
			Thing { v -> v[index] }
		}

		is AstNode.PrefixExpression -> when (node.type) {
			TokenType.Minus -> Thing { v -> -closurize(node.operand, inputs, functions).eval(v) }
			else -> throw ExecutionError("Unsupported prefix operator '${node.type}'")
		}

		is AstNode.OperatorExpression -> {
			val left = closurize(node.left, inputs, functions)
			val right = closurize(node.right, inputs, functions)

			return when (node.type) {
				TokenType.Plus -> Thing { v -> left.eval(v) + right.eval(v) }
				TokenType.Minus -> Thing { v -> left.eval(v) - right.eval(v) }
				TokenType.Star -> Thing { v -> left.eval(v) * right.eval(v) }
				TokenType.Slash -> Thing { v -> left.eval(v) / right.eval(v) }
				TokenType.Percent ->Thing { v -> left.eval(v) % right.eval(v) }
				TokenType.Caret -> Thing { v -> left.eval(v).toDouble().pow(right.eval(v).toDouble()).toFloat() }
				else -> throw ExecutionError("Unsupported infix operator '${node.type}'")
			}
		}

		is AstNode.FunctionCall -> {
			val func =
				functions[node.function] ?: throw ExecutionError("Unknown function '${node.function}'")

			if (node.arguments.size != func.argCount)
				throw ExecutionError("Wrong number of arguments (expected ${func.argCount}, got ${node.arguments.size}) for '${func.name}'")

			val args = node.arguments.map { closurize(it, inputs, functions) }
			return Thing { v-> func.body(args.map { it.eval(v) }) }
		}
	}
}

fun interface Thing {
	fun eval(inputs: FloatArray): Float
}
