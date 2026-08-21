package dev.lynxize.scopemod.fabric

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import dev.lynxize.scopemod.ScopeMod
import net.minecraft.client.gui.screens.Screen

class ModMenuIntegration : ModMenuApi {
	override fun getModConfigScreenFactory(): ConfigScreenFactory<*> {
		return ConfigScreenFactory { parent: Screen? -> ScopeMod.getConfigScreen(parent) }
	}
}