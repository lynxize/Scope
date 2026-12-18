plugins {
	id("dev.kikugie.loom-back-compat")
	kotlin("jvm")
	kotlin("plugin.serialization")
	java
}

repositories {
	maven(uri("https://maven.fabricmc.net/"))
	maven(uri("https://maven.terraformersmc.com/"))
	maven(uri("https://maven.isxander.dev/releases"))
	mavenCentral()
}

sourceSets.main.get().kotlin.exclude("**/neoforge/*")

version = property("mod_version") as String + "+" + property("minecraft_version")
group = property("maven_group") as String
base.archivesName = property("archives_base_name") as String

val javaVersion = (property("java_version") as String).toInt()
kotlin.jvmToolchain(javaVersion)
java.toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))

// todo: don't duplicate these between here and neoforge
stonecutter {
	replacements.string(current.parsed < "26") {
		replace("GuiGraphicsExtractor", "GuiGraphics")
		replace("extractCameraOverlays", "renderCameraOverlays")
		replace("extractTextureOverlay", "renderTextureOverlay")
	}
	replacements.string(current.parsed < "1.21.11") {
		replace("Identifier", "ResourceLocation")
	}
	val loader = "fabric"
	constants.match(loader, "fabric", "neoforge")
}

dependencies {
	minecraft("com.mojang:minecraft:${property("minecraft_version")}")

	if(sc.current.parsed < "26") {
		mappings(loom.officialMojangMappings())
	}

	modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
	modImplementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")

	modImplementation("dev.isxander:yet-another-config-lib:${property("yacl_version")}-fabric")
	modImplementation("com.terraformersmc:modmenu:${property("fabric_mod_menu_version")}")
}

tasks {
	processResources {
		fun prop(name: String) = project.property(name) as String

		filesMatching("scope.mixins.json") {
			expand(
				"java_version" to prop("java_version"),
			)
		}
		filesMatching("fabric.mod.json") {
			expand(
				"mod_version" to project.version,
				"minecraft_version" to prop("minecraft_version"),
				"modmenu_version" to prop("fabric_mod_menu_version"),
				"fabric_kotlin_version" to prop("fabric_kotlin_version"),
				"fabric_loader_version" to prop("fabric_loader_version"),
				"fabric_key_api" to if (sc.current.parsed >= "26") "fabric-key-mapping-api-v1" else "fabric-key-binding-api-v1"
			)
		}
		exclude("META-INF/neoforge.mods.toml")
	}

	loomx.modJar {
		archiveClassifier.set("fabric")
		from(rootProject.projectDir.resolve("LICENSE"))
	}
}