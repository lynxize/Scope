import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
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

allprojects {
	apply(plugin = "java")
	apply(plugin = "kotlin")
	apply(plugin = "architectury-plugin")

	version = property("mod_version") as String
	group = property("maven_group") as String

	base {
		archivesName.set(property("archives_base_name") as String)
	}

	repositories {
		maven(uri("https://maven.terraformersmc.com/"))
		maven(uri("https://maven.gegy.dev"))
		maven(uri("https://maven.isxander.dev/releases"))
		maven(uri("https://maven.architectury.dev/"))

		mavenCentral()
	}
}

subprojects {
	apply(plugin = "dev.architectury.loom-no-remap")
	apply(plugin = "org.jetbrains.kotlin.plugin.serialization")

	dependencies {
		"minecraft"("net.minecraft:minecraft:${property("minecraft_version")}")
	}

	tasks.withType<Jar> {
		from(rootProject.projectDir.resolve("LICENSE"))
		archiveClassifier.set("dev")
	}
}


tasks.register<Jar>("createMultiPlatformJar") {
	// this feels kind of fragile, and honestly I expect the multiplatform jar to break
	// as soon as we add any more dependencies or try to jij something, idk
	// seems to work for now though, so might as well use it
	description = "Crete a multiplatform jar (hopefully)"
	archiveClassifier.set("multiplatform")
	duplicatesStrategy = DuplicatesStrategy.EXCLUDE

	val shadowTasks = listOf(project(":fabric"), project(":neoforge")).map { it.tasks.shadowJar }
	dependsOn(shadowTasks)
	from(shadowTasks.map { zipTree(it.get().archiveFile) })
}

tasks.register<Copy>("copyJars") {
	description = "Copy all platform jars to root project output"
	dependsOn("createMultiPlatformJar")
	from(subprojects.map { it.tasks.withType<ShadowJar>() })
	into(tasks.jar.get().archiveFile.get().asFile.parentFile)
}

tasks.build {
	dependsOn("copyJars")
}

tasks.test.get().enabled = false
tasks.jar.get().enabled = false