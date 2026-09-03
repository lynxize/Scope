package dev.lynxize.scopemod.expression

abstract class ExpressionError(message: String) : RuntimeException(message)

class TokenizationError(message: String) : ExpressionError(message)
class ParseError(message: String) : ExpressionError(message)
class ExecutionError(message: String) : ExpressionError(message)