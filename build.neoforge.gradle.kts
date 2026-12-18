plugins {
	kotlin("jvm")
	java
	id("net.neoforged.moddev")
	//id("net.neoforged.gradle.userdev")
	kotlin("plugin.serialization")
}

repositories {
	maven(uri("https://thedarkcolour.github.io/KotlinForForge/"))
	maven(uri("https://maven.isxander.dev/releases"))
	mavenCentral()
}

sourceSets.main.get().kotlin.exclude("**/fabric/*")

version = property("mod_version") as String + "+" + property("minecraft_version")
group = property("maven_group") as String
base.archivesName = property("archives_base_name") as String

val javaVersion = (property("java_version") as String).toInt()
kotlin.jvmToolchain(javaVersion)
java.toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))

// todo: don't duplicate these between here and fabric
stonecutter {
	replacements.string(current.parsed < "26") {
		replace("GuiGraphicsExtractor", "GuiGraphics")
		replace("extractCameraOverlays", "renderCameraOverlays")
		replace("extractTextureOverlay", "renderTextureOverlay")
	}
	replacements.string(current.parsed < "1.21.11") {
		replace("Identifier", "ResourceLocation")
	}
	val loader = "neoforge"
	constants.match(loader, "fabric", "neoforge")
}

// moddevgradle nonsense (remove on going back to neogradle)
neoForge {
	version = property("neoforge_version") as String
	runs.create("client").client()

	mods {
		create("scope").modSourceSets.add(sourceSets.main)
	}
}

dependencies {
	//implementation("net.neoforged:neoforge:${property("neoforge_version")}")

	implementation("dev.isxander:yet-another-config-lib:${property("yacl_version")}-neoforge")
	implementation("thedarkcolour:kotlinforforge-neoforge:${property("forge_kotlin_version")}")
}

tasks {
	processResources {
		fun prop(name: String) = project.property(name) as String

		filesMatching("scope.mixins.json") {
			expand(
				"java_version" to prop("java_version"),
			)
		}
		filesMatching("META-INF/neoforge.mods.toml") {
			expand(
				"mod_version" to project.version,
				"minecraft_version" to prop("minecraft_version"),
				"neoforge_version" to prop("neoforge_version"),
				"forge_kotlin_version" to prop("forge_kotlin_version")
			)
		}
		exclude("fabric.mod.json")
	}

	jar {
		archiveClassifier.set("neoforge")
		from(rootProject.projectDir.resolve("LICENSE"))
	}
}