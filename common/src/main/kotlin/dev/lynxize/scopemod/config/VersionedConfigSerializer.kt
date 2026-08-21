package dev.lynxize.scopemod.config

import dev.lynxize.scopemod.ScopeMod.logger
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.serializer

object VersionedConfigSerializer : JsonContentPolymorphicSerializer<ConfigVersion>(ConfigVersion::class) {
	override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ConfigVersion> {
		val version = element.jsonObject["config_version"]?.jsonPrimitive?.intOrNull ?: run {
			logger.info("Found no config version, assuming v3")
			3
		}

		@OptIn(InternalSerializationApi::class)
		return ConfigVersion.versions[version]!!.serializer()
	}
}