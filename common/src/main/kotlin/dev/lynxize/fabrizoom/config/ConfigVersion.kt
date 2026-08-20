package dev.lynxize.fabrizoom.config

import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable(with = VersionedConfigSerializer::class)
sealed interface ConfigVersion {
	@Suppress("PropertyName")
	val CONFIG_VERSION: Int

	fun migrateForward(): ConfigVersion = throw UnsupportedOperationException()

	// small reflection crimes
	companion object {
		@Suppress("NO_REFLECTION_IN_CLASS_PATH") // I think both kff and flk include it?
		val versions: Map<Int, KClass<out ConfigVersion>> = ConfigVersion::class.sealedSubclasses.associateBy { v ->
			val instance = v.java.constructors.find { it.parameterCount == 0 && it.canAccess(null) }!!.newInstance()
			v.java.getDeclaredField("CONFIG_VERSION").also { it.isAccessible = true }.get(instance) as Int
		}
		val currentVersion = versions.keys.max()

		// sanity check
		init {
			check(ConfigurableValues::class == versions[currentVersion])
		}
	}
}