package dev.lynxize.scopemod.config

import com.mojang.blaze3d.Blaze3D
import dev.lynxize.scopemod.ScopeMod
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import java.net.URI

//$ if >1.21.1 'import net.minecraft.util.Util' else 'import net.minecraft.Util'
import net.minecraft.util.Util

class ConfigFallbackScreen(
	val parent: Screen? = null
) : Screen(Component.literal("${ScopeMod.MOD_NAME} Config Fallback")) {
	override fun init() {
		val yaclButton = Button
			.builder(Component.translatable("config.scope.fallback.getyacl"))
			//? if <26.3
			//{ _ -> Util.getPlatform().openUri("https://modrinth.com/mod/yacl") }
			//? if >=26.3
			{ _ -> Blaze3D.openUri(URI("https://modrinth.com/mod/yacl")) }
			.bounds(40, 120, 120, 20)
			.build()

		val closeButton = Button
			.builder(Component.translatable("config.scope.fallback.close"))
			{ button ->
				//? if >=26.2
				Minecraft.getInstance().gui.setScreen(parent)
				//? if <26.2
				//Minecraft.getInstance().setScreen(parent)
			}
			.bounds(170, 120, 120, 20)
			.build()

		addRenderableWidget(yaclButton)
		addRenderableWidget(closeButton)
	}

	//? if >=26.4 {
	override fun extractRenderState(graphics: GuiGraphicsExtractor) {
		super.extractRenderState(graphics)
	//? } elif >=26 {
	/*override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
		super.extractRenderState(graphics, mouseX, mouseY, a)
	*///? } else {
	/*override fun render(graphics: GuiGraphicsExtractor, x: Int, y: Int, a: Float) {
		super.render(graphics, x, y, a)
	*///?}

		//$ if >=26 'graphics.text(' else 'graphics.drawString('
		graphics.text(
			this.font,
			Component.translatable("config.scope.fallback.title")
				.withStyle(ChatFormatting.BOLD),
			40, 40 - this.font.lineHeight - 10,
			0xFFFFFFFFu.toInt(), true
		)
		//$ if >=26 'graphics.text(' else 'graphics.drawString('
		graphics.text(
			this.font,
			Component.translatable("config.scope.fallback.description.1"),
			40, 80 - this.font.lineHeight - 10,
			0x5FFFFFFFu.toInt(), true
		)
		//$ if >=26 'graphics.text(' else 'graphics.drawString('
		graphics.text(
			this.font,
			Component.translatable("config.scope.fallback.description.2"),
			40, 80,
			0x5FFFFFFFu.toInt(), true
		)
	}
}