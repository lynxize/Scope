package dev.lynxize.scopemod

import dev.lynxize.scopemod.config.ConfigHandler
import dev.lynxize.scopemod.config.createConfigScreen
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvents
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object ScopeMod {
	const val MOD_ID = "scope"
	val logger: Logger = LoggerFactory.getLogger("Scope")

	lateinit var platform: ModPlatform

	val ZOOM_OVERLAY = identifier("textures/zoom_overlay.png")

	var shouldOpenConfigScreen = false

	fun identifier(path: String) = Identifier.fromNamespaceAndPath(MOD_ID, path)


	fun init(platform: ModPlatform) {
		check(!this::platform.isInitialized)

		logger.info("Scope on ${platform.platformName} :3")
		this.platform = platform

		ConfigHandler.loadConfig()
		platform.init()
		platform.setTickCallback(::onClientTick)
		platform.setFrameCallback(ZoomLogic::update)
	}

	private fun onClientTick() {
		val client = Minecraft.getInstance()

		if (shouldOpenConfigScreen) {
			// exists because opening a screen in the context of a command is pain
			client.setScreenAndShow(createConfigScreen(null))
			shouldOpenConfigScreen = false
		}
	}
}