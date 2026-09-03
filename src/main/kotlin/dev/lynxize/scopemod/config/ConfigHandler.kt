package dev.lynxize.scopemod.config

import dev.lynxize.scopemod.ScopeMod
import dev.lynxize.scopemod.ScopeMod.logger
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlin.io.path.readText
import kotlin.io.path.writeText


object ConfigHandler {
	@JvmStatic
	var values: ConfigurableValues = ConfigurableValues()

	private val json = Json {
		allowComments = true
		allowTrailingComma = true
		prettyPrint = true
		ignoreUnknownKeys = true
		@OptIn(ExperimentalSerializationApi::class)
		namingStrategy = JsonNamingStrategy.SnakeCase
	}

	private fun applyDefaultConfig() {
		values = ConfigurableValues()
	}

	fun saveConfig() {
		try {
			ScopeMod.platform.getConfigPath().writeText(
				json.encodeToString(values)
			)
			logger.info("Saved configuration")
		} catch (e: Exception) {
			e.printStackTrace()
			logger.warn("Could not save config!")
		}
	}

	fun loadConfig() {
		try {
			var config = json.decodeFromString(
				VersionedConfig.serializer(),
				ScopeMod.platform.getConfigPath().readText()
			)

			// migrate if necessary
			val current = VersionedConfig.currentVersion
			if (config.CONFIG_VERSION != current) {
				logger.warn("Config version mismatch! Found: ${config.CONFIG_VERSION}, current: $current")
				check(config.CONFIG_VERSION < current) { "Cannot migrate config backward" }

				while (config.CONFIG_VERSION < current) {
					val old = config
					config = config.migrateForward()
					logger.info("Migrated $old to $config")
				}
			}

			check(VersionedConfig.versions[current]!!.isInstance(config))

			values = config as ConfigurableValues
			logger.info("Loaded existing configuration")

		} catch (e: Exception) {
			e.printStackTrace()
			logger.warn("Could not load config! Using default values")
			applyDefaultConfig()
		}
	}
}