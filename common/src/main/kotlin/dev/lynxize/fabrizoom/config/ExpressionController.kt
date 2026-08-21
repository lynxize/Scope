package dev.lynxize.fabrizoom.config

import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.gui.controllers.string.IStringController
import dev.lynxize.fabrizoom.expression.Expressions
import net.minecraft.network.chat.Component

// provides syntax highlighting for the expressions
class ExpressionController(
	val option: Option<String>,
	val extraConstants: Set<String>,
	val extraFunctions: Set<String>,
): IStringController<String> {
	override fun option(): Option<String> = option
	override fun getString(): String = option.pendingValue()
	override fun setFromString(value: String) = option.requestSet(value)
	override fun formatValue(): Component = Expressions.highlight(string, extraConstants, extraFunctions)
}