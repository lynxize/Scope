package dev.lynxize.fabrizoom.neoforge

import dev.lynxize.fabrizoom.FabriZoom
import net.neoforged.fml.common.Mod
import net.neoforged.fml.loading.FMLEnvironment


@Mod("fabrizoom")
object NeoForgeEntrypoint {
	init {
		if (FMLEnvironment.getDist().isClient) {
			FabriZoom.init(NeoForgePlatform())
		}
	}
}