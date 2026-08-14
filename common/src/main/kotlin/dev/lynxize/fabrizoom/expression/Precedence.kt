package dev.lynxize.fabrizoom.expression

enum class Precedence: Comparable<Precedence> {
	None,
	Sum,
	Product,
	Exponent,
	Prefix,
	Postfix,
	Call;

	companion object {
		val lowest get() = entries[0]
	}

	operator fun minus(value: Int) = entries[(ordinal - value).coerceAtLeast(0)]
	operator fun plus(value: Int) = entries[(ordinal + value).coerceAtMost(entries.lastIndex)]
}
