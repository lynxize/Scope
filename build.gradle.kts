import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar.Companion.shadowJar

plugins {
	kotlin("jvm")
	java

	id("architectury-plugin")
	id("dev.architectury.loom-no-remap") apply false
	id("com.gradleup.shadow") apply false
	kotlin("plugin.serialization") apply false
}

val javaVersion = property("java_version").toString().toInt()
kotlin.jvmToolchain(javaVersion)
java.toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
architectury.minecraft = property("minecraft_version") as String

tasks.build {
	dependsOn(project(":neoforge").tasks.shadowJar)
	dependsOn(project(":fabric").tasks.shadowJar)
}

subprojects {
	apply(plugin = "dev.architectury.loom-no-remap")
	apply(plugin = "org.jetbrains.kotlin.plugin.serialization")

	dependencies {
		"minecraft"("net.minecraft:minecraft:${property("minecraft_version")}")
	}

	base {
		archivesName.set(property("archives_base_name") as String)
	}

	tasks.withType<Jar> {
		from(rootProject.projectDir.resolve("LICENSE"))
		archiveClassifier.set("dev")
	}
}

allprojects {
	apply(plugin = "java")
	apply(plugin = "kotlin")
	apply(plugin = "architectury-plugin")
	apply(plugin = "com.gradleup.shadow")

	version = property("mod_version") as String
	group = property("maven_group") as String

	repositories {
		maven(uri("https://maven.terraformersmc.com/"))
		maven(uri("https://maven.gegy.dev"))
		maven(uri("https://maven.isxander.dev/releases"))
		maven(uri("https://maven.architectury.dev/"))

		mavenCentral()
	}
}
