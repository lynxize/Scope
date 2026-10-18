pluginManagement {
	repositories {
		maven("https://maven.fabricmc.net/")
		maven("https://maven.neoforged.net/releases")
		maven("https://maven.kikugie.dev/releases")
		gradlePluginPortal()
	}

	plugins {
		id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
		kotlin("jvm") version providers.gradleProperty("kotlin_version").get()
		kotlin("plugin.serialization") version providers.gradleProperty("kotlin_version").get()
		//id("net.neoforged.gradle.userdev") version providers.gradleProperty("neoforge_userdev_version").get()
		id("net.neoforged.moddev") version providers.gradleProperty("neoforge_moddev_version").get()
	}
}

rootProject.name = "Scope"

plugins {
	id("dev.kikugie.stonecutter") version providers.gradleProperty("stonecutter_version").get()
	id("dev.kikugie.loom-back-compat") version providers.gradleProperty("loom_compat_version").get()
}

stonecutter {
	shared {
		fun mc(loader: String, vararg versions: String) = versions.forEach {
			version("$it-$loader", it).buildscript = "build.$loader.gradle.kts"
		}
		mc("fabric","1.21.11", "26.1", "26.2", "26.3")
		mc("neoforge", "1.21.11", "26.1", "26.2", "26.3")
	}
	create(rootProject)
}