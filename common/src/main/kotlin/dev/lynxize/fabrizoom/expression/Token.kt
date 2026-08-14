package dev.lynxize.fabrizoom.expression

data class Token(
	val type: TokenType,
	// val line: Int,
	val lexeme: String,
)