plugins {
	id("com.gradleup.shadow")
}

architectury {
	platformSetupLoomIde()
	fabric()
}

val common = configurations.create("common")
val shadowCommon = configurations.create("shadowCommon")
val developmentFabric = configurations.getByName("developmentFabric")

configurations {
	compileClasspath.get().extendsFrom(common)
	runtimeClasspath.get().extendsFrom(common)
	developmentFabric.extendsFrom(common)
}

dependencies {
	implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")

	common(project(":common")) { isTransitive = false }
	shadowCommon(project(":common", configuration = "transformProductionFabric")) { isTransitive = false }

	implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
	implementation("dev.isxander:yet-another-config-lib:${property("yacl_version")}-fabric")
	implementation("com.terraformersmc:modmenu:${property("fabric_mod_menu_version")}")
	implementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")
}

tasks {
	processResources {
		filesMatching("fabric.mod.json") {
			expand("version" to project.version)
		}
	}

	shadowJar {
		configurations = listOf(shadowCommon)
		archiveClassifier.set("fabric")
	}
}