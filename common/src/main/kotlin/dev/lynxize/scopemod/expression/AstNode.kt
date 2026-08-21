package dev.lynxize.scopemod.expression

sealed interface AstNode {

	data class PrefixExpression(
		val type: TokenType,
		val operand: AstNode
	) : AstNode

	data class OperatorExpression(
		val type: TokenType,
		val left: AstNode,
		val right: AstNode
	) : AstNode

	data class FunctionCall(
		val function: String,
		val arguments: List<AstNode>
	) : AstNode

	// apparently inlining these has a measurable performance impact (roughly ~15% ish faster)
	// I'm kind of surprised, but *shrug*, might as well
	@JvmInline
	value class Identifier(val name: String) : AstNode

	@JvmInline
	value class Constant(val value: Float) : AstNode
}
