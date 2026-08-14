package dev.lynxize.fabrizoom.expression

object Tokenizer {

	private class ScanContext(
		val source: String,
	) {
		var tokens = mutableListOf<Token>()

		var start = 0
		var current = 0
		var line = 1

		val isAtEnd get() = current >= source.length
	}

	fun tokenize(source: String): List<Token> {
		val ctx = ScanContext(source.lowercase())
		context(ctx) {
			while (!ctx.isAtEnd) {
				ctx.start = ctx.current
				scanNextToken()
			}
			addToken(TokenType.Eof)
		}
		return ctx.tokens
	}

	context(ctx: ScanContext)
	private fun scanNextToken() = when (val c = consume()) {
		'(' -> addToken(TokenType.LeftParen)
		')' -> addToken(TokenType.RightParen)
		',' -> addToken(TokenType.Comma)
		'.' -> addToken(TokenType.Dot)
		'-' -> addToken(TokenType.Minus)
		'+' -> addToken(TokenType.Plus)
		'*' -> addToken(TokenType.Star)
		'^' -> addToken(TokenType.Caret)
		'/' -> {
			//if (peek() == '/') {
			//	// comment
			//	while (peek() != '\n' && !ctx.isAtEnd ) consume()
			//} else addToken(TokenType.Slash)
			addToken(TokenType.Slash)
		}
		'\n' -> {
			addToken(TokenType.NewLine)
			ctx.line++
		}
		'\t', '\r', ' ' -> {}

		else -> {
			if (isDigit(c)) scanNumber()
			else if (isAlpha(c)) scanIdentifier()
			else throw IllegalStateException("Unexpected character $c at line ${ctx.line}")
		}
	}

	context(ctx: ScanContext)
	private fun scanIdentifier() {
		while (isAlphaNumeric(peek())) consume()

		addToken(TokenType.Identifier)
	}

	context(ctx: ScanContext)
	private fun scanNumber() {
		while (isDigit(peek())) consume()

		if (peek() == '.' && isDigit(peekNext())) {
			consume()
			while (isDigit(peek())) consume()
		}

		addToken(TokenType.Number)
	}

	context(ctx: ScanContext)
	private fun addToken(type: TokenType) {
		val text = ctx.source.substring(ctx.start, ctx.current)
		ctx.tokens.add(Token(type, /* ctx.line,*/ text.lowercase()))
	}

	context(ctx: ScanContext)
	private fun consume() = ctx.source[ctx.current++]
	context(ctx: ScanContext)
	private fun peek() = if (ctx.isAtEnd) '\u0000' else ctx.source[ctx.current]
	context(ctx: ScanContext)
	private fun peekNext() = if (ctx.current + 1 >= ctx.source.length) '\u0000' else ctx.source[ctx.current + 1]

	private fun isDigit(c: Char) = c in '0'..'9'
	private fun isAlpha(c: Char) = c in 'a'..'z' || c in 'A'..'Z' || c == '_'
	private fun isAlphaNumeric(c: Char) = isAlpha(c) || isDigit(c)
}