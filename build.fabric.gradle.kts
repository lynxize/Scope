plugins {
	id("net.fabricmc.fabric-loom")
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


version = property("mod_version") as String
group = property("maven_group") as String
base.archivesName = property("archives_base_name") as String

val javaVersion = (property("java_version") as String).toInt()
kotlin.jvmToolchain(javaVersion)
java.toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))

dependencies {
	minecraft("net.minecraft:minecraft:${property("minecraft_version")}")

	implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
	implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
	implementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")

	implementation("dev.isxander:yet-another-config-lib:${property("yacl_version")}-fabric")
	implementation("com.terraformersmc:modmenu:${property("fabric_mod_menu_version")}")
}

sourceSets.main.get().kotlin.exclude("**/neoforge/*")

tasks {
	processResources {
		fun prop(name: String) = project.property(name) as String

		filesMatching("fabric.mod.json") {
			expand(
				"mod_version" to project.version,
				"minecraft_version" to prop("minecraft_version"),
				"modmenu_version" to prop("fabric_mod_menu_version"),
				"fabric_kotlin_version" to prop("fabric_kotlin_version"),
				"fabric_loader_version" to prop("fabric_loader_version")
			)
		}
		exclude("META-INF/neoforge.mods.toml")
	}

	jar {
		archiveClassifier.set("fabric")
	}
}