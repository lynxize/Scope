package dev.lynxize.fabrizoom.expression

enum class TokenType {
	LeftParen, RightParen,

	Comma, Dot,

	Minus, Plus, Slash, Star, Caret,

	Number,
	Identifier,

	NewLine, Eof,
}