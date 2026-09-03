package dev.lynxize.scopemod.config

import dev.lynxize.scopemod.ScopeMod
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.util.Util

class ConfigFallbackScreen(
	val parent: Screen? = null
) : Screen(Component.literal("${ScopeMod.MOD_NAME} Config Fallback")) {
	override fun init() {
		val yaclButton = Button
			.builder(Component.translatable("config.scope.fallback.getyacl"))
			{ _ -> Util.getPlatform().openUri("https://modrinth.com/mod/yacl") }
			.bounds(40, 120, 120, 20)
			.build()

		val closeButton = Button
			.builder(Component.translatable("config.scope.fallback.close"))
			{ button -> Minecraft.getInstance().gui.setScreen(parent) }
			.bounds(170, 120, 120, 20)
			.build()

		addRenderableWidget(yaclButton)
		addRenderableWidget(closeButton)
	}

	override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
		super.extractRenderState(graphics, mouseX, mouseY, a)

		graphics.text(
			this.font,
			Component.translatable("config.scope.fallback.title")
				.withStyle(ChatFormatting.BOLD),
			40, 40 - this.font.lineHeight - 10,
			0xFFFFFFFFu.toInt(), true
		)
		graphics.text(
			this.font,
			Component.translatable("config.scope.fallback.description.1"),
			40, 80 - this.font.lineHeight - 10,
			0x5FFFFFFFu.toInt(), true
		)
		graphics.text(
			this.font,
			Component.translatable("config.scope.fallback.description.2"),
			40, 80,
			0x5FFFFFFFu.toInt(), true
		)
	}
}