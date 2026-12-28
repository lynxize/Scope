package dev.lynxize.scopemod.config

import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.gui.controllers.string.IStringController
import dev.lynxize.scopemod.expression.Expressions
import net.minecraft.network.chat.Component

// provides syntax highlighting for the expressions
class ExpressionController(
	val option: Option<String>,
	val extraConstants: List<String>,
	val extraFunctions: Set<String>,
) : IStringController<String> {
	override fun option(): Option<String> = option
	override fun getString(): String = option.pendingValue()
	override fun setFromString(value: String) = option.requestSet(value)
	override fun formatValue(): Component = Expressions.highlight(string, extraConstants, extraFunctions)
}