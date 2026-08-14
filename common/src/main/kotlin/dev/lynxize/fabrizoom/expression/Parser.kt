package dev.lynxize.fabrizoom.expression

object Parser {
	val prefixParseRules = mapOf<TokenType, PrefixParseRule>(
		TokenType.Minus to PrefixOperatorParseRule(),
		TokenType.Identifier to IdentifierParseRule(),
		TokenType.Number to ConstantParseRule(),
		TokenType.LeftParen to ParenGroupParseRule(),
	)

	val infixParseRules = mapOf<TokenType, InfixParseRule>(
		TokenType.Plus to BinaryOperatorParseRule(Precedence.Sum),
		TokenType.Minus to BinaryOperatorParseRule(Precedence.Sum),
		TokenType.Star to BinaryOperatorParseRule(Precedence.Product),
		TokenType.Slash to BinaryOperatorParseRule(Precedence.Product),
		TokenType.Caret to BinaryOperatorParseRule(Precedence.Exponent, true),
		TokenType.LeftParen to FunctionCallParseRule()
	)

	fun parse(tokens: List<Token>): AstNode {
		val ctx = ParseContext(tokens)
		context(ctx) {
			return parseExpression()
		}
	}

	class ParseContext(
		val tokens: List<Token>,
	) {
		val iter = tokens.iterator()
		val read = ArrayDeque<Token>()
		val currentPrecedence get() = infixParseRules[peekToken().type]?.precedence ?: Precedence.lowest
	}

	context(ctx: ParseContext)
	fun parseExpression(precedence: Precedence = Precedence.lowest): AstNode {
		var token = consumeToken()

		val prefix = prefixParseRules[token.type] ?: run {
			throw IllegalStateException("Couldn't parse ${token.lexeme} (${token.type})")
		}

		var left = prefix.parse(this, token)
		while (precedence < ctx.currentPrecedence) {
			token = consumeToken()
			val infix = infixParseRules[token.type] ?: run {
				throw IllegalStateException("Couldn't parse infix ${token.lexeme}")
			}
			left = infix.parse(this, token, left)
		}
		return left
	}

	context(ctx: ParseContext)
	fun consumeExpected(type: TokenType): Token {
		val found = peekToken()
		check(found.type == type) { "Expected $type found $found" }
		return consumeToken()
	}

	context(ctx: ParseContext)
	fun consumeOptional(type: TokenType): Token? {
		val found = peekToken()
		if (found.type != type) return null
		return consumeToken()
	}

	context(ctx: ParseContext)
	private fun consumeToken(): Token {
		peekToken()
		return ctx.read.removeFirst()
	}

	context(ctx: ParseContext)
	fun peekToken(distance: Int = 0): Token {
		while (distance >= ctx.read.size) {
			ctx.read.add(ctx.iter.next())
		}
		return ctx.read[distance]
	}
}