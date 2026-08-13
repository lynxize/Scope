package dev.lynxize.fabrizoom.fabric

import dev.lynxize.fabrizoom.FabriZoom
import net.fabricmc.api.ClientModInitializer

@Suppress("unused")
class FabricEntrypoint : ClientModInitializer {
	override fun onInitializeClient() {
		FabriZoom.init(FabricPlatform())
	}
}