package dev.lynxize.scopemod.expression

enum class TokenType {
	LeftParen, RightParen, Comma,

	Minus, Plus, Slash, Star, Caret,

	Number,
	Identifier,

	End,
}