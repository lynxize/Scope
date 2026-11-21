package dev.lynxize.scopemod.fabric

import dev.lynxize.scopemod.Keybinds
import dev.lynxize.scopemod.ModPlatform
import dev.lynxize.scopemod.ScopeMod
import dev.lynxize.scopemod.commands
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Path


class FabricPlatform : ModPlatform {
	override val platformName = "Fabric"

	private var onTickCallback: (() -> Unit)? = null
	private var onFrameCallback: (() -> Unit)? = null

	override fun getConfigPath(): Path =
		FabricLoader.getInstance().configDir.resolve("${ScopeMod.MOD_ID}.json")

	override fun setTickCallback(onTick: () -> Unit) {
		onTickCallback = onTick
	}

	override fun setFrameCallback(onFrame: () -> Unit) {
		onFrameCallback = onFrame
	}

	override fun isYaclPresent(): Boolean {
		return FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")
	}

	override fun init() {
		ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
			dispatcher.register(
				commands<FabricClientCommandSource>(FabricClientCommandSource::sendFeedback)
			)
		}

		//? if >=26.2
		net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents.END_EXTRACTION.register { _ ->
		//? if 26.1
		//net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.END_EXTRACTION.register { _ ->
		//? if >1.21.1 <26
		//net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.END_EXTRACTION.register { _ ->
		//? if 1.21.1
		//net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.END.register { _ ->
			onFrameCallback?.invoke()
		}

		ClientTickEvents.END_CLIENT_TICK.register { _ ->
			onTickCallback?.invoke()
		}

		Keybinds.all.forEach {
			//? if >=26
			net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(it)
			//? if <26
			//net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(it)
		}
	}
}