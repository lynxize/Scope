package dev.lynxize.scopemod.config

import dev.isxander.yacl3.api.Binding
import dev.isxander.yacl3.api.ButtonOption
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.OptionGroup
import dev.isxander.yacl3.api.StateManager
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.api.controller.EnumControllerBuilder
import dev.isxander.yacl3.gui.YACLScreen
import dev.isxander.yacl3.gui.controllers.TickBoxController
import dev.isxander.yacl3.gui.controllers.slider.FloatSliderController
import dev.lynxize.scopemod.Presets
import dev.lynxize.scopemod.ZoomMouseMode
import dev.lynxize.scopemod.ZoomOverlay
import dev.lynxize.scopemod.ZoomTransition
import dev.lynxize.scopemod.expression.Expressions
import dev.lynxize.scopemod.expression.Function
import dev.lynxize.scopemod.expression.defaultConstants
import dev.lynxize.scopemod.expression.defaultFunctions
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor

// Welcome to Builder Hell:tm:
// Have fun!

// tbh the SpruceUI config screen was a lot cleaner
// but it was causing too many issues.


// todo: I don't like having global state like this tbh
private var selectedPreset = Presets.DEFAULT

internal fun createYaclConfigScreen(parent: Screen?): Screen {
	return YetAnotherConfigLib.createBuilder()
		.title(Component.literal("config.scope.title"))
		.category(
			ConfigCategory.createBuilder()
				.name(Component.translatable("config.scope.category.basic"))
				.group(presetOptions())
				.group(generalOptions())
				.group(mouseOptions())
				.group(transitionOptions())
				.build()
		)
		.category(
			ConfigCategory.createBuilder()
				.name(Component.translatable("config.scope.category.advanced"))
				.group(customExpressionOptions())
				.group(miscAdvancedOptions())
				.build()
		)
		.save(ConfigHandler::saveConfig)
		.build()
		.generateScreen(parent)
}

private fun presetOptions() = OptionGroup.createBuilder()
	.name(Component.translatable("config.scope.preset.title"))
	.option(
		Option.createBuilder<Presets>()
			.name(Component.translatable("config.scope.preset.select"))
			.description(OptionDescription.of(Component.translatable("config.scope.preset.select.description")))
			.stateManager(StateManager.createInstant(
				Binding.generic(
					Presets.CUSTOM,
					{ selectedPreset },
					{ value -> selectedPreset = value }
				)
			))
			.controller { option ->
				EnumControllerBuilder.create(option)
					.enumClass(Presets::class.java)
					.formatValue { e: Presets -> Component.translatable(e.translationKey) }
			}
			.build()
	)
	.option(
		ButtonOption.createBuilder()
			.name(Component.translatable("config.scope.preset.apply"))
			.description(OptionDescription.of(Component.translatable("config.scope.preset.apply.description")))
			.action { screen: YACLScreen?, _: ButtonOption? ->
				ConfigHandler.values = selectedPreset.values?.copy(
					// preserve custom expressions
					customZoomMultiplierExpression = ConfigHandler.values.customZoomMultiplierExpression,
					customOverlayAlphaExpression = ConfigHandler.values.customOverlayAlphaExpression,
					customMouseModeExpression = ConfigHandler.values.customMouseModeExpression,
				) ?: ConfigHandler.values
				ConfigHandler.saveConfig()
				screen?.onClose()
			}
			.build())
	.build()

