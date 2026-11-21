package dev.lynxize.scopemod

import com.mojang.blaze3d.platform.InputConstants
import dev.lynxize.scopemod.ScopeMod.identifier
import net.minecraft.client.KeyMapping

object Keybinds {
	private val CATEGORY =
		//$ if >1.21.1 'KeyMapping.Category.register(identifier("general"))' else '"key.category.scope.general"'
		KeyMapping.Category.register(identifier("general"))

	private val type =
		//$ if >=26.3 'InputConstants.Type.KEYBOARD' else 'InputConstants.Type.KEYSYM'
		InputConstants.Type.KEYBOARD

	val zoom = KeyMapping("key.scope.zoom", type, InputConstants.KEY_C, CATEGORY)
	val increaseZoom = KeyMapping("key.scope.increase", type, InputConstants.UNKNOWN.value, CATEGORY)
	val decreaseZoom = KeyMapping("key.scope.decrease", type, InputConstants.UNKNOWN.value, CATEGORY)
	val resetZoom = KeyMapping("key.scope.reset", type, InputConstants.UNKNOWN.value, CATEGORY)

	val all = arrayOf(zoom, increaseZoom, decreaseZoom, resetZoom)
}