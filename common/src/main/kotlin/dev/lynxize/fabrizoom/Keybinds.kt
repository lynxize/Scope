package dev.lynxize.fabrizoom

import com.mojang.blaze3d.platform.InputConstants
import dev.lynxize.fabrizoom.FabriZoom.identifier
import net.minecraft.client.KeyMapping
import org.lwjgl.glfw.GLFW


object Keybinds {
	private val CATEGORY = KeyMapping.Category.register(identifier("keybinds")) // FIXME: REGISTRATION HACK

	val zoom =
		KeyMapping("key.fabrizoom.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY)

	val increaseZoom =
		KeyMapping("key.fabrizoom.increase", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.value, CATEGORY)

	val decreaseZoom =
		KeyMapping("key.fabrizoom.decrease", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.value, CATEGORY)

	val resetZoom =
		KeyMapping("key.fabrizoom.reset", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.value, CATEGORY)

	val all = arrayOf(zoom, increaseZoom, decreaseZoom, resetZoom)
}