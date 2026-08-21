package dev.lynxize.scopemod.expression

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
		TokenType.Percent to BinaryOperatorParseRule(Precedence.Product),
		TokenType.Caret to BinaryOperatorParseRule(Precedence.Exponent, true),
		TokenType.LeftParen to FunctionCallParseRule()
	)

	fun parse(tokens: List<Token>): AstNode {
		val ctx = ParseContext(tokens)
		val result = context(ctx) { parseExpression() }
		// kind of an awful error message but *shrug
		if (ctx.iter.hasNext()) throw ParseError("Leftover tokens after parsed expression")
		return result
	}

	@Suppress("CanBeParameter")
	class ParseContext(val tokens: List<Token>) {
		val iter = tokens.iterator()
		val read = ArrayDeque<Token>()
		val currentPrecedence get() = infixParseRules[peekToken().type]?.precedence ?: Precedence.lowest
	}

	context(ctx: ParseContext)
	fun parseExpression(precedence: Precedence = Precedence.lowest): AstNode {
		var token = consumeToken()

		val prefixRule =
			prefixParseRules[token.type] ?: throw ParseError("Couldn't parse token '${token.lexeme}' (${token.type})")
		var left = prefixRule.parse(this, token)

		while (precedence < ctx.currentPrecedence) {
			token = consumeToken()

			val infixRule = infixParseRules[token.type] ?: throw ParseError("Couldn't parse infix ${token.lexeme}")
			left = infixRule.parse(this, token, left)
		}
		return left
	}

	context(ctx: ParseContext)
	fun consumeExpectedToken(type: TokenType): Token {
		val found = peekToken()
		if (found.type != type) throw ParseError("Expected $type found $found")

		return consumeToken()
	}

	context(ctx: ParseContext)
	fun consumeOptionalToken(type: TokenType): Token? {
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
		try {
			while (distance >= ctx.read.size) {
				ctx.read.add(ctx.iter.next())
			}
			return ctx.read[distance]
		} catch (_: NoSuchElementException) {
			throw ParseError("Attempted to peek out of bounds")
		}
	}
}