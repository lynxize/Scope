package dev.lynxize.fabrizoom.expression

import dev.lynxize.fabrizoom.FabriZoom.logger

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
	): Float? {
		val ast = getOrParse(src) ?: return null

		return try {
			// not a fan of constantly copying this map, but eh, it's small
			val constants = Runner.defaultConstants.toMutableMap()
			constants.putAll(extraConstants)

			Runner.evaluate(ast, constants)
		} catch (e: ExpressionError) {
			logger.warn("Error evaluating $src: $e")
			null
		}
	}

	fun validate(src: String): Boolean {
		return try {
			val tokens = Tokenizer.tokenize(src)
			val ast = Parser.parse(tokens)
			// todo: should check functions/constants names
			true
		} catch (e: ExpressionError) {
			false
		}
	}
}