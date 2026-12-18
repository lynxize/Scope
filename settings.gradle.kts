pluginManagement {
	repositories {
		maven("https://maven.fabricmc.net/")
		maven("https://maven.neoforged.net/releases")
		maven("https://maven.kikugie.dev/releases")
		gradlePluginPortal()
	}

	infix fun PluginDependencySpec.byProp(property: String) =
		this version providers.gradleProperty(property).get()

	plugins {
		id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
		kotlin("jvm") byProp "kotlin_version"
		kotlin("plugin.serialization") byProp "kotlin_version"
		//id("net.neoforged.gradle.userdev") byProp "neoforge_userdev_version"
		id("net.neoforged.moddev") byProp "neoforge_moddev_version"
	}
}

rootProject.name = "Scope"

plugins {
	infix fun PluginDependencySpec.byProp(property: String) =
		this version providers.gradleProperty(property).get()

	id("dev.kikugie.stonecutter") byProp "stonecutter_version"
	id("dev.kikugie.loom-back-compat") byProp "loom_compat_version"
}

stonecutter {
	shared {
		fun mc(loader: String, vararg versions: String) = versions.forEach {
			version("$it-$loader", it).buildscript = "build.$loader.gradle.kts"
		}
		mc("fabric","1.21.1", "1.21.11", "26.1", "26.2", "26.3", "26.4")
		mc("neoforge", "1.21.1", "1.21.11", "26.1", "26.2", "26.3", "26.4")
	}
	create(rootProject)
}