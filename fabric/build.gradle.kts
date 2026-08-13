architectury {
	platformSetupLoomIde()
	fabric()
}

loom {
	accessWidenerPath.set(project(":common").loom.accessWidenerPath)
}

val common by configurations.registering
val shadowCommon by configurations.registering
configurations {
	configurations.compileClasspath.get().extendsFrom(common.get())
	configurations.runtimeClasspath.get().extendsFrom(common.get())
	configurations["developmentFabric"].extendsFrom(common.get())
}


dependencies {
	implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
	implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
	implementation("com.terraformersmc:modmenu:${property("fabric_mod_menu_version")}")
	implementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")

	common(project(":common")) { isTransitive = false }
	shadowCommon(project(":common", configuration = "transformProductionFabric")) { isTransitive = false }

	implementation("dev.isxander:yet-another-config-lib:${property("yacl_version")}-fabric")
}

tasks {
	processResources {
		inputs.property("version", project.version)

		filesMatching("fabric.mod.json") {
			expand("version" to project.version)
		}
	}

	shadowJar {
		exclude("architectury.common.json")
		configurations = listOf(shadowCommon.get())
		from(rootProject.file("LICENSE"))
		archiveClassifier.set("fabric")
	}

	jar {
		archiveClassifier.set("dev")
	}
}