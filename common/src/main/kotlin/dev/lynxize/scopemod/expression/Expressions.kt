package dev.lynxize.scopemod.expression

import dev.lynxize.scopemod.ScopeMod.logger
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor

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

	// another silly "optimization" of sorts, avoids copying a lot of maps around when
	// custom functions/constants are needed. (rough benchmark shows this is worth having)
	// though there are definitely cleaner ways to work around this lol
	private class TwoMapsInATrenchcoat<K, V>(
		val base: Map<K, V>,
		var additional: Map<K, V>
	) : Map<K, V> {
		override fun containsKey(key: K) = base.containsKey(key) || additional.containsKey(key)
		override fun containsValue(value: V) = base.containsValue(value) || additional.containsValue(value)
		override fun get(key: K): V? = additional[key] ?: base[key]
		override fun isEmpty() = base.isEmpty() && additional.isEmpty()
		override val size: Int get() = base.size + additional.size
		override val entries: Set<Map.Entry<K, V>> get() = base.entries + additional.entries
		override val keys: Set<K> get() = base.keys + additional.keys
		override val values: Collection<V> get() = base.values + additional.values
	}

	private var functions = TwoMapsInATrenchcoat(
		defaultFunctions,
		emptyMap(),
	)

	private var constants = TwoMapsInATrenchcoat(
		defaultConstants,
		emptyMap(),
	)

	private fun getOrParse(src: String): AstNode? {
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

	fun evaluate(
		src: String,
		extraConstants: Map<String, Float> = emptyMap(),
		extraFunctions: Map<String, Function> = emptyMap(),
	): Float? {
		val ast = getOrParse(src) ?: return null

		return try {
			constants.additional = extraConstants
			functions.additional = extraFunctions
			Runner.evaluate(ast, constants, functions)
		} catch (e: ExpressionError) {
			logger.warn("Error evaluating $src: $e")
			null
		} finally {
			constants.additional = mapOf()
			functions.additional = mapOf()
		}
	}

	fun validate(
		src: String,
		extraConstants: Map<String, Float> = emptyMap(),
		extraFunctions: Map<String, Function> = emptyMap()
	): Boolean {
		// this works well enough for now. since there isn't real control flow
		// everything is evaluated so this should be fine
		return evaluate(src, extraConstants, extraFunctions) != null
	}

	// maybe validate() should do this...
	fun getErrorMessage(
		src: String,
		extraConstants: Map<String, Float> = emptyMap(),
		extraFunctions: Map<String, Function> = emptyMap()
	): String? {
		return try {
			constants.additional = extraConstants
			functions.additional = extraFunctions

			val tokens = Tokenizer.tokenize(src)
			val ast = Parser.parse(tokens)
			Runner.evaluate(ast, constants, functions)
			null
		} catch (e: ExpressionError) {
			return e.message
		} finally {
			constants.additional = mapOf()
			functions.additional = mapOf()
		}
	}

	fun highlight(
		src: String,
		extraConstants: Set<String> = emptySet(),
		extraFunctions: Set<String> = emptySet(),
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
					TokenType.Number -> TextColor.LIGHT_PURPLE
					TokenType.Minus, TokenType.Plus, TokenType.Caret,
					TokenType.Slash, TokenType.Star, TokenType.Percent -> TextColor.GOLD
					TokenType.LeftParen, TokenType.RightParen, TokenType.Comma -> TextColor.GRAY
					TokenType.End -> TextColor.BLACK
					TokenType.Identifier -> {
						// best effort, not perfect because there's no great way to tell
						// whether this ident is a function call or constant
						if (constants.base.containsKey(lexeme) || extraConstants.contains(lexeme)) TextColor.AQUA
						else if (functions.base.containsKey(lexeme) || extraFunctions.contains(lexeme)) TextColor.GREEN
						else TextColor.RED
					}
				}
			))
		}

		return component
	}
}