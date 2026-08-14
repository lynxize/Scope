package dev.lynxize.fabrizoom.expression

sealed interface AstNode

data class PrefixExpression(
	val type: TokenType,
	val operand: AstNode
) : AstNode

data class PostfixExpression(
	val type: TokenType,
	val operand: AstNode
): AstNode

data class OperatorExpression(
	val type: TokenType,
	val left: AstNode,
	val right: AstNode
): AstNode

data class Identifier(
	val name: String
): AstNode

data class Constant(
	val value: Float,
): AstNode

data class Call(
	val function: String,
	val arguments: List<AstNode>
): AstNode