package dev.lynxize.scopemod.expression

sealed interface ParseRule

interface PrefixParseRule : ParseRule {
	context(ctx: Parser.ParseContext)
	fun parse(parser: Parser, token: Token): AstNode
}

interface InfixParseRule : ParseRule {
	val precedence: Precedence

	context(ctx: Parser.ParseContext)
	fun parse(parser: Parser, token: Token, left: AstNode): AstNode
}

class PrefixOperatorParseRule : PrefixParseRule {
	context(ctx: Parser.ParseContext)
	override fun parse(parser: Parser, token: Token): AstNode {
		val operand = parser.parseExpression(Precedence.Prefix)
		return AstNode.PrefixExpression(token.type, operand)
	}
}

class BinaryOperatorParseRule(
	override val precedence: Precedence,
	val isRightAssociative: Boolean = false
) : InfixParseRule {
	context(ctx: Parser.ParseContext)
	override fun parse(parser: Parser, token: Token, left: AstNode): AstNode {
		val right = parser.parseExpression(precedence - if (isRightAssociative) 1 else 0)
		return AstNode.OperatorExpression(token.type, left, right)
	}
}

class ParenGroupParseRule : PrefixParseRule {
	context(ctx: Parser.ParseContext)
	override fun parse(parser: Parser, token: Token): AstNode {
		val exp = parser.parseExpression()
		parser.consumeExpectedToken(TokenType.RightParen)
		return exp
	}
}

class IdentifierParseRule : PrefixParseRule {
	context(ctx: Parser.ParseContext)
	override fun parse(parser: Parser, token: Token): AstNode {
		return AstNode.Identifier(token.lexeme)
	}
}

class ConstantParseRule : PrefixParseRule {
	context(ctx: Parser.ParseContext)
	override fun parse(parser: Parser, token: Token): AstNode {
		return AstNode.Constant(token.lexeme.toFloat())
	}
}

class FunctionCallParseRule : InfixParseRule {
	override val precedence = Precedence.Call

	context(ctx: Parser.ParseContext)
	override fun parse(parser: Parser, token: Token, left: AstNode): AstNode {
		if (left !is AstNode.Identifier) throw ParseError("Function call requires identifier, found $left")

		val arguments = mutableListOf<AstNode>()
		while (parser.peekToken().type != TokenType.RightParen) {
			parser.consumeOptionalToken(TokenType.Comma)
			arguments += parser.parseExpression(Precedence.lowest)
		}
		parser.consumeExpectedToken(TokenType.RightParen)

		return AstNode.FunctionCall(left.name, arguments)
	}
}