package dev.lynxize.fabrizoom.neoforge

import com.mojang.brigadier.builder.LiteralArgumentBuilder.literal
import dev.lynxize.fabrizoom.FabriZoom
import dev.lynxize.fabrizoom.Keybinds
import dev.lynxize.fabrizoom.Platform
import dev.lynxize.fabrizoom.config.createConfigScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.commands.CommandSourceStack
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModContainer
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

class NeoForgePlatform : Platform {
	override val platformName: String = "NeoForge"

	private var onTickCallback: (() -> Unit)? = null
	private var onFrameCallback: ((Float) -> Unit)? = null

	override fun getConfigPath(): Path = FMLPaths.CONFIGDIR.get().resolve("fabrizoom.json")

	override fun setTickCallback(onTick: () -> Unit) {
		onTickCallback = onTick
	}

	override fun setFrameCallback(onFrame: (Float) -> Unit) {
		onFrameCallback = onFrame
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
			fun onAddClientCommands(event: RegisterClientCommandsEvent) = event.dispatcher.register(literal<CommandSourceStack>("fabrizoom").executes {
					FabriZoom.shouldOpenConfigScreen = true
					1
				})
		})

		MOD_CONTEXT.getKEventBus().register(object {
			@SubscribeEvent
			fun onAddKeybinds(event: RegisterKeyMappingsEvent) = Keybinds.all.forEach { event.register(it) }
		})

		ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory::class.java) {
			IConfigScreenFactory { _: ModContainer, parent: Screen? ->
				createConfigScreen(parent)
			}
		}
	}
}