package dev.lynxize.scopemod

import java.nio.file.Path

interface Platform {
	val platformName: String

	fun init()
	fun getConfigPath(): Path
	fun setTickCallback(onTick: () -> Unit)
	fun setFrameCallback(onFrame: (Float) -> Unit)
}