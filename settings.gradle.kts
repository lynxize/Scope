pluginManagement {
	repositories {
		mavenCentral()
		maven("https://maven.fabricmc.net/")
		maven("https://maven.architectury.dev/")
		maven("https://maven.minecraftforge.net/")
		gradlePluginPortal()
	}

	plugins {
		kotlin("jvm") version providers.gradleProperty("kotlin_version").get()
		kotlin("plugin.serialization") version providers.gradleProperty("kotlin_version").get()
		id("architectury-plugin") version providers.gradleProperty("architectury_gradle_plugin_version").get()
		id("dev.architectury.loom-no-remap") version providers.gradleProperty("architectury_loom_version").get()
		id("com.gradleup.shadow") version providers.gradleProperty("shadow_version").get()
	}
}

rootProject.name = "fabrizoom"

include("common", "fabric", "neoforge")