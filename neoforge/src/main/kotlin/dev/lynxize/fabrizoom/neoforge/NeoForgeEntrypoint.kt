package dev.lynxize.fabrizoom.neoforge

import dev.lynxize.fabrizoom.FabriZoom
import dev.lynxize.fabrizoom.config.createConfigScreen
import net.minecraft.client.gui.screens.Screen
import net.neoforged.fml.ModContainer
import net.neoforged.fml.ModLoadingContext
import net.neoforged.fml.common.Mod
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.client.gui.IConfigScreenFactory


@Mod("fabrizoom")
object NeoForgeEntrypoint {
	init {
		if (FMLEnvironment.getDist().isClient) {
			FabriZoom.init(NeoForgePlatform())
		}

		ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory::class.java) {
			IConfigScreenFactory { _: ModContainer, parent: Screen? ->
				createConfigScreen(parent)
			}
		}
	}
}