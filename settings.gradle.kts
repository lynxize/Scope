pluginManagement {
	repositories {
		mavenCentral()
		maven("https://maven.fabricmc.net/")
		maven("https://maven.neoforged.net/releases")
		gradlePluginPortal()
	}

	plugins {
		kotlin("jvm") version providers.gradleProperty("kotlin_version").get()
		kotlin("plugin.serialization") version providers.gradleProperty("kotlin_version").get()
		//id("com.gradleup.shadow") version providers.gradleProperty("shadow_version").get()
		id("net.neoforged.gradle.userdev") version providers.gradleProperty("neoforge_userdev_version").get()
		id("net.fabricmc.fabric-loom") version providers.gradleProperty("fabric_loom_version").get()
	}
}

rootProject.name = "Scope"

plugins {
	id("dev.kikugie.stonecutter") version providers.gradleProperty("stonecutter_version").get()
}

stonecutter {
	shared {
		fun mc(loader: String, vararg versions: String) = versions.forEach {
			version("$it-$loader", it).buildscript = "build.$loader.gradle.kts"
		}
		mc("fabric","26.2")
		mc("neoforge", "26.2")
	}
	create(rootProject)
}