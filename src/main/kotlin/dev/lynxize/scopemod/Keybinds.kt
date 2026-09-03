package dev.lynxize.scopemod

import com.mojang.blaze3d.platform.InputConstants
import dev.lynxize.scopemod.ScopeMod.identifier
import net.minecraft.client.KeyMapping

object Keybinds {
	private val CATEGORY = KeyMapping.Category.register(identifier("general"))

	//? if >=26.3
	private val type = InputConstants.Type.KEYBOARD
	//? if <26.3
	//private val type = InputConstants.Type.KEYSYM

	//? if >=26.3
	val zoom = KeyMapping("key.scope.zoom", type, org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_C, CATEGORY)
	//? if <26.3
	//val zoom = KeyMapping("key.scope.zoom", type, org.lwjgl.glfw.GLFW.GLFW_KEY_C, CATEGORY)

	val increaseZoom = KeyMapping("key.scope.increase", type, InputConstants.UNKNOWN.value, CATEGORY)
	val decreaseZoom = KeyMapping("key.scope.decrease", type, InputConstants.UNKNOWN.value, CATEGORY)
	val resetZoom = KeyMapping("key.scope.reset", type, InputConstants.UNKNOWN.value, CATEGORY)

	val all = arrayOf(zoom, increaseZoom, decreaseZoom, resetZoom)
}