package dev.lynxize.scopemod.neoforge

import dev.lynxize.scopemod.Keybinds
import dev.lynxize.scopemod.ModPlatform
import dev.lynxize.scopemod.ScopeMod
import dev.lynxize.scopemod.commands
import net.minecraft.client.gui.screens.Screen
import net.minecraft.commands.CommandSourceStack
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModContainer
import net.neoforged.fml.ModList
import net.neoforged.fml.ModLoadingContext
import net.neoforged.fml.loading.FMLPaths
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import net.neoforged.neoforge.common.NeoForge
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_CONTEXT
import java.nio.file.Path

class NeoForgePlatform : ModPlatform {
	override val platformName: String = "NeoForge"

	private var onTickCallback: (() -> Unit)? = null
	private var onFrameCallback: ((Float) -> Unit)? = null

	override fun getConfigPath(): Path = FMLPaths.CONFIGDIR.get().resolve("scope.json")

	override fun setTickCallback(onTick: () -> Unit) {
		onTickCallback = onTick
	}

	override fun setFrameCallback(onFrame: (Float) -> Unit) {
		onFrameCallback = onFrame
	}

	override fun isYaclPresent(): Boolean {
		return ModList.get().isLoaded("yet_another_config_lib_v3")
	}

	override fun init() {
		NeoForge.EVENT_BUS.register(object {
			@SubscribeEvent
			fun onClientTick(event: ClientTickEvent.Post) {
				onTickCallback?.invoke()
			}

			@SubscribeEvent
			fun onExtractRenderState(event: ExtractLevelRenderStateEvent) {
				onFrameCallback?.invoke(event.deltaTracker.realtimeDeltaTicks)
			}

			@SubscribeEvent
			fun onAddClientCommands(event: RegisterClientCommandsEvent) = event.dispatcher.register(
				commands(CommandSourceStack::sendSystemMessage)
			)
		})

		MOD_CONTEXT.getKEventBus().register(object {
			@SubscribeEvent
			fun onAddKeybinds(event: RegisterKeyMappingsEvent) = Keybinds.all.forEach { event.register(it) }
		})

		ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory::class.java) {
			IConfigScreenFactory { _: ModContainer, parent: Screen? ->
				ScopeMod.getConfigScreen(parent)
			}
		}
	}
}