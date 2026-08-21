package dev.lynxize.fabrizoom.expression

enum class TokenType {
	LeftParen, RightParen, Comma,

	Minus, Plus, Slash, Star, Caret,

	Number,
	Identifier,

	End,
}