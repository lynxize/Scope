package dev.lynxize.scopemod.fabric

import dev.lynxize.scopemod.ScopeMod
import net.fabricmc.api.ClientModInitializer

@Suppress("unused")
class FabricEntrypoint : ClientModInitializer {
	override fun onInitializeClient() {
		ScopeMod.init(FabricPlatform())
	}
}