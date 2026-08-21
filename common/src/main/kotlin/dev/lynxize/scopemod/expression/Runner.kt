package dev.lynxize.scopemod.expression

import kotlin.math.pow

object Runner {
	// it would probably be possible to instead compile the ast into jvm bytecode or something
	// but I'm not smart enough to do that
	//
	// this is only meant for simple expressions so this should be fast enough, and is definitely safer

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
		maxDepth: Int = 64,
	): Float {
		val ctx = EvaluationContext(constants, functions, maxDepth)
		context(ctx) {
			return eval(ast)
		}
	}


	context(ctx: EvaluationContext)
	private fun eval(node: AstNode): Float {
		// recursion depth check wrapper around evalNode
		if (ctx.depth > ctx.maxDepth)
			throw ExecutionError("Evaluation exceeded max recursion depth of ${ctx.maxDepth}")

		ctx.depth++
		val result = evalNode(node)
		ctx.depth--
		return result
	}

	@Suppress("NOTHING_TO_INLINE")
	context(ctx: EvaluationContext)
	private inline fun evalNode(node: AstNode): Float = when (node) {
		is AstNode.Constant -> return node.value
		is AstNode.Identifier -> return ctx.constants[node.name] ?: run {
			throw ExecutionError("Unknown constant '${node.name}'")
		}

		is AstNode.PrefixExpression -> {
			when (node.type) {
				TokenType.Minus -> return -eval(node.operand)
				else -> throw ExecutionError("Unsupported prefix operator '${node.type}'")
			}
		}

		is AstNode.OperatorExpression -> {
			val left = eval(node.left)
			val right = eval(node.right)

			return when (node.type) {
				TokenType.Plus -> left + right
				TokenType.Minus -> left - right
				TokenType.Star -> left * right
				TokenType.Slash -> left / right
				TokenType.Percent -> left % right
				TokenType.Caret -> left.toDouble().pow(right.toDouble()).toFloat()
				else -> throw ExecutionError("Unsupported infix operator '${node.type}'")
			}
		}

		is AstNode.FunctionCall -> {
			val func =
				ctx.functions[node.function] ?: throw ExecutionError("Unknown function '${node.function}'")

			if (node.arguments.size != func.argCount)
				throw ExecutionError("Wrong number of arguments (expected ${func.argCount}, got ${node.arguments.size}) for '${func.name}'")

			val args = node.arguments.map { eval(it) }
			return func.body(args)
		}
	}
}