package dev.lynxize.scopemod

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder.literal
import com.mojang.brigadier.builder.RequiredArgumentBuilder.argument
import dev.lynxize.scopemod.config.ConfigHandler.values
import dev.lynxize.scopemod.expression.Expression
import dev.lynxize.scopemod.expression.Expressions
import dev.lynxize.scopemod.expression.Parser
import dev.lynxize.scopemod.expression.Tokenizer
import net.minecraft.network.chat.Component
import kotlin.time.measureTime

// this is a bit annoying because FabricClientCommandSource does not extend CommandSourceStack
// and I really don't want to duplicate the debug commands between fabric and neoforge, so we have to
// make this generic.
//
// the only reason we care about the source is sending messages, so we just pass in the method.
// bit jank, but it works
fun <T> commands(
	sendMessage: T.(Component) -> Unit
): LiteralArgumentBuilder<T> = literal<T>(ScopeMod.MOD_ID)
	.then(
		literal<T>("debug")
			.requires { values.enableDebug }
			.then(
				literal<T>("tokenize")
				.then(
					argument<T, String>("src", StringArgumentType.string())
						.executes { ctx ->
							val src = ctx.getArgument("src", String::class.java)
							val tokens = Tokenizer.tokenize(src)

							ctx.source.sendMessage(Component.literal(tokens.joinToString("\n")))
							Command.SINGLE_SUCCESS
						}
				)
			)
			.then(
				literal<T>("parse")
				.then(
					argument<T, String>("src", StringArgumentType.string())
						.executes { ctx ->
							val src = ctx.getArgument("src", String::class.java)
							val tokens = Tokenizer.tokenize(src)
							val ast = Parser.parse(tokens)

							ctx.source.sendMessage(Component.literal(indentNested(ast.toString())))
							Command.SINGLE_SUCCESS
						}
				)
			)
			.then(
				literal<T>("eval")
				.then(
					argument<T, String>("src", StringArgumentType.string())
						/*
						.executes { ctx ->
							val src = ctx.getArgument("src", String::class.java)
							val tokens = Tokenizer.tokenize(src)
							val ast = Parser.parse(tokens)
							val res = Closureizer.evaluate(ast)

							ctx.source.sendMessage(Component.literal("Result: $res"))
							Command.SINGLE_SUCCESS
						}
						 */
						.then(
							argument<T, Int>("runs", IntegerArgumentType.integer(1))
								.executes { ctx ->
									val src = ctx.getArgument("src", String::class.java)
									val count = ctx.getArgument("runs", Int::class.java)

									val exp = Expression()
									exp.addDefaults()
									exp.setSource(src)

									var res: Float? = null
									val time = measureTime {
										repeat(count) {
											res = exp.eval()
										}
									}

									ctx.source.sendMessage(Component.literal("Result: $res"))
									ctx.source.sendMessage(Component.literal("$count runs took ${time.inWholeMicroseconds / 1000f}ms"))

									Command.SINGLE_SUCCESS
								}
						)
				)
			)
	)
	.then(
		literal<T>("config")
			.executes {
				ScopeMod.shouldOpenConfigScreen = true
				Command.SINGLE_SUCCESS
			}
	)
	.then(
		literal<T>("calc")
			.then(
				argument<T, String>("src", StringArgumentType.greedyString())
					/*
					// todo: fix on neoforge?
					//? if !(neoforge && >=26.4) {
					.suggests { ctx, builder ->
						try {
							val src = ctx.getArgument("src", String::class.java)
							val err = Expressions.validate(src)
							val high = Expressions.highlight(src)

							builder.suggest(err ?: "Result: ${Expressions.evaluate(src)}", high)
						}
						catch (_: IllegalArgumentException) {} // neoforge, sometimes
						builder.buildFuture()
					}
					//? }
					.executes { ctx ->
						val src = ctx.getArgument("src", String::class.java)
						val err = Expressions.validate(src)
						val high = Expressions.highlight(src)

						ctx.source.sendMessage(
							if (err != null)
								Component.literal(err).withColor(Colors.RED)
							else high.copy()
								.append(Component.literal(" -> "))
								.append(Expressions.highlight(Expressions.evaluate(src).toString()))
						)
						Command.SINGLE_SUCCESS
					}
					 */
			)
	)


fun indentNested(string: String): String {
	// loosely derived from https://gist.github.com/mayankmkh/92084bdf2b59288d3e74c3735cccbf9f

	var level = 0
	fun padding() = "".padStart(level * 2)

	val builder = StringBuilder(string.length)
	var ignoreSpace = false

	for (char in string) {
		when (char) {
			'(', '[', '{' -> {
				level++
				builder.appendLine(char).append(padding())
			}
			')', ']', '}' -> {
				level--
				builder.appendLine().append(padding()).append(char)
			}
			',' -> {
				builder.appendLine(char).append(padding())
				ignoreSpace = true
			}
			' ' if ignoreSpace -> {
				ignoreSpace = false
			}
			else -> builder.append(char)
		}
	}

	return builder.toString()
}