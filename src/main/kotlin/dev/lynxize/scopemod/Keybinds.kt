package dev.lynxize.scopemod

import com.mojang.blaze3d.platform.InputConstants
import dev.lynxize.scopemod.ScopeMod.identifier
import net.minecraft.client.KeyMapping
import org.lwjgl.glfw.GLFW


object Keybinds {
	private val CATEGORY = KeyMapping.Category.register(identifier("general"))

	val zoom =
		KeyMapping("key.scope.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY)

	val increaseZoom =
		KeyMapping("key.scope.increase", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.value, CATEGORY)

	val decreaseZoom =
		KeyMapping("key.scope.decrease", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.value, CATEGORY)

	val resetZoom =
		KeyMapping("key.scope.reset", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.value, CATEGORY)

	val all = arrayOf(zoom, increaseZoom, decreaseZoom, resetZoom)
}