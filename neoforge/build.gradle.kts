plugins {
	id("com.gradleup.shadow")
}

architectury {
	platformSetupLoomIde()
	neoForge()
}

val common = configurations.create("common")
val shadowCommon = configurations.create("shadowCommon")
val developmentNeoForge = configurations.getByName("developmentNeoForge")

configurations {
	compileClasspath.get().extendsFrom(common)
	runtimeClasspath.get().extendsFrom(common)
	developmentNeoForge.extendsFrom(common)
}

repositories {
	maven("https://maven.neoforged.net/releases")
	maven("https://thedarkcolour.github.io/KotlinForForge/")
}

dependencies {
	neoForge("net.neoforged:neoforge:${property("neoforge_version")}")

	common(project(":common")) { isTransitive = false }
	shadowCommon(project(":common", configuration = "transformProductionNeoForge")) { isTransitive = false }

	implementation("dev.isxander:yet-another-config-lib:${property("yacl_version")}-neoforge")
	implementation("thedarkcolour:kotlinforforge-neoforge:${property("forge_kotlin_version")}")
}

tasks {
	processResources {
		filesMatching("META-INF/neoforge.mods.toml") {
			expand("mod_version" to project.version)
		}
	}

	shadowJar {
		configurations = listOf(shadowCommon)
		archiveClassifier.set("neoforge")
	}
}