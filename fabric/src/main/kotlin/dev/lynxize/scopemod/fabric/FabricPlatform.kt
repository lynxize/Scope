package dev.lynxize.scopemod.fabric

import dev.lynxize.scopemod.Keybinds
import dev.lynxize.scopemod.ModPlatform
import dev.lynxize.scopemod.commands
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Path


class FabricPlatform : ModPlatform {
	override val platformName = "Fabric"

	private var onTickCallback: (() -> Unit)? = null
	private var onFrameCallback: ((Float) -> Unit)? = null

	override fun getConfigPath(): Path = FabricLoader.getInstance().configDir.resolve("scope.json")

	override fun setTickCallback(onTick: () -> Unit) {
		onTickCallback = onTick
	}

	override fun setFrameCallback(onFrame: (Float) -> Unit) {
		onFrameCallback = onFrame
	}

	override fun isYaclPresent(): Boolean {
		return FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")
	}

	override fun init() {
		ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
			dispatcher.register(commands<FabricClientCommandSource>(
				FabricClientCommandSource::sendFeedback
			))
		}

		LevelExtractionEvents.END_EXTRACTION.register { ctx ->
			val delta = ctx.deltaTracker().realtimeDeltaTicks
			onFrameCallback?.invoke(delta)
		}

		ClientTickEvents.END_CLIENT_TICK.register { _ ->
			onTickCallback?.invoke()
		}

		Keybinds.all.forEach { KeyMappingHelper.registerKeyMapping(it) }
	}
}