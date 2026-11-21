package dev.lynxize.scopemod

import dev.lynxize.scopemod.config.ConfigFallbackScreen
import dev.lynxize.scopemod.config.ConfigHandler
import dev.lynxize.scopemod.config.createYaclConfigScreen
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object ScopeMod {
	const val MOD_ID = "scope"
	const val MOD_NAME = "Scope"

	val logger: Logger = LoggerFactory.getLogger(MOD_NAME)

	lateinit var platform: ModPlatform

	val ZOOM_OVERLAY = identifier("textures/zoom_overlay.png")

	var shouldOpenConfigScreen = false

	fun identifier(path: String) = Identifier.fromNamespaceAndPath(MOD_ID, path)


	fun init(platform: ModPlatform) {
		check(!this::platform.isInitialized)

		logger.info("$MOD_NAME on ${platform.platformName} :3")
		this.platform = platform

		ConfigHandler.loadConfig()
		platform.init()
		platform.setTickCallback(::onClientTick)
		platform.setFrameCallback(ZoomLogic::update)
	}

	private fun onClientTick() {
		// exists because opening a screen in the context of a command is pain
		if (shouldOpenConfigScreen) {
			val client = Minecraft.getInstance()
			//$ if 1.21.1 'client.setScreen(getConfigScreen())' else 'client.setScreenAndShow(getConfigScreen())'
			client.setScreenAndShow(getConfigScreen())
			shouldOpenConfigScreen = false
		}
	}

	fun getConfigScreen(parent: Screen? = null): Screen {
		return if (platform.isYaclPresent()) createYaclConfigScreen(parent)
		else ConfigFallbackScreen(parent)
	}
}