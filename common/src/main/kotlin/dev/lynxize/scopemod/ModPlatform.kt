package dev.lynxize.scopemod

import java.nio.file.Path

interface ModPlatform {
	val platformName: String

	fun init()
	fun getConfigPath(): Path
	fun isYaclPresent(): Boolean
	fun setTickCallback(onTick: () -> Unit)
	fun setFrameCallback(onFrame: (Float) -> Unit)
}