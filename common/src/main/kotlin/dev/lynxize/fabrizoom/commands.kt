package dev.lynxize.fabrizoom

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder.literal
import com.mojang.brigadier.builder.RequiredArgumentBuilder.argument
import dev.lynxize.fabrizoom.expression.Parser
import dev.lynxize.fabrizoom.expression.Runner

import dev.lynxize.fabrizoom.expression.Tokenizer
import net.minecraft.network.chat.Component

// this is a bit annoying because FabricClientCommandSource does not extend CommandSourceStack
// and I really don't want to duplicate the debug commands between fabric and neoforge, so we have to
// make this generic.
//
// the only reason we care about the source is sending messages, so we just pass in the method.
// bit jank, but it works
inline fun <reified T> commands(
	crossinline sendMessage: T.(Component) -> Unit
): LiteralArgumentBuilder<T> = literal<T>("fabrizoom")
	.then(literal<T>("debug")
		.then(literal<T>("tokenize")
			.then(argument<T, String>("src", StringArgumentType.string())
				.executes { ctx ->
					val src = ctx.getArgument("src", String::class.java)
					val tokens = Tokenizer.tokenize(src)

					ctx.source.sendMessage(Component.literal(tokens.joinToString(", ")))
					Command.SINGLE_SUCCESS
				}
			)
		)
		.then(literal<T>("parse")
			.then(argument<T, String>("src", StringArgumentType.string())
				.executes { ctx ->
					val src = ctx.getArgument("src", String::class.java)
					val tokens = Tokenizer.tokenize(src)
					val ast = Parser.parse(tokens)

					ctx.source.sendMessage(Component.literal(ast.toString()))
					Command.SINGLE_SUCCESS
				}
			)
		)
		.then(literal<T>("eval")
			.then(argument<T, String>("src", StringArgumentType.string())
				.executes { ctx ->
					val src = ctx.getArgument("src", String::class.java)
					val tokens = Tokenizer.tokenize(src)
					val ast = Parser.parse(tokens)
					val res = Runner.evaluate(ast)

					ctx.source.sendMessage(Component.literal("Result: $res"))
					Command.SINGLE_SUCCESS
				}
			)
		)
	)
	.then(literal<T>("config")
		.executes {
			FabriZoom.shouldOpenConfigScreen = true
			Command.SINGLE_SUCCESS
		}
	)
