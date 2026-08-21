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

	lateinit var platform: Platform

	val ZOOM_OVERLAY = identifier("textures/zoom_overlay.png")

	var shouldOpenConfigScreen = false

	fun identifier(path: String) = Identifier.fromNamespaceAndPath(MOD_ID, path)


	fun init(platform: Platform) {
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

		// todo: might want to check this more often than per tick
		// (though stepping would need to account for frame time)
		if (ZoomLogic.isZooming) {
			if (Keybinds.decreaseZoom.isDown) ZoomLogic.stepZoomDivisor(false)
			if (Keybinds.increaseZoom.isDown) ZoomLogic.stepZoomDivisor(true)
			if (Keybinds.resetZoom.isDown || !Keybinds.zoom.isDown)
				ZoomLogic.targetZoomDivisor = ConfigHandler.values.targetZoomDivisor
		}

		if (ConfigHandler.values.playSoundOnZoom) {
			if (!ZoomLogic.isZooming && Keybinds.zoom.isDown)
				client.player?.playSound(SoundEvents.SPYGLASS_USE, 1f, 1f)

			if (ZoomLogic.isZooming && !Keybinds.zoom.isDown)
				client.player?.playSound(SoundEvents.SPYGLASS_STOP_USING, 1f, 1f)
		}

		ZoomLogic.isZooming = Keybinds.zoom.isDown
	}
}