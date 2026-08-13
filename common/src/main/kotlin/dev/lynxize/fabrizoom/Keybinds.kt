package dev.lynxize.fabrizoom

import com.mojang.blaze3d.platform.InputConstants
import dev.lynxize.fabrizoom.FabriZoom.identifier
import net.minecraft.client.KeyMapping
import org.lwjgl.glfw.GLFW


/**
 * Handles the mod's zoom-related keybinds
 */
object Keybinds {
	/** Translation key for the keybind category */
	private val CATEGORY = KeyMapping.Category.register(identifier("keybinds")) // FIXME: REGISTRATION HACK

	/** The primary key for zooming */
	val zoomKey = KeyMapping("key.fabrizoom.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY)

	/** The key to increase the zoom divisor */
	val increaseKey =
		KeyMapping("key.fabrizoom.increase", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.value, CATEGORY)

	/** The key to decrease the zoom divisor */
	val decreaseKey =
		KeyMapping("key.fabrizoom.decrease", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.value, CATEGORY)

	/** The key to reset the zoom divisor */
	val resetKey = KeyMapping("key.fabrizoom.reset", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.value, CATEGORY)

	val all = arrayOf(zoomKey, increaseKey, decreaseKey, resetKey)
}