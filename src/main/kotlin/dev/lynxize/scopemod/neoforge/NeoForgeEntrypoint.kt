package dev.lynxize.scopemod.neoforge

import dev.lynxize.scopemod.ScopeMod
import net.neoforged.fml.common.Mod
import net.neoforged.fml.loading.FMLEnvironment


@Suppress("unused")
@Mod(ScopeMod.MOD_ID)
object NeoForgeEntrypoint {
	init {
		//$ if >=1.21.11 'if (FMLEnvironment.getDist().isClient) {' else 'if (FMLEnvironment.dist.isClient) {'
		if (FMLEnvironment.getDist().isClient) {
			ScopeMod.init(NeoForgePlatform())
		}
	}
}