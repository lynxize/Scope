package dev.lynxize.scopemod.expression

import dev.lynxize.scopemod.Colors
import dev.lynxize.scopemod.ScopeMod.logger
import net.minecraft.network.chat.Component

// wrapper around the rest (Tokenizer/Parser/Runner) to make it nicer to use
object Expressions {

	// rather than constantly re-parse (which is most of the execution time), keep a few parsed trees around
	// rough benchmark, 10000 executions of a relatively complex expression went from 10ms to under 2ms
	private val cacheSize = 32
	private val cache = object : LinkedHashMap<String, AstNode>(cacheSize) {
		override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, AstNode>?): Boolean {
			return size >= cacheSize
		}
	}

	fun getOrParse(src: String): AstNode? {
		if (cache.containsKey(src)) {
			// removing and readding makes this the linkedhashmap's newest entry
			val ast = cache.remove(src)!!
			cache[src] = ast
			return ast
		}

		return try {
			val tokens = Tokenizer.tokenize(src)
			val ast = Parser.parse(tokens)
			cache[src] = ast
			ast
		} catch (e: ExpressionError) {
			logger.warn("Error parsing $src: $e")
			null
		}
	}

	/** Returns null if [src] is valid, otherwise returns an error message */
	fun validate(
		src: String,
		inputs: List<String>,
		functions: List<Function>
	): String? {
		// this is a lot slower than evaluate() since we're ignoring the cache
		return try {
			val tokens = Tokenizer.tokenize(src)
			val ast = Parser.parse(tokens)
			val exp = Closureizer.closurize(ast, inputs, functions.associateBy { it.name })
			null
		} catch (e: ExpressionError) {
			return e.message
		}
	}

	fun highlight(
		src: String,
		inputs: List<String> = emptyList(),
		functions: Set<String> = emptySet(),
	): Component {
		val tokens = try {
			Tokenizer.tokenize(src)
		} catch (_: ExpressionError) {
			return Component.literal(src)
		}

		var remainingSrc = src.lowercase()
		val component = Component.literal("")
		for ((type, lexeme) in tokens) {
			// the token list has no whitespace info, so attempt to add back the spaces, at least
			// (definitely isn't perfect)
			// if tokens kept track of their column/line that might be better
			val trimmed = remainingSrc.trimStart()
			val spaces = remainingSrc.length - trimmed.length
			if (spaces > 0) component.append(" ".repeat(spaces))
			remainingSrc = trimmed.removePrefix(lexeme)

			component.append(Component.literal(lexeme).withColor(
				when (type) {
					TokenType.Number -> Colors.LIGHT_PURPLE
					TokenType.Minus, TokenType.Plus, TokenType.Caret,
					TokenType.Slash, TokenType.Star, TokenType.Percent -> Colors.GOLD
					TokenType.LeftParen, TokenType.RightParen, TokenType.Comma -> Colors.GRAY
					TokenType.End -> Colors.BLACK
					TokenType.Identifier -> {
						// best effort, not perfect because there's no great way to tell
						// whether this ident is a function call or constant
						if (defaultConstants.containsKey(lexeme) || inputs.contains(lexeme)) Colors.AQUA
						else if (defaultFunctionsByName.containsKey(lexeme) || functions.contains(lexeme)) Colors.GREEN
						else Colors.RED
					}
				}
			))
		}

		return component
	}
}