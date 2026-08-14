package dev.lynxize.fabrizoom.fabric

import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import dev.lynxize.fabrizoom.FabriZoom
import dev.lynxize.fabrizoom.Keybinds
import dev.lynxize.fabrizoom.Platform
import dev.lynxize.fabrizoom.commands
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.commands.CommandSourceStack
import java.nio.file.Path


class FabricPlatform : Platform {
	override val platformName = "Fabric"

	private var onTickCallback: (() -> Unit)? = null
	private var onFrameCallback: ((Float) -> Unit)? = null

	override fun getConfigPath(): Path = FabricLoader.getInstance().configDir.resolve("fabrizoom.json")

	override fun setTickCallback(onTick: () -> Unit) {
		onTickCallback = onTick
	}

	override fun setFrameCallback(onFrame: (Float) -> Unit) {
		onFrameCallback = onFrame
	}

	override fun init() {
		ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
			dispatcher.register(commands<FabricClientCommandSource>(
				FabricClientCommandSource::sendFeedback
			))
		}

		LevelExtractionEvents.END_EXTRACTION.register { it ->
			val delta = it.deltaTracker().realtimeDeltaTicks
			onFrameCallback?.invoke(delta)
		}

		ClientTickEvents.END_CLIENT_TICK.register { _ ->
			onTickCallback?.invoke()
		}

		Keybinds.all.forEach { KeyMappingHelper.registerKeyMapping(it) }
	}
}