private fun generalOptions() = OptionGroup.createBuilder()
	.name(Component.translatable("config.scope.general.title"))
	.option(
		Option.createBuilder<Float>()
			.name(Component.translatable("config.scope.general.zoomdivisor"))
			.description(OptionDescription.of(Component.translatable("config.scope.general.zoomdivisor.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values!!.targetZoomDivisor,
					{ ConfigHandler.values.targetZoomDivisor },
					{ value -> ConfigHandler.values.targetZoomDivisor = value }
				)
			)
			.customController { option ->
				FloatSliderController(option, 1f, 12f, 0.1f)
			}
			.build()
	)
	.option(
		Option.createBuilder<Float>()
			.name(Component.translatable("config.scope.general.minzoomdivisor"))
			.description(OptionDescription.of(Component.translatable("config.scope.general.minzoomdivisor.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.minimumZoomDivisor,
					{ ConfigHandler.values.minimumZoomDivisor },
					{ value -> ConfigHandler.values.minimumZoomDivisor = value }
				)
			)
			.customController { option ->
				FloatSliderController(option, 1f, 12f, 0.1f)
			}
			.build()
	)
	.option(
		Option.createBuilder<Float>()
			.name(Component.translatable("config.scope.general.maxzoomdivisor"))
			.description(OptionDescription.of(Component.translatable("config.scope.general.maxzoomdivisor.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.maximumZoomDivisor,
					{ ConfigHandler.values.maximumZoomDivisor },
					{ value -> ConfigHandler.values.maximumZoomDivisor = value }
				)
			)
			.customController { option ->
				FloatSliderController(option, 1f, 16f, 0.1f)
			}
			.build()
	)
	.option(
		Option.createBuilder<Boolean>()
			.name(Component.translatable("config.scope.general.zoomscroll"))
			.description(OptionDescription.of(Component.translatable("config.scope.general.zoomscroll.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.scrollToZoom,
					{ ConfigHandler.values.scrollToZoom },
					{ value -> ConfigHandler.values.scrollToZoom = value }
				)
			)
			.customController { option ->
				TickBoxController(option)
			}
			.build()
	)
	.option(
		Option.createBuilder<Float>()
			.name(Component.translatable("config.scope.general.scrollmultiplier"))
			.description(OptionDescription.of(Component.translatable("config.scope.general.scrollmultiplier.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.scrollMultiplier,
					{ ConfigHandler.values.scrollMultiplier },
					{ value -> ConfigHandler.values.scrollMultiplier = value }
				)
			)
			.customController { option ->
				FloatSliderController(option, 0.1f, 3f, 0.1f)
			}
			.build()
	)
	.option(
		Option.createBuilder<Boolean>()
			.name(Component.translatable("config.scope.general.zoomhud"))
			.description(OptionDescription.of(Component.translatable("config.scope.general.zoomhud.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.zoomHud,
					{ ConfigHandler.values.zoomHud },
					{ value -> ConfigHandler.values.zoomHud = value }
				)
			)
			.customController { option ->
				TickBoxController(option)
			}
			.build()
	)
	.option(
		Option.createBuilder<Boolean>()
			.name(Component.translatable("config.scope.general.zoomsound"))
			.description(OptionDescription.of(Component.translatable("config.scope.general.zoomsound.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.playSoundOnZoom,
					{ ConfigHandler.values.playSoundOnZoom },
					{ value -> ConfigHandler.values.playSoundOnZoom = value }
				)
			)
			.customController { option ->
				TickBoxController(option)
			}
			.build()
	)
	.option(
		Option.createBuilder<ZoomOverlay>()
			.name(Component.translatable("config.scope.general.overlay"))
			.description(OptionDescription.of(Component.translatable("config.scope.general.overlay.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.overlay,
					{ ConfigHandler.values.overlay },
					{ value -> ConfigHandler.values.overlay = value }
				)
			)
			.controller { option ->
				EnumControllerBuilder.create(option)
					.enumClass(ZoomOverlay::class.java)
					.formatValue { e: ZoomOverlay -> Component.translatable(e.translationKey) }
			}
			.build()
	)
	.build()


private fun mouseOptions() = OptionGroup.createBuilder()
	.name(Component.translatable("config.scope.mouse.title"))
	.option(
		Option.createBuilder<ZoomMouseMode>()
			.name(Component.translatable("config.scope.mouse.mode"))
			.description(OptionDescription.of(Component.translatable("config.scope.mouse.mode.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values!!.mouseMode,
					{ ConfigHandler.values.mouseMode },
					{ value -> ConfigHandler.values.mouseMode = value }
				)
			)
			.controller { option ->
				EnumControllerBuilder.create(option)
					.enumClass(ZoomMouseMode::class.java)
					.formatValue { e: ZoomMouseMode -> Component.translatable(e.translationKey) }
			}
			.build()
	)
	.option(
		Option.createBuilder<Float>()
			.name(Component.translatable("config.scope.mouse.sensitivity"))
			.description(OptionDescription.of(Component.translatable("config.scope.mouse.sensitivity.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.mouseSensitivity,
					{ ConfigHandler.values.mouseSensitivity },
					{ value -> ConfigHandler.values.mouseSensitivity = value }
				)
			)
			.customController { option ->
				FloatSliderController(option, 0.05f, 1.5f, 0.01f)
			}
			.build()
	)
	.option(
		Option.createBuilder<Float>()
			.name(Component.translatable("config.scope.mouse.cinematicmultiplier"))
			.description(OptionDescription.of(Component.translatable("config.scope.mouse.cinematicmultiplier.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.cinematicMouseMultiplier,
					{ ConfigHandler.values.cinematicMouseMultiplier },
					{ value -> ConfigHandler.values.cinematicMouseMultiplier = value }
				)
			)
			.customController { option ->
				FloatSliderController(option, 1f, 10f, 0.01f)
			}
			.build()
	)
	.build()


private fun transitionOptions() = OptionGroup.createBuilder()
	.name(Component.translatable("config.scope.transition.title"))
	.option(
		Option.createBuilder<ZoomTransition>()
			.name(Component.translatable("config.scope.transition"))
			.description(OptionDescription.of(Component.translatable("config.scope.transition.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values!!.transition,
					{ ConfigHandler.values.transition },
					{ value -> ConfigHandler.values.transition = value }
				)
			)
			.controller { option ->
				EnumControllerBuilder.create(option)
					.enumClass(ZoomTransition::class.java)
					.formatValue { e: ZoomTransition -> Component.translatable(e.translationKey) }
			}
			.build()
	)
	.option(
		Option.createBuilder<Float>()
			.name(Component.translatable("config.scope.transition.linearstep"))
			.description(OptionDescription.of(Component.translatable("config.scope.transition.linearstep.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.linearStep,
					{ ConfigHandler.values.linearStep },
					{ value -> ConfigHandler.values.linearStep = value }
				)
			)
			.customController { option ->
				FloatSliderController(option, 0.05f, 5f, 0.01f)
			}
			.build()
	)
	.option(
		Option.createBuilder<Float>()
			.name(Component.translatable("config.scope.transition.smoothmultiplier"))
			.description(OptionDescription.of(Component.translatable("config.scope.transition.smoothmultiplier.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values.smoothMultiplier,
					{ ConfigHandler.values.smoothMultiplier },
					{ value -> ConfigHandler.values.smoothMultiplier = value }
				)
			)
			.customController { option ->
				FloatSliderController(option, 0.1f, 3f, 0.01f)
			}
			.build()
	)
	.build()


private fun customExpressionOptions() = OptionGroup.createBuilder()
	.name(Component.translatable("config.scope.expression.title"))
	.description(
		OptionDescription.of(
			Component.translatable("config.scope.expression.overview")
				.append(
					Component.translatable("config.scope.expression.default_functions").withStyle(ChatFormatting.BOLD)
				)
				.append(
					Component.literal(defaultFunctions.keys.joinToString("\n") { "  $it" })
						.withColor(TextColor.GREEN)
				)
				.append(
					Component.translatable("config.scope.expression.default_constants")
						.withStyle(ChatFormatting.BOLD)
				)
				.append(
					Component.literal(defaultConstants.keys.joinToString("\n") { "  $it" })
						.withColor(TextColor.AQUA)
				)
		)
	)
	.option(
		expressionOption(
			Component.translatable("config.scope.expression.zoommultiplier"),
			Component.translatable("config.scope.expression.zoommultiplier.description"),
			Binding.generic(
				Presets.DEFAULT.values!!.customZoomMultiplierExpression,
				{ ConfigHandler.values.customZoomMultiplierExpression },
				{ value -> ConfigHandler.values.customZoomMultiplierExpression = value }
			),
			listOf(
				"target", "current", "previous", "zooming", "linear_step",
				"smooth_multiplier", "time_delta", "time"
			)
		)
	)
	.option(
		expressionOption(
			Component.translatable("config.scope.expression.overlayalpha"),
			Component.translatable("config.scope.expression.overlayalpha.description"),
			Binding.generic(
				Presets.DEFAULT.values.customOverlayAlphaExpression,
				{ ConfigHandler.values.customOverlayAlphaExpression },
				{ value -> ConfigHandler.values.customOverlayAlphaExpression = value }
			),
			listOf(
				"target", "current", "previous", "target_zoom_multiplier", "zooming",
				"linear_step", "smooth_multiplier", "time_delta", "time"
			)
		)
	)
	.option(
		expressionOption(
			Component.translatable("config.scope.expression.mouse"),
			Component.translatable("config.scope.expression.mouse.description"),
			Binding.generic(
				Presets.DEFAULT.values.customMouseModeExpression,
				{ ConfigHandler.values.customMouseModeExpression },
				{ value -> ConfigHandler.values.customMouseModeExpression = value }
			),
			listOf(
				"mouse_delta", "time_delta", "vanilla_sensitivity", "sensitivity", "cinematic_multiplier"
			),
			listOf("smooth" to 2)
		)
	)
	.build()


private fun miscAdvancedOptions() = OptionGroup.createBuilder()
	.name(Component.translatable("config.scope.advanced.title"))
	.option(
		Option.createBuilder<Boolean>()
			.name(Component.translatable("config.scope.advanced.debug"))
			.description(OptionDescription.of(Component.translatable("config.scope.advanced.debug.description")))
			.binding(
				Binding.generic(
					Presets.DEFAULT.values!!.enableDebug,
					{ ConfigHandler.values.enableDebug },
					{ value -> ConfigHandler.values.enableDebug = value }
				)
			)
			.customController { option ->
				TickBoxController(option)
			}
			.build()
	)
	.build()


// messy but it works pretty well
private fun expressionOption(
	name: Component,
	baseDescription: Component,
	binding: Binding<String>,
	constants: List<String> = emptyList(),
	functions: List<Pair<String, Int>> = emptyList()
) = Option.createBuilder<String>()
	.name(name)
	.description { src ->
		val builder = OptionDescription.createBuilder()
		builder.text(baseDescription)

		// build dummy functions to validate with
		val validationExtraFunctions = mutableMapOf<String, Function>()
		if (functions.isNotEmpty()) {
			builder.text(Component.literal("\n"))
			builder.text(
				Component
					.translatable("config.scope.expression.additional_functions")
					.withStyle(ChatFormatting.BOLD)
			)
		}
		for ((name, argCount) in functions) {
			builder.text(Component.literal("  $name").withColor(TextColor.GREEN))
			validationExtraFunctions[name] = Function(name, argCount) { 0f }
		}

		val validationExtraConstants = mutableMapOf<String, Float>()
		if (constants.isNotEmpty()) {
			builder.text(Component.literal("\n"))
			builder.text(
				Component
					.translatable("config.scope.expression.additional_constants")
					.withStyle(ChatFormatting.BOLD)
			)
		}
		for (name in constants) {
			builder.text(Component.literal("  $name").withColor(TextColor.AQUA))
			validationExtraConstants[name] = 0f
		}

		builder.text(Component.literal("\n"))
		builder.text(Component.translatable("config.scope.expression.status").withStyle(ChatFormatting.BOLD))
		val msg = Expressions.validate(src, validationExtraConstants, validationExtraFunctions)
		if (msg != null) {
			builder.text(Component.literal(msg).withColor(TextColor.RED))
		} else {
			builder.text(Component.literal("Valid").withColor(TextColor.GREEN))
		}

		builder.build()
	}
	.customController { option ->
		ExpressionController(
			option,
			constants.toSet(),
			functions.map { it.first }.toSet()
		)
	}
	.binding(binding)
	.build()