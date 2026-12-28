package dev.lynxize.scopemod.expression

import it.unimi.dsi.fastutil.floats.FloatArrayList
import kotlin.collections.iterator

class Expression {
	private val inputs = mutableListOf<String>()
	private val values = FloatArrayList()

	private val functions = mutableMapOf<String, Function>()

	private var currentSrc: String? = null
	private var exp: Thing? = null

	private var dirty = true

	fun setInput(name: String, value: Float) {
		if (!inputs.contains(name)) {
			inputs.add(name)
			values.add(0f)
		}
		values.set(inputs.indexOf(name), value)
	}

	fun setFunction(function: Function) {
		if (functions.containsKey(function.name)) dirty = true
		functions[function.name] = function
	}

	fun addDefaults() {
		for ([name, value] in defaultConstants) setInput(name, value)
		for (function in defaultFunctions) setFunction(function)
	}

	fun setSource(src: String) {
		if (src == currentSrc) return
		dirty = true
		currentSrc = src
	}

	fun eval(): Float? {
		if (dirty) {
			val ast = Expressions.getOrParse(currentSrc ?: return null) ?: return null
			exp = Closureizer.closurize(ast, inputs, functions)
		}
		return exp?.eval(values.elements())
	}
}