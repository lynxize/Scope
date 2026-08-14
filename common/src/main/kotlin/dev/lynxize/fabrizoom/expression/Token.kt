package dev.lynxize.fabrizoom.expression

data class Token(
	val type: TokenType,
	val lexeme: String,
)