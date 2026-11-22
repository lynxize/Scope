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
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import net.neoforged.neoforge.common.NeoForge
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_CONTEXT
import java.nio.file.Path

class NeoForgePlatform : ModPlatform {
	override val platformName: String = "NeoForge"

	private var onTickCallback: (() -> Unit)? = null
	private var onFrameCallback: (() -> Unit)? = null

	override fun getConfigPath(): Path =
		FMLPaths.CONFIGDIR.get().resolve("${ScopeMod.MOD_ID}.json")

	override fun setTickCallback(onTick: () -> Unit) {
		onTickCallback = onTick
	}

	override fun setFrameCallback(onFrame: () -> Unit) {
		onFrameCallback = onFrame
	}

	override fun isYaclPresent(): Boolean {
		return ModList.get().isLoaded("yet_another_config_lib_v3")
	}

	@Suppress("unused")
	override fun init() {
		NeoForge.EVENT_BUS.register(object {
			@SubscribeEvent
			fun onClientTick(event: ClientTickEvent.Post) {
				onTickCallback?.invoke()
			}

			@SubscribeEvent
			fun onExtractRenderState(
				//$ if >=1.21.11 'event: net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent' else 'event: net.neoforged.neoforge.client.event.RenderLevelStageEvent'
				event: net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent
			) {
				onFrameCallback?.invoke()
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