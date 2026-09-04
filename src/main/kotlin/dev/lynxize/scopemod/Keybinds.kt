package dev.lynxize.scopemod

import com.mojang.blaze3d.platform.InputConstants
import dev.lynxize.scopemod.ScopeMod.identifier
import net.minecraft.client.KeyMapping

object Keybinds {
	private val CATEGORY = KeyMapping.Category.register(identifier("general"))

	private val type =
		//$ if >=26.3 'InputConstants.Type.KEYBOARD' else 'InputConstants.Type.KEYSYM'
		InputConstants.Type.KEYBOARD

	private val c =
		//$ if >=26.3 'org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_C' else 'org.lwjgl.glfw.GLFW.GLFW_KEY_C'
		org.lwjgl.sdl.SDLScancode.SDL_SCANCODE_C

	val zoom = KeyMapping("key.scope.zoom", type, c, CATEGORY)
	val increaseZoom = KeyMapping("key.scope.increase", type, InputConstants.UNKNOWN.value, CATEGORY)
	val decreaseZoom = KeyMapping("key.scope.decrease", type, InputConstants.UNKNOWN.value, CATEGORY)
	val resetZoom = KeyMapping("key.scope.reset", type, InputConstants.UNKNOWN.value, CATEGORY)

	val all = arrayOf(zoom, increaseZoom, decreaseZoom, resetZoom)
}