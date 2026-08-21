package dev.lynxize.scopemod.expression

data class Token(
	val type: TokenType,
	val lexeme: String,
)