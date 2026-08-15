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

	// another silly "optimization" of sorts, avoids copying a lot of maps around when
	// custom functions/constants are needed. (rough benchmark shows this is worth having)
	// though there are definitely cleaner ways to work around this lol
	private class TwoMapsInATrenchcoat<K, V>(
		val base: Map<K, V>,
		var additional: Map<K, V>
	): Map<K, V> {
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
		Runner.defaultFunctions,
		emptyMap(),
	)

	private var constants = TwoMapsInATrenchcoat(
		Runner.defaultConstants,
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
		extraFunctions: Map<String, Runner.Function> = emptyMap(),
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