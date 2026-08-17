package dev.lynxize.fabrizoom.config

import dev.lynxize.fabrizoom.FabriZoom
import dev.lynxize.fabrizoom.FabriZoom.logger
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import kotlinx.serialization.json.encodeToStream
import java.nio.file.StandardOpenOption
import kotlin.io.path.outputStream
import kotlin.io.path.readText


@OptIn(ExperimentalSerializationApi::class)
object ConfigHandler {
	@JvmStatic
	var values: ConfigurableValues = ConfigurableValues()

	private val json = Json {
		allowComments = true
		allowTrailingComma = true
		prettyPrint = true
		ignoreUnknownKeys = true
		namingStrategy = JsonNamingStrategy.SnakeCase
	}

	private fun applyDefaultConfig() {
		values = ConfigurableValues()
	}

	fun saveConfig() {
		try {
			json.encodeToStream(
				values,
				FabriZoom.platform.getConfigPath().outputStream(
					StandardOpenOption.TRUNCATE_EXISTING,
					StandardOpenOption.CREATE
				)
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
				ConfigVersion.serializer(),
				FabriZoom.platform.getConfigPath().readText()
			)

			// migrate if necessary
			val current = ConfigVersion.currentVersion
			if (config.CONFIG_VERSION != current) {
				logger.warn("Config version mismatch! Found: ${config.CONFIG_VERSION}, current: $current")
				check(config.CONFIG_VERSION < current) { "Cannot migrate config backward" }

				while (config.CONFIG_VERSION < current) {
					val old = config
					config = config.migrateForward()
					logger.info("Migrated $old to $config")
				}
			}

			check(ConfigVersion.versions[current]!!.isInstance(config))

			values = config as ConfigurableValues
			logger.info("Loaded existing configuration")

		} catch (e: Exception) {
			e.printStackTrace()
			logger.warn("Could not load config! Using default values")
			applyDefaultConfig()
		}
	}
}