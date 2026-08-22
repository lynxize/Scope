package dev.lynxize.scopemod.neoforge

import dev.lynxize.scopemod.ScopeMod
import net.neoforged.fml.common.Mod
import net.neoforged.fml.loading.FMLEnvironment


@Mod(ScopeMod.MOD_ID)
object NeoForgeEntrypoint {
	init {
		if (FMLEnvironment.getDist().isClient) {
			ScopeMod.init(NeoForgePlatform())
		}
	}
}