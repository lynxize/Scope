package dev.lynxize.fabrizoom.config

import dev.lynxize.fabrizoom.FabriZoom
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.serializer

object ConfigSerializer : JsonContentPolymorphicSerializer<ConfigVersion>(ConfigVersion::class) {
	override fun selectDeserializer(element: JsonElement): DeserializationStrategy<ConfigVersion> {
		val version = element.jsonObject["CONFIG_VERSION"]?.jsonPrimitive?.intOrNull ?: run {
			FabriZoom.logger.info("Found no config version, assuming v3")
			3
		}

		@OptIn(InternalSerializationApi::class)
		return ConfigVersion.versions[version]!!.serializer()
	}
}