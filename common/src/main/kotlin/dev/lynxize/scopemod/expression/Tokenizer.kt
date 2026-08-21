package dev.lynxize.scopemod.expression

object Tokenizer {
	private class ScanContext(val source: String) {
		var tokens = mutableListOf<Token>()
		var start = 0
		var current = 0
		val isAtEnd get() = current >= source.length
	}

	fun tokenize(source: String): List<Token> {
		val ctx = ScanContext(source.lowercase())
		context(ctx) {
			while (!ctx.isAtEnd) {
				ctx.start = ctx.current
				scanNextToken()
			}
			ctx.start = ctx.current
			addToken(TokenType.End)
		}
		return ctx.tokens
	}

	context(ctx: ScanContext)
	private fun scanNextToken() = when (val c = consume()) {
		'(' -> addToken(TokenType.LeftParen)
		')' -> addToken(TokenType.RightParen)
		',' -> addToken(TokenType.Comma)
		'-' -> addToken(TokenType.Minus)
		'+' -> addToken(TokenType.Plus)
		'*' -> addToken(TokenType.Star)
		'^' -> addToken(TokenType.Caret)
		'/' -> addToken(TokenType.Slash)
		'%' -> addToken(TokenType.Percent)
		else if c.isWhitespace() -> {}
		else -> {
			if (c.isDigit()) scanNumber()
			else if (c.isLetter()) scanIdentifier()
			else throw TokenizationError("Unexpected character '$c'")
		}
	}

	context(ctx: ScanContext)
	private fun scanIdentifier() {
		while (peek().isLetterOrDigitOrUnderscore()) consume()
		addToken(TokenType.Identifier)
	}

	context(ctx: ScanContext)
	private fun scanNumber() {
		while (peek().isDigit()) consume()
		if (peek() == '.' && peekNext().isDigit()) {
			consume()
			while (peek().isDigit()) consume()
		}

		addToken(TokenType.Number)
	}

	context(ctx: ScanContext)
	private fun addToken(type: TokenType) {
		val text = ctx.source.substring(ctx.start, ctx.current)
		ctx.tokens.add(Token(type, text.lowercase()))
	}

	context(ctx: ScanContext)
	private fun consume() = ctx.source[ctx.current++]

	context(ctx: ScanContext)
	private fun peek() = if (ctx.isAtEnd) '\u0000' else ctx.source[ctx.current]

	context(ctx: ScanContext)
	private fun peekNext() = if (ctx.current + 1 >= ctx.source.length) '\u0000' else ctx.source[ctx.current + 1]

	private fun Char.isLetterOrDigitOrUnderscore() = this.isLetterOrDigit() || this == '_'
}