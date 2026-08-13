package dev.lynxize.fabrizoom.fabric

import dev.lynxize.fabrizoom.FabriZoom
import dev.lynxize.fabrizoom.Keybinds
import dev.lynxize.fabrizoom.Platform
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import java.nio.file.Path


class FabricPlatform : Platform {
	override val platformName = "Fabric"
	override fun getConfigPath(): Path = FabricLoader.getInstance().configDir.resolve("fabrizoom.json")
	override fun registerKeybinds() = Keybinds.all.forEach { KeyBindingHelper.registerKeyBinding(it) }
	override fun registerTick(onTick: (Minecraft) -> Unit) = ClientTickEvents.END_CLIENT_TICK.register(onTick)
	override fun registerCommand() {
		ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
			dispatcher.register(
				ClientCommandManager.literal("fabrizoom").executes {
					FabriZoom.shouldOpenConfigScreen = true
					1
				}
			)
		}
	}
